package com.gtextras.load;

import com.gtextras.GTExtras;

import java.util.HashMap;
import java.util.Map;

/** Time spent in each script's recipe event, logged slowest first once all of them have run. */
public final class LoadTimes {
    private static final Map<String, Long> SCRIPTS = new HashMap<>();

    private LoadTimes() {
    }

    public static void add(String script, long nanos) {
        SCRIPTS.merge(script, nanos, Long::sum);
    }

    public static void log() {
        if (SCRIPTS.isEmpty()) return;
        long total = SCRIPTS.values().stream().mapToLong(Long::longValue).sum();
        StringBuilder text = new StringBuilder("Recipe scripts took ").append(total / 1_000_000).append(" ms. Slowest:");
        SCRIPTS.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(25)
                .filter(entry -> entry.getValue() >= 5_000_000)
                .forEach(entry -> text.append("\n  ").append(entry.getValue() / 1_000_000).append(" ms  ").append(entry.getKey()));
        GTExtras.LOGGER.info(text.toString());
        SCRIPTS.clear();
    }
}
