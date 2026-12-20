@echo off
setlocal
cd /d "%~dp0.." || exit /b 1
if not exist data mkdir data
set "BASE=https://raw.githubusercontent.com/UniversalDependencies/UD_Japanese-GSD/c662dc96ed5ee5ac0fc8b5e44261557e431f50e6"
for %%S in (train dev test) do (
  curl.exe -fsSL --retry 3 "%BASE%/ja_gsd-ud-%%S.conllu" -o "data\ja_gsd-ud-%%S.conllu.part" || exit /b 1
  move /Y "data\ja_gsd-ud-%%S.conllu.part" "data\ja_gsd-ud-%%S.conllu" >nul || exit /b 1
)
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; Get-Content scripts/data.sha256 | ForEach-Object { $hash,$name = $_ -split '\s+'; if ((Get-FileHash -Algorithm SHA256 ('data/'+$name)).Hash -ne $hash) { throw $name }; Write-Host $name OK }"
exit /b %errorlevel%
