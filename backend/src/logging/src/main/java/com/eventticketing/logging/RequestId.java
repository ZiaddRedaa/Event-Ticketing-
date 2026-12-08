package com.eventticketing.logging;

import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;

public final class RequestId {
    public static final String HEADER = "X-Request-Id";
    static final String MDC_KEY = "requestId";

    private RequestId() {
    }

    public static ClientHttpResponse forward(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        String requestId = MDC.get(MDC_KEY);
        if (requestId != null) {
            request.getHeaders().set(HEADER, requestId);
        }
        return execution.execute(request, body);
    }
}
