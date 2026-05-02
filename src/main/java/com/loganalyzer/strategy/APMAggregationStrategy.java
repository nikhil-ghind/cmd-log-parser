package com.loganalyzer.strategy;

import com.loganalyzer.model.APMLogEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class APMAggregationStrategy implements AggregationStrategy<APMLogEntry> {

    @Override
    public Map<String, Object> aggregate(List<APMLogEntry> entries) {
        Map<String, List<Double>> grouped = new TreeMap<>();
        for (APMLogEntry e : entries) {
            grouped.computeIfAbsent(e.getMetric(), k -> new ArrayList<>()).add(e.getValue());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> g : grouped.entrySet()) {
            List<Double> values = g.getValue();
            Collections.sort(values);
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("minimum", values.get(0));
            stats.put("median", median(values));
            stats.put("average", average(values));
            stats.put("max", values.get(values.size() - 1));
            result.put(g.getKey(), stats);
        }
        return result;
    }

    private double median(List<Double> sorted) {
        int n = sorted.size();
        if (n % 2 == 1) {
            return sorted.get(n / 2);
        }
        return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    private double average(List<Double> values) {
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.size();
    }
}
