# Japanese dependency parsing with Apache OpenNLP and UD Japanese-GSD

[Java example](#use-from-another-project) · [Model card and evaluation](docs/MODELS.md) · [Attribution](NOTICE)

`nlp4j-model-ja-dependency-gsd` packages two Japanese dependency models trained with
[Apache OpenNLP](https://opennlp.apache.org/) on
[UD Japanese-GSD](https://github.com/UniversalDependencies/UD_Japanese-GSD).
A single Maven dependency gives your application a ready-to-use OpenNLP
`DependencyParser`. You can skip downloading the corpus, training a model and
managing model files at runtime.

For example, given the words and part-of-speech tags for **私は本を読みます。**
(“I read a book.”), the default model identifies **私** (“I”) as the subject
and **本** (“book”) as the object of **読み** (“read”).

## How the data, parser and JAR fit together

### UD Japanese-GSD provides the training examples

[UD Japanese-GSD](https://universaldependencies.org/treebanks/ja_gsd/index.html)
is a Japanese treebank, a collection of sentences annotated with grammatical
relationships. Its sentences come from Google Universal Dependency Treebanks 2.0.
The project follows the Japanese conventions of [Universal Dependencies](https://universaldependencies.org/)
and uses word boundaries based on Japanese short units (SUW).

Each sentence in the [CoNLL-U files](https://universaldependencies.org/format.html)
records both the input to the parser and the answers it learns to predict.

| CoNLL-U field | Role | Example from 私は本を読みます。 |
|---|---|---|
| `FORM` | Input word | 本 (book) |
| `UPOS` | Input Universal POS tag | `NOUN` |
| `HEAD` | Predicted index of the governing word | `5` (読み) |
| `DEPREL` | Predicted relation to that word | `obj` (object) |

### Apache OpenNLP learns and predicts the relationships

OpenNLP 3.0.1 reads the treebank directly. The training scripts select UPOS
with `-tagset u` and train a feedforward network and a maximum entropy model
on the same training split. The development split supports model comparison.
The separate test split measures how well each model parses unseen sentences.

### NLP4J makes the trained models available to Java applications

[JapaneseGsdModel](src/main/java/nlp4j/model/ja/dependency/gsd/JapaneseGsdModel.java)
loads the selected model from the JAR and returns OpenNLP's standard
`DependencyParser`. Both models use the same API, so switching models requires
only a change to the factory call.

| Model | Factory method | Test UAS | Test LAS |
|---|---|---:|---:|
| Feedforward (default) | `createParser()` | 91.88% | 90.22% |
| Maximum entropy | `createMaximumEntropyParser()` | 86.94% | 81.95% |

UAS measures correct heads. LAS requires both the correct head and relation.
These scores include punctuation and use the treebank's gold word boundaries
and UPOS tags. For raw Japanese text, first tokenize each sentence and assign
one UPOS tag per token. Differences in segmentation or tagging can affect accuracy.

## Build and run

From the directory containing pom.xml, use JDK 21 and Maven 3.9.x.

```shell
mvn clean install
mvn -q test-compile exec:java
mvn -q test-compile exec:java -Dexec.args=me
```

The first build downloads Maven dependencies. The examples print CoNLL-U for 私は本を読みます。
The Java example fills UPOS in column 4. The native OpenNLP CLI echoes input tags in XPOS (column 5).
To build source and Javadoc archives locally, run `mvn -Prelease clean verify`.
The profile does not sign or publish artifacts. Verify SCM and developer details before release.

## Use from another project

After local installation, add the following to your Maven dependencies.

```xml
<dependency>
  <groupId>org.nlp4j</groupId>
  <artifactId>nlp4j-model-ja-dependency-gsd</artifactId>
  <version>0.1.0.0</version>
</dependency>
```

```java
import java.io.IOException;
import nlp4j.model.ja.dependency.gsd.JapaneseGsdModel;
import opennlp.tools.depparse.DependencyArc;

public class Example {
    public static void main(String[] args) throws IOException {
        var parser = JapaneseGsdModel.createParser();
        String[] words = {"私", "は", "本", "を", "読み", "ます", "。"};
        String[] upos = {"PRON", "ADP", "NOUN", "ADP", "VERB", "AUX", "PUNCT"};
        var tree = parser.parse(words, upos);
        for (var arc : tree.arcs()) {
            String head = arc.head() == DependencyArc.ROOT_HEAD ? "ROOT" : words[arc.head()];
            System.out.printf("%s -> %s (%s)%n", words[arc.dependent()], head, arc.relation());
        }
    }
}
```

For the default model, the example prints the following dependencies.

```text
私 -> 読み (nsubj)
は -> 私 (case)
本 -> 読み (obj)
を -> 本 (case)
読み -> ROOT (root)
ます -> 読み (aux)
。 -> 読み (punct)
```

Use `createFeedforwardParser()` or `createMaximumEntropyParser()` for explicit selection.
Each call loads one model. Reuse the parser for subsequent sentences. Java indices start at zero.
See [the runnable example](src/test/java/nlp4j/model/ja/dependency/gsd/JapaneseGsdExample.java)
for conversion to one-based CoNLL-U with root 0.

### Examples

| Example | Description |
|---|---|
| [JapaneseGsdExample1_FF.java](https://github.com/oyahiroki/nlp4j-model-ja-dependency-gsd/blob/main/src/test/java/nlp4j/model/ja/dependency/gsd/JapaneseGsdExample1_FF.java) | Feedforward dependency parser (default) |
| [JapaneseGsdExample2_ME.java](https://github.com/oyahiroki/nlp4j-model-ja-dependency-gsd/blob/main/src/test/java/nlp4j/model/ja/dependency/gsd/JapaneseGsdExample2_ME.java) | Maximum entropy dependency parser |

Both examples use the same Japanese sentence and UPOS tags, allowing a direct comparison of the two parsing models. Expected output is included as comments in each source file.



## Reproduce

Install [Apache OpenNLP 3.0.1](https://opennlp.apache.org/download.html) and put its bin directory on PATH.
Run these from the project root. The download script uses curl and checks the SHA-256 of all three splits.
Windows also uses PowerShell. Linux uses sha256sum.

| Task | Windows cmd.exe | Linux / WSL |
|---|---|---|
| Parse example | `scripts\parse-ff.bat` | `bash scripts/run.sh parse ff` |
| Fetch train, dev and test | `scripts\download.bat` | `bash scripts/run.sh download` |
| Score packaged weights | `scripts\evaluate-ff.bat dev` | `bash scripts/run.sh evaluate ff dev` |
| Retrain under work/ | `scripts\train-ff.bat` | `bash scripts/run.sh train ff` |
| Score local weights | `scripts\evaluate-ff.bat test work` | `bash scripts/run.sh evaluate ff test work` |

Replace ff with me for maximum entropy. Choose dev for tuning and test for final evaluation.
Training uses OpenNLP defaults and overwrites the corresponding file in work/.
To ship new weights, explicitly copy them into src/main/resources/nlp4j/model/ja/dependency/gsd/,
update the model card, hashes and regression tests, then rebuild.

## Licensing

Code and scripts use [Apache-2.0](LICENSE). The model files use
[CC BY-SA 4.0](LICENSE-CC-BY-SA-4.0.txt). Preserve the [attribution](NOTICE)
and identify changes when redistributing. UD Japanese-GSD data is downloaded separately.
