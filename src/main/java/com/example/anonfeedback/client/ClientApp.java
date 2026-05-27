package com.example.anonfeedback.client;

import com.example.anonfeedback.common.RequestData;
import com.example.anonfeedback.common.ResponseData;
import com.example.anonfeedback.common.TransportMode;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClientApp extends Application {

    private final FeedbackClient feedbackClient = new FeedbackClient();
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void start(Stage stage) {
        TextField nameField = new TextField();
        nameField.setPromptText("Имя участника");

        TextField eventField = new TextField();
        eventField.setPromptText("Название мероприятия");

        TextField serverHostField = new TextField("127.0.0.1");
        TextField serverPortField = new TextField("5000");

        TextField proxyHostField = new TextField("127.0.0.1");
        TextField proxyPortField = new TextField("6000");

        Spinner<Integer> scoreSpinner = new Spinner<>(1, 5, 5);
        scoreSpinner.setEditable(false);

        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Комментарий");
        commentArea.setPrefRowCount(4);

        ComboBox<TransportMode> modeBox = new ComboBox<>();
        modeBox.getItems().addAll(TransportMode.values());
        modeBox.getSelectionModel().select(0);

        TextArea logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setWrapText(true);

        Label modeHint = new Label();
        updateModeHint(modeHint, modeBox.getValue());

        modeBox.valueProperty().addListener((obs, oldValue, newValue) -> updateModeHint(modeHint, newValue));

        Button registerButton = new Button("Регистрация");
        Button rateButton = new Button("Оценка");
        Button commentButton = new Button("Коммент");
        Button resultsButton = new Button("Результаты");
        Button clearButton = new Button("Очистить лог");

        registerButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                appendLog(logArea, "Имя не заполнено");
                return;
            }
            sendAndShow(modeBox.getValue(), serverHostField, serverPortField, proxyHostField, proxyPortField,
                    RequestData.register(name), logArea);
        });

        rateButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String event = eventField.getText().trim();
            if (name.isEmpty() || event.isEmpty()) {
                appendLog(logArea, "Нужно заполнить имя и мероприятие");
                return;
            }
            sendAndShow(modeBox.getValue(), serverHostField, serverPortField, proxyHostField, proxyPortField,
                    RequestData.rate(name, event, scoreSpinner.getValue()), logArea);
        });

        commentButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String event = eventField.getText().trim();
            String comment = commentArea.getText().trim().replace("\r", " ").replace("\n", " ");
            if (name.isEmpty() || event.isEmpty() || comment.isEmpty()) {
                appendLog(logArea, "Нужно заполнить имя, мероприятие и комментарий");
                return;
            }
            sendAndShow(modeBox.getValue(), serverHostField, serverPortField, proxyHostField, proxyPortField,
                    RequestData.comment(name, event, comment), logArea);
        });

        resultsButton.setOnAction(e -> {
            String event = eventField.getText().trim();
            if (event.isEmpty()) {
                appendLog(logArea, "Введите название мероприятия");
                return;
            }
            sendAndShow(modeBox.getValue(), serverHostField, serverPortField, proxyHostField, proxyPortField,
                    RequestData.results(event), logArea);
        });

        clearButton.setOnAction(e -> logArea.clear());

        GridPane settings = new GridPane();
        settings.setHgap(10);
        settings.setVgap(10);

        int row = 0;
        settings.add(new Label("Имя:"), 0, row);
        settings.add(nameField, 1, row);

        row++;
        settings.add(new Label("Мероприятие:"), 0, row);
        settings.add(eventField, 1, row);

        row++;
        settings.add(new Label("Оценка:"), 0, row);
        settings.add(scoreSpinner, 1, row);

        row++;
        settings.add(new Label("Режим:"), 0, row);
        settings.add(modeBox, 1, row);

        row++;
        settings.add(modeHint, 1, row);

        row++;
        settings.add(new Label("Сервер host/port:"), 0, row);
        HBox serverBox = new HBox(8, serverHostField, serverPortField);
        settings.add(serverBox, 1, row);

        row++;
        settings.add(new Label("Прокси host/port:"), 0, row);
        HBox proxyBox = new HBox(8, proxyHostField, proxyPortField);
        settings.add(proxyBox, 1, row);

        VBox form = new VBox(10, settings, new Label("Комментарий:"), commentArea);
        form.setPadding(new Insets(12));

        HBox buttons = new HBox(10, registerButton, rateButton, commentButton, resultsButton, clearButton);
        buttons.setPadding(new Insets(0, 12, 0, 12));

        VBox center = new VBox(10, buttons, new Label("Лог:"), logArea);
        center.setPadding(new Insets(0, 12, 12, 12));
        VBox.setVgrow(logArea, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(form);
        root.setCenter(center);

        Scene scene = new Scene(root, 860, 700);
        stage.setTitle("Анонимная оценка мероприятий — вариант 11");
        stage.setScene(scene);
        stage.show();

        appendLog(logArea, "Клиент запущен");
        appendLog(logArea, "Режим: " + modeBox.getValue());
    }

    private void sendAndShow(TransportMode mode,
                             TextField serverHostField,
                             TextField serverPortField,
                             TextField proxyHostField,
                             TextField proxyPortField,
                             RequestData request,
                             TextArea logArea) {
        try {
            String serverHost = serverHostField.getText().trim();
            int serverPort = Integer.parseInt(serverPortField.getText().trim());
            String proxyHost = proxyHostField.getText().trim();
            int proxyPort = Integer.parseInt(proxyPortField.getText().trim());

            appendLog(logArea, "→ " + request.toPlainText());
            ResponseData response = feedbackClient.send(mode, serverHost, serverPort, proxyHost, proxyPort, request);
            appendResponse(logArea, response);
        } catch (Exception ex) {
            appendLog(logArea, "Ошибка: " + ex.getMessage());
        }
    }

    private void appendResponse(TextArea logArea, ResponseData response) {
        appendLog(logArea, (response.isSuccess() ? "OK" : "ERR") + " | " + response.getMessage());
        for (String line : response.getLines()) {
            appendLog(logArea, "  " + line);
        }
    }

    private void updateModeHint(Label label, TransportMode mode) {
        if (mode == null) {
            label.setText("");
            return;
        }
        label.setText(switch (mode) {
            case DIRECT_PLAIN -> "Прямое соединение, plain text виден в Wireshark";
            case PROXY_PLAIN -> "Прокси скрывает IP клиента, текст по-прежнему читаем";
            case DIRECT_PROTO -> "Прямое соединение, содержимое упаковано в ProtoBuf";
            case PROXY_PROTO -> "Прокси скрывает IP, ProtoBuf скрывает содержимое";
        });
    }

    private void appendLog(TextArea logArea, String text) {
        String line = "[" + LocalTime.now().format(timeFormatter) + "] " + text + "\n";
        logArea.appendText(line);
    }

    public static void main(String[] args) {
        launch(args);
    }
}