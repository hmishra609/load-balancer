package org.example.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.lb.LoadBalancer;
import org.example.models.BackendNode;
import org.example.models.Request;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ReverseProxyHandler implements HttpHandler {

    private final LoadBalancer loadBalancer;
    private final HttpClient httpClient;

    public ReverseProxyHandler(LoadBalancer loadBalancer) {
        this.loadBalancer = loadBalancer;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Request request =getRequest(exchange);
        BackendNode backendNode;

        try{
            backendNode = loadBalancer.route(request);
        } catch (Exception exception){
            sendErrorResponse(exchange, 503, "503 Service Unavailable: No healthy backends.");
            return;
        }
        try{
        HttpRequest forwardingRequest =prepareForwardingRequest(request, backendNode);

        HttpResponse<byte[]> response =httpClient.send(forwardingRequest,HttpResponse.BodyHandlers.ofByteArray());
        exchange.sendResponseHeaders(response.statusCode(),response.body().length);

        try(OutputStream os = exchange.getResponseBody()){
            os.write(response.body());
        }


        } catch (Exception exception){
            System.err.println("Failed to route to " + backendNode.getId()+": "+exception.getMessage());
            sendErrorResponse(exchange, 502, "502 Bad Gateway: Failed to forward request.");
        }
    }

    private Request getRequest(HttpExchange exchange) {
        String host= exchange.getRemoteAddress().getAddress().getHostAddress();
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        InputStream body = exchange.getRequestBody() == null ? null : exchange.getRequestBody();
        Map headers = exchange.getRequestHeaders() == null ? null : exchange.getRequestHeaders();

        return new Request(method,host,path,body,headers);
    }

    private HttpRequest prepareForwardingRequest(Request request, BackendNode backendNode)  {
        try {
        URI uri = URI.create(backendNode.getUrl()+ request.getPath());
        byte[] requestBody= null;
        requestBody = request.getBody().readAllBytes();

        return HttpRequest.newBuilder().uri(uri)
                .method(request.getMethod(),HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendErrorResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
        byte[] response = message.getBytes();
        exchange.sendResponseHeaders(statusCode, response.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }


}
