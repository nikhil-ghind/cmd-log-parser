package com.loganalyzer.handler;

import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.RequestLogEntry;

import java.util.Map;

public class RequestLogHandler extends LogHandler {

    @Override
    protected boolean canHandle(String line) {
        return line.contains("request_method=") && line.contains("response_status=");
    }

    @Override
    protected LogEntry parse(String line) {
        Map<String, String> kv = parseKeyValuePairs(line);
        String method = kv.get("request_method");
        String url = kv.get("request_url");
        String statusStr = kv.get("response_status");
        String timeStr = kv.get("response_time_ms");
        if (method == null || url == null || statusStr == null || timeStr == null) {
            return null;
        }
        try {
            int status = Integer.parseInt(statusStr);
            double time = Double.parseDouble(timeStr);
            return new RequestLogEntry(method, url, status, time);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
