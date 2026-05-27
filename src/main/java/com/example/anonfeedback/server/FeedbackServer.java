package com.example.anonfeedback.server;

import com.example.anonfeedback.common.FrameIO;
import com.example.anonfeedback.common.ProtocolCodec;
import com.example.anonfeedback.common.RequestData;
import com.example.anonfeedback.common.ResponseData;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FeedbackServer {
    private final int port;
    private final FeedbackStore store;
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public FeedbackServer(int port) {
        this.port = port;
        this.store = new FeedbackStore();
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер запущен на порту " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                pool.submit(() -> handleClient(socket));
            }
        }
    }

    private void handleClient(Socket socket) {
        try (Socket client = socket) {
            FrameIO.Frame frame = FrameIO.readFrame(client.getInputStream());
            RequestData request = ProtocolCodec.decodeRequest(frame.format(), frame.payload());
            ResponseData response = process(request);

            byte[] responseBytes = ProtocolCodec.encodeResponse(response, frame.format());
            FrameIO.writeFrame(client.getOutputStream(), frame.format(), responseBytes);
        } catch (Exception ex) {
            System.err.println("Ошибка обработки клиента: " + ex.getMessage());
        }
    }

    private ResponseData process(RequestData request) {
        String command = request.getCommand().toUpperCase(Locale.ROOT);
        return switch (command) {
            case "REGISTER" -> store.register(request.getName());
            case "RATE" -> store.rate(request.getName(), request.getEvent(), request.getScore());
            case "COMMENT" -> store.comment(request.getName(), request.getEvent(), request.getText());
            case "RESULTS" -> store.results(request.getEvent());
            default -> ResponseData.error("Неизвестная команда: " + command);
        };
    }
}