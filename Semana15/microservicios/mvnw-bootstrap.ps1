$ErrorActionPreference = 'Stop'
$MavenVersion = '3.10.2'
$MavenHome = Join-Path $env:USERPROFILE ".m2\wrapper\apache-maven-$MavenVersion"
$MavenCmd = Join-Path $MavenHome 'bin\mvn.cmd'

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Error 'Java no está disponible. Instala un JDK compatible y abre una terminal nueva.'
    exit 1
}

if (-not (Test-Path $MavenCmd)) {
    $WrapperRoot = Join-Path $env:USERPROFILE '.m2\wrapper'
    $ZipPath = Join-Path $env:TEMP "apache-maven-$MavenVersion-bin.zip"
    $BaseUrl = "https://dlcdn.apache.org/maven/maven-3/$MavenVersion/binaries/apache-maven-$MavenVersion-bin.zip"
    $ChecksumUrl = "https://downloads.apache.org/maven/maven-3/$MavenVersion/binaries/apache-maven-$MavenVersion-bin.zip.sha512"
    New-Item -ItemType Directory -Force -Path $WrapperRoot | Out-Null
    Write-Host "Descargando Apache Maven $MavenVersion (solo la primera vez)..."
    Invoke-WebRequest -UseBasicParsing -Uri $BaseUrl -OutFile $ZipPath
    $ExpectedHash = ((Invoke-WebRequest -UseBasicParsing -Uri $ChecksumUrl).Content.Trim() -split '\s+')[0].ToLowerInvariant()
    $ActualHash = (Get-FileHash -LiteralPath $ZipPath -Algorithm SHA512).Hash.ToLowerInvariant()
    if ($ActualHash -ne $ExpectedHash) {
        Remove-Item -LiteralPath $ZipPath -Force
        throw 'La verificación SHA-512 de Maven falló; no se instalará el archivo descargado.'
    }
    Expand-Archive -LiteralPath $ZipPath -DestinationPath $WrapperRoot -Force
    Remove-Item -LiteralPath $ZipPath -Force
}

if (-not (Test-Path $MavenCmd)) {
    Write-Error "No se encontró mvn.cmd en $MavenHome después de extraer Maven."
    exit 1
}

& $MavenCmd @args
exit $LASTEXITCODE
