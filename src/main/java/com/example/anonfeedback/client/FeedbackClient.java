package com.example.anonfeedback.client;

import com.example.anonfeedback.common.FrameIO;
import com.example.anonfeedback.common.ProtocolCodec;
import com.example.anonfeedback.common.RequestData;
import com.example.anonfeedback.common.ResponseData;
import com.example.anonfeedback.common.TransportMode;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class FeedbackClient {

    public ResponseData send(TransportMode mode,
                             String serverHost,
                             int serverPort,
                             String proxyHost,
                             int proxyPort,
                             RequestData request) throws IOException {

        boolean useProxy = mode.usesProxy();
        String host = useProxy ? proxyHost : serverHost;
        int port = useProxy ? proxyPort : serverPort;

        byte format = mode.wireFormat();
        byte[] payload = ProtocolCodec.encodeRequest(request, format);

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 3000);
            socket.setSoTimeout(5000);

            FrameIO.writeFrame(socket.getOutputStream(), format, payload);

            FrameIO.Frame responseFrame = FrameIO.readFrame(socket.getInputStream());
            return ProtocolCodec.decodeResponse(responseFrame.format(), responseFrame.payload());
        }
    }
}