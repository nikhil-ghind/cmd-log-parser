package com.loganalyzer.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;

public class JSONWriter {
    private final ObjectMapper mapper;

    public JSONWriter() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void writeToFile(Map<String, Object> data, String filename) throws IOException {
        Map<String, Object> safe = data == null ? Collections.emptyMap() : data;
        mapper.writeValue(new File(filename), safe);
    }
}
