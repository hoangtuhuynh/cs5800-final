package org.cs5800.weatheralert.api;

import org.cs5800.weatheralert.config.AppSettings;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final AppSettings settings;

    public HealthController(AppSettings settings) {
        this.settings = settings;
    }

    @GetMapping
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "weather-alert-hub",
                "demoMode", settings.isDemoMode(),
                "messaging", settings.isDemoMode() ? "in-memory" : "rabbitmq"
        );
    }
}
