package com.trading212.sdk.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class JdkHttpExecutor implements HttpExecutor {

  private final HttpClient httpClient;
  private final String apiKeyId;
  private final String secretKey;
  private final String baseUrl;
  private final ObjectMapper objectMapper;

  public JdkHttpExecutor(
      HttpClient httpClient,
      String apiKeyId,
      String secretKey,
      String baseUrl,
      ObjectMapper objectMapper) {
    this.httpClient = httpClient;
    this.apiKeyId = apiKeyId;
    this.secretKey = secretKey;
    this.baseUrl = baseUrl;
    this.objectMapper = objectMapper;
  }

  @Override
  public <T> ApiResponse<T> execute(ApiRequest request, TypeReference<T> responseType) {
    String url = baseUrl + request.path();
    String encoded =
        Base64.getEncoder()
            .encodeToString((apiKeyId + ":" + secretKey).getBytes(StandardCharsets.UTF_8));
    String authHeader = "Basic " + encoded;
    HttpRequest.Builder builder =
        HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Authorization", authHeader)
            .header("Content-Type", "application/json");
    switch (request.method()) {
      case "GET" -> builder.GET();
      case "POST" -> {
        try {
          String json = objectMapper.writeValueAsString(request.body());
          builder.POST(HttpRequest.BodyPublishers.ofString(json));
        } catch (JsonProcessingException e) {
          throw new RuntimeException("Failed to serialise request body", e);
        }
      }
    }
    HttpRequest httpRequest = builder.build();

    try {
      HttpResponse<String> response =
          httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

      T body = objectMapper.readValue(response.body(), responseType);

      return new ApiResponse<>(response.statusCode(), body, null, response.headers().map());
    } catch (IOException e) {
      throw new RuntimeException("HTTP request failed", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("HTTP request interrupted");
    }
  }
}
