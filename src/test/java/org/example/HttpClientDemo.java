package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HttpClientDemo {
    public static void main(String[] args) {
        try {
            HttpClient httpClient = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.google.com")).method("GET", HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<byte[]> httpResponse = null;

            httpResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

            System.out.println("Response code: " + httpResponse.statusCode());
            System.out.println("Response body: " + new String(httpResponse.body()));
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
