package com.networknt.rpc.security;

import com.networknt.rpc.router.RpcStartupHookProvider;
import com.networknt.rpc.router.SchemaHandler;
import io.undertow.Undertow;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HybridRuleDataTest {
    private static final String SERVICE = "test/service/check/1";

    @Test
    void schemaAndAccessRulesUseTheSameRpcData() throws Exception {
        var saved = new HashMap<>(SchemaHandler.services);
        var previous = RpcStartupHookProvider.serviceMap.put(SERVICE, new TestServiceHybridHandler());
        try {
            var schema = new SchemaHandler();
            SchemaHandler.services.put(SERVICE, Map.of());
            var access = new AccessControlHandler();
            access.setNext(exchange -> exchange.getResponseSender().send("allowed"));
            schema.setNext(access);
            var server = Undertow.builder().addHttpListener(0, "127.0.0.1")
                    .setIoThreads(1).setWorkerThreads(2).setHandler(schema).build();
            server.start();
            try (var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()) {
                int port = ((InetSocketAddress) server.getListenerInfo().get(0).getAddress()).getPort();
                String url = "http://127.0.0.1:" + port + "/api/json";
                for (String envelope : new String[]{
                        """
                        {"host":"test","service":"service","action":"check","version":"1","data":%s}
                        """,
                        """
                        {"jsonrpc":"2.0","id":1,"method":"test/service/check/1","params":%s}
                        """}) {
                    for (boolean blocked : new boolean[]{false, true}) {
                        String message = envelope.formatted(blocked ? "{\"blocked\":true}" : "{}").trim();
                        int expected = blocked ? 403 : 200;
                        for (String type : new String[]{"application/json", "text/plain"}) {
                            var post = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5))
                                    .header("Content-Type", type)
                                    .method(type.equals("text/plain") ? "post" : "POST",
                                            HttpRequest.BodyPublishers.ofString(message)).build();
                            assertEquals(expected, client.send(post, HttpResponse.BodyHandlers.discarding()).statusCode());
                        }
                        var cmd = URLEncoder.encode(message, StandardCharsets.UTF_8);
                        var get = HttpRequest.newBuilder(URI.create(url + "?cmd=" + cmd)).timeout(Duration.ofSeconds(5)).build();
                        assertEquals(expected, client.send(get, HttpResponse.BodyHandlers.discarding()).statusCode());
                    }
                }
            } finally {
                server.stop();
            }
        } finally {
            SchemaHandler.services.clear();
            SchemaHandler.services.putAll(saved);
            if (previous == null) RpcStartupHookProvider.serviceMap.remove(SERVICE);
            else RpcStartupHookProvider.serviceMap.put(SERVICE, previous);
        }
    }
}
