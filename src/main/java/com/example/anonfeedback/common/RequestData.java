package com.example.anonfeedback.common;

import java.util.Locale;

public final class RequestData {
    private final String command;
    private final String name;
    private final String event;
    private final int score;
    private final String text;

    private RequestData(String command, String name, String event, int score, String text) {
        this.command = command;
        this.name = name;
        this.event = event;
        this.score = score;
        this.text = text;
    }

    public static RequestData register(String name) {
        return new RequestData("REGISTER", name, "", 0, "");
    }

    public static RequestData rate(String name, String event, int score) {
        return new RequestData("RATE", name, event, score, "");
    }

    public static RequestData comment(String name, String event, String text) {
        return new RequestData("COMMENT", name, event, 0, text);
    }

    public static RequestData results(String event) {
        return new RequestData("RESULTS", "", event, 0, "");
    }

    public static RequestData fromPlainText(String payload) {
        String[] lines = payload.split("\\R", -1);
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("Пустой запрос");
        }

        String[] parts = lines[0].split("\\|", 4);
        String command = parts[0].trim().toUpperCase(Locale.ROOT);

        return switch (command) {
            case "REGISTER" -> {
                if (parts.length < 2) throw new IllegalArgumentException("REGISTER требует name");
                yield register(parts[1].trim());
            }
            case "RATE" -> {
                if (parts.length < 4) throw new IllegalArgumentException("RATE требует name|event|score");
                yield rate(parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim()));
            }
            case "COMMENT" -> {
                if (parts.length < 4) throw new IllegalArgumentException("COMMENT требует name|event|text");
                yield comment(parts[1].trim(), parts[2].trim(), parts[3]);
            }
            case "RESULTS" -> {
                if (parts.length < 2) throw new IllegalArgumentException("RESULTS требует event");
                yield results(parts[1].trim());
            }
            default -> throw new IllegalArgumentException("Неизвестная команда: " + command);
        };
    }

    public String toPlainText() {
        return switch (command) {
            case "REGISTER" -> "REGISTER|" + name;
            case "RATE" -> "RATE|" + name + "|" + event + "|" + score;
            case "COMMENT" -> "COMMENT|" + name + "|" + event + "|" + text;
            case "RESULTS" -> "RESULTS|" + event;
            default -> command;
        };
    }

    public String getCommand() {
        return command;
    }

    public String getName() {
        return name;
    }

    public String getEvent() {
        return event;
    }

    public int getScore() {
        return score;
    }

    public String getText() {
        return text;
    }
}