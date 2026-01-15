package com.manh.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/private")
    public ResponseEntity<String> securedEndpoint(OAuth2AuthenticationToken authentication) {
        return ResponseEntity.ok("Hello, " + authentication.getPrincipal().getAttributes().get("preferred_username"));
    }

    @GetMapping("/api/jwt")
    public ResponseEntity<String> jwtBased(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok("JWT Subject: " + jwt.getSubject());
    }
}

