package com.loganalyzer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loganalyzer.util.JSONWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JSONWriterTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void writesSimpleMap(@TempDir Path tmp) throws Exception {
        Path out = tmp.resolve("out.json");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", "x");
        new JSONWriter().writeToFile(data, out.toString());
        Map<?, ?> read = MAPPER.readValue(out.toFile(), Map.class);
        assertEquals(1, read.get("a"));
        assertEquals("x", read.get("b"));
    }

    @Test
    void writesEmptyMap(@TempDir Path tmp) throws Exception {
        Path out = tmp.resolve("empty.json");
        new JSONWriter().writeToFile(new LinkedHashMap<>(), out.toString());
        assertTrue(MAPPER.readValue(out.toFile(), Map.class).isEmpty());
    }

    @Test
    void writesNullAsEmpty(@TempDir Path tmp) throws Exception {
        Path out = tmp.resolve("null.json");
        new JSONWriter().writeToFile(null, out.toString());
        assertTrue(MAPPER.readValue(out.toFile(), Map.class).isEmpty());
    }

    @Test
    void writesNestedMap(@TempDir Path tmp) throws Exception {
        Path out = tmp.resolve("nested.json");
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("min", 1);
        inner.put("max", 9);
        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put("cpu", inner);
        new JSONWriter().writeToFile(outer, out.toString());
        @SuppressWarnings("unchecked")
        Map<String, Object> read = MAPPER.readValue(out.toFile(), Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> cpu = (Map<String, Object>) read.get("cpu");
        assertEquals(1, cpu.get("min"));
        assertEquals(9, cpu.get("max"));
    }

    @Test
    void outputIsPrettyPrinted(@TempDir Path tmp) throws Exception {
        Path out = tmp.resolve("pp.json");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", 2);
        new JSONWriter().writeToFile(data, out.toString());
        String text = Files.readString(out);
        assertTrue(text.contains("\n"));
    }

    @Test
    void overwritesExistingFile(@TempDir Path tmp) throws Exception {
        Path out = tmp.resolve("ow.json");
        Files.writeString(out, "junk");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("k", "v");
        new JSONWriter().writeToFile(data, out.toString());
        assertEquals("v", MAPPER.readValue(out.toFile(), Map.class).get("k"));
    }
}
