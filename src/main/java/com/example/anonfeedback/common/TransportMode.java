package com.example.anonfeedback.common;

public enum TransportMode {
    DIRECT_PLAIN("0 — прямое соединение (plain)", false, false),
    PROXY_PLAIN("1 — прокси (plain)", true, false),
    DIRECT_PROTO("2 — прямое соединение (ProtoBuf)", false, true),
    PROXY_PROTO("3 — прокси + ProtoBuf", true, true);

    private final String label;
    private final boolean proxy;
    private final boolean protobuf;

    TransportMode(String label, boolean proxy, boolean protobuf) {
        this.label = label;
        this.proxy = proxy;
        this.protobuf = protobuf;
    }

    public boolean usesProxy() {
        return proxy;
    }

    public boolean usesProto() {
        return protobuf;
    }

    public byte wireFormat() {
        return (byte) (protobuf ? 1 : 0);
    }

    @Override
    public String toString() {
        return label;
    }
}