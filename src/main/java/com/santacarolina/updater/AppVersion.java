package com.santacarolina.updater;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AppVersion implements Comparable<AppVersion> {

    private static final Logger logger = LogManager.getLogger(AppVersion.class);
    private static final String APP_INFO_RESOURCE = "app-info.properties";

    private final int major;
    private final int minor;
    private final int patch;
    private final String raw;

    private AppVersion(int major, int minor, int patch, String raw) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.raw = raw;
    }

    public static AppVersion parse(String versionText) {
        if (StringUtils.isBlank(versionText)) {
            throw new IllegalArgumentException("Versão vazia ou nula.");
        }
        String cleaned = versionText.trim();
        if (cleaned.startsWith("v") || cleaned.startsWith("V")) {
            cleaned = cleaned.substring(1);
        }
        int qualifierIdx = cleaned.indexOf('-');
        String core = qualifierIdx >= 0 ? cleaned.substring(0, qualifierIdx) : cleaned;
        String[] parts = core.split("\\.");
        if (parts.length < 1 || parts.length > 3) {
            throw new IllegalArgumentException("Formato de versão inválido: " + versionText);
        }
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length >= 2 ? Integer.parseInt(parts[1]) : 0;
            int patch = parts.length >= 3 ? Integer.parseInt(parts[2]) : 0;
            if (major < 0 || minor < 0 || patch < 0) {
                throw new IllegalArgumentException("Versão não pode conter números negativos: " + versionText);
            }
            return new AppVersion(major, minor, patch, major + "." + minor + "." + patch);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Formato de versão inválido: " + versionText, e);
        }
    }

    public static AppVersion current() {
        String manifestVersion = AppVersion.class.getPackage() != null
                ? AppVersion.class.getPackage().getImplementationVersion()
                : null;
        if (!StringUtils.isBlank(manifestVersion)) {
            try {
                return parse(manifestVersion);
            } catch (IllegalArgumentException e) {
                logger.warn("Implementation-Version inválido no manifest: {}", manifestVersion);
            }
        }

        try (InputStream in = AppVersion.class.getClassLoader().getResourceAsStream(APP_INFO_RESOURCE)) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String propVersion = props.getProperty("app.version");
                if (!StringUtils.isBlank(propVersion)) {
                    return parse(propVersion);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            logger.warn("Não foi possível ler {}: {}", APP_INFO_RESOURCE, e.getMessage());
        }

        return new AppVersion(0, 0, 0, "0.0.0");
    }

    public int getMajor() { return major; }
    public int getMinor() { return minor; }
    public int getPatch() { return patch; }

    public boolean isNewerThan(AppVersion other) {
        return this.compareTo(other) > 0;
    }

    @Override
    public int compareTo(AppVersion o) {
        int cmp = Integer.compare(this.major, o.major);
        if (cmp != 0) return cmp;
        cmp = Integer.compare(this.minor, o.minor);
        if (cmp != 0) return cmp;
        return Integer.compare(this.patch, o.patch);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AppVersion that)) return false;
        return major == that.major && minor == that.minor && patch == that.patch;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch);
    }

    @Override
    public String toString() {
        return raw;
    }

}
