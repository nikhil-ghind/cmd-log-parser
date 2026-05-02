package com.loganalyzer.handler;

import com.loganalyzer.model.LogEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class LogHandler {
    private LogHandler next;
    protected final List<LogEntry> entries = new ArrayList<>();

    private static final Pattern KV_PATTERN =
            Pattern.compile("([a-zA-Z_][a-zA-Z0-9_]*)=(\"([^\"]*)\"|([^\\s]+))");

    public LogHandler setNext(LogHandler next) {
        this.next = next;
        return next;
    }

    public void handle(String line) {
        if (line == null || line.isBlank()) {
            return;
        }
        if (canHandle(line)) {
            LogEntry entry = parse(line);
            if (entry != null) {
                entries.add(entry);
            }
            return;
        }
        if (next != null) {
            next.handle(line);
        }
    }

    public List<LogEntry> getEntries() {
        return entries;
    }

    protected abstract boolean canHandle(String line);

    protected abstract LogEntry parse(String line);

    protected static Map<String, String> parseKeyValuePairs(String line) {
        Map<String, String> map = new HashMap<>();
        Matcher m = KV_PATTERN.matcher(line);
        while (m.find()) {
            String key = m.group(1);
            String quoted = m.group(3);
            String unquoted = m.group(4);
            map.put(key, quoted != null ? quoted : unquoted);
        }
        return map;
    }
}
