package com.santacarolina.updater;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.santacarolina.util.ApiRequest;
import com.santacarolina.util.PathResolver;

public class UpdateService {

    public static final String DEFAULT_RELEASES_PATH = "/releases";
    private static final Duration CHECK_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration DOWNLOAD_TIMEOUT = Duration.ofMinutes(5);

    private static final Logger logger = LogManager.getLogger(UpdateService.class);

    private final String releasesBaseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    @FunctionalInterface
    public interface ProgressListener {
        void onProgress(String statusText, long bytesDownloaded, long totalBytes);
    }

    public UpdateService() {
        this(ApiRequest.URL_BACKEND + DEFAULT_RELEASES_PATH);
    }

    public UpdateService(String releasesBaseUrl) {
        this.releasesBaseUrl = trimTrailingSlash(releasesBaseUrl);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CHECK_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public String getReleasesBaseUrl() {
        return releasesBaseUrl;
    }

    public Optional<ReleaseManifest> checkForUpdate(AppVersion currentVersion) throws UpdateException {
        URI manifestUri = URI.create(releasesBaseUrl + "/latest.json");
        HttpRequest request = HttpRequest.newBuilder(manifestUri)
                .timeout(CHECK_TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                logger.debug("Manifesto de atualização não encontrado em {}", manifestUri);
                return Optional.empty();
            }
            if (response.statusCode() != 200) {
                throw new UpdateException("Servidor respondeu HTTP " + response.statusCode() + " ao verificar atualizações.");
            }
            ReleaseManifest manifest = objectMapper.readValue(response.body(), ReleaseManifest.class);
            if (manifest == null || StringUtils.isBlank(manifest.version())) {
                throw new UpdateException("Manifesto de atualização (latest.json) inválido.");
            }

            AppVersion remoteVersion = AppVersion.parse(manifest.version());
            if (remoteVersion.isNewerThan(currentVersion)) {
                return Optional.of(manifest);
            }
            return Optional.empty();
        } catch (UpdateException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UpdateException("Verificação de atualização interrompida.", e);
        } catch (IOException | IllegalArgumentException e) {
            throw new UpdateException("Não foi possível consultar o servidor de atualizações: " + e.getMessage(), e);
        }
    }

    public Path downloadAndStage(ReleaseManifest manifest, Path baseInstallDir, ProgressListener listener)
            throws UpdateException {
        validateJavaRequirement(manifest);

        String downloadUrl = resolveDownloadUrl(manifest);
        Path tempZip = baseInstallDir.resolve("update-" + manifest.version() + ".zip.tmp");
        Path stagingDir = baseInstallDir.resolve("staging");

        try {
            Files.createDirectories(baseInstallDir);
            String computedSha256 = downloadFile(downloadUrl, tempZip, listener);

            if (!StringUtils.isBlank(manifest.sha256())) {
                notify(listener, "Verificando integridade (SHA-256)...", -1, -1);
                if (!manifest.sha256().trim().equalsIgnoreCase(computedSha256)) {
                    throw new UpdateException(
                            "Falha na verificação de integridade (SHA-256) do pacote baixado."
                    );
                }
            }

            notify(listener, "Extraindo nova versão...", -1, -1);
            deleteDirectoryQuietly(stagingDir);
            extractDistributionZip(tempZip, stagingDir);
            validateStagedDistribution(stagingDir);

            return stagingDir;
        } catch (UpdateException e) {
            deleteDirectoryQuietly(stagingDir);
            throw e;
        } catch (IOException e) {
            deleteDirectoryQuietly(stagingDir);
            throw new UpdateException("Erro ao preparar a atualização: " + e.getMessage(), e);
        } finally {
            try {
                Files.deleteIfExists(tempZip);
            } catch (IOException e) {
                logger.warn("Não foi possível remover arquivo temporário {}: {}", tempZip, e.getMessage());
            }
        }
    }

    private void validateJavaRequirement(ReleaseManifest manifest) throws UpdateException {
        int currentJava = Runtime.version().feature();
        if (manifest.minJavaVersion() > 0 && currentJava < manifest.minJavaVersion()) {
            throw new UpdateException(
                    "Esta atualização requer Java " + manifest.minJavaVersion()
                            + " ou superior (versão atual: Java " + currentJava + ")."
            );
        }
    }

    private String resolveDownloadUrl(ReleaseManifest manifest) throws UpdateException {
        if (!StringUtils.isBlank(manifest.downloadUrl())) {
            String url = manifest.downloadUrl().trim();
            if (url.startsWith("http://") || url.startsWith("https://")) {
                return url;
            }
            return releasesBaseUrl + "/" + url.replaceFirst("^/+", "");
        }
        if (!StringUtils.isBlank(manifest.fileName())) {
            return releasesBaseUrl + "/" + manifest.fileName().trim().replaceFirst("^/+", "");
        }
        throw new UpdateException("Manifesto não informa o arquivo para download.");
    }

