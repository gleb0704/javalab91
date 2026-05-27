package com.example.anonfeedback.common;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public final class ResponseData {
    private final boolean success;
    private final String message;
    private final List<String> lines;

    private ResponseData(boolean success, String message, List<String> lines) {
        this.success = success;
        this.message = message;
        this.lines = List.copyOf(lines);
    }

    public static ResponseData ok(String message) {
        return new ResponseData(true, message, List.of());
    }

    public static ResponseData ok(String message, List<String> lines) {
        return new ResponseData(true, message, lines);
    }

    public static ResponseData error(String message) {
        return new ResponseData(false, message, List.of());
    }

    public static ResponseData fromPlainText(String payload) {
        String[] rawLines = payload.split("\\R", -1);
        if (rawLines.length == 0 || rawLines[0].isBlank()) {
            return ResponseData.error("Пустой ответ");
        }

        String[] head = rawLines[0].split("\\|", 2);
        boolean success = head[0].trim().equalsIgnoreCase("OK");
        String message = head.length > 1 ? head[1] : "";

        List<String> lines = new ArrayList<>();
        for (int i = 1; i < rawLines.length; i++) {
            if (!rawLines[i].isEmpty()) {
                lines.add(rawLines[i]);
            }
        }
        return new ResponseData(success, message, lines);
    }

    public String toPlainText() {
        StringJoiner joiner = new StringJoiner("\n");
        joiner.add((success ? "OK" : "ERR") + "|" + message);
        for (String line : lines) {
            joiner.add(line);
        }
        return joiner.toString();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getLines() {
        return lines;
    }
}