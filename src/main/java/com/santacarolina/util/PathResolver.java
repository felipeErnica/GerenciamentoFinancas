package com.santacarolina.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Resolve caminhos entre máquinas Windows e Linux quando compartilham um servidor/banco Windows.
 *
 * <p>No Linux, o mapeamento opcional pode ser configurado em
 * {@code ~/.config/gerenciamento-financas/path-mapping.properties} (ou via
 * {@code -Dfinancas.pathMapping=/caminho/arquivo.properties}), no formato:
 * <pre>
 * C\:\\Financeiro=/mnt/financeiro
 * \\\\192.168.0.234\\Financeiro=/mnt/financeiro
 * </pre>
 */
public final class PathResolver {

    public static final String PATH_MAPPING_PROPERTY = "financas.pathMapping";

    private static final Logger logger = LogManager.getLogger(PathResolver.class);
    private static final String APP_CONFIG_DIR = "gerenciamento-financas";
    private static final String MAPPING_FILE_NAME = "path-mapping.properties";

    private static volatile List<PathMapping> cachedMappings;

    private PathResolver() {}

    public record PathMapping(String windowsPrefix, String linuxPrefix) {}

    public static boolean isLinux() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("nux") || os.contains("nix") || os.contains("aix");
    }

    public static boolean isWindows() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("win");
    }

    public static Path getDefaultConfigDirectory() {
        if (isWindows()) {
            String appData = System.getenv("APPDATA");
            if (!StringUtils.isBlank(appData)) {
                return Paths.get(appData, APP_CONFIG_DIR);
            }
            return Paths.get(System.getProperty("user.home"), APP_CONFIG_DIR);
        }
        String xdgConfigHome = System.getenv("XDG_CONFIG_HOME");
        if (!StringUtils.isBlank(xdgConfigHome)) {
            return Paths.get(xdgConfigHome, APP_CONFIG_DIR);
        }
        return Paths.get(System.getProperty("user.home"), ".config", APP_CONFIG_DIR);
    }

    public static Path getMappingFilePath() {
        String override = System.getProperty(PATH_MAPPING_PROPERTY);
        if (!StringUtils.isBlank(override)) {
            return Paths.get(override);
        }
        return getDefaultConfigDirectory().resolve(MAPPING_FILE_NAME);
    }

    public static void reloadMappings() {
        cachedMappings = null;
    }

    public static String toLocalPath(String storedPath) {
        return toLocalPath(storedPath, getMappings(), isLinux());
    }

    public static String toStoredPath(String localPath) {
        return toStoredPath(localPath, getMappings(), isLinux());
    }

    static String toLocalPath(String storedPath, List<PathMapping> mappings, boolean linuxOs) {
        if (StringUtils.isBlank(storedPath)) return storedPath;
        if (!linuxOs || mappings.isEmpty()) return storedPath;

        String trimmed = storedPath.trim();
        String normalizedInput = normalizeSlashes(trimmed);

        List<PathMapping> ordered = new ArrayList<>(mappings);
        ordered.sort(Comparator.comparingInt((PathMapping m) -> trimTrailingSlash(normalizeSlashes(m.windowsPrefix())).length()).reversed());

        for (PathMapping mapping : ordered) {
            String winPrefix = trimTrailingSlash(normalizeSlashes(mapping.windowsPrefix()));
            if (winPrefix.isEmpty()) continue;

            if (startsWithPathPrefixIgnoreCase(normalizedInput, winPrefix)) {
                String remainder = normalizedInput.substring(winPrefix.length());
                String linuxBase = trimTrailingSlash(mapping.linuxPrefix());
                if (remainder.isEmpty()) {
                    return linuxBase.isEmpty() ? "/" : linuxBase;
                }
                return linuxBase + remainder;
            }
        }

        return trimmed;
    }

    static String toStoredPath(String localPath, List<PathMapping> mappings, boolean linuxOs) {
        if (StringUtils.isBlank(localPath)) return localPath;
        if (!linuxOs || mappings.isEmpty()) return localPath;

        String trimmed = localPath.trim();
        String normalizedInput = normalizeSlashes(trimmed);

        List<PathMapping> ordered = new ArrayList<>(mappings);
        ordered.sort(Comparator.comparingInt((PathMapping m) -> trimTrailingSlash(normalizeSlashes(m.linuxPrefix())).length()).reversed());

        for (PathMapping mapping : ordered) {
            String linuxPrefix = trimTrailingSlash(normalizeSlashes(mapping.linuxPrefix()));
            if (linuxPrefix.isEmpty()) continue;

            if (startsWithPathPrefix(normalizedInput, linuxPrefix)) {
                String remainder = normalizedInput.substring(linuxPrefix.length());
                String winBase = trimTrailingBackslash(mapping.windowsPrefix().replace('/', '\\'));
                String winRemainder = remainder.replace('/', '\\');
                return winBase + winRemainder;
            }
        }

        return trimmed;
    }

    public static boolean isExistingDirectory(String path) {
        if (StringUtils.isBlank(path)) return false;
        try {
            Path resolved = Paths.get(toLocalPath(path));
            return Files.isDirectory(resolved);
        } catch (InvalidPathException e) {
            logger.warn("Caminho de diretório inválido: {}", path, e);
            return false;
        }
    }

    public static boolean isExistingFile(String path) {
        if (StringUtils.isBlank(path)) return false;
        try {
            Path resolved = Paths.get(toLocalPath(path));
            return Files.isRegularFile(resolved);
        } catch (InvalidPathException e) {
            logger.warn("Caminho de arquivo inválido: {}", path, e);
            return false;
        }
    }

    public static File resolveInitialDirectory(String path) {
        if (!StringUtils.isBlank(path)) {
            try {
                Path resolved = Paths.get(toLocalPath(path));
                if (Files.isDirectory(resolved)) {
                    return resolved.toFile();
                }
                if (Files.isRegularFile(resolved)) {
                    Path parent = resolved.getParent();
                    if (parent != null && Files.isDirectory(parent)) {
                        return parent.toFile();
                    }
                }
            } catch (InvalidPathException e) {
                logger.warn("Diretório inicial inválido '{}', usando pasta do usuário.", path);
            }
        }
        return new File(System.getProperty("user.home", "."));
    }

    private static List<PathMapping> getMappings() {
        List<PathMapping> current = cachedMappings;
        if (current != null) return current;

        List<PathMapping> loaded = loadMappingsFromFile(getMappingFilePath());
        cachedMappings = loaded;
        return loaded;
    }

    static List<PathMapping> loadMappingsFromFile(Path filePath) {
        List<PathMapping> result = new ArrayList<>();
        if (filePath == null || !Files.isRegularFile(filePath)) {
            return result;
        }

        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(filePath)) {
            properties.load(in);
            for (String key : properties.stringPropertyNames()) {
                String value = properties.getProperty(key);
                if (!StringUtils.isBlank(key) && !StringUtils.isBlank(value)) {
                    result.add(new PathMapping(key.trim(), value.trim()));
                }
            }
            logger.info("Carregados {} mapeamento(s) de caminho de {}", result.size(), filePath);
        } catch (IOException e) {
            logger.warn("Não foi possível ler arquivo de mapeamento de caminhos {}: {}", filePath, e.getMessage());
        }
        return result;
    }

    private static String normalizeSlashes(String path) {
        return path.replace('\\', '/');
    }

    private static String trimTrailingSlash(String path) {
        int end = path.length();
        while (end > 1 && path.charAt(end - 1) == '/') {
            end--;
        }
        return path.substring(0, end);
    }

    private static String trimTrailingBackslash(String path) {
        int end = path.length();
        while (end > 1 && path.charAt(end - 1) == '\\') {
            end--;
        }
        return path.substring(0, end);
    }

    private static boolean startsWithPathPrefixIgnoreCase(String path, String prefix) {
        if (path.length() < prefix.length()) return false;
        if (!path.regionMatches(true, 0, prefix, 0, prefix.length())) return false;
        return path.length() == prefix.length() || path.charAt(prefix.length()) == '/';
    }

    private static boolean startsWithPathPrefix(String path, String prefix) {
        if (!path.startsWith(prefix)) return false;
        return path.length() == prefix.length() || path.charAt(prefix.length()) == '/';
    }
}
