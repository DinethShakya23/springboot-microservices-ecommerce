# Launch the React frontend in the background
$root = $PSScriptRoot | Split-Path -Parent
Set-Location $root

if (!(Test-Path "logs")) { New-Item -ItemType Directory -Path "logs" | Out-Null }

$outLog = Join-Path $root "logs\frontend.log"
$errLog = Join-Path $root "logs\frontend-error.log"
$frontendDir = Join-Path $root "frontend"

Start-Process -FilePath "cmd.exe" -ArgumentList "/c","cd /d `"$frontendDir`" && npm run dev" -WindowStyle Hidden -RedirectStandardOutput $outLog -RedirectStandardError $errLog
