package com.loganalyzer.strategy;

import com.loganalyzer.model.ApplicationLogEntry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ApplicationAggregationStrategy implements AggregationStrategy<ApplicationLogEntry> {

    @Override
    public Map<String, Object> aggregate(List<ApplicationLogEntry> entries) {
        Map<String, Integer> counts = new TreeMap<>();
        for (ApplicationLogEntry e : entries) {
            counts.merge(e.getLevel(), 1, Integer::sum);
        }
        return new LinkedHashMap<>(counts);
    }
}
