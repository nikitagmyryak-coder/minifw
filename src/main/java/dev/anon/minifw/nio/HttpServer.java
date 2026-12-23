package dev.anon.minifw.nio;

import dev.anon.minifw.http.HttpRequest;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

public class HttpServer {
    private final int port;

    public HttpServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (Selector selector = Selector.open();
             ServerSocketChannel server = ServerSocketChannel.open()) {

            server.bind(new InetSocketAddress(port));
            server.configureBlocking(false);
            server.register(selector, SelectionKey.OP_ACCEPT);

            while (true) {
                selector.select();
                Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();

                while (iterator.hasNext()) {
                    SelectionKey key = iterator.next();
                    iterator.remove();

                    try{
                        if (key.isAcceptable()) {
                            accept(selector, server);
                        } else if (key.isReadable()) {
                            read(key);
                        } else if (key.isWritable()) {
                            write(key);
                        }

                    }catch(IOException e){
                        key.cancel();
                        try{
                            key.channel().close();
                        } catch (IOException e1) {
                            e1.printStackTrace();
                        }
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void accept(Selector selector, ServerSocketChannel server) throws IOException {
        SocketChannel client = server.accept();

        if(client == null) {
            return;
        }

        ByteBuffer inputBuffer = ByteBuffer.allocate(8192);
        ByteBuffer outputBuffer = ByteBuffer.allocate(8192);
        ClientConnection clientConnection = new ClientConnection(inputBuffer, outputBuffer);

        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ, clientConnection);
        System.out.println("client connected");
    }

    private int findHeadersEnd(ByteBuffer buffer) {
        for(int i = 0; i <= buffer.limit() - 4; i++) {
            if(buffer.get(i) == 13 && buffer.get(i+1) == 10 && buffer.get(i+2) == 13 && buffer.get(i+3) == 10) {
                return i + 4;
            }
        }
        return -1;
    }

    private void read(SelectionKey key) throws IOException {
        SocketChannel client = (SocketChannel) key.channel();

        ClientConnection connection = (ClientConnection) key.attachment();
        ByteBuffer buffer = connection.inputBuffer;
        int bytesRead = client.read(buffer);

        if (bytesRead == -1) {
            client.close();
            return;
        }

        buffer.flip();

        int end = findHeadersEnd(buffer);
        if (end == -1 && buffer.remaining() < buffer.capacity()) {
            buffer.compact();
            return;
        }
        if(end == -1 && buffer.remaining() == buffer.capacity()) {
            client.close();
            return;
        }

        String headers = StandardCharsets.UTF_8.decode(buffer.slice(0, end)).toString();
        connection.request = HttpRequest.parse(headers);

        String contentLength = connection.request.getHeader("Host");
        int contentLengthInt = 0;

        if(contentLength != null) {
            contentLengthInt = Integer.parseInt(contentLength);
        }

        connection.setContentLength(contentLengthInt);

        System.out.println(connection.request.getMethod() + " " + connection.request.getPath());
        System.out.println(connection.request.getHeader("Host"));

        respond(key, connection.request);

        buffer.position(end);
        buffer.compact();
    }

    private void respond(SelectionKey key, HttpRequest request) throws IOException {

        ClientConnection connection = (ClientConnection) key.attachment();

        byte[] body = ("Hello from " + request.getPath()).getBytes(StandardCharsets.UTF_8);
        byte[] responseHeaders = ("HTTP/1.1 200 OK\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "\r\n").getBytes(StandardCharsets.UTF_8);
        byte[] headerAndBody = new byte[responseHeaders.length + body.length];

        System.arraycopy(responseHeaders, 0,
                headerAndBody, 0, responseHeaders.length);
        System.arraycopy(body, 0,
                headerAndBody, responseHeaders.length, body.length);

        connection.outputBuffer.put(headerAndBody).flip();

        key.interestOps(SelectionKey.OP_WRITE);
    }

    private  void write(SelectionKey key) throws IOException {
        ClientConnection connection = (ClientConnection) key.attachment();
        SocketChannel client = (SocketChannel) key.channel();

        client.write(connection.outputBuffer);

        if(connection.outputBuffer.remaining() > 0) {
            key.interestOps(SelectionKey.OP_WRITE);
        }else {
            connection.outputBuffer.clear();
            key.interestOps(SelectionKey.OP_READ);
        }
    }


    public static void main(String[] args) throws IOException {
        new HttpServer(8080).start();
    }
}
