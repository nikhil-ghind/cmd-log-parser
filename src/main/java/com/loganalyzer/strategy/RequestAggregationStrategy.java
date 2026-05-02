package com.loganalyzer.strategy;

import com.loganalyzer.model.RequestLogEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class RequestAggregationStrategy implements AggregationStrategy<RequestLogEntry> {

    @Override
    public Map<String, Object> aggregate(List<RequestLogEntry> entries) {
        Map<String, List<RequestLogEntry>> grouped = new TreeMap<>();
        for (RequestLogEntry e : entries) {
            grouped.computeIfAbsent(e.getUrl(), k -> new ArrayList<>()).add(e);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<RequestLogEntry>> g : grouped.entrySet()) {
            List<RequestLogEntry> list = g.getValue();
            List<Double> times = new ArrayList<>();
            int c2 = 0, c4 = 0, c5 = 0;
            for (RequestLogEntry e : list) {
                times.add(e.getResponseTimeMs());
                int s = e.getStatus();
                if (s >= 200 && s < 300) c2++;
                else if (s >= 400 && s < 500) c4++;
                else if (s >= 500 && s < 600) c5++;
            }
            Collections.sort(times);

            Map<String, Object> responseTimes = new LinkedHashMap<>();
            responseTimes.put("min", times.get(0));
            responseTimes.put("max", times.get(times.size() - 1));
            responseTimes.put("50_percentile", percentile(times, 50));
            responseTimes.put("90_percentile", percentile(times, 90));
            responseTimes.put("95_percentile", percentile(times, 95));
            responseTimes.put("99_percentile", percentile(times, 99));

            Map<String, Object> statusCodes = new LinkedHashMap<>();
            statusCodes.put("2XX", c2);
            statusCodes.put("4XX", c4);
            statusCodes.put("5XX", c5);

            Map<String, Object> endpointData = new LinkedHashMap<>();
            endpointData.put("response_times", responseTimes);
            endpointData.put("status_codes", statusCodes);
            result.put(g.getKey(), endpointData);
        }
        return result;
    }

    private double percentile(List<Double> sorted, double p) {
        if (sorted.size() == 1) return sorted.get(0);
        double idx = (p / 100.0) * (sorted.size() - 1);
        int lo = (int) Math.floor(idx);
        int hi = (int) Math.ceil(idx);
        if (lo == hi) return sorted.get(lo);
        double frac = idx - lo;
        return sorted.get(lo) + frac * (sorted.get(hi) - sorted.get(lo));
    }
}
