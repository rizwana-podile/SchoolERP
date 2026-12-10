$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Write-Host "Starting SCHOLARIO Backend (port 8085) and Frontend (port 5175)..."
if (Test-Path "C:\Users\user\tools\jdk17\jdk-17.0.21.1+2") {
    $env:JAVA_HOME = "C:\Users\user\tools\jdk17\jdk-17.0.21.1+2"
    $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
}
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\backend'; java -jar target\scholario-erp-backend-1.0.0.jar"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\frontend'; npm run dev"
