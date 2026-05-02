package com.loganalyzer;

import com.loganalyzer.handler.APMLogHandler;
import com.loganalyzer.handler.ApplicationLogHandler;
import com.loganalyzer.handler.RequestLogHandler;
import com.loganalyzer.model.LogEntry;
import com.loganalyzer.strategy.APMAggregationStrategy;
import com.loganalyzer.strategy.ApplicationAggregationStrategy;
import com.loganalyzer.strategy.RequestAggregationStrategy;
import com.loganalyzer.util.JSONWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class LogAnalyzer {

    private static final String DEFAULT_OUTPUT_DIR = "output";

    public static void main(String[] args) {
        String filename = parseArg(args, "--file");
        if (filename == null) {
            System.err.println("Usage: java -jar log-analyzer.jar --file <filename.txt> [--output <dir>]");
            System.exit(1);
        }

        Path path = Paths.get(filename);
        if (!Files.exists(path)) {
            System.err.println("Error: file not found: " + filename);
            System.exit(1);
        }

        String outputDir = parseArg(args, "--output");
        if (outputDir == null) outputDir = DEFAULT_OUTPUT_DIR;

        try {
            new LogAnalyzer().run(path, Paths.get(outputDir));
        } catch (IOException e) {
            System.err.println("Error processing file: " + e.getMessage());
            System.exit(1);
        }
    }

    static String parseArg(String[] args, String flag) {
        for (int i = 0; i < args.length; i++) {
            if (flag.equals(args[i]) && i + 1 < args.length) {
                return args[i + 1];
            }
        }
        return null;
    }

    static String parseFileArg(String[] args) {
        return parseArg(args, "--file");
    }

    public void run(Path path, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);

        APMLogHandler apmHandler = new APMLogHandler();
        RequestLogHandler requestHandler = new RequestLogHandler();
        ApplicationLogHandler appHandler = new ApplicationLogHandler();
        apmHandler.setNext(requestHandler).setNext(appHandler);

        try (Stream<String> lines = Files.lines(path)) {
            lines.forEach(apmHandler::handle);
        }

        JSONWriter writer = new JSONWriter();
        Path apm = outputDir.resolve("apm.json");
        Path req = outputDir.resolve("request.json");
        Path app = outputDir.resolve("application.json");

        writer.writeToFile(
                new APMAggregationStrategy().aggregate(toTyped(apmHandler.getEntries())),
                apm.toString());
        writer.writeToFile(
                new RequestAggregationStrategy().aggregate(toTyped(requestHandler.getEntries())),
                req.toString());
        writer.writeToFile(
                new ApplicationAggregationStrategy().aggregate(toTyped(appHandler.getEntries())),
                app.toString());

        System.out.println("APM logs: " + apmHandler.getEntries().size() + " -> " + apm);
        System.out.println("Request logs: " + requestHandler.getEntries().size() + " -> " + req);
        System.out.println("Application logs: " + appHandler.getEntries().size() + " -> " + app);
    }

    @SuppressWarnings("unchecked")
    private static <T extends LogEntry> List<T> toTyped(List<LogEntry> raw) {
        List<T> out = new ArrayList<>(raw.size());
        for (LogEntry e : raw) out.add((T) e);
        return out;
    }
}
