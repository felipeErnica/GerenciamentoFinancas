package com.santacarolina.updater;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.santacarolina.util.PathResolver;

class UpdateApplierTest {

    @Test
    void linuxHelperSwapsStagingToCurrentAndPreservesPrevious(@TempDir Path tempDir) throws Exception {
        if (!PathResolver.isLinux()) return;

        Path currentBin = Files.createDirectories(tempDir.resolve("current/bin"));
        Files.writeString(currentBin.resolve("GerenciamentoFinancas"), "#!/bin/sh\necho v1\n");
        Path currentLib = Files.createDirectories(tempDir.resolve("current/lib"));
        Files.writeString(currentLib.resolve("app-1.0.0.jar"), "v1");

        Path stagingBin = Files.createDirectories(tempDir.resolve("staging/bin"));
        Files.writeString(stagingBin.resolve("GerenciamentoFinancas"), "#!/bin/sh\necho v2\n");
        Path stagingLib = Files.createDirectories(tempDir.resolve("staging/lib"));
        Files.writeString(stagingLib.resolve("app-1.1.0.jar"), "v2");

        Process helper = UpdateApplier.launchLinuxHelper(tempDir, 0, false);
        assertTrue(helper.waitFor(10, TimeUnit.SECONDS));
        assertEquals(0, helper.exitValue());

        assertFalse(Files.exists(tempDir.resolve("staging")));
        assertTrue(Files.isRegularFile(tempDir.resolve("current/lib/app-1.1.0.jar")));
        assertTrue(Files.isExecutable(tempDir.resolve("current/bin/GerenciamentoFinancas")));
        assertTrue(Files.isRegularFile(tempDir.resolve("previous/lib/app-1.0.0.jar")));
    }

    @Test
    void writesWindowsHelperScriptWithRollbackAndGuiLauncher(@TempDir Path tempDir) throws Exception {
        Path script = UpdateApplier.writeWindowsHelperScript(tempDir, true);
        String content = Files.readString(script);

        assertTrue(content.contains("Move-Item -Force $currentDir $previousDir"));
        assertTrue(content.contains("Move-Item -Force $stagingDir $currentDir"));
        assertTrue(content.contains("Move-Item -Force $previousDir $currentDir"));
        assertTrue(content.contains("Start-Process -FilePath $env:UPDATER_JAVAW"));
        assertTrue(content.contains("%~dp0..\\lib\\*"));
    }

}
