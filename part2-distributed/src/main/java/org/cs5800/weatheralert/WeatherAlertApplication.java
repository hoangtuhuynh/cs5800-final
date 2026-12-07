package org.cs5800.weatheralert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;

/**
 * Spring Boot entry point for the Weather Alert Notification Hub.
 * RabbitMQ auto-config is excluded by default; re-enabled when app.demo-mode=false
 * via {@link org.cs5800.weatheralert.config.RabbitAutoConfig}.
 */
@SpringBootApplication(exclude = RabbitAutoConfiguration.class)
public class WeatherAlertApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherAlertApplication.class, args);
    }
}
