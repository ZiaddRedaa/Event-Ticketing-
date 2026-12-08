package com.eventticketing.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final Pattern UUID_FORMAT = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    private final boolean returnRequestId;

    public RequestLoggingFilter(@Value("${app.logging.return-request-id:false}") boolean returnRequestId) {
        this.returnRequestId = returnRequestId;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = request.getHeader(RequestId.HEADER);
        if (requestId == null || !UUID_FORMAT.matcher(requestId).matches()) {
            requestId = UUID.randomUUID().toString();
        }
        long started = System.nanoTime();
        String previousRequestId = MDC.get(RequestId.MDC_KEY);
        MDC.put(RequestId.MDC_KEY, requestId);
        if (returnRequestId) {
            response.setHeader(RequestId.HEADER, requestId);
        }

        HttpServletRequest requestWithId = new RequestWithId(request, requestId);
        Throwable failure = null;
        try {
            chain.doFilter(requestWithId, response);
        } catch (ServletException | IOException | RuntimeException | Error exception) {
            failure = exception;
            throw exception;
        } finally {
            try {
                writeRequestLog(requestWithId, response, started, failure);
            } finally {
                if (previousRequestId == null) {
                    MDC.remove(RequestId.MDC_KEY);
                } else {
                    MDC.put(RequestId.MDC_KEY, previousRequestId);
                }
            }
        }
    }

    private void writeRequestLog(HttpServletRequest request, HttpServletResponse response, long started,
                                 Throwable failure) {
        Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
        int status = response.getStatus();
        if (failure != null) {
            if (!response.isCommitted() && status < 400) {
                status = 500;
            }
            log.error("http_request method={} route={} status={} durationMs={} errorType={}",
                    request.getMethod(), route, status, duration, failure.getClass().getSimpleName());
        } else if (status >= 500) {
            log.error("http_request method={} route={} status={} durationMs={}",
                    request.getMethod(), route, status, duration);
        } else if (status >= 400) {
            log.warn("http_request method={} route={} status={} durationMs={}",
                    request.getMethod(), route, status, duration);
        } else {
            log.info("http_request method={} route={} status={} durationMs={}",
                    request.getMethod(), route, status, duration);
        }
    }

    private static class RequestWithId extends HttpServletRequestWrapper {
        private final String requestId;

        RequestWithId(HttpServletRequest request, String requestId) {
            super(request);
            this.requestId = requestId;
        }

        @Override
        public String getHeader(String name) {
            return RequestId.HEADER.equalsIgnoreCase(name) ? requestId : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            return RequestId.HEADER.equalsIgnoreCase(name)
                    ? Collections.enumeration(List.of(requestId)) : super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = Collections.list(super.getHeaderNames());
            if (names.stream().noneMatch(RequestId.HEADER::equalsIgnoreCase)) {
                names.add(RequestId.HEADER);
            }
            return Collections.enumeration(names);
        }
    }
}
