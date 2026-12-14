package com.santacarolina.util;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.santacarolina.util.PathResolver.PathMapping;

class PathResolverTest {

    @AfterEach
    void tearDown() {
        System.clearProperty(PathResolver.PATH_MAPPING_PROPERTY);
        PathResolver.reloadMappings();
    }

    @Test
    void translatesWindowsDriveAndUncPathsToLinux() {
        List<PathMapping> mappings = List.of(
                new PathMapping("C:\\Financeiro", "/mnt/financeiro"),
                new PathMapping("C:\\Financeiro\\Boletos", "/mnt/boletos"),
                new PathMapping("\\\\192.168.0.234\\Compartilhado", "/mnt/servidor")
        );

        assertEquals(
                "/mnt/financeiro/2026/nota.pdf",
                PathResolver.toLocalPath("C:\\Financeiro\\2026\\nota.pdf", mappings, true)
        );
        assertEquals(
                "/mnt/financeiro/2026/nota.pdf",
                PathResolver.toLocalPath("c:\\financeiro\\2026\\nota.pdf", mappings, true)
        );
        assertEquals(
                "/mnt/boletos/jan/boleto.pdf",
                PathResolver.toLocalPath("C:\\Financeiro\\Boletos\\jan\\boleto.pdf", mappings, true)
        );
        assertEquals(
                "/mnt/servidor/extratos/bb.ofx",
                PathResolver.toLocalPath("\\\\192.168.0.234\\Compartilhado\\extratos\\bb.ofx", mappings, true)
        );
        // Prefixo parcial não deve casar com diretório diferente
        assertEquals(
                "C:\\FinanceiroBackup\\arquivo.pdf",
                PathResolver.toLocalPath("C:\\FinanceiroBackup\\arquivo.pdf", mappings, true)
        );
    }

    @Test
    void translatesLinuxPathsBackToWindowsWhenMapped() {
        List<PathMapping> mappings = List.of(
                new PathMapping("C:\\Financeiro", "/mnt/financeiro"),
                new PathMapping("C:\\Financeiro\\Boletos", "/mnt/financeiro/boletos")
        );

        assertEquals(
                "C:\\Financeiro\\2026\\doc.pdf",
                PathResolver.toStoredPath("/mnt/financeiro/2026/doc.pdf", mappings, true)
        );
        assertEquals(
                "C:\\Financeiro\\Boletos\\jan.pdf",
                PathResolver.toStoredPath("/mnt/financeiro/boletos/jan.pdf", mappings, true)
        );
        // Caminho local não mapeado permanece intacto
        assertEquals(
                "/home/usuario/Downloads/relatorio.xlsx",
                PathResolver.toStoredPath("/home/usuario/Downloads/relatorio.xlsx", mappings, true)
        );
    }

    @Test
    void doesNotModifyPathsOnWindows() {
        List<PathMapping> mappings = List.of(
                new PathMapping("C:\\Financeiro", "/mnt/financeiro")
        );

        assertEquals(
                "C:\\Financeiro\\doc.pdf",
                PathResolver.toLocalPath("C:\\Financeiro\\doc.pdf", mappings, false)
        );
        assertEquals(
                "C:\\Financeiro\\doc.pdf",
                PathResolver.toStoredPath("C:\\Financeiro\\doc.pdf", mappings, false)
        );
    }

    @Test
    void loadsMappingsFromPropertiesFileAndResolvesDirectories(@TempDir Path tempDir) throws IOException {
        Path localShare = Files.createDirectory(tempDir.resolve("financeiro"));
        Path sampleFile = Files.writeString(localShare.resolve("doc.pdf"), "conteudo");
        Path propsFile = tempDir.resolve("path-mapping.properties");
        Files.writeString(propsFile, "C\\:\\\\Financeiro=" + localShare.toAbsolutePath() + "\n");

        System.setProperty(PathResolver.PATH_MAPPING_PROPERTY, propsFile.toString());
        PathResolver.reloadMappings();

        if (PathResolver.isLinux()) {
            assertTrue(PathResolver.isExistingDirectory("C:\\Financeiro"));
            assertFalse(PathResolver.isExistingDirectory("C:\\Financeiro\\doc.pdf"));
            assertTrue(PathResolver.isExistingFile("C:\\Financeiro\\doc.pdf"));
            assertEquals(localShare.toFile(), PathResolver.resolveInitialDirectory("C:\\Financeiro"));
            assertEquals(localShare.toFile(), PathResolver.resolveInitialDirectory("C:\\Financeiro\\doc.pdf"));
        }

        assertTrue(PathResolver.isExistingDirectory(localShare.toString()));
        assertFalse(PathResolver.isExistingDirectory(sampleFile.toString()));
        assertFalse(PathResolver.isExistingDirectory(tempDir.resolve("nao-existe").toString()));

        File fallback = PathResolver.resolveInitialDirectory(tempDir.resolve("inexistente").toString());
        assertEquals(new File(System.getProperty("user.home", ".")), fallback);
    }

}
