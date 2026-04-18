package com.trading212.sdk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trading212.sdk.internal.JdkHttpExecutor;
import java.net.http.HttpClient;

public final class Trading212Client {

  private final JdkHttpExecutor executor;

  private Trading212Client(Builder builder) {
    this.executor =
        new JdkHttpExecutor(
            HttpClient.newHttpClient(),
            builder.apiKey,
            builder.apiSecret,
            builder.environment.getBaseUrl(),
            new ObjectMapper());
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String apiKey;
    private String apiSecret;
    private Environment environment = Environment.DEMO;

    public Builder credentials(String apiKey, String apiSecret) {
      this.apiKey = apiKey;
      this.apiSecret = apiSecret;
      return this;
    }

    public Builder environment(Environment environment) {
      this.environment = environment;
      return this;
    }

    public Trading212Client build() {
      if (apiKey == null || apiSecret == null) {
        throw new IllegalStateException("Credentials must be set");
      }
      return new Trading212Client(this);
    }
  }
}
