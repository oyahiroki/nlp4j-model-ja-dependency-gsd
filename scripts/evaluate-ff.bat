@echo off
setlocal
cd /d "%~dp0.." || exit /b 1
set "MODELS=src\main\resources\nlp4j\model\ja\dependency\gsd"
set "SPLIT=%~1"
if "%SPLIT%"=="" set "SPLIT=dev"
if not "%SPLIT%"=="dev" if not "%SPLIT%"=="test" exit /b 2
if "%~2"=="work" set "MODELS=work"
if not "%~2"=="" if not "%~2"=="work" if not "%~2"=="bundled" exit /b 2
call opennlp.bat FeedforwardDependencyParserEvaluator.conllu -model "%MODELS%\ja-depparse-gsd-ff.bin" -data "data\ja_gsd-ud-%SPLIT%.conllu" -tagset u
exit /b %errorlevel%
