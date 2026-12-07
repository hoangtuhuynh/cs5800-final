package org.cs5800.weatheralert.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.cs5800.weatheralert.config.AppSettings;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * RabbitMQ publisher for weather alerts (used when app.demo-mode=false).
 */
public class RabbitAlertPublisher implements AlertPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitAlertPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final AppSettings settings;
    private final ObjectMapper objectMapper;

    public RabbitAlertPublisher(RabbitTemplate rabbitTemplate, AppSettings settings, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.settings = settings;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(WeatherAlert alert) {
        try {
            String json = objectMapper.writeValueAsString(alert);
            rabbitTemplate.convertAndSend(
                    settings.getRabbitExchange(),
                    settings.getRabbitRoutingKey(),
                    json);
            log.info("[RabbitMQ] published alert id={} to exchange={}",
                    alert.getId(), settings.getRabbitExchange());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish alert to RabbitMQ", e);
        }
    }
}