    private String downloadFile(String url, Path targetFile, ProgressListener listener) throws UpdateException {
        notify(listener, "Baixando atualização...", 0, -1);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(DOWNLOAD_TIMEOUT)
                .GET()
                .build();

        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() != 200) {
                throw new UpdateException("Falha no download da atualização (HTTP " + response.statusCode() + ").");
            }

            long totalBytes = response.headers().firstValueAsLong("Content-Length").orElse(-1L);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (InputStream in = response.body();
                 OutputStream fileOut = Files.newOutputStream(targetFile);
                 DigestOutputStream digestOut = new DigestOutputStream(fileOut, digest)) {
                byte[] buffer = new byte[16 * 1024];
                long downloaded = 0;
                int read;
                while ((read = in.read(buffer)) != -1) {
                    digestOut.write(buffer, 0, read);
                    downloaded += read;
                    notify(listener, "Baixando atualização...", downloaded, totalBytes);
                }
            }

            return HexFormat.of().formatHex(digest.digest());
        } catch (UpdateException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UpdateException("Download interrompido.", e);
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new UpdateException("Erro durante o download da atualização: " + e.getMessage(), e);
        }
    }

    static void extractDistributionZip(Path zipPath, Path targetDir) throws IOException, UpdateException {
        Files.createDirectories(targetDir);
        Path normalizedTarget = targetDir.toAbsolutePath().normalize();

        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            String commonRoot = detectSingleRootDirectory(zipFile);

            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String entryName = entry.getName().replace('\\', '/');
                if (commonRoot != null) {
                    if (entryName.equals(commonRoot) || entryName.equals(commonRoot + "/")) {
                        continue;
                    }
                    if (entryName.startsWith(commonRoot + "/")) {
                        entryName = entryName.substring(commonRoot.length() + 1);
                    }
                }
                if (entryName.isEmpty()) continue;

                Path destination = normalizedTarget.resolve(entryName).normalize();
                if (!destination.startsWith(normalizedTarget)) {
                    throw new UpdateException("Entrada ZIP inválida detectada (Zip Slip): " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(destination);
                } else {
                    if (destination.getParent() != null) {
                        Files.createDirectories(destination.getParent());
                    }
                    try (InputStream in = zipFile.getInputStream(entry)) {
                        Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        }

        restoreUnixExecutableBits(normalizedTarget);
    }

    private static String detectSingleRootDirectory(ZipFile zipFile) {
        String candidate = null;
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        while (entries.hasMoreElements()) {
            String name = entries.nextElement().getName().replace('\\', '/');
            if (name.isEmpty()) continue;
            int slash = name.indexOf('/');
            if (slash < 0) {
                return null;
            }
            String root = name.substring(0, slash);
            if (candidate == null) {
                candidate = root;
            } else if (!candidate.equals(root)) {
                return null;
            }
        }
        return candidate;
    }

    private static void restoreUnixExecutableBits(Path stagingDir) {
        if (!PathResolver.isLinux()) return;
        Path binDir = stagingDir.resolve("bin");
        if (!Files.isDirectory(binDir)) return;
        try (Stream<Path> files = Files.list(binDir)) {
            files.filter(Files::isRegularFile)
                    .filter(p -> !p.getFileName().toString().toLowerCase().endsWith(".bat"))
                    .forEach(p -> {
                        try {
                            Files.setPosixFilePermissions(p, PosixFilePermissions.fromString("rwxr-xr-x"));
                        } catch (IOException e) {
                            logger.warn("Não foi possível definir permissão executável em {}: {}", p, e.getMessage());
                        }
                    });
        } catch (IOException e) {
            logger.warn("Erro ao ajustar permissões em {}: {}", binDir, e.getMessage());
        }
    }

    private static void validateStagedDistribution(Path stagingDir) throws UpdateException, IOException {
        Path libDir = stagingDir.resolve("lib");
        if (!Files.isDirectory(libDir)) {
            throw new UpdateException("Pacote de atualização inválido: diretório 'lib' ausente.");
        }
        List<Path> jars = new ArrayList<>();
        try (Stream<Path> stream = Files.list(libDir)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".jar")).forEach(jars::add);
        }
        if (jars.isEmpty()) {
            throw new UpdateException("Pacote de atualização inválido: nenhum JAR encontrado em 'lib'.");
        }
    }

    private static void deleteDirectoryQuietly(Path dir) {
        if (dir == null || !Files.exists(dir)) return;
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }

    private static void notify(ProgressListener listener, String status, long downloaded, long total) {
        if (listener != null) {
            listener.onProgress(status, downloaded, total);
        }
    }

    private static String trimTrailingSlash(String url) {
        String trimmed = url.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

}
