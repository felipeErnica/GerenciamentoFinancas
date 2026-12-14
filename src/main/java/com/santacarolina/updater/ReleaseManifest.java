package com.santacarolina.updater;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReleaseManifest(
        String version,
        boolean mandatory,
        int minJavaVersion,
        String releaseDate,
        String changelog,
        String fileName,
        String downloadUrl,
        String sha256
) {}
