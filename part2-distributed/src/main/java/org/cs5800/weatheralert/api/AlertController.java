package org.cs5800.weatheralert.api;

import org.cs5800.weatheralert.api.dto.AlertCheckResponse;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.patterns.AlertOrchestratorFacade;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertOrchestratorFacade facade;

    public AlertController(AlertOrchestratorFacade facade) {
        this.facade = facade;
    }

    @PostMapping("/check/{city}")
    public AlertCheckResponse check(@PathVariable String city) {
        List<WeatherAlert> alerts = facade.checkCity(city);
        return AlertCheckResponse.from(city, alerts);
    }
}
