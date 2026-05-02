package com.loganalyzer.strategy;

import com.loganalyzer.model.LogEntry;

import java.util.List;
import java.util.Map;

public interface AggregationStrategy<T extends LogEntry> {
    Map<String, Object> aggregate(List<T> entries);
}
