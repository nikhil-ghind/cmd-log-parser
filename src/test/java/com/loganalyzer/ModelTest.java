package com.loganalyzer;

import com.loganalyzer.model.APMLogEntry;
import com.loganalyzer.model.ApplicationLogEntry;
import com.loganalyzer.model.RequestLogEntry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void apmGetters() {
        APMLogEntry e = new APMLogEntry("cpu", 75.5);
        assertEquals("cpu", e.getMetric());
        assertEquals(75.5, e.getValue());
    }

    @Test
    void apmType() { assertEquals("APM", new APMLogEntry("x", 1).getType()); }

    @Test
    void apmToStringContainsFields() {
        assertTrue(new APMLogEntry("cpu", 1).toString().contains("cpu"));
    }

    @Test
    void requestGetters() {
        RequestLogEntry e = new RequestLogEntry("POST", "/x", 200, 50.0);
        assertEquals("POST", e.getMethod());
        assertEquals("/x", e.getUrl());
        assertEquals(200, e.getStatus());
        assertEquals(50.0, e.getResponseTimeMs());
    }

    @Test
    void requestType() { assertEquals("REQUEST", new RequestLogEntry("GET", "/", 200, 1).getType()); }

    @Test
    void requestToStringContainsFields() {
        assertTrue(new RequestLogEntry("GET", "/x", 200, 1).toString().contains("/x"));
    }

    @Test
    void applicationLevelIsUppercased() {
        assertEquals("INFO", new ApplicationLogEntry("info", "x").getLevel());
        assertEquals("ERROR", new ApplicationLogEntry("Error", "x").getLevel());
    }

    @Test
    void applicationGetters() {
        ApplicationLogEntry e = new ApplicationLogEntry("WARNING", "msg");
        assertEquals("WARNING", e.getLevel());
        assertEquals("msg", e.getMessage());
    }

    @Test
    void applicationType() { assertEquals("APPLICATION", new ApplicationLogEntry("INFO", "x").getType()); }

    @Test
    void applicationToStringContainsFields() {
        assertTrue(new ApplicationLogEntry("INFO", "msg").toString().contains("INFO"));
    }
}
