# MiniFW — Java NIO HTTP Server

## Getting Started

### Requirements

- Java JDK
- IntelliJ IDEA (recommended)

### Running the Server

1. Clone the repository:

   ```bash
   git clone https://github.com/asuslava/MiniFW.git
   ```

2. Open the project in IntelliJ IDEA.

3. Navigate to:

   `src/main/java/dev/anon/minifw/nio/HttpServer.java`

4. Run the `main()` method.

The server starts on port **8080**.

### Testing

Open your browser and visit:

```text
http://localhost:8080/
```

You should receive a response similar to:

```text
Hello from /
```

---

## About the Project

MiniFW is a small HTTP server built from scratch using Java NIO.

The main purpose of this project is to understand how network servers work internally, rather than relying on high-level frameworks such as Spring Boot.

The project focuses on low-level networking concepts, including TCP connections, non-blocking I/O, HTTP message parsing, and connection management.

## Technologies

- **Java** — primary programming language.
- **Java NIO** — non-blocking network communication.
- **TCP** — transport protocol for client-server communication.
- **HTTP/1.1** — application-layer protocol.

## How It Works

The server uses Java NIO components to handle multiple client connections:

- `ServerSocketChannel` — accepts incoming client connections.
- `SocketChannel` — handles communication with individual clients.
- `Selector` — monitors multiple channels and notifies the server when they are ready for operations.
- `SelectionKey` — represents a channel's registered operations.
- `ByteBuffer` — stores incoming and outgoing network data.

Each client connection has its own `ClientConnection` object, which stores its buffers and request-processing state.

HTTP headers are parsed into an `HttpRequest` object.

## Current Features

- Non-blocking server socket.
- Client connection acceptance.
- Multiple client connection management using a `Selector`.
- HTTP request header parsing.
- Basic HTTP response generation.
- Non-blocking response writing.
- Per-client input and output buffers.

## Learning Goals

This project is being developed as a practical way to explore:

- Java NIO and non-blocking I/O.
- TCP connection lifecycle.
- HTTP/1.1 message structure.
- ByteBuffer state management.
- Partial reads and writes.
- Client connection state management.

## Project Status

MiniFW is an educational project under active development. New features and improvements are being implemented incrementally as part of the learning process.
