package com.trading212.sdk;

public enum Environment {
  LIVE("https://live.trading212.com"),
  DEMO("https://demo.trading212.com");

  private final String baseUrl;

  Environment(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public String getBaseUrl() {
    return this.baseUrl;
  }
}
