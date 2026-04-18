package com.trading212.sdk.internal

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.tomakehurst.wiremock.WireMockServer
import spock.lang.Shared
import spock.lang.Specification

import java.net.http.HttpClient
import java.util.Base64

import static com.github.tomakehurst.wiremock.client.WireMock.*
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig

class JdkHttpExecutorSpec extends Specification {

  @Shared WireMockServer wireMock = new WireMockServer(wireMockConfig().dynamicPort())

  def setupSpec() { wireMock.start() }
  def cleanupSpec() { wireMock.stop() }
  def setup() { wireMock.resetAll() }

  def 'GET request sends Basic auth header and deserializes JSON response'() {
    given:
    def apiKey = 'test-key'
    def apiSecret = 'test-secret'
    def expectedAuth = 'Basic ' + Base64.encoder.encodeToString("${apiKey}:${apiSecret}".bytes)

    wireMock.stubFor(get(urlEqualTo('/api/v0/equity/account/cash'))
        .willReturn(okJson('{"free": 1000.50, "total": 1500.75, "currencyCode": "GBP"}')))

    def executor = new JdkHttpExecutor(
        HttpClient.newHttpClient(),
        apiKey,
        apiSecret,
        "${wireMock.baseUrl()}/api/v0",
        new ObjectMapper())

    def request = new ApiRequest('GET', '/equity/account/cash', [:], null)

    when:
    def response = executor.execute(request, new TypeReference<Map<String,
            Object>>() {})

    then:
    response.statusCode() == 200
    response.body()['free'] == 1000.50
    response.body()['currencyCode'] == 'GBP'

    and: 'the auth header was sent'
    wireMock.verify(getRequestedFor(urlEqualTo('/api/v0/equity/account/cash'))
        .withHeader('Authorization', equalTo(expectedAuth)))
  }
}
