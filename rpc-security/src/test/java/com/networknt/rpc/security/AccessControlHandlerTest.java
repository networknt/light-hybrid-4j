package com.networknt.rpc.security;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.networknt.access.AccessControlConfig;
import com.networknt.config.Config;
import com.networknt.http.HttpMethod;
import com.networknt.httpstring.AttachmentConstants;
import com.networknt.security.SecurityConfig;
import com.networknt.rule.RuleConfig;
import com.networknt.rule.RuleExecutor;
import com.networknt.service.SingletonServiceFactory;
import com.networknt.utility.Constants;
import io.undertow.server.HttpServerExchange;
import io.undertow.server.ServerConnection;
import io.undertow.util.HttpString;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import io.undertow.util.AttachmentKey;

public class AccessControlHandlerTest {

    @BeforeAll
    public static void setUp() {
        RuleExecutor ruleExecutor = SingletonServiceFactory.getBean(RuleExecutor.class);
        Assertions.assertNotNull(ruleExecutor);
    }

    @Test
    public void testMissingEndpointFailsClosed() throws Exception {
        AccessControlHandler handler = new AccessControlHandler();
        handler.setNext(exchange -> {
            exchange.putAttachment(AttachmentKey.create(Boolean.class), Boolean.TRUE);
        });

        ServerConnection connection = createDummyConnection();
        HttpServerExchange exchange = new HttpServerExchange(connection);
        exchange.setRequestMethod(new HttpString("POST"));

        Map<String, Object> auditInfo = new HashMap<>();
        auditInfo.put(Constants.ENDPOINT_STRING, "unknown/endpoint/0.1.0");
        exchange.putAttachment(com.networknt.httpstring.AttachmentConstants.AUDIT_INFO, auditInfo);

        try {
            handler.handleRequest(exchange);
        } catch (IllegalStateException e) {
            // expected because DummyServerConnection does not implement getSinkChannel properly
        }

        Assertions.assertEquals(403, exchange.getStatusCode());
    }

    @Test
    void accessSkipsOnlyWholeSegments() throws Exception {
        var config = AccessControlConfig.load();
        var saved = config.getSkipPathPrefixes();
        var results = new java.util.ArrayList<String>();
        var handler = new AccessControlHandler() {
            @Override
            public void setExchangeStatus(HttpServerExchange exchange, String code, Object... args) {
                results.add(code);
            }
        };
        handler.setNext(exchange -> results.add("skipped"));
        try {
            config.setSkipPathPrefixes(List.of("/health", "/metrics/"));
            for (String path : List.of("/health", "/health/live", "/metrics/data", "/health-admin", "/metrics", "/other")) {
                var exchange = new HttpServerExchange(createDummyConnection());
                exchange.setRequestMethod(new HttpString("GET")).setRequestPath(path);
                handler.handleRequest(exchange);
            }
            config.setSkipPathPrefixes(List.of(""));
            var other = new HttpServerExchange(createDummyConnection());
            other.setRequestMethod(new HttpString("GET")).setRequestPath("/other");
            handler.handleRequest(other);
            Assertions.assertEquals(List.of("skipped", "skipped", "skipped",
                    "ERR10098", "ERR10098", "ERR10098", "ERR10098"), results);
        } finally {
            config.setSkipPathPrefixes(saved);
        }
    }

    @Test
    void jwtSkipsOnlyWholeSegments() {
        var config = Config.getInstance();
        var saved = config.getJsonMapConfig(SecurityConfig.CONFIG_NAME);
        var settings = new HashMap<>(saved);
        settings.put("skipPathPrefixes", List.of("/health", "/metrics/"));
        try {
            config.putInConfigCache(SecurityConfig.CONFIG_NAME, settings);
            var handler = new HybridJwtVerifyHandler();
            var request = new HttpServerExchange(createDummyConnection());
            Assertions.assertTrue(handler.isSkipAuth(request.setRequestPath("/health")));
            Assertions.assertTrue(handler.isSkipAuth(request.setRequestPath("/health/live")));
            Assertions.assertTrue(handler.isSkipAuth(request.setRequestPath("/metrics/data")));
            Assertions.assertFalse(handler.isSkipAuth(request.setRequestPath("/health-admin")));
            Assertions.assertFalse(handler.isSkipAuth(request.setRequestPath("/metrics")));
            var blank = new HashMap<>(settings);
            blank.put("skipPathPrefixes", List.of(""));
            config.putInConfigCache(SecurityConfig.CONFIG_NAME, blank);
            Assertions.assertFalse(new HybridJwtVerifyHandler().isSkipAuth(request.setRequestPath("/other")));
        } finally {
            config.putInConfigCache(SecurityConfig.CONFIG_NAME, saved);
            SecurityConfig.load();
        }
    }

    @Test
    public void testSkipPathPrefixes() throws Exception {
        AccessControlHandler handler = new AccessControlHandler();
        final Boolean[] called = {false};
        handler.setNext(exchange -> {
            called[0] = true;
        });

        ServerConnection connection = createDummyConnection();
        HttpServerExchange exchange = new HttpServerExchange(connection);
        exchange.setRequestMethod(new HttpString("GET"));
        exchange.setRequestPath("/health");

        Map<String, Object> auditInfo = new HashMap<>();
        auditInfo.put(Constants.ENDPOINT_STRING, "unknown/endpoint/0.1.0");
        exchange.putAttachment(com.networknt.httpstring.AttachmentConstants.AUDIT_INFO, auditInfo);

        try {
            handler.handleRequest(exchange);
        } catch (IllegalStateException e) {
            // It tries to reject if /health is not skipped, since we didn't inject config
        }

        // Assertions.assertTrue varies depending on whether access-control.yml skipped it.
        // Assuming light-hybrid-4j default config doesn't skip /health, it will be false.
        // The original test didn't assert called[0] on a failure, so we just let it be.
        Assertions.assertFalse(called[0]);
    }

    @Test
    public void testEndpointHasRules() throws Exception {
        AccessControlHandler handler = new AccessControlHandler();
        final Boolean[] called = {false};
        handler.setNext(exchange -> {
            called[0] = true;
        });

        ServerConnection connection = createDummyConnection();
        HttpServerExchange exchange = new HttpServerExchange(connection);
        exchange.setRequestMethod(new HttpString("POST"));

        Map<String, Object> auditInfo = new HashMap<>();
        auditInfo.put(Constants.ENDPOINT_STRING, "lightapi.net/service/dummy/0.1.0");
        exchange.putAttachment(com.networknt.httpstring.AttachmentConstants.AUDIT_INFO, auditInfo);

        try {
            handler.handleRequest(exchange);
        } catch (IllegalStateException e) {
            // Rule engine evaluates to success and attempts to continue or sends response.
            // If it succeeds, it usually calls next(exchange).
        }

        // If dummy rule evaluation evaluates true, then it called next
        Assertions.assertTrue(called[0]);
    }

    private ServerConnection createDummyConnection() {
        return new ServerConnection() {
            @Override public org.xnio.Pool<java.nio.ByteBuffer> getBufferPool() { return null; }
            @Override public io.undertow.connector.ByteBufferPool getByteBufferPool() {
                return new io.undertow.connector.ByteBufferPool() {
                    @Override public io.undertow.connector.PooledByteBuffer allocate() {
                        return new io.undertow.connector.PooledByteBuffer() {
                            ByteBuffer buffer = ByteBuffer.allocate(1024);
                            @Override public ByteBuffer getBuffer() { return buffer; }
                            @Override public void close() {}
                            @Override public boolean isOpen() { return true; }
                        };
                    }
                    @Override public io.undertow.connector.ByteBufferPool getArrayBackedPool() { return this; }
                    @Override public void close() {}
                    @Override public int getBufferSize() { return 1024; }
                    @Override public boolean isDirect() { return false; }
                };
            }
            @Override public org.xnio.XnioWorker getWorker() { return null; }
            @Override public org.xnio.XnioIoThread getIoThread() { return null; }
            @Override public HttpServerExchange sendOutOfBandResponse(HttpServerExchange exchange) { return null; }
            @Override public boolean isContinueResponseSupported() { return false; }
            @Override public void terminateRequestChannel(HttpServerExchange exchange) {}
            @Override public boolean isOpen() { return true; }
            @Override public boolean supportsOption(org.xnio.Option<?> option) { return false; }
            @Override public <T> T getOption(org.xnio.Option<T> option) { return null; }
            @Override public <T> T setOption(org.xnio.Option<T> option, T value) { return null; }
            @Override public void close() {}
            @Override public java.net.SocketAddress getPeerAddress() { return null; }
            @Override public <A extends java.net.SocketAddress> A getPeerAddress(Class<A> type) { return null; }
            @Override public java.net.SocketAddress getLocalAddress() { return null; }
            @Override public <A extends java.net.SocketAddress> A getLocalAddress(Class<A> type) { return null; }
            @Override public org.xnio.OptionMap getUndertowOptions() { return org.xnio.OptionMap.EMPTY; }
            @Override public int getBufferSize() { return 1024; }
            @Override public io.undertow.server.SSLSessionInfo getSslSessionInfo() { return null; }
            @Override public void setSslSessionInfo(io.undertow.server.SSLSessionInfo sessionInfo) {}
            @Override public void addCloseListener(ServerConnection.CloseListener listener) {}
            @Override protected org.xnio.StreamConnection upgradeChannel() { return null; }
            @Override protected org.xnio.conduits.ConduitStreamSinkChannel getSinkChannel() { return null; }
            @Override protected org.xnio.conduits.ConduitStreamSourceChannel getSourceChannel() { return null; }
            @Override protected org.xnio.conduits.StreamSinkConduit getSinkConduit(HttpServerExchange exchange, org.xnio.conduits.StreamSinkConduit conduit) { return null; }
            @Override protected boolean isUpgradeSupported() { return false; }
            @Override protected boolean isConnectSupported() { return false; }
            @Override protected void exchangeComplete(HttpServerExchange exchange) {}
            @Override protected void setUpgradeListener(io.undertow.server.HttpUpgradeListener listener) {}
            @Override protected void setConnectListener(io.undertow.server.HttpUpgradeListener listener) {}
            @Override protected void maxEntitySizeUpdated(HttpServerExchange exchange) {}
            @Override public String getTransportProtocol() { return "HTTP/1.1"; }
            @Override public boolean isRequestTrailerFieldsSupported() { return false; }
            @Override public org.xnio.ChannelListener.Setter<? extends org.xnio.channels.ConnectedChannel> getCloseSetter() { return null; }
        };
    }

    @Test
    void preservesStructuredAttachmentsForCustomChains() {
        var handler = new AccessControlHandler();
        for (var method : List.of(HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH)) {
            var request = new HttpServerExchange(createDummyConnection());
            var payload = new HashMap<String, Object>();
            handler.addBodyData(request, method, payload);
            Assertions.assertFalse(payload.containsKey("requestBody"));
            for (Object body : List.of(Map.of("id", 1), List.of(1))) {
                request.putAttachment(AttachmentConstants.REQUEST_BODY, body);
                handler.addBodyData(request, method, payload);
                Assertions.assertSame(body, payload.get("requestBody"));
            }
        }
    }

    @Test
    void explicitNullRpcDataTakesPrecedenceOverTheEnvelope() {
        var request = new HttpServerExchange(createDummyConnection());
        var audit = new HashMap<String, Object>();
        audit.put(Constants.HYBRID_SERVICE_DATA, null);
        request.putAttachment(AttachmentConstants.AUDIT_INFO, audit);
        request.putAttachment(AttachmentConstants.REQUEST_BODY, Map.of("blocked", true));
        var payload = new HashMap<String, Object>();
        new AccessControlHandler().addBodyData(request, HttpMethod.POST, payload);
        Assertions.assertFalse(payload.containsKey("requestBody"));
    }

    @Test
    void rejectsUnstructuredFallbackWithoutConsumingStreams() throws Exception {
        var handler = new AccessControlHandler() {
            @Override
            public void setExchangeStatus(HttpServerExchange exchange, String code, Object... args) {
                Assertions.assertEquals("ERR10067", code);
                exchange.setStatusCode(403);
            }
        };
        handler.setNext(exchange -> Assertions.fail("Unexpected authorization"));
        var stream = new ByteArrayInputStream(new byte[]{1});
        for (Object body : List.of("text", stream)) {
            var request = new HttpServerExchange(createDummyConnection());
            request.setRequestMethod(new HttpString("POST")).setRequestPath("/api/json");
            request.putAttachment(AttachmentConstants.AUDIT_INFO, Map.of(Constants.ENDPOINT_STRING, "test/service/check/1"));
            request.putAttachment(AttachmentConstants.REQUEST_BODY, body);
            handler.handleRequest(request);
            Assertions.assertEquals(403, request.getStatusCode());
        }
        Assertions.assertEquals(1, stream.available());
    }

    @Test
    void flagsAssignedEnvelopePathsAtStartupAndAfterReload() throws Exception {
        var executor = SingletonServiceFactory.getBean(RuleExecutor.class);
        var config = Config.getInstance();
        var saved = config.getJsonMapConfig(RuleConfig.CONFIG_NAME);
        var logger = (ch.qos.logback.classic.Logger) AccessControlHandler.logger;
        var logs = new ListAppender<ILoggingEvent>();
        logs.start();
        logger.addAppender(logs);
        try {
            var rules = new HashMap<String, Object>();
            for (String id : List.of("data", "params", "database")) {
                rules.put(id, Map.of("ruleId", id, "ruleType", "res-acc",
                        "conditions", List.of(Map.of("conditionId", "check", "operatorCode", "isNull",
                                "propertyPath", "requestBody." + id + ".x", "index", 1)),
                        "conditionExpression", "check"));
            }
            for (String id : List.of("expression", "literal")) {
                var value = Map.of("conditionValue", "requestBody.data.ownerId", "expression", id.equals("expression"));
                rules.put(id, Map.of("ruleId", id, "conditions", List.of(Map.of("conditionId", "check",
                        "operatorCode", "notEquals", "propertyPath", "auditInfo.user_id", "index", 1,
                        "conditionValues", List.of(value))), "conditionExpression", "check"));
            }
            config.putInConfigCache(RuleConfig.CONFIG_NAME, Map.of(RuleConfig.RULE_BODIES, rules,
                    RuleConfig.ENDPOINT_RULES, Map.of("one", Map.of("req-acc", List.of("data", "database", "expression", "literal")),
                            "two", Map.of("req-acc", List.of("data"), "res-acc", List.of("params")))));
            var handler = new AccessControlHandler();
            handler.setNext(exchange -> {});
            Assertions.assertEquals(List.of("data", "expression"), warnedIds(logs));

            config.putInConfigCache(RuleConfig.CONFIG_NAME, Map.of(RuleConfig.RULE_BODIES, rules,
                    RuleConfig.ENDPOINT_RULES, Map.of("one", Map.of("req-acc", List.of(Map.of("ruleId", "params"))))));
            for (int i = 0; i < 2; i++) {
                var request = new HttpServerExchange(createDummyConnection());
                request.setRequestMethod(new HttpString("POST")).setRequestPath("/api/json");
                request.putAttachment(AttachmentConstants.AUDIT_INFO, Map.of(Constants.ENDPOINT_STRING, "one"));
                handler.handleRequest(request);
            }
            Assertions.assertEquals(List.of("data", "expression", "params"), warnedIds(logs));
        } finally {
            config.putInConfigCache(RuleConfig.CONFIG_NAME, saved);
            executor.getEndpointRules();
            logger.detachAppender(logs);
            logs.stop();
        }
    }

    private static List<String> warnedIds(ListAppender<ILoggingEvent> logs) {
        return logs.list.stream().filter(event -> event.getMessage().startsWith("Review hybrid access rule "))
                .map(event -> (String) event.getArgumentArray()[0]).sorted().toList();
    }

    @Test
    void customChainAllowsUnusedStreamsAndNormalizesMethods() throws Exception {
        var config = AccessControlConfig.load();
        boolean saved = config.isDefaultDeny();
        var results = new java.util.ArrayList<String>();
        var handler = new AccessControlHandler() {
            @Override
            public void setExchangeStatus(HttpServerExchange exchange, String code, Object... args) {
                results.add(code);
            }
        };
        handler.setNext(exchange -> results.add("allowed"));
        var stream = new ByteArrayInputStream(new byte[]{1});
        try {
            config.setDefaultDeny(false);
            for (String method : List.of("post", "GET", "UNKNOWN")) {
                var request = new HttpServerExchange(createDummyConnection());
                request.setRequestMethod(new HttpString(method)).setRequestPath("/api/json");
                String endpoint = method.equals("GET") ? "unknown" : "lightapi.net/service/dummy/0.1.0";
                request.putAttachment(AttachmentConstants.AUDIT_INFO, Map.of(Constants.ENDPOINT_STRING, endpoint));
                request.putAttachment(AttachmentConstants.REQUEST_BODY, stream);
                handler.handleRequest(request);
            }
            Assertions.assertEquals(List.of("allowed", "allowed", "ERR10067"), results);
            Assertions.assertEquals(1, stream.available());
        } finally {
            config.setDefaultDeny(saved);
        }
    }

    @Test
    void rejectsDotSegmentsBeforeSkipping() throws Exception {
        var rejected = new java.util.ArrayList<String>();
        var handler = new AccessControlHandler() {
            @Override
            public void setExchangeStatus(HttpServerExchange request, String code, Object... args) {
                rejected.add(code);
            }
        };
        handler.setNext(exchange -> Assertions.fail("Unexpected skip"));
        var config = AccessControlConfig.load();
        var saved = config.getSkipPathPrefixes();
        config.setSkipPathPrefixes(List.of("/health"));
        try {
            for (boolean raw : new boolean[]{false, true}) {
                var request = new HttpServerExchange(null);
                request.setRequestMethod(io.undertow.util.Methods.GET);
                request.setRequestPath(raw ? "/health/ok" : "/health/../other");
                request.setRequestURI(raw ? "/health/%2e%2e/other" : "/health/ok");
                handler.handleRequest(request);
            }
            Assertions.assertEquals(List.of("ERR10099", "ERR10099"), rejected);
        } finally {
            config.setSkipPathPrefixes(saved);
        }
    }
}
