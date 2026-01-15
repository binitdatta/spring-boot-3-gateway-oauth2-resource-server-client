package com.manh.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.*;

public class HttpServletRequestWrapperWithBearerToken extends HttpServletRequestWrapper {

    private final String bearerToken;

    public HttpServletRequestWrapperWithBearerToken(HttpServletRequest request, String token) {
        super(request);
        this.bearerToken = token;
    }

    @Override
    public String getHeader(String name) {
        if ("Authorization".equalsIgnoreCase(name)) {
            return "Bearer " + bearerToken;
        }
        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        if ("Authorization".equalsIgnoreCase(name)) {
            return Collections.enumeration(List.of("Bearer " + bearerToken));
        }
        return super.getHeaders(name);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        List<String> headerNames = Collections.list(super.getHeaderNames());
        if (!headerNames.contains("Authorization")) {
            headerNames.add("Authorization");
        }
        return Collections.enumeration(headerNames);
    }
}
