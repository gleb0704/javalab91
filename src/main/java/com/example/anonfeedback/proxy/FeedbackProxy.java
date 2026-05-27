package com.example.anonfeedback.proxy;

import com.example.anonfeedback.common.FrameIO;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FeedbackProxy {
    private final int listenPort;
    private final String serverHost;
    private final int serverPort;
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public FeedbackProxy(int listenPort, String serverHost, int serverPort) {
        this.listenPort = listenPort;
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }

    public void start() throws IOException {
        try (ServerSocket proxySocket = new ServerSocket(listenPort)) {
            System.out.println("Прокси запущен на порту " + listenPort + " -> " + serverHost + ":" + serverPort);
            while (true) {
                Socket client = proxySocket.accept();
                pool.submit(() -> handleClient(client));
            }
        }
    }

    private void handleClient(Socket clientSocket) {
        try (Socket client = clientSocket;
             Socket server = new Socket(serverHost, serverPort)) {

            FrameIO.Frame requestFrame = FrameIO.readFrame(client.getInputStream());
            FrameIO.writeFrame(server.getOutputStream(), requestFrame.format(), requestFrame.payload());

            FrameIO.Frame responseFrame = FrameIO.readFrame(server.getInputStream());
            FrameIO.writeFrame(client.getOutputStream(), responseFrame.format(), responseFrame.payload());
        } catch (Exception ex) {
            System.err.println("Ошибка прокси: " + ex.getMessage());
        }
    }
}