//package com.manh.config;
//
//
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.cloud.gateway.server.mvc.filter.GatewayFilter;
//import org.springframework.cloud.gateway.server.mvc.filter.GatewayFilterFactory;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.oauth2.client.*;
//import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
//import org.springframework.security.oauth2.core.OAuth2AccessToken;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.RestClient;
//
//import java.util.function.Consumer;
//
//@Component
//public class TokenRelayMvcGatewayFilterFactory implements GatewayFilterFactory<Object> {
//
//    @Autowired
//    private OAuth2AuthorizedClientService clientService;
//
//    @Override
//    public GatewayFilter apply(Object config) {
//        return (exchange, chain) -> {
//            HttpServletRequest request = exchange.getRequest();
//            Authentication auth = (Authentication) request.getUserPrincipal();
//
//            if (auth instanceof OAuth2AuthenticationToken token) {
//                String clientRegistrationId = token.getAuthorizedClientRegistrationId();
//                OAuth2AuthorizedClient client =
//                        clientService.loadAuthorizedClient(clientRegistrationId, token.getName());
//
//                if (client != null && client.getAccessToken() != null) {
//                    String accessToken = client.getAccessToken().getTokenValue();
//                    // Forward Authorization header
//                    exchange.mutate()
//                            .request(r -> r.header("Authorization", "Bearer " + accessToken))
//                            .build();
//                }
//            }
//
//            return chain.filter(exchange);
//        };
//    }
//
//    @Override
//    public Class<Object> getConfigClass() {
//        return Object.class;
//    }
//}
//
