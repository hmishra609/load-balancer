package org.example.models;

import com.sun.net.httpserver.Headers;

import java.io.InputStream;
import java.util.Map;

public class Request {
    private final String method;
    private final String host;
    private final String path;
    private final InputStream body;
    private final Map<String, String> headers;

    public Request(String method, String host, String path, InputStream body, Map headers) {

        this.method = method;
        this.host = host;
        this.path = path;
        this.body = body;
        this.headers = headers;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public InputStream getBody() {
        return body;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }
    public String getHost() {
        return host;
    }

    @Override
    public String toString() {
        return "Request{" +
                "method='" + method + '\'' +
                ", host='" + host + '\'' +
                ", path='" + path + '\'' +
                ", body='" + body + '\'' +
                ", headers=" + headers +
                '}';
    }
}
