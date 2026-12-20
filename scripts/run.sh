#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
base=https://raw.githubusercontent.com/UniversalDependencies/UD_Japanese-GSD/c662dc96ed5ee5ac0fc8b5e44261557e431f50e6
models=src/main/resources/nlp4j/model/ja/dependency/gsd
if [[ ${1:-} == download ]]; then
  mkdir -p data
  (cd data
   for split in train dev test; do
     file=ja_gsd-ud-$split.conllu
     curl -fsSL --retry 3 "$base/$file" -o "$file.part"
     mv "$file.part" "$file"
   done
   sha256sum -c ../scripts/data.sha256)
  exit 0
fi
case ${2:-} in
  ff) name=ja-depparse-gsd-ff.bin; train=FeedforwardDependencyParserTrainer; evaltool=FeedforwardDependencyParserEvaluator; parser=FeedforwardDependencyParser ;;
  me) name=ja-depparse-gsd.bin; train=DependencyParserTrainerME; evaltool=DependencyParserEvaluator; parser=DependencyParserME ;;
  *) echo 'Usage: run.sh download | train {ff|me} | evaluate {ff|me} [dev|test] [bundled|work] | parse {ff|me}' >&2; exit 2 ;;
esac
case "$1" in
  train)
    mkdir -p work
    opennlp "$train.conllu" -lang jpn -data data/ja_gsd-ud-train.conllu -model "work/$name" -tagset u ;;
  evaluate)
    split=${3:-dev}
    [[ $split == dev || $split == test ]] || exit 2
    case ${4:-bundled} in bundled) ;; work) models=work ;; *) exit 2 ;; esac
    opennlp "$evaltool.conllu" -model "$models/$name" -data "data/ja_gsd-ud-$split.conllu" -tagset u ;;
  parse) opennlp "$parser" "$models/$name" < examples/input.txt ;;
  *) exit 2 ;;
esac
