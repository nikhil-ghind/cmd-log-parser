package com.loganalyzer.handler;

import com.loganalyzer.model.APMLogEntry;
import com.loganalyzer.model.LogEntry;

import java.util.Map;

public class APMLogHandler extends LogHandler {

    @Override
    protected boolean canHandle(String line) {
        return line.contains("metric=") && line.contains("value=");
    }

    @Override
    protected LogEntry parse(String line) {
        Map<String, String> kv = parseKeyValuePairs(line);
        String metric = kv.get("metric");
        String valueStr = kv.get("value");
        if (metric == null || valueStr == null) {
            return null;
        }
        try {
            return new APMLogEntry(metric, Double.parseDouble(valueStr));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
