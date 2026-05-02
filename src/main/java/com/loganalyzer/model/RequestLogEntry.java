package com.loganalyzer.model;

public class RequestLogEntry extends LogEntry {
    private final String method;
    private final String url;
    private final int status;
    private final double responseTimeMs;

    public RequestLogEntry(String method, String url, int status, double responseTimeMs) {
        this.method = method;
        this.url = url;
        this.status = status;
        this.responseTimeMs = responseTimeMs;
    }

    public String getMethod() { return method; }
    public String getUrl() { return url; }
    public int getStatus() { return status; }
    public double getResponseTimeMs() { return responseTimeMs; }

    @Override
    public String getType() { return "REQUEST"; }

    @Override
    public String toString() {
        return "RequestLogEntry{method='" + method + "', url='" + url
                + "', status=" + status + ", responseTimeMs=" + responseTimeMs + "}";
    }
}
