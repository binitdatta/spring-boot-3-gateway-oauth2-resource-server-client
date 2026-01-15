package com.manh.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

//@RestController
public class ProxyController {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${downstream.user-service-url:http://localhost:34041/api/users/me}")
    private String userServiceUrl;

    @GetMapping("/api/users/me")
    public ResponseEntity<String> forwardUserInfo(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing Authorization header");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            return restTemplate.exchange(userServiceUrl, HttpMethod.GET, entity, String.class);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Downstream Error: " + ex.getMessage());
        }
    }
}
