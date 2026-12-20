@echo off
setlocal
cd /d "%~dp0.." || exit /b 1
set "MODELS=src\main\resources\nlp4j\model\ja\dependency\gsd"
call opennlp.bat FeedforwardDependencyParser "%MODELS%\ja-depparse-gsd-ff.bin" < examples\input.txt
exit /b %errorlevel%
