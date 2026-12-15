package com.santacarolina.updater;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.santacarolina.GerenciamentoFinancas;
import com.santacarolina.util.PathResolver;
import com.santacarolina.util.SingleInstanceLock;

/**
 * Aplica a atualização extraída em {@code <base>/staging} substituindo {@code <base>/current}
 * fora do processo Java (com backup/rollback em {@code <base>/previous}) e reinicia o aplicativo.
 */
public final class UpdateApplier {

    public static final String INSTALL_DIR_PROPERTY = "financas.installDir";
    private static final String APP_NAME = "GerenciamentoFinancas";
    private static final String MAIN_CLASS = GerenciamentoFinancas.class.getName();
    private static final String UPDATE_LOG_FILE = "last-update.log";

    private static final Logger logger = LogManager.getLogger(UpdateApplier.class);

    private UpdateApplier() {}

    public static Optional<Path> detectInstallBaseDir() {
        String override = System.getProperty(INSTALL_DIR_PROPERTY);
        if (!StringUtils.isBlank(override)) {
            return Optional.of(Paths.get(override).toAbsolutePath().normalize());
        }

        try {
            URL location = GerenciamentoFinancas.class.getProtectionDomain().getCodeSource().getLocation();
            if (location == null) return Optional.empty();
            Path codePath = Paths.get(location.toURI()).toAbsolutePath().normalize();
            if (!Files.isRegularFile(codePath) || !codePath.getFileName().toString().endsWith(".jar")) {
                return Optional.empty();
            }

            Path libDir = codePath.getParent();
            if (libDir == null || !"lib".equalsIgnoreCase(libDir.getFileName().toString())) {
                return Optional.empty();
            }

            Path currentDir = libDir.getParent();
            if (currentDir == null || !"current".equalsIgnoreCase(currentDir.getFileName().toString())) {
                return Optional.empty();
            }

            Path baseDir = currentDir.getParent();
            return Optional.ofNullable(baseDir);
        } catch (URISyntaxException | SecurityException e) {
            logger.warn("Não foi possível detectar o diretório de instalação: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public static void applyAndRestart(Path baseInstallDir) throws UpdateException {
        long currentPid = ProcessHandle.current().pid();
        try {
            SingleInstanceLock.release();
            if (PathResolver.isWindows()) {
                launchWindowsHelper(baseInstallDir, currentPid, true);
            } else {
                launchLinuxHelper(baseInstallDir, currentPid, true);
            }
        } catch (IOException e) {
            throw new UpdateException("Falha ao iniciar o aplicador de atualização: " + e.getMessage(), e);
        }
        System.exit(0);
    }

    static Process launchLinuxHelper(Path baseInstallDir, long pidToWait, boolean relaunch) throws IOException {
        Path script = writeLinuxHelperScript(baseInstallDir, relaunch);
        Path logFile = baseInstallDir.resolve(UPDATE_LOG_FILE);
        return new ProcessBuilder("/bin/sh", script.toAbsolutePath().toString(), Long.toString(pidToWait),
                baseInstallDir.toAbsolutePath().toString())
                .directory(baseInstallDir.toFile())
                .redirectInput(ProcessBuilder.Redirect.from(new File("/dev/null")))
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.to(logFile.toFile()))
                .start();
    }

    static Path writeLinuxHelperScript(Path baseInstallDir, boolean relaunch) throws IOException {
        Path script = baseInstallDir.resolve("apply-update.sh");
        String relaunchCmd = relaunch
                ? "echo \"[updater] Relançando aplicativo: $LAUNCHER\"\nnohup \"$LAUNCHER\" >/dev/null 2>&1 &\n"
                : "";
        String content = """
                #!/bin/sh
                set -eu
                PID="$1"
                BASE_DIR="$2"
                cd "$BASE_DIR"
                CURRENT_DIR="$BASE_DIR/current"
                PREVIOUS_DIR="$BASE_DIR/previous"
                STAGING_DIR="$BASE_DIR/staging"
                LAUNCHER="$CURRENT_DIR/bin/%s"

                echo "[updater] Aguardando encerramento do PID $PID..."
                i=0
                while [ "$PID" -gt 0 ] && kill -0 "$PID" 2>/dev/null && [ "$i" -lt 60 ]; do
                  sleep 0.25
                  i=$((i + 1))
                done

                rm -rf "$PREVIOUS_DIR"
                if [ -d "$CURRENT_DIR" ]; then
                  echo "[updater] Movendo current -> previous"
                  mv "$CURRENT_DIR" "$PREVIOUS_DIR"
                fi

                if [ -e "$CURRENT_DIR" ]; then
                  echo "[updater] ERRO: $CURRENT_DIR ainda existe após tentativa de backup."
                  exit 1
                fi

                echo "[updater] Promovendo staging -> current"
                if ! mv "$STAGING_DIR" "$CURRENT_DIR"; then
                  echo "[updater] Falha ao promover staging; executando rollback."
                  if [ -d "$PREVIOUS_DIR" ]; then
                    mv "$PREVIOUS_DIR" "$CURRENT_DIR"
                  fi
                  exit 1
                fi

                chmod +x "$LAUNCHER" 2>/dev/null || true
                echo "[updater] Atualização concluída com sucesso."
                %s""".formatted(APP_NAME, relaunchCmd);

        Files.writeString(script, content, StandardCharsets.UTF_8);
        try {
            Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwxr-xr-x"));
        } catch (UnsupportedOperationException ignored) {}
        return script;
    }

    static Process launchWindowsHelper(Path baseInstallDir, long pidToWait, boolean relaunch) throws IOException {
        Path script = writeWindowsHelperScript(baseInstallDir, relaunch);
        Path logFile = baseInstallDir.resolve(UPDATE_LOG_FILE);
        Path javawCandidate = Paths.get(System.getProperty("java.home"), "bin", "javaw.exe");
        String javawPath = Files.exists(javawCandidate) ? javawCandidate.toAbsolutePath().toString() : "javaw.exe";

        ProcessBuilder pb = new ProcessBuilder(
                "powershell.exe",
                "-NoProfile",
                "-NonInteractive",
                "-WindowStyle", "Hidden",
                "-ExecutionPolicy", "Bypass",
                "-File", script.toAbsolutePath().toString()
        );
        pb.directory(baseInstallDir.toFile());
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.to(logFile.toFile()));
        pb.environment().put("UPDATER_PID", Long.toString(pidToWait));
        pb.environment().put("UPDATER_BASE_DIR", baseInstallDir.toAbsolutePath().toString());
        pb.environment().put("UPDATER_JAVAW", javawPath);
        pb.environment().put("UPDATER_MAIN_CLASS", MAIN_CLASS);
        return pb.start();
    }

