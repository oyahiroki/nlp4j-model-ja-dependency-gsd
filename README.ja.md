# NLP4J 日本語依存構造解析モデル

JDK 21、Maven 3.9系で利用できます。2種類の学習済みモデルをJARに同梱しているので、再学習は不要です。入力には、分割済みの単語と同じ長さのUPOS配列を用意します。生の日本語テキストを分割する機能や辞書は含みません。

## Windows で動作確認

ZIPを展開し、pom.xml のあるフォルダーでコマンドプロンプトを開きます。

```bat
java -version
mvn -version
mvn clean install
mvn -q test-compile exec:java
mvn -q test-compile exec:java -Dexec.args=me
```

最初の実行でMavenが依存ライブラリを取得します。文字化けする場合は `chcp 65001` を実行し、端末をUTF-8にしてください。Eclipseでは「既存 Maven プロジェクト」として取り込み、src/test/java の JapaneseGsdExample をJavaアプリケーションとして実行できます。

## Java API

別プロジェクトから利用するときは、ローカルインストール後に [READMEのdependencyとJavaコード](README.md#use-from-another-project) を使います。OpenNLPの DependencyParser が返ります。

| メソッド | モデル |
|---|---|
| `JapaneseGsdModel.createParser()` | Feedforward（既定） |
| `JapaneseGsdModel.createFeedforwardParser()` | Feedforward |
| `JapaneseGsdModel.createMaximumEntropyParser()` | 最大エントロピー |

各メソッドは呼び出しごとにモデルを読み込みます。複数文を順番に解析する場合は生成したパーサーを再利用します。

「私は本を読みます。」では、Javaで「読み」の添字は4、CoNLL-UのIDは5です。Javaでは文の根を DependencyArc.ROOT_HEAD と照合します。CoNLL-Uでは根のHEADは0です。Javaサンプルは入力したUPOSを4列目に出力します。OpenNLP標準CLIでは入力タグが5列目に出ます。

## 再評価と再学習

この手順でのみOpenNLP 3.0.1のCLIを使います。bin にPATHを通してください。サンプル入力は examples/input.txt にあります。

```bat
scripts\parse-ff.bat
scripts\parse-me.bat
scripts\download.bat
scripts\evaluate-ff.bat dev
scripts\evaluate-me.bat dev
scripts\evaluate-ff.bat test
scripts\evaluate-me.bat test
```

再学習は必要なモデルだけ実行できます。work フォルダーにある同名の結果は上書きされます。

```bat
scripts\train-ff.bat
scripts\train-me.bat
scripts\evaluate-ff.bat dev work
scripts\evaluate-me.bat dev work
```

評価コマンドの第2引数を省略すると同梱モデルを使います。再学習の結果を採用する場合だけ、work 内の .bin を src/main/resources/nlp4j/model/ja/dependency/gsd/ にコピーし、評価記録とハッシュ値を更新してビルドしてください。WSLでのコマンドは [英語版](README.md#reproduce) にあります。

## 配布に関する設定

コードはApache-2.0、同梱モデルはCC BY-SA 4.0です。[NOTICE](NOTICE) に出典と変更内容を記載しています。
学習データは別途取得します。[評価記録](docs/MODELS.md) は正解の単語分割・品詞を使った結果です。

`mvn -Prelease clean verify` で通常のJARに加えてソースとJavadocのJARを生成します。署名や公開は行いません。公開前にpom.xmlのSCM URL、開発者情報と配布条件を確認してください。
