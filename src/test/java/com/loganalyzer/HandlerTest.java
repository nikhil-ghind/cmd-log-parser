package com.loganalyzer;

import com.loganalyzer.handler.APMLogHandler;
import com.loganalyzer.handler.ApplicationLogHandler;
import com.loganalyzer.handler.RequestLogHandler;
import com.loganalyzer.model.APMLogEntry;
import com.loganalyzer.model.ApplicationLogEntry;
import com.loganalyzer.model.RequestLogEntry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HandlerTest {

    @Test
    void apmHandlerParsesValidLine() {
        APMLogHandler h = new APMLogHandler();
        h.handle("timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72");
        assertEquals(1, h.getEntries().size());
        APMLogEntry e = (APMLogEntry) h.getEntries().get(0);
        assertEquals("cpu_usage_percent", e.getMetric());
        assertEquals(72.0, e.getValue());
    }

    @Test
    void apmHandlerSkipsWhenNotApm() {
        APMLogHandler h = new APMLogHandler();
        h.handle("timestamp=2024-02-24T16:22:20Z level=INFO message=\"hello\"");
        assertEquals(0, h.getEntries().size());
    }

    @Test
    void apmHandlerSkipsCorruptedValue() {
        APMLogHandler h = new APMLogHandler();
        h.handle("metric=cpu_usage value=abc");
        assertEquals(0, h.getEntries().size());
    }

    @Test
    void requestHandlerParsesValidLine() {
        RequestLogHandler h = new RequestLogHandler();
        h.handle("request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200");
        assertEquals(1, h.getEntries().size());
        RequestLogEntry e = (RequestLogEntry) h.getEntries().get(0);
        assertEquals("POST", e.getMethod());
        assertEquals("/api/update", e.getUrl());
        assertEquals(202, e.getStatus());
        assertEquals(200.0, e.getResponseTimeMs());
    }

    @Test
    void requestHandlerSkipsMissingFields() {
        RequestLogHandler h = new RequestLogHandler();
        h.handle("request_method=POST response_status=202");
        assertEquals(0, h.getEntries().size());
    }

    @Test
    void applicationHandlerParsesValidLine() {
        ApplicationLogHandler h = new ApplicationLogHandler();
        h.handle("timestamp=2024-02-24T16:22:20Z level=info message=\"Scheduled maintenance starting\"");
        assertEquals(1, h.getEntries().size());
        ApplicationLogEntry e = (ApplicationLogEntry) h.getEntries().get(0);
        assertEquals("INFO", e.getLevel());
        assertEquals("Scheduled maintenance starting", e.getMessage());
    }

    @Test
    void applicationHandlerSkipsApmLines() {
        ApplicationLogHandler h = new ApplicationLogHandler();
        h.handle("metric=cpu_usage value=10 level=INFO");
        assertEquals(0, h.getEntries().size());
    }

    @Test
    void chainRoutesEachLineToCorrectHandler() {
        APMLogHandler apm = new APMLogHandler();
        RequestLogHandler req = new RequestLogHandler();
        ApplicationLogHandler app = new ApplicationLogHandler();
        apm.setNext(req).setNext(app);

        apm.handle("metric=cpu value=1");
        apm.handle("request_method=GET request_url=\"/x\" response_status=200 response_time_ms=10");
        apm.handle("level=ERROR message=\"x\"");
        apm.handle("totally invalid line");
        apm.handle("");

        assertEquals(1, apm.getEntries().size());
        assertEquals(1, req.getEntries().size());
        assertEquals(1, app.getEntries().size());
    }

    @Test
    void chainIgnoresBlankAndNullLines() {
        APMLogHandler apm = new APMLogHandler();
        apm.handle(null);
        apm.handle("   ");
        assertEquals(0, apm.getEntries().size());
    }

    @Test
    void parsesQuotedAndUnquotedValuesTogether() {
        ApplicationLogHandler h = new ApplicationLogHandler();
        h.handle("level=WARNING message=\"a b c\" host=webserver1");
        ApplicationLogEntry e = (ApplicationLogEntry) h.getEntries().get(0);
        assertEquals("a b c", e.getMessage());
    }

    @Test
    void apmHandlesDecimalValues() {
        APMLogHandler h = new APMLogHandler();
        h.handle("metric=cpu value=12.75");
        assertEquals(12.75, ((APMLogEntry) h.getEntries().get(0)).getValue());
    }

    @Test
    void requestHandlesLargeNumbers() {
        RequestLogHandler h = new RequestLogHandler();
        h.handle("request_method=GET request_url=\"/x\" response_status=200 response_time_ms=999999");
        assertEquals(999999.0, ((RequestLogEntry) h.getEntries().get(0)).getResponseTimeMs());
    }
}
