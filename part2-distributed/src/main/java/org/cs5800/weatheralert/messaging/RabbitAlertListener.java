package org.cs5800.weatheralert.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

/**
 * Spring AMQP listener that bridges RabbitMQ messages to AlertConsumer.
 * Only active when app.demo-mode=false (see MessagingConfig).
 */
public class RabbitAlertListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitAlertListener.class);

    private final AlertConsumer alertConsumer;
    private final ObjectMapper objectMapper;

    public RabbitAlertListener(AlertConsumer alertConsumer, ObjectMapper objectMapper) {
        this.alertConsumer = alertConsumer;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${app.rabbit.queue:weather.notifications}")
    public void handleMessage(String json) {
        try {
            WeatherAlert alert = objectMapper.readValue(json, WeatherAlert.class);
            log.info("[RabbitMQ] consumed alert id={}", alert.getId());
            alertConsumer.onAlert(alert);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to consume RabbitMQ alert", e);
        }
    }
}
