package com.example.anonfeedback.common;

import com.example.anonfeedback.proto.FeedbackProto;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class ProtocolCodec {
    private ProtocolCodec() {
    }

    public static byte[] encodeRequest(RequestData request, byte format) {
        if (format == FrameIO.FORMAT_PLAIN) {
            return request.toPlainText().getBytes(StandardCharsets.UTF_8);
        }

        FeedbackProto.FeedbackRequest proto = FeedbackProto.FeedbackRequest.newBuilder()
                .setCommand(request.getCommand())
                .setName(request.getName())
                .setEvent(request.getEvent())
                .setScore(request.getScore())
                .setText(request.getText())
                .build();

        return proto.toByteArray();
    }

    public static RequestData decodeRequest(byte format, byte[] payload) throws IOException {
        if (format == FrameIO.FORMAT_PLAIN) {
            return RequestData.fromPlainText(new String(payload, StandardCharsets.UTF_8));
        }

        FeedbackProto.FeedbackRequest proto = FeedbackProto.FeedbackRequest.parseFrom(payload);
        return switch (proto.getCommand().trim().toUpperCase()) {
            case "REGISTER" -> RequestData.register(proto.getName());
            case "RATE" -> RequestData.rate(proto.getName(), proto.getEvent(), proto.getScore());
            case "COMMENT" -> RequestData.comment(proto.getName(), proto.getEvent(), proto.getText());
            case "RESULTS" -> RequestData.results(proto.getEvent());
            default -> throw new IOException("Неизвестная команда ProtoBuf: " + proto.getCommand());
        };
    }

    public static byte[] encodeResponse(ResponseData response, byte format) {
        if (format == FrameIO.FORMAT_PLAIN) {
            return response.toPlainText().getBytes(StandardCharsets.UTF_8);
        }

        FeedbackProto.FeedbackResponse.Builder builder = FeedbackProto.FeedbackResponse.newBuilder()
                .setSuccess(response.isSuccess())
                .setMessage(response.getMessage());

        for (String line : response.getLines()) {
            builder.addLines(line);
        }

        return builder.build().toByteArray();
    }

    public static ResponseData decodeResponse(byte format, byte[] payload) throws IOException {
        if (format == FrameIO.FORMAT_PLAIN) {
            return ResponseData.fromPlainText(new String(payload, StandardCharsets.UTF_8));
        }

        FeedbackProto.FeedbackResponse proto = FeedbackProto.FeedbackResponse.parseFrom(payload);
        if (!proto.getSuccess()) {
            return ResponseData.error(proto.getMessage());
        }
        return ResponseData.ok(proto.getMessage(), proto.getLinesList());
    }
}