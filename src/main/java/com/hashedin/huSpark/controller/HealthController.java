package com.hashedin.huSpark.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight health endpoint used for liveness checks and smoke testing.
 * Exposes:
 *  - GET /health -> returns plain "OK" when application starts successfully
 */
@RestController
public class HealthController {
    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
