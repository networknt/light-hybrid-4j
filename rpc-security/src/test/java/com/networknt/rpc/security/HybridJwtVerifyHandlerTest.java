package com.networknt.rpc.security;

import com.networknt.config.Config;
import com.networknt.security.AbstractJwtVerifyHandler;
import com.networknt.security.SecurityConfig;
import io.undertow.Undertow;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

class HybridJwtVerifyHandlerTest {
    @Test
    void rejectsDotSegmentsBeforeEvaluatingSkipRules() throws Exception {
        var config = Config.getInstance();
        var saved = config.getJsonMapConfig(SecurityConfig.CONFIG_NAME);
        var savedHandlerConfig = AbstractJwtVerifyHandler.config;
        var savedJwtVerifier = AbstractJwtVerifyHandler.jwtVerifier;
        var settings = new HashMap<>(saved);
        settings.put("skipPathPrefixes", List.of("/fixtures"));
        try {
            config.putInConfigCache(SecurityConfig.CONFIG_NAME, settings);
            var jwt = spy(new HybridJwtVerifyHandler());
            var downstreamCalls = new AtomicInteger();
            jwt.setNext(exchange -> {
                downstreamCalls.incrementAndGet();
                exchange.getResponseSender().send("forwarded");
            });

            var server = Undertow.builder().addHttpListener(0, "127.0.0.1")
                    .setIoThreads(1).setWorkerThreads(2).setHandler(jwt).build();
            server.start();
            try (var client = HttpClient.newHttpClient()) {
                int port = ((InetSocketAddress) server.getListenerInfo().get(0).getAddress()).getPort();
                String baseUrl = "http://127.0.0.1:" + port;
                for (String path : List.of("/fixtures/./file", "/fixtures/../file",
                        "/fixtures/%2e%2e/file", "/fixtures/..;key=value/file")) {
                    var response = get(client, baseUrl, path);
                    assertEquals(400, response.statusCode(), path);
                    assertEquals("ERR10099", config.getMapper().readTree(response.body()).path("code").asText(), path);
                }
                verify(jwt, never()).isSkipAuth(any());
                assertEquals(0, downstreamCalls.get());

                for (String path : List.of("/fixtures/.well-known", "/fixtures/file.txt")) {
                    var response = get(client, baseUrl, path);
                    assertEquals(200, response.statusCode(), path);
                    assertEquals("forwarded", response.body(), path);
                }

                var unauthorized = get(client, baseUrl, "/file.txt");
                assertEquals(401, unauthorized.statusCode());
                assertEquals("ERR10002", config.getMapper().readTree(unauthorized.body()).path("code").asText());
                assertEquals(2, downstreamCalls.get());
            } finally {
                server.stop();
            }
        } finally {
            config.putInConfigCache(SecurityConfig.CONFIG_NAME, saved);
            SecurityConfig.load();
            AbstractJwtVerifyHandler.config = savedHandlerConfig;
            AbstractJwtVerifyHandler.jwtVerifier = savedJwtVerifier;
        }
    }

    private static HttpResponse<String> get(HttpClient client, String baseUrl, String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(5)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
