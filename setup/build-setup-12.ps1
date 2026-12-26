param([int]$Part = 0)
$ErrorActionPreference = "Stop"

$root  = "C:\фиксы zimcut\фикс 6"
$setup = Join-Path $root "setup"
$src   = Join-Path $setup "payload-src"
$docs  = Join-Path $setup "docs"
$build = Join-Path $setup "build\ZimCut"
$out   = Join-Path $setup "out"
$tmp   = Join-Path $env:TEMP "zimcut-setup-build"
$csc   = "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'

$ver   = "1.2"

Add-Type -AssemblyName System.IO.Compression.FileSystem

function Zip-Dir([string]$dir, [string]$zip) {
    if (Test-Path $zip) { Remove-Item $zip -Force }
    [IO.Compression.ZipFile]::CreateFromDirectory($dir, $zip, [IO.Compression.CompressionLevel]::Optimal, $false)
}

function Sync-Payload {
    Write-Host "== sync payload-src from build"
    Copy-Item (Join-Path $build "ZimCut.exe") $src -Force
    Copy-Item (Join-Path $build "app\*") (Join-Path $src "app") -Recurse -Force
    if (Test-Path (Join-Path $src "runtime")) { Remove-Item (Join-Path $src "runtime") -Recurse -Force }
    New-Item -ItemType Directory -Force -Path (Join-Path $src "runtime") | Out-Null
    Copy-Item (Join-Path $build "runtime\*") (Join-Path $src "runtime") -Recurse -Force
    Copy-Item (Join-Path $root "zimcut.ico") $src -Force
    Copy-Item (Join-Path $root "zimundo.ico") $src -Force
    Copy-Item (Join-Path $docs "README.md") $src -Force
    Copy-Item (Join-Path $docs "screenshot.png") $src -Force
    Copy-Item (Join-Path $docs "LICENSE.txt") $src -Force
    if (Test-Path (Join-Path $src "GUIDE.md")) { Remove-Item (Join-Path $src "GUIDE.md") -Force }

    Write-Host "== build uninstaller"
    & $csc /nologo /target:winexe /win32icon:"$(Join-Path $root 'zimcut.ico')" `
        /out:"$(Join-Path $src 'ZimCutUninstall.exe')" (Join-Path $setup "src\Uninstall.cs")
    if ($LASTEXITCODE -ne 0) { throw "uninstaller compile failed" }
    Copy-Item (Join-Path $src "ZimCutUninstall.exe") $out -Force
}

function Make-Setup([string]$payloadDir, [string]$payloadZip, [string]$exeName) {
    Write-Host "== payload zip: $payloadZip"
    Zip-Dir $payloadDir $payloadZip
    Write-Host "== compile setup: $exeName"
    & $csc /nologo /target:winexe /win32icon:"$(Join-Path $root 'zimcut.ico')" `
        /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll `
        /resource:"$payloadZip,payload.zip" `
        /resource:"$(Join-Path $setup 'img\appicon.ico'),appicon.ico" `
        /out:"$(Join-Path $out $exeName)" (Join-Path $setup "src\Setup.cs")
    if ($LASTEXITCODE -ne 0) { throw "setup compile failed: $exeName" }
}

function Make-Portable([string]$payloadDir, [string]$zipName) {
    $stage = Join-Path $tmp ("stage-" + [IO.Path]::GetFileNameWithoutExtension($zipName))
    if (Test-Path $stage) { Remove-Item $stage -Recurse -Force }
    $appDir = Join-Path $stage ("ZimCut-" + $ver)
    New-Item -ItemType Directory -Force -Path $appDir | Out-Null
    Copy-Item (Join-Path $payloadDir "*") $appDir -Recurse -Force
    Write-Host "== portable zip: $zipName"
    Zip-Dir $appDir (Join-Path $setup $zipName)
    Remove-Item $stage -Recurse -Force
}

New-Item -ItemType Directory -Force -Path $tmp | Out-Null
New-Item -ItemType Directory -Force -Path $out | Out-Null

if ($Part -eq 1) {
    Sync-Payload

    $noff = Join-Path $tmp "payload-noff"
    if (Test-Path $noff) { Remove-Item $noff -Recurse -Force }
    Write-Host "== copy payload (no ffmpeg)"
    Copy-Item $src $noff -Recurse -Force
    Remove-Item (Join-Path $noff "app\ffmpeg") -Recurse -Force -ErrorAction SilentlyContinue
    Remove-Item (Join-Path $noff "LICENSE-ffmpeg.txt") -Force -ErrorAction SilentlyContinue

    Make-Setup $noff (Join-Path $tmp "payload-noff.zip") "ZimCut-Setup-$ver.exe"
    Make-Portable $noff "ZimCut-$ver.zip"
    Write-Host "PART 1 DONE"
}

if ($Part -eq 2) {
    Make-Setup $src (Join-Path $tmp "payload-ff.zip") "ZimCut-Setup-$ver-ffmpeg.exe"
    Make-Portable $src "ZimCut-$ver-ffmpeg.zip"
    Write-Host "PART 2 DONE"
}

Get-ChildItem $out | Select-Object Name, Length | Format-Table -AutoSize
Get-ChildItem $setup -File -Filter "ZimCut-$ver*.zip" | Select-Object Name, Length | Format-Table -AutoSize
