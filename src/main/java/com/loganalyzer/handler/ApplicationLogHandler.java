package com.loganalyzer.handler;

import com.loganalyzer.model.ApplicationLogEntry;
import com.loganalyzer.model.LogEntry;

import java.util.Map;

public class ApplicationLogHandler extends LogHandler {

    @Override
    protected boolean canHandle(String line) {
        return line.contains("level=")
                && !line.contains("metric=")
                && !line.contains("request_method=");
    }

    @Override
    protected LogEntry parse(String line) {
        Map<String, String> kv = parseKeyValuePairs(line);
        String level = kv.get("level");
        if (level == null) {
            return null;
        }
        return new ApplicationLogEntry(level, kv.get("message"));
    }
}
