package com.projectmanagement.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger("API");
    private static final int MAX_BODY = 2000;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("traceId", traceId);
        response.setHeader("X-Trace-Id", traceId);

        ContentCachingRequestWrapper req = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper res = new ContentCachingResponseWrapper(response);

        long start = System.currentTimeMillis();
        String url = request.getRequestURI() + (request.getQueryString() == null ? "" : "?" + request.getQueryString());
        log.info("--> {} {} (client={})", request.getMethod(), url, request.getRemoteAddr());

        try {
            chain.doFilter(req, res);
        } finally {
            long took = System.currentTimeMillis() - start;
            log.info("    request body : {}", body(req.getContentAsByteArray()));
            log.info("<-- {} {} {} in {} ms", request.getMethod(), url, res.getStatus(), took);
            log.info("    response body: {}", body(res.getContentAsByteArray()));
            res.copyBodyToResponse(); // IMPORTANT: otherwise the client gets an empty body
            MDC.clear();
        }
    }

    private String body(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "<empty>";
        }
        String s = new String(bytes, StandardCharsets.UTF_8).replaceAll("\\s+", " ");
        return s.length() > MAX_BODY ? s.substring(0, MAX_BODY) + "...(truncated)" : s;
    }
}
