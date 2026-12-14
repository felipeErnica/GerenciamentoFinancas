param(
    [string]$ReleasesUrl = "http://192.168.0.234:5005/releases"
)

$ErrorActionPreference = 'Stop'
$ReleasesUrl = $ReleasesUrl.TrimEnd('/')

$javawCmd = Get-Command javaw.exe -ErrorAction SilentlyContinue
if (-not $javawCmd) {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\javaw.exe'))) {
        $javawPath = Join-Path $env:JAVA_HOME 'bin\javaw.exe'
    } else {
        Write-Error "Java (javaw.exe) não encontrado. Instale o JDK/JRE 21+ antes de continuar."
        exit 1
    }
} else {
    $javawPath = $javawCmd.Source
}

$baseDir = Join-Path $env:LOCALAPPDATA 'GerenciamentoFinancas'
$currentDir = Join-Path $baseDir 'current'
$previousDir = Join-Path $baseDir 'previous'
$stagingDir = Join-Path $baseDir 'staging'

$tmpDir = Join-Path ([System.IO.Path]::GetTempPath()) ("gf-install-" + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force -Path $tmpDir | Out-Null

try {
    Write-Host "Consultando versão mais recente em $ReleasesUrl/latest.json ..."
    $manifest = Invoke-RestMethod -Uri "$ReleasesUrl/latest.json" -UseBasicParsing
    $version = $manifest.version
    $fileName = $manifest.fileName
    $downloadUrl = if ($manifest.downloadUrl) {
        if ($manifest.downloadUrl -match '^https?://') { $manifest.downloadUrl } else { "$ReleasesUrl/$($manifest.downloadUrl.TrimStart('/'))" }
    } else {
        "$ReleasesUrl/$fileName"
    }

    $zipPath = Join-Path $tmpDir $fileName
    Write-Host "Baixando Gerenciamento de Finanças v$version ($fileName)..."
    Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath -UseBasicParsing

    if ($manifest.sha256) {
        $actualHash = (Get-FileHash -Path $zipPath -Algorithm SHA256).Hash
        if ($actualHash.ToLowerInvariant() -ne $manifest.sha256.ToLowerInvariant()) {
            throw "SHA-256 inválido! Esperado: $($manifest.sha256) | Recebido: $actualHash"
        }
        Write-Host "Integridade SHA-256 verificada."
    }

    New-Item -ItemType Directory -Force -Path $baseDir | Out-Null
    if (Test-Path $stagingDir) { Remove-Item -Recurse -Force $stagingDir }

    $extractDir = Join-Path $tmpDir 'extract'
    Expand-Archive -Path $zipPath -DestinationPath $extractDir -Force

    $topDirs = Get-ChildItem -Path $extractDir -Directory
    if ($topDirs.Count -eq 1 -and (Test-Path (Join-Path $topDirs[0].FullName 'lib'))) {
        Move-Item -Force $topDirs[0].FullName $stagingDir
    } else {
        Move-Item -Force $extractDir $stagingDir
    }

    if (Test-Path $previousDir) { Remove-Item -Recurse -Force $previousDir }
    if (Test-Path $currentDir) { Move-Item -Force $currentDir $previousDir }
    Move-Item -Force $stagingDir $currentDir

    $iconPath = Join-Path $baseDir 'main_icon.ico'
    try {
        Invoke-WebRequest -Uri "$ReleasesUrl/main_icon.ico" -OutFile $iconPath -UseBasicParsing
    } catch {
        Write-Warning "Não foi possível baixar o ícone do servidor."
    }

    $mainClass = 'com.santacarolina.GerenciamentoFinancas'
    $guiLauncher = Join-Path $currentDir 'bin\GerenciamentoFinancas-gui.bat'
    $guiContent = "@echo off`r`nstart `"`" `"$javawPath`" -cp `"%~dp0..\lib\*`" $mainClass`r`n"
    Set-Content -Path $guiLauncher -Value $guiContent -Encoding ASCII

    $wsh = New-Object -ComObject WScript.Shell
    $targets = @(
        [Environment]::GetFolderPath('Programs'),
        [Environment]::GetFolderPath('Desktop')
    )
    foreach ($folder in $targets) {
        if ([string]::IsNullOrWhiteSpace($folder) -or -not (Test-Path $folder)) { continue }
        $lnkPath = Join-Path $folder 'Gerenciamento de Finanças.lnk'
        $shortcut = $wsh.CreateShortcut($lnkPath)
        $shortcut.TargetPath = $javawPath
        $shortcut.Arguments = '-cp "' + (Join-Path $currentDir 'lib\*') + '" ' + $mainClass
        $shortcut.WorkingDirectory = $currentDir
        if (Test-Path $iconPath) { $shortcut.IconLocation = "$iconPath,0" }
        $shortcut.Description = 'Sistema de Gerenciamento de Finanças'
        $shortcut.Save()
    }

    Write-Host "Gerenciamento de Finanças v$version instalado com sucesso em $currentDir"
} finally {
    if (Test-Path $tmpDir) { Remove-Item -Recurse -Force $tmpDir -ErrorAction SilentlyContinue }
}
