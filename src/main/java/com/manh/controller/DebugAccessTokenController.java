package com.manh.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DebugAccessTokenController {

    private final OAuth2AuthorizedClientService clientService;

    public DebugAccessTokenController(OAuth2AuthorizedClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/access-token")
    public Map<String, Object> getToken(
            @AuthenticationPrincipal OidcUser user,
            OAuth2AuthenticationToken authentication) {

        String clientRegistrationId = authentication.getAuthorizedClientRegistrationId();

        OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(
                clientRegistrationId,
                authentication.getName()
        );

        if (client != null && client.getAccessToken() != null) {
            return Map.of(
                    "access_token", client.getAccessToken().getTokenValue(),
                    "token_type", client.getAccessToken().getTokenType().getValue(),
                    "expires_at", client.getAccessToken().getExpiresAt(),
                    "scopes", client.getAccessToken().getScopes(),
                    "id_token_claims", user.getClaims()
            );
        }

        return Map.of("error", "No access token found");
    }
}
