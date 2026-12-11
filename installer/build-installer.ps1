# Prepara o stage e compila o instalador Inno Setup do Chamar Senha.
param(
    [string]$AppVersion = "1.0.0",
    [string]$IsccPath = ""
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$stageDir = Join-Path $projectRoot "target\installer\Chamar Senha"
$distDir = Join-Path $projectRoot "target\dist"
$iconSource = Join-Path $projectRoot "src\br\com\onesys\chamarsenha\resources\logo_chamar_senha.ico"

Push-Location $projectRoot
try {
    Write-Host "Compilando o projeto Maven..."
    & mvn -q -DskipTests package
    if ($LASTEXITCODE -ne 0) {
        throw "Falha ao compilar o projeto Maven."
    }

    $jarFile = Get-ChildItem -Path (Join-Path $projectRoot "target") -Filter "chamarsenha-*.jar" |
        Where-Object { $_.Name -notlike "*-sources.jar" -and $_.Name -notlike "*-javadoc.jar" } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if (-not $jarFile) {
        throw "JAR do aplicativo nao encontrado em target\"
    }

    if (Test-Path $stageDir) {
        Remove-Item -Path $stageDir -Recurse -Force
    }
    New-Item -ItemType Directory -Force -Path $stageDir | Out-Null
    New-Item -ItemType Directory -Force -Path (Join-Path $stageDir "lib") | Out-Null

    Copy-Item -Path $jarFile.FullName -Destination (Join-Path $stageDir "ChamarSenha.jar") -Force
    Copy-Item -Path (Join-Path $projectRoot "lib\*") -Destination (Join-Path $stageDir "lib") -Force
    Copy-Item -Path $iconSource -Destination (Join-Path $stageDir "logo_chamar_senha.ico") -Force

    Write-Host "Stage criado em: $stageDir"

    $compiler = $IsccPath
    if ([string]::IsNullOrWhiteSpace($compiler)) {
        $candidates = @(
            "${env:ProgramFiles(x86)}\Inno Setup 6\ISCC.exe",
            "$env:ProgramFiles\Inno Setup 6\ISCC.exe"
        )
        foreach ($candidate in $candidates) {
            if (Test-Path $candidate) {
                $compiler = $candidate
                break
            }
        }
    }

    if ([string]::IsNullOrWhiteSpace($compiler) -or -not (Test-Path $compiler)) {
        throw "Inno Setup nao encontrado. Informe -IsccPath ou instale o Inno Setup 6."
    }

    New-Item -ItemType Directory -Force -Path $distDir | Out-Null

    $issFile = Join-Path $PSScriptRoot "inno\chamarsenha.iss"
  & $compiler "/DAppVersion=$AppVersion" $issFile
    if ($LASTEXITCODE -ne 0) {
        throw "Falha ao compilar o instalador Inno Setup."
    }

    Write-Host "Instalador gerado em: $distDir"
}
finally {
    Pop-Location
}