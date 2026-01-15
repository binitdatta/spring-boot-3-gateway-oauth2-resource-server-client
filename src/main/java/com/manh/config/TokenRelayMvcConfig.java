package com.manh.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
//import org.springframework.web.filter.reactive.ServerHttpObservationFilter;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.Optional;

@Configuration
public class TokenRelayMvcConfig {

    Logger logger  = LoggerFactory.getLogger("TokenRelayMvcConfig");

    private final OAuth2AuthorizedClientService clientService;

    public TokenRelayMvcConfig(OAuth2AuthorizedClientService clientService) {
        this.clientService = clientService;
    }

    @Bean
    public HandlerFilterFunction<ServerResponse, ServerResponse> tokenRelayFilter() {
        return (request, next) -> {
            Authentication auth = request.servletRequest().getUserPrincipal() instanceof Authentication
                    ? (Authentication) request.servletRequest().getUserPrincipal()
                    : null;
            logger.info("Authentication :" + auth.getPrincipal().toString());
            if (auth instanceof OAuth2AuthenticationToken oauthToken) {
                String clientRegistrationId = oauthToken.getAuthorizedClientRegistrationId();
                OAuth2AuthorizedClient authorizedClient = clientService.loadAuthorizedClient(
                        clientRegistrationId, oauthToken.getName());

                if (authorizedClient != null) {
                    OAuth2AccessToken token = authorizedClient.getAccessToken();
                    if (token != null) {
                        ServerRequest updatedRequest = ServerRequest.from(request)
                                .headers(headers -> headers.setBearerAuth(token.getTokenValue()))
                                .build();
                        return next.handle(updatedRequest);
                    }
                }
            }

            return next.handle(request);
        };
    }
}

