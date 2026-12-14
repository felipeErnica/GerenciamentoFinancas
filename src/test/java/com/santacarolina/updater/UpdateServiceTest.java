package com.santacarolina.updater;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.santacarolina.util.PathResolver;
import com.sun.net.httpserver.HttpServer;

class UpdateServiceTest {

    @Test
    void checksDownloadsVerifiesSha256AndStagesZip(@TempDir Path tempDir) throws Exception {
        Path zipFile = createFakeDistZip(tempDir.resolve("GerenciamentoFinancas-1.1.0.zip"), "GerenciamentoFinancas-1.1.0");
        byte[] zipBytes = Files.readAllBytes(zipFile);
        String sha256 = sha256Hex(zipBytes);

        String manifestJson = """
                {
                  "version": "1.1.0",
                  "mandatory": true,
                  "minJavaVersion": 21,
                  "releaseDate": "2026-12-14",
                  "changelog": "Teste de atualização obrigatória",
                  "fileName": "GerenciamentoFinancas-1.1.0.zip",
                  "sha256": "%s"
                }
                """.formatted(sha256);

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        try {
            server.createContext("/releases/latest.json", exchange -> {
                byte[] body = manifestJson.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.createContext("/releases/GerenciamentoFinancas-1.1.0.zip", exchange -> {
                exchange.getResponseHeaders().add("Content-Type", "application/zip");
                exchange.sendResponseHeaders(200, zipBytes.length);
                exchange.getResponseBody().write(zipBytes);
                exchange.close();
            });
            server.start();

            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/releases";
            UpdateService service = new UpdateService(baseUrl);

            Optional<ReleaseManifest> found = service.checkForUpdate(AppVersion.parse("1.0.0"));
            assertTrue(found.isPresent());
            assertTrue(found.get().mandatory());
            assertEquals("1.1.0", found.get().version());

            assertTrue(service.checkForUpdate(AppVersion.parse("1.1.0")).isEmpty());

            Path installBase = tempDir.resolve("install");
            AtomicInteger progressCalls = new AtomicInteger();
            Path staging = service.downloadAndStage(found.get(), installBase, (s, d, t) -> progressCalls.incrementAndGet());

            assertTrue(progressCalls.get() > 0);
            assertTrue(Files.isRegularFile(staging.resolve("lib/GerenciamentoFinancas-1.1.0.jar")));
            Path unixLauncher = staging.resolve("bin/GerenciamentoFinancas");
            assertTrue(Files.isRegularFile(unixLauncher));
            if (PathResolver.isLinux()) {
                assertTrue(Files.isExecutable(unixLauncher));
            }
        } finally {
            server.stop(0);
        }
    }

    @Test
    void rejectsInvalidSha256AndCleansUp(@TempDir Path tempDir) throws Exception {
        Path zipFile = createFakeDistZip(tempDir.resolve("pkg.zip"), "GerenciamentoFinancas-1.2.0");
        byte[] zipBytes = Files.readAllBytes(zipFile);

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        try {
            server.createContext("/releases/pkg.zip", exchange -> {
                exchange.sendResponseHeaders(200, zipBytes.length);
                exchange.getResponseBody().write(zipBytes);
                exchange.close();
            });
            server.start();

            UpdateService service = new UpdateService("http://127.0.0.1:" + server.getAddress().getPort() + "/releases");
            ReleaseManifest badManifest = new ReleaseManifest(
                    "1.2.0", true, 21, "2026-12-14", "bad", "pkg.zip", null,
                    "0000000000000000000000000000000000000000000000000000000000000000"
            );

            Path installBase = tempDir.resolve("install-bad");
            assertThrows(UpdateException.class, () -> service.downloadAndStage(badManifest, installBase, null));
            assertFalse(Files.exists(installBase.resolve("staging")));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void rejectsZipSlipEntries(@TempDir Path tempDir) throws IOException {
        Path maliciousZip = tempDir.resolve("evil.zip");
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(maliciousZip))) {
            zos.putNextEntry(new ZipEntry("root/../../evil.txt"));
            zos.write("owned".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        Path staging = tempDir.resolve("staging");
        assertThrows(UpdateException.class, () -> UpdateService.extractDistributionZip(maliciousZip, staging));
        assertFalse(Files.exists(tempDir.resolve("evil.txt")));
    }

    private static Path createFakeDistZip(Path zipPath, String rootName) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            zos.putNextEntry(new ZipEntry(rootName + "/bin/GerenciamentoFinancas"));
            zos.write("#!/bin/sh\necho ok\n".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry(rootName + "/bin/GerenciamentoFinancas.bat"));
            zos.write("@echo off\r\necho ok\r\n".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry(rootName + "/lib/GerenciamentoFinancas-1.1.0.jar"));
            zos.write("fake-jar-bytes".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return zipPath;
    }

    private static String sha256Hex(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(md.digest(data));
    }

}
