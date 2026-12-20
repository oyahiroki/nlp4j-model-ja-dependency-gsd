@echo off
setlocal
cd /d "%~dp0.." || exit /b 1
set "MODELS=src\main\resources\nlp4j\model\ja\dependency\gsd"
if not exist work mkdir work
call opennlp.bat DependencyParserTrainerME.conllu -lang jpn -data data\ja_gsd-ud-train.conllu -model work\ja-depparse-gsd.bin -tagset u
exit /b %errorlevel%
