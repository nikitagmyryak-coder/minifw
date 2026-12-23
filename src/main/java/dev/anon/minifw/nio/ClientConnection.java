package dev.anon.minifw.nio;

import java.nio.ByteBuffer;

public class ClientConnection {
    private int contentLength = 0;
    private int bodyBytesRead = 0;
    ByteBuffer inputBuffer;
    ByteBuffer outputBuffer;

    ClientConnection(ByteBuffer inputBuffer, ByteBuffer outputBuffer){
        this.inputBuffer = inputBuffer;
        this.outputBuffer = outputBuffer;
    }

    void setContentLength(int length) {
        contentLength = length;
    }

    void addBodyBytesRead(int bytes) {
        bodyBytesRead += bytes;
    }

    boolean isBodyComplete() {
        return bodyBytesRead >= contentLength;
    }
}
