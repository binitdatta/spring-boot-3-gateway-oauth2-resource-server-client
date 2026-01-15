package com.manh.controller;

import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DebugController {
    @GetMapping("/token")
    public String token(OAuth2AuthenticationToken authentication) {
        return authentication.getPrincipal().getAttributes().toString();
    }
}

