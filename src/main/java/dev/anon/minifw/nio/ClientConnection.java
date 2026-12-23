package dev.anon.minifw.nio;

import dev.anon.minifw.http.HttpRequest;
import java.nio.ByteBuffer;

public class ClientConnection {
    private int contentLength = 0;
    private int bodyBytesRead = 0;
    ByteBuffer inputBuffer;
    ByteBuffer outputBuffer;
    HttpRequest request;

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
