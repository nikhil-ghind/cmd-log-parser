package com.loganalyzer;

import com.loganalyzer.model.APMLogEntry;
import com.loganalyzer.model.ApplicationLogEntry;
import com.loganalyzer.model.RequestLogEntry;
import com.loganalyzer.strategy.APMAggregationStrategy;
import com.loganalyzer.strategy.ApplicationAggregationStrategy;
import com.loganalyzer.strategy.RequestAggregationStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AggregationTest {

    @Test
    @SuppressWarnings("unchecked")
    void apmStrategyComputesStats() {
        APMAggregationStrategy s = new APMAggregationStrategy();
        Map<String, Object> out = s.aggregate(List.of(
                new APMLogEntry("cpu", 60),
                new APMLogEntry("cpu", 70),
                new APMLogEntry("cpu", 80),
                new APMLogEntry("cpu", 90)
        ));
        Map<String, Object> cpu = (Map<String, Object>) out.get("cpu");
        assertEquals(60.0, cpu.get("minimum"));
        assertEquals(75.0, cpu.get("median"));
        assertEquals(75.0, cpu.get("average"));
        assertEquals(90.0, cpu.get("max"));
    }

    @Test
    void applicationStrategyCountsByLevel() {
        ApplicationAggregationStrategy s = new ApplicationAggregationStrategy();
        Map<String, Object> out = s.aggregate(List.of(
                new ApplicationLogEntry("INFO", "x"),
                new ApplicationLogEntry("INFO", "y"),
                new ApplicationLogEntry("ERROR", "z")
        ));
        assertEquals(2, out.get("INFO"));
        assertEquals(1, out.get("ERROR"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void requestStrategyComputesPercentilesAndStatusBuckets() {
        RequestAggregationStrategy s = new RequestAggregationStrategy();
        Map<String, Object> out = s.aggregate(List.of(
                new RequestLogEntry("GET", "/x", 200, 100),
                new RequestLogEntry("GET", "/x", 200, 200),
                new RequestLogEntry("GET", "/x", 500, 300),
                new RequestLogEntry("GET", "/x", 404, 400)
        ));
        Map<String, Object> x = (Map<String, Object>) out.get("/x");
        Map<String, Object> times = (Map<String, Object>) x.get("response_times");
        assertEquals(100.0, times.get("min"));
        assertEquals(400.0, times.get("max"));
        Map<String, Object> codes = (Map<String, Object>) x.get("status_codes");
        assertEquals(2, codes.get("2XX"));
        assertEquals(1, codes.get("4XX"));
        assertEquals(1, codes.get("5XX"));
    }

    @Test
    void emptyInputProducesEmptyMaps() {
        assertTrue(new APMAggregationStrategy().aggregate(List.of()).isEmpty());
        assertTrue(new RequestAggregationStrategy().aggregate(List.of()).isEmpty());
        assertTrue(new ApplicationAggregationStrategy().aggregate(List.of()).isEmpty());
    }
}
