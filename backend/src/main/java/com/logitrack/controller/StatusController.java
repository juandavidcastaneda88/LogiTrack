package com.logitrack.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class StatusController {
    private final JdbcTemplate jdbcTemplate;
    public StatusController(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    @GetMapping
    public Map<String, Object> status() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return Map.of("application", "LogiTrack", "status", "UP", "database", "UP", "timestamp", Instant.now());
        } catch (Exception ex) {
            return Map.of("application", "LogiTrack", "status", "DEGRADED", "database", "DOWN", "timestamp", Instant.now());
        }
    }
}
