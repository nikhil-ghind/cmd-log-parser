package com.loganalyzer.model;

public class ApplicationLogEntry extends LogEntry {
    private final String level;
    private final String message;

    public ApplicationLogEntry(String level, String message) {
        this.level = level == null ? null : level.toUpperCase();
        this.message = message;
    }

    public String getLevel() { return level; }
    public String getMessage() { return message; }

    @Override
    public String getType() { return "APPLICATION"; }

    @Override
    public String toString() {
        return "ApplicationLogEntry{level='" + level + "', message='" + message + "'}";
    }
}
