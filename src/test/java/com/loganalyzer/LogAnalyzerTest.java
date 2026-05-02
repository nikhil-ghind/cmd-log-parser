package com.loganalyzer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LogAnalyzerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void parsesFileArgFromArgs() {
        assertEquals("foo.txt", LogAnalyzer.parseFileArg(new String[]{"--file", "foo.txt"}));
    }

    @Test
    void parsesFileArgReturnsNullWhenAbsent() {
        assertNull(LogAnalyzer.parseFileArg(new String[]{}));
        assertNull(LogAnalyzer.parseFileArg(new String[]{"--file"}));
        assertNull(LogAnalyzer.parseFileArg(new String[]{"--other", "x"}));
    }

    @Test
    void runProducesAllThreeJsonFiles(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("in.txt");
        Files.writeString(log, """
                metric=cpu value=10
                metric=cpu value=20
                level=INFO message="hi"
                request_method=GET request_url="/a" response_status=200 response_time_ms=50
                """);
        Path out = tmp.resolve("output");
        new LogAnalyzer().run(log, out);
        assertTrue(Files.exists(out.resolve("apm.json")));
        assertTrue(Files.exists(out.resolve("request.json")));
        assertTrue(Files.exists(out.resolve("application.json")));
    }

    @Test
    @SuppressWarnings("unchecked")
    void apmJsonMatchesExpectedShape(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("in.txt");
        Files.writeString(log, "metric=cpu value=10\nmetric=cpu value=30\n");
        Path out = tmp.resolve("output");
        new LogAnalyzer().run(log, out);
        Map<String, Object> json = MAPPER.readValue(out.resolve("apm.json").toFile(), Map.class);
        Map<String, Object> cpu = (Map<String, Object>) json.get("cpu");
        assertEquals(10.0, cpu.get("minimum"));
        assertEquals(30.0, cpu.get("max"));
        assertEquals(20.0, cpu.get("average"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void emptyFileProducesEmptyJsonObjects(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("empty.txt");
        Files.writeString(log, "");
        Path out = tmp.resolve("output");
        new LogAnalyzer().run(log, out);
        assertTrue(((Map<String, Object>) MAPPER.readValue(out.resolve("apm.json").toFile(), Map.class)).isEmpty());
        assertTrue(((Map<String, Object>) MAPPER.readValue(out.resolve("request.json").toFile(), Map.class)).isEmpty());
        assertTrue(((Map<String, Object>) MAPPER.readValue(out.resolve("application.json").toFile(), Map.class)).isEmpty());
    }

    @Test
    void corruptedLinesAreIgnored(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("corrupt.txt");
        Files.writeString(log, """
                garbage line
                metric=cpu value=10
                also garbage
                """);
        Path out = tmp.resolve("output");
        new LogAnalyzer().run(log, out);
        assertTrue(Files.exists(out.resolve("apm.json")));
    }

    @Test
    @SuppressWarnings("unchecked")
    void mixedTypesAllAggregated(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("mix.txt");
        Files.writeString(log, """
                metric=cpu value=10
                level=ERROR message="boom"
                level=ERROR message="boom2"
                request_method=GET request_url="/a" response_status=500 response_time_ms=50
                """);
        Path out = tmp.resolve("output");
        new LogAnalyzer().run(log, out);
        Map<String, Object> app = MAPPER.readValue(out.resolve("application.json").toFile(), Map.class);
        assertEquals(2, app.get("ERROR"));
    }

    @Test
    void runOnSampleFile(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("sample.txt");
        Files.copy(new File("sample.txt").toPath(), log);
        Path out = tmp.resolve("output");
        new LogAnalyzer().run(log, out);
        assertTrue(Files.size(out.resolve("apm.json")) > 0);
        assertTrue(Files.size(out.resolve("request.json")) > 0);
        assertTrue(Files.size(out.resolve("application.json")) > 0);
    }

    @Test
    void parsesOutputArg() {
        assertEquals("results", LogAnalyzer.parseArg(
                new String[]{"--file", "x.txt", "--output", "results"}, "--output"));
        assertNull(LogAnalyzer.parseArg(new String[]{"--file", "x.txt"}, "--output"));
    }

    @Test
    void customOutputDirIsCreatedAndUsed(@TempDir Path tmp) throws Exception {
        Path log = tmp.resolve("in.txt");
        Files.writeString(log, "metric=cpu value=1\n");
        Path out = tmp.resolve("nested/results");
        new LogAnalyzer().run(log, out);
        assertTrue(Files.isDirectory(out));
        assertTrue(Files.exists(out.resolve("apm.json")));
    }
}
