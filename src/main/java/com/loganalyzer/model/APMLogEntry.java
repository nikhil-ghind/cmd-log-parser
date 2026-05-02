package com.loganalyzer.model;

public class APMLogEntry extends LogEntry {
    private final String metric;
    private final double value;

    public APMLogEntry(String metric, double value) {
        this.metric = metric;
        this.value = value;
    }

    public String getMetric() { return metric; }
    public double getValue() { return value; }

    @Override
    public String getType() { return "APM"; }

    @Override
    public String toString() {
        return "APMLogEntry{metric='" + metric + "', value=" + value + "}";
    }
}