    static Path writeWindowsHelperScript(Path baseInstallDir, boolean relaunch) throws IOException {
        Path script = baseInstallDir.resolve("apply-update.ps1");
        String relaunchBlock = relaunch
                ? """
                  $libGlob = Join-Path $currentDir 'lib\\*'
                  Write-Output "[updater] Relançando aplicativo em $baseDir"
                  Start-Process -FilePath $env:UPDATER_JAVAW -ArgumentList ('-cp "' + $libGlob + '" ' + $env:UPDATER_MAIN_CLASS) -WorkingDirectory $baseDir
                  """
                : "";
        String content = """
                $ErrorActionPreference = 'Stop'
                $pidToWait = [int]$env:UPDATER_PID
                $baseDir = $env:UPDATER_BASE_DIR
                Set-Location -LiteralPath $baseDir

                $currentDir = Join-Path $baseDir 'current'
                $previousDir = Join-Path $baseDir 'previous'
                $stagingDir = Join-Path $baseDir 'staging'

                Write-Output "[updater] Iniciando atualização em $baseDir (aguardando PID $pidToWait)"
                if ($pidToWait -gt 0) {
                    Wait-Process -Id $pidToWait -Timeout 15 -ErrorAction SilentlyContinue
                    Start-Sleep -Milliseconds 300
                }

                $movedCurrent = $false
                $lastError = ''
                for ($attempt = 1; $attempt -le 15; $attempt++) {
                    try {
                        if (Test-Path -LiteralPath $previousDir) {
                            Remove-Item -LiteralPath $previousDir -Recurse -Force
                        }
                        if (Test-Path -LiteralPath $currentDir) {
                            Move-Item -LiteralPath $currentDir -Destination $previousDir -Force
                            $movedCurrent = $true
                        }
                        break
                    } catch {
                        $lastError = $_.Exception.Message
                        Write-Output "[updater] Tentativa $attempt/15 falhou ao mover current: $lastError"
                        Start-Sleep -Milliseconds 500
                    }
                }

                if (Test-Path -LiteralPath $currentDir) {
                    throw "Não foi possível mover '$currentDir' após 15 tentativas: $lastError"
                }

                try {
                    Write-Output "[updater] Promovendo staging -> current"
                    Move-Item -LiteralPath $stagingDir -Destination $currentDir -Force
                } catch {
                    Write-Output "[updater] Falha ao promover staging: $($_.Exception.Message). Executando rollback."
                    if ($movedCurrent -and (Test-Path -LiteralPath $previousDir) -and -not (Test-Path -LiteralPath $currentDir)) {
                        Move-Item -LiteralPath $previousDir -Destination $currentDir -Force
                    }
                    throw
                }

                $guiLauncher = Join-Path $currentDir 'bin\\%s-gui.bat'
                $guiContent = "@echo off`r`nstart `"`" `"$($env:UPDATER_JAVAW)`" -cp `"%%~dp0..\\lib\\*`" $($env:UPDATER_MAIN_CLASS)`r`n"
                Set-Content -Path $guiLauncher -Value $guiContent -Encoding ASCII
                Write-Output "[updater] Atualização concluída com sucesso."
                %s""".formatted(APP_NAME, relaunchBlock);

        Files.writeString(script, content.replace("\n", "\r\n"), StandardCharsets.UTF_8);
        return script;
    }

}
