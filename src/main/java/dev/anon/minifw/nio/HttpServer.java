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
        } catch (Exception e) {
            e.printStackTrace();
            //todo handle bad client input
        }
    }

    private void accept(Selector selector, ServerSocketChannel server) throws IOException {
        SocketChannel client = server.accept();

        if(client == null) {
            return;
        }
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ, ByteBuffer.allocate(8192));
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

        ByteBuffer buffer = (ByteBuffer) key.attachment();
        int bytesRead = client.read(buffer);

        if (bytesRead == -1) {
            client.close();
            return;
        }

        buffer.flip();

        int end = findHeadersEnd(buffer);
        if (end == -1) {
            buffer.compact();
            return;
        }

        String headers = StandardCharsets.UTF_8.decode(buffer.slice(0, end)).toString();
        HttpRequest request = HttpRequest.parse(headers);
        System.out.println(request.getMethod() + " " + request.getPath());
        System.out.println(request.getHeader("Host"));

        respond(client, request);

        buffer.position(end);
        buffer.compact();
    }

    private void respond(SocketChannel client, HttpRequest request) throws IOException {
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

        client.write(ByteBuffer.wrap(headerAndBody));
    }

    public static void main(String[] args) throws IOException {
        new HttpServer(8080).start();
    }
}
