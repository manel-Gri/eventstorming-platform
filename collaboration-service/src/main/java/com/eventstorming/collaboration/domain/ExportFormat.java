package com.eventstorming.collaboration.domain;

public enum ExportFormat {
    JSON("json", "application/json"),
    PLANTUML("puml", "text/plain");

    private final String extension;
    private final String mediaType;

    ExportFormat(String extension, String mediaType) {
        this.extension = extension;
        this.mediaType = mediaType;
    }

    public String extension() {
        return extension;
    }

    public String mediaType() {
        return mediaType;
    }
}
