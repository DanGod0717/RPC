package com.dangod.rpc.common.protocol;

/**
 * Message types carried in the RPC protocol header.
 */
public enum MessageType {

    REQUEST((byte) 1),
    RESPONSE((byte) 2),
    HEARTBEAT((byte) 3);

    private final byte code;

    MessageType(byte code) {
        this.code = code;
    }

    public byte getCode() {
        return code;
    }
}
