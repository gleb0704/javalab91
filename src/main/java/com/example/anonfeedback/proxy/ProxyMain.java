package com.example.anonfeedback.proxy;

public class ProxyMain {
    public static void main(String[] args) throws Exception {
        int listenPort = 6000;
        String serverHost = "127.0.0.1";
        int serverPort = 5000;

        if (args.length > 0) {
            listenPort = Integer.parseInt(args[0]);
        }
        if (args.length > 1) {
            serverHost = args[1];
        }
        if (args.length > 2) {
            serverPort = Integer.parseInt(args[2]);
        }

        new FeedbackProxy(listenPort, serverHost, serverPort).start();
    }
}