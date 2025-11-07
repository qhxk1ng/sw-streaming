package com.smallworlds.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DotenvLoader {
    private static final Map<String, String> ENV = Collections.unmodifiableMap(loadDotenv());

    private DotenvLoader() {}

    private static Map<String, String> loadDotenv() {
        try {
            Path path = Paths.get(".env");
            Map<String, String> map = new HashMap<>();
            if (!Files.exists(path)) {
                return map;
            }
            List<String> lines = Files.readAllLines(path);
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int idx = line.indexOf('=');
                if (idx <= 0) continue;
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();

                if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }

                // Basic unescape for common sequences
                value = value.replace("\\n", "\n")
                        .replace("\\r", "\r")
                        .replace("\\\"", "\"")
                        .replace("\\'", "'");

                map.put(key, value);
            }
            return map;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Get variable preferring values from `.env`, falling back to system env.
     * Throws IllegalStateException if neither is present or value is empty.
     */
    public static String get(String key) {
        String v = ENV.get(key);
        if (v == null || v.isEmpty()) v = System.getenv(key);
        if (v == null || v.isEmpty()) {
            throw new IllegalStateException("Required environment variable not set: " + key);
        }
        return v;
    }
}
