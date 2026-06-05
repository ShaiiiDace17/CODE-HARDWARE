package com.pos.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActivityLogService {
    private static final List<String> logs = new ArrayList<>();

    private ActivityLogService() {
        // Utility class
    }

    public static synchronized void log(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        logs.add(String.format("[%s] %s", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")), message));
    }

    public static synchronized List<String> getLogs() {
        return Collections.unmodifiableList(new ArrayList<>(logs));
    }

    public static synchronized void clearLogs() {
        logs.clear();
    }
}
