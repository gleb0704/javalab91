package com.example.anonfeedback.server;

import com.example.anonfeedback.common.ResponseData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class FeedbackStore {
    private final Set<String> participants = ConcurrentHashMap.newKeySet();
    private final Map<String, EventFeedback> events = new ConcurrentHashMap<>();

    public ResponseData register(String name) {
        if (name == null || name.isBlank()) {
            return ResponseData.error("Имя не может быть пустым");
        }
        boolean added = participants.add(name);
        if (added) {
            return ResponseData.ok("Участник " + name + " зарегистрирован");
        }
        return ResponseData.ok("Участник " + name + " уже был зарегистрирован");
    }

    public ResponseData rate(String name, String event, int score) {
        if (!isRegistered(name)) {
            return ResponseData.error("Сначала зарегистрируйтесь: " + name);
        }
        if (event == null || event.isBlank()) {
            return ResponseData.error("Название мероприятия не может быть пустым");
        }
        if (score < 1 || score > 5) {
            return ResponseData.error("Оценка должна быть от 1 до 5");
        }

        EventFeedback feedback = events.computeIfAbsent(event, e -> new EventFeedback());
        feedback.addRating(score);
        return ResponseData.ok("Оценка сохранена для \"" + event + "\"");
    }

    public ResponseData comment(String name, String event, String text) {
        if (!isRegistered(name)) {
            return ResponseData.error("Сначала зарегистрируйтесь: " + name);
        }
        if (event == null || event.isBlank()) {
            return ResponseData.error("Название мероприятия не может быть пустым");
        }
        if (text == null || text.isBlank()) {
            return ResponseData.error("Текст комментария не может быть пустым");
        }

        EventFeedback feedback = events.computeIfAbsent(event, e -> new EventFeedback());
        feedback.addComment(text);
        return ResponseData.ok("Комментарий сохранён для \"" + event + "\"");
    }

    public ResponseData results(String event) {
        if (event == null || event.isBlank()) {
            return ResponseData.error("Название мероприятия не может быть пустым");
        }

        EventFeedback feedback = events.get(event);
        if (feedback == null) {
            return ResponseData.ok("По мероприятию \"" + event + "\" пока нет оценок и комментариев",
                    List.of("Votes: 0", "Average rating: 0.00", "Comments: (none)"));
        }

        List<String> lines = new ArrayList<>();
        lines.add("Event: " + event);
        lines.add("Votes: " + feedback.getVotes());
        lines.add(String.format(Locale.US, "Average rating: %.2f", feedback.getAverage()));
        lines.add("Comments:");
        if (feedback.getComments().isEmpty()) {
            lines.add("  (none)");
        } else {
            int index = 1;
            for (String comment : feedback.getComments()) {
                lines.add("  " + index++ + ". " + comment);
            }
        }
        return ResponseData.ok("Результаты по \"" + event + "\"", lines);
    }

    private boolean isRegistered(String name) {
        return name != null && !name.isBlank() && participants.contains(name);
    }

    private static final class EventFeedback {
        private final AtomicInteger votes = new AtomicInteger(0);
        private final AtomicInteger sum = new AtomicInteger(0);
        private final List<String> comments = new java.util.concurrent.CopyOnWriteArrayList<>();

        void addRating(int score) {
            votes.incrementAndGet();
            sum.addAndGet(score);
        }

        void addComment(String text) {
            comments.add(text);
        }

        int getVotes() {
            return votes.get();
        }

        double getAverage() {
            int count = votes.get();
            if (count == 0) {
                return 0.0;
            }
            return (double) sum.get() / count;
        }

        List<String> getComments() {
            return comments;
        }
    }
}