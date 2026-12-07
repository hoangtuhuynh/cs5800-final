package org.cs5800.weatheralert.config;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Configuration;

/**
 * Enables RabbitMQ auto-configuration only when app.demo-mode=false.
 * Demo-mode keeps RabbitAutoConfiguration excluded from the main application.
 */
@Configuration
@ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
@ImportAutoConfiguration(RabbitAutoConfiguration.class)
@EnableRabbit
public class RabbitAutoConfig {
}
