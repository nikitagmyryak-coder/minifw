package dev.anon.minifw.nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

public class EchoServer {
    private final int port;

    public EchoServer(int port) {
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

                    if (key.isAcceptable()) {
                        accept(selector, server);
                    } else if (key.isReadable()) {
                        read(key);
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
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ, ByteBuffer.allocate(8192));
        client.write(ByteBuffer.wrap(new byte[] {
                (byte) 0xFF, (byte) 0xFB, 0x01
        }));
        System.out.println("client connected");
    }

    private void read(SelectionKey key) throws IOException {
        SocketChannel client = (SocketChannel) key.channel();

        ByteBuffer buffer = (ByteBuffer) key.attachment();
        int bytesRead = client.read(buffer);

        if(bytesRead == -1) {
            client.close();
            return;
        }

        buffer.flip();

        if (buffer.hasRemaining() && buffer.get(0) == (byte) 0xFF) {
            buffer.clear();
            return;
        }

        String text = StandardCharsets.UTF_8.decode(buffer).toString();
        String upper = text.toUpperCase();
        client.write(ByteBuffer.wrap(upper.getBytes(StandardCharsets.UTF_8)));
        System.out.println(upper);

        buffer.compact();
    }

    public static void main(String[] args) throws IOException {
        new EchoServer(8080).start();
    }
}
