package com.vipulconda.secureapi.web;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "service", "secure-api-jwt-rbac",
                "docs", "See README for API examples");
    }
}
