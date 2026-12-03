package dev.anon.minifw.http;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private final String method;
    private final String path;
    private final String version;
    private final Map<String, String> headers;
    private final byte[] body;

    public HttpRequest(String method, String path, String version, Map<String, String> headers, byte[] body) {
        this.method = method;
        this.path = path;
        this.version = version;
        this.headers = headers;
        this.body = body;
    }

    public String getMethod()  {
        return method;
    }
    public String getPath()    {
        return path;
    }
    public String getVersion() {
        return version;
    }
    public String getHeader(String name) {
        return headers.get(name.toLowerCase());
    }
    public byte[] getBody() {
        return body;
    }

    public static HttpRequest parse(String raw) {
        String[] lines = raw.split("\r\n");

        String[] requestLine = lines[0].split(" ");
        String method = requestLine[0];
        String path = requestLine[1];
        String version = requestLine[2];

        Map<String, String> headers = new HashMap<>();
        for (int i = 1; i < lines.length; i++) {
            int colon = lines[i].indexOf(':');
            String name = lines[i].substring(0, colon).trim().toLowerCase();
            String value = lines[i].substring(colon + 1).trim();
            headers.put(name, value);
        }

        return new HttpRequest(method, path, version, headers, new byte[0]);
    }
}