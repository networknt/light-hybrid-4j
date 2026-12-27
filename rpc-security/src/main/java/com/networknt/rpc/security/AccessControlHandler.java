package com.networknt.rpc.security;

import com.networknt.access.AccessControlConfig;
import com.networknt.config.JsonMapper;
import com.networknt.handler.Handler;
import com.networknt.handler.MiddlewareHandler;
import com.networknt.handler.RequestPathValidator;
import com.networknt.http.HttpMethod;
import com.networknt.httpstring.AttachmentConstants;
import com.networknt.rule.RuleConstants;
import com.networknt.rule.RuleExecutor;
import com.networknt.service.SingletonServiceFactory;
import com.networknt.security.UnifiedSecurityConfig;
import com.networknt.utility.Constants;
import io.undertow.Handlers;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.HeaderMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccessControlHandler implements MiddlewareHandler {
    static final Logger logger = LoggerFactory.getLogger(AccessControlHandler.class);
    static final String REQUEST_PATH_DENIED = "ERR10098";
    static final String ACCESS_CONTROL_ERROR = "ERR10067";
    static final String ACCESS_CONTROL_MISSING = "ERR10069";
    static final String STARTUP_HOOK_NOT_LOADED = "ERR11019";
    static final String REQUEST_ACCESS = "req-acc";
    private volatile HttpHandler next;
    private final RuleExecutor ruleExecutor;

    public AccessControlHandler() {
        AccessControlConfig.load();
        ruleExecutor = SingletonServiceFactory.getBean(RuleExecutor.class);
        if (logger.isInfoEnabled())
            logger.info("AccessControlHandler is loaded.");
    }

    @Override
    @SuppressWarnings("unchecked")
    public void handleRequest(final HttpServerExchange exchange) throws Exception {
        if (RequestPathValidator.hasDotSegment(exchange)) {
            setExchangeStatus(exchange, RequestPathValidator.AMBIGUOUS_REQUEST_PATH);
            return;
        }
        AccessControlConfig config = AccessControlConfig.load();
        if (logger.isDebugEnabled()) logger.debug("AccessControlHandler.handleRequest starts.");
        String reqPath = exchange.getRequestPath();
        // if request path is in the skipPathPrefixes in the config, call the next handler directly to skip the security check.
        if (config.getSkipPathPrefixes() != null && config.getSkipPathPrefixes().stream()
                .anyMatch(prefix -> UnifiedSecurityConfig.matchesPathPrefix(reqPath, prefix))) {
            if(logger.isTraceEnabled()) logger.trace("Skip request path base on skipPathPrefixes for {}", reqPath);
            if (logger.isDebugEnabled()) logger.debug("AccessControlHandler.handleRequest ends with path skipped.");
            Handler.next(exchange, next);
            return;
        }

        Map<String, Object> auditInfo = exchange.getAttachment(AttachmentConstants.AUDIT_INFO);

        // This map is the input for the rule. For different req-acc access control rules, the input might be different.
        // so we just put as many objects into the map in case the rule needs it for the access control calculation.
        Map<String, Object> ruleEnginePayload = new HashMap<>();

        // get the endpoint to look up and execute the applicable access control rules via RuleExecutor.
        Object value = auditInfo == null ? null : auditInfo.get(Constants.ENDPOINT_STRING);
        if (!(value instanceof String endpoint) || endpoint.isBlank()) {
            logger.error("Access denied: cannot resolve endpoint for {} {}",
                    safeLogValue(String.valueOf(exchange.getRequestMethod())), safeLogValue(reqPath));
            setExchangeStatus(exchange, REQUEST_PATH_DENIED);
            return;
        }
        Object data = requestData(exchange, auditInfo);
        if (data != null && !(data instanceof Map<?, ?> || data instanceof List<?>)) {
            logger.warn("Access denied: unstructured RPC request data");
            setExchangeStatus(exchange, ACCESS_CONTROL_ERROR, endpoint);
            return;
        }
        this.populateRuleEnginePayload(exchange, auditInfo, ruleEnginePayload);

        // execute rules using the executor
        if (ruleExecutor == null) {
            // Fail closed if the RuleExecutor bean is not available (e.g., missing service.singletons wiring).
            logger.error("RuleExecutor bean is not available. Please check service.singletons configuration.");
            setExchangeStatus(exchange, STARTUP_HOOK_NOT_LOADED, "RuleExecutor");
            return;
        }
        Map<String, Object> result = ruleExecutor.executeRules(endpoint, REQUEST_ACCESS, ruleEnginePayload);
        if (result == null) {
            if (config.isDefaultDeny()) {
                logger.error("Access control rule is missing and default deny is true for endpoint {}", endpoint);
                setExchangeStatus(exchange, ACCESS_CONTROL_MISSING, endpoint);
            } else {
                if (logger.isDebugEnabled()) logger.debug("AccessControlHandler.handleRequest ends.");
                next(exchange);
            }
        } else {
            boolean res = (Boolean)result.getOrDefault(RuleConstants.RESULT, false);
            if (res) {
                this.next(exchange);
            } else {
                logger.error(JsonMapper.toJson(result));
                setExchangeStatus(exchange, ACCESS_CONTROL_ERROR, endpoint);
            }
        }
    }

    /**
     * Populate the rule engine payload with basic request information.
     *
     * @param exchange - current exchange.
     * @param auditInfo - audit info.
     * @param ruleEnginePayload - hashmap for all basic request info.
     */
    protected void populateRuleEnginePayload(HttpServerExchange exchange, Map<String, Object> auditInfo, Map<String, Object> ruleEnginePayload) {
        HeaderMap requestHeaders = exchange.getRequestHeaders();
        HttpMethod httpMethod = HttpMethod.resolve(exchange.getRequestMethod().toString());
        Map<String, Deque<String>> queryParameters = exchange.getQueryParameters();
        Map<String, Deque<String>> pathParameters = exchange.getPathParameters();

        ruleEnginePayload.put("auditInfo", auditInfo); // Jwt info is in this object.
        ruleEnginePayload.put("headers", requestHeaders);
        ruleEnginePayload.put("queryParameters", queryParameters);
        ruleEnginePayload.put("pathParameters", pathParameters);
        ruleEnginePayload.put("method", httpMethod.toString());

        this.addBodyData(exchange, httpMethod, ruleEnginePayload);
    }

    private static Object requestData(HttpServerExchange exchange, Map<String, Object> auditInfo) {
        // Authorize exactly what JsonHandler passes to the service, including explicit null
        // params. Only custom chains without SchemaHandler use the generic attachment.
        if (auditInfo != null && auditInfo.containsKey(Constants.HYBRID_SERVICE_DATA)) {
            return auditInfo.get(Constants.HYBRID_SERVICE_DATA);
        }
        return exchange.getAttachment(AttachmentConstants.REQUEST_BODY);
    }

    protected void addBodyData(HttpServerExchange exchange, HttpMethod httpMethod, Map<String, Object> ruleEnginePayload) {
        Object data = requestData(exchange, exchange.getAttachment(AttachmentConstants.AUDIT_INFO));
        if (data instanceof Map<?, ?> || data instanceof List<?>) {
            ruleEnginePayload.put("requestBody", data);
        }
    }

    private static String safeLogValue(String value) {
        if (value == null) return "<missing>";
        int query = value.indexOf('?');
        int end = Math.min(query < 0 ? value.length() : query, 512);
        return value.substring(0, end).replaceAll("[^!-~]", "_");
    }

    protected void next(HttpServerExchange exchange) throws Exception {
        Handler.next(exchange, next);
    }

    @Override
    public HttpHandler getNext() {
        return next;
    }

    @Override
    public MiddlewareHandler setNext(final HttpHandler next) {
        Handlers.handlerNotNull(next);
        this.next = next;
        return this;
    }

    @Override
    public boolean isEnabled() {
        return AccessControlConfig.load().isEnabled();
    }
}
