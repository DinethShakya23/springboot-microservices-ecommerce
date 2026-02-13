# Launch a Spring Boot service in the background
param(
    [string]$Service,
    [string]$Args
)

$root = $PSScriptRoot | Split-Path -Parent
Set-Location $root

if (!(Test-Path "logs")) { New-Item -ItemType Directory -Path "logs" | Out-Null }

$outLog = Join-Path $root "logs/$Service.log"
$errLog = Join-Path $root "logs/$Service-error.log"

Start-Process -FilePath ".\mvnw.cmd" -ArgumentList $Args -WindowStyle Hidden -RedirectStandardOutput $outLog -RedirectStandardError $errLog
