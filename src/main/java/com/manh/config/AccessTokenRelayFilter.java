package com.manh.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AccessTokenRelayFilter extends OncePerRequestFilter {

    private final OAuth2AuthorizedClientService clientService;

    public AccessTokenRelayFilter(OAuth2AuthorizedClientService clientService) {
        this.clientService = clientService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Apply only to routes you forward (e.g., /api/**)
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication auth = (Authentication) request.getUserPrincipal();
        if (auth instanceof OAuth2AuthenticationToken oauth2Token) {
            OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(
                    oauth2Token.getAuthorizedClientRegistrationId(),
                    oauth2Token.getName()
            );

            if (client != null && client.getAccessToken() != null) {
                // Wrap request to inject Authorization header
                HttpServletRequest wrappedRequest = new HttpServletRequestWrapper(request) {
                    @Override
                    public String getHeader(String name) {
                        if ("Authorization".equalsIgnoreCase(name)) {
                            return "Bearer " + client.getAccessToken().getTokenValue();
                        }
                        return super.getHeader(name);
                    }
                };

                filterChain.doFilter(wrappedRequest, response);
                return;
            }
        }

        // Fall back to normal chain if no access token found
        filterChain.doFilter(request, response);
    }
}
