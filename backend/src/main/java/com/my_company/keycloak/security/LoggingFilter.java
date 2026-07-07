package com.my_company.keycloak.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import java.io.IOException;

@Slf4j
@Component
public class LoggingFilter extends OncePerRequestFilter {

    @Value("${app.logging.enable-body:true}")
    private boolean enableBody;

    @Value("${app.logging.max-body-size:1024}")
    private int maxBodySize;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, maxBodySize);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        try {
            chain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            logHttpTraffic(wrappedRequest, wrappedResponse);
            
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void logHttpTraffic(ContentCachingRequestWrapper req, ContentCachingResponseWrapper res) {
        String reqBody = "";
        String resBody = "";

        if (enableBody) {
            reqBody = getCachedBody(req.getContentAsByteArray());
            resBody = getCachedBody(res.getContentAsByteArray());
        }

        log.info("HTTP INBOUND -> Method: [{}], URI: [{}], Status: [{}], Payload: [{}]", 
                req.getMethod(), req.getRequestURI(), res.getStatus(), reqBody);

        log.info("HTTP OUTBOUND -> Status: [{}], Payload: [{}]", res.getStatus(), resBody);
    }

    private String getCachedBody(byte[] buf) {
        if (buf == null || buf.length == 0) return "[empty]";
        int length = Math.min(buf.length, maxBodySize);
        return new String(buf, 0, length).replaceAll("\\s+", " ");
    }
}