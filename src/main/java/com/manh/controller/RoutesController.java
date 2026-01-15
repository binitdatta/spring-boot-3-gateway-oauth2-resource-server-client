//package com.manh.controller;
//
//import org.springframework.cloud.gateway.server.mvc.config.GatewayProperties;
//import org.springframework.cloud.gateway.server.mvc.common.RouteDefinition;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
//@RestController
//public class RoutesController {
//
//    private final GatewayProperties gatewayProperties;
//
//    public RoutesController(GatewayProperties gatewayProperties) {
//        this.gatewayProperties = gatewayProperties;
//    }
//
//    @GetMapping("/routes")
//    public List<RouteDefinition> getRoutes() {
//        return gatewayProperties.getRoutes();
//    }
//}
