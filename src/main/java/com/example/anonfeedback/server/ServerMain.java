package com.example.anonfeedback.server;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        int port = 5000;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        new FeedbackServer(port).start();
    }
}