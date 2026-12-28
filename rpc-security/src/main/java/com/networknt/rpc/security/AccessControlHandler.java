package com.networknt.rpc.security;

import com.networknt.access.AccessControlConfig;
import com.networknt.config.JsonMapper;
import com.networknt.handler.Handler;
import com.networknt.handler.MiddlewareHandler;
import com.networknt.handler.RequestPathValidator;
import com.networknt.http.HttpMethod;
import com.networknt.httpstring.AttachmentConstants;
import com.networknt.rule.Rule;
import com.networknt.rule.RuleAssignment;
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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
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
        warnOnEnvelopePaths();
        if (logger.isInfoEnabled())
            logger.info("AccessControlHandler is loaded.");
    }

    // The standard executor replaces these maps when it accepts a configuration reload.
    private record InspectedRules(Map<?, ?> assignments, Map<?, ?> rules) {}
    private volatile InspectedRules inspected;

    private void warnOnEnvelopePaths() {
        if (ruleExecutor == null) return;
        var assignments = ruleExecutor.getEndpointRules();
        var rules = ruleExecutor.getRules();
        var previous = inspected;
        if (previous != null && previous.assignments() == assignments && previous.rules() == rules) return;
        synchronized (this) {
            if (inspected != previous) return;
            if (assignments != null && rules != null) {
                var ids = new HashSet<String>();
                for (var endpoint : assignments.values()) {
                    if (endpoint instanceof Map<?, ?> types && types.get(REQUEST_ACCESS) instanceof List<?> assigned) {
                        for (var assignment : assigned) {
                            try {
                                ids.add(RuleAssignment.ruleId(assignment));
                            } catch (IllegalArgumentException ignored) {
                                // Leave malformed assignments to the executor.
                            }
                        }
                    }
                }
                for (String id : ids) warnOnEnvelopePath(id, rules.get(id));
            }
            inspected = new InspectedRules(assignments, rules);
        }
    }

    // Real service fields can also be named data or params. Warn without rewriting the rule.
    private static void warnOnEnvelopePath(String id, Rule rule) {
        if (rule == null || rule.getConditions() == null) return;
        for (var condition : rule.getConditions()) {
            if (condition == null) continue;
            var values = condition.getConditionValues();
            if (isEnvelopePath(condition.getPropertyPath()) || (values != null && values.stream()
                    .anyMatch(value -> value != null && value.isExpression() && isEnvelopePath(value.getConditionValue())))) {
                logger.warn("Review hybrid access rule {} for an RPC envelope path. "
                        + "requestBody now contains the service data. Missing fields may pass negative conditions.",
                        safeLogValue(id));
                break;
            }
        }
    }

    private static boolean isEnvelopePath(String path) {
        return path != null && (path.startsWith("requestBody.data.") || path.startsWith("requestBody.params.")
                || path.equals("requestBody.data") || path.equals("requestBody.params"));
    }

    private static HttpMethod resolveMethod(HttpServerExchange exchange) {
        return HttpMethod.resolve(exchange.getRequestMethod().toString().toUpperCase(Locale.ROOT));
    }

    // Standard rules can run in parallel and resolve property paths directly on the supplied map.
    private static final class RulePayload extends HashMap<String, Object> {
        private volatile boolean bodyRead;

        @Override
        public Object get(Object key) {
            if ("requestBody".equals(key)) bodyRead = true;
            return super.get(key);
        }

        @Override
        public Object getOrDefault(Object key, Object fallback) {
            if ("requestBody".equals(key)) bodyRead = true;
            return super.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(Object key) {
            if ("requestBody".equals(key)) bodyRead = true;
            return super.containsKey(key);
        }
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
        RulePayload ruleEnginePayload = new RulePayload();

        // get the endpoint to look up and execute the applicable access control rules via RuleExecutor.
        Object value = auditInfo == null ? null : auditInfo.get(Constants.ENDPOINT_STRING);
        if (!(value instanceof String endpoint) || endpoint.isBlank()) {
            logger.error("Access denied: cannot resolve endpoint for {} {}",
                    safeLogValue(String.valueOf(exchange.getRequestMethod())), safeLogValue(reqPath));
            setExchangeStatus(exchange, REQUEST_PATH_DENIED);
            return;
        }
        if (resolveMethod(exchange) == null) {
            logger.warn("Access denied: unsupported HTTP method {}", safeLogValue(exchange.getRequestMethod().toString()));
            setExchangeStatus(exchange, ACCESS_CONTROL_ERROR, endpoint);
            return;
        }
        Object data = requestData(exchange, auditInfo);
        boolean unavailable = data != null && !(data instanceof Map<?, ?> || data instanceof List<?>);
        this.populateRuleEnginePayload(exchange, auditInfo, ruleEnginePayload);

        // execute rules using the executor
        if (ruleExecutor == null) {
            // Fail closed if the RuleExecutor bean is not available (e.g., missing service.singletons wiring).
            logger.error("RuleExecutor bean is not available. Please check service.singletons configuration.");
            setExchangeStatus(exchange, STARTUP_HOOK_NOT_LOADED, "RuleExecutor");
            return;
        }
        warnOnEnvelopePaths();
        Map<String, Object> result = ruleExecutor.executeRules(endpoint, REQUEST_ACCESS, ruleEnginePayload);
        if (unavailable && ruleEnginePayload.bodyRead) {
            logger.warn("Access denied: access rule requires structured RPC data");
            setExchangeStatus(exchange, ACCESS_CONTROL_ERROR, endpoint);
            return;
        }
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
        HttpMethod httpMethod = resolveMethod(exchange);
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
