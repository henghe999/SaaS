$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$mvn = Join-Path $root ".tools\apache-maven-3.9.9\bin\mvn.cmd"

if (-not (Test-Path $mvn)) {
    throw "Maven not found: $mvn"
}

Write-Host "Installing dependent modules into local Maven repository..." -ForegroundColor Cyan
& $mvn -DskipTests install

Write-Host "Starting platform service..." -ForegroundColor Green
& $mvn -f (Join-Path $root "cloudpos-platform\pom.xml") spring-boot:run
