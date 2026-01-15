//package com.manh.config;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletRequestWrapper;
//import org.springframework.beans.factory.annotation.Autowired;
////import org.springframework.cloud.gateway.server.mvc.filter.http.HttpExchangeFilterFunction;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.oauth2.client.*;
//import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.util.function.Function;
//
//@Component("TokenRelayMvc")
//public class TokenRelayMvc implements HttpExchangeFilterFunction {
//
//    @Autowired
//    private OAuth2AuthorizedClientService clientService;
//
//    @Override
//    public Function<HttpServletRequest, HttpServletRequest> apply(HttpServletRequest request) {
//
//        Authentication auth = (Authentication) request.getUserPrincipal();
//        if (auth instanceof OAuth2AuthenticationToken token) {
//            OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(
//                    token.getAuthorizedClientRegistrationId(), token.getName());
//
//            if (client != null && client.getAccessToken() != null) {
//                String tokenValue = client.getAccessToken().getTokenValue();
//
//                return original -> new HttpServletRequestWrapper(original) {
//                    @Override
//                    public String getHeader(String name) {
//                        if ("Authorization".equalsIgnoreCase(name)) {
//                            return "Bearer " + tokenValue;
//                        }
//                        return super.getHeader(name);
//                    }
//                };
//            }
//        }
//
//        return Function.identity();
//    }
//}
