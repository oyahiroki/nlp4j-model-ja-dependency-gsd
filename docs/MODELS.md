# Model card · UD Japanese-GSD

These are newly trained OpenNLP 3.0.1 models. Their binary metadata may differ from other runs.
The evaluation below was run on the files in this distribution. See [model digests](models.sha256).

## Attachment scores

UAS counts correct heads. LAS requires both the head and the dependency label.
Gold token boundaries and UPOS tags are supplied. Errors introduced by an external tokenizer
or POS tagger are outside this evaluation.

| Model | Split | Tokens | UAS | LAS | Non-punctuation tokens | UAS excl. punct. | LAS excl. punct. |
|---|---|---:|---:|---:|---:|---:|---:|
| Feedforward | dev | 12287 | 93.13% | 91.46% | 11121 | 92.67% | 90.83% |
| MaxEnt | dev | 12287 | 87.44% | 82.37% | 11121 | 86.54% | 80.97% |
| Feedforward | test | 13034 | 91.88% | 90.22% | 11743 | 91.50% | 89.66% |
| MaxEnt | test | 13034 | 86.94% | 81.95% | 11743 | 86.22% | 80.76% |

## Training

- [UD Japanese-GSD](https://github.com/UniversalDependencies/UD_Japanese-GSD/tree/c662dc96ed5ee5ac0fc8b5e44261557e431f50e6), train split only. [Data digests](../scripts/data.sha256).
- OpenJDK 21, language jpn, tagset u. Default CLI options, no external word vectors.
- DependencyParserTrainerME.conllu used cutoff 5 and 100 iterations.
- FeedforwardDependencyParserTrainer.conllu used 10 epochs without beam refinement.
- Both arc-standard trainers skipped 39 non-projective examples. The models predict projective trees.
- Input should follow the UD Japanese-GSD segmentation convention. User dictionary merges can affect accuracy.
- The example below is a smoke test. Compare the first token with the MaxEnt output, which attaches 私 to 本.

## Feedforward example (OpenNLP CLI)

```text
1	私	_	_	PRON	_	5	nsubj	_	_
2	は	_	_	ADP	_	1	case	_	_
3	本	_	_	NOUN	_	5	obj	_	_
4	を	_	_	ADP	_	3	case	_	_
5	読み	_	_	VERB	_	0	root	_	_
6	ます	_	_	AUX	_	5	aux	_	_
7	。	_	_	PUNCT	_	5	punct	_	_
```

[Training and evaluation commands](../README.md#reproduce) · [Attribution](../NOTICE)
