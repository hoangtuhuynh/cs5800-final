package org.cs5800.weatheralert.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.cs5800.weatheralert.messaging.AlertConsumer;
import org.cs5800.weatheralert.messaging.AlertPublisher;
import org.cs5800.weatheralert.messaging.InMemoryMessageBroker;
import org.cs5800.weatheralert.messaging.NotificationAlertConsumer;
import org.cs5800.weatheralert.messaging.RabbitAlertListener;
import org.cs5800.weatheralert.messaging.RabbitAlertPublisher;
import org.cs5800.weatheralert.notify.ChannelNotificationSender;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {

    @Bean
    public NotificationAlertConsumer notificationAlertConsumer(ChannelNotificationSender sender) {
        return new NotificationAlertConsumer(sender);
    }

    /**
     * Single AlertPublisher bean for demo-mode (avoids duplicate InMemory + alias beans).
     */
    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "true", matchIfMissing = true)
    public AlertPublisher alertPublisher(NotificationAlertConsumer consumer) {
        InMemoryMessageBroker broker = new InMemoryMessageBroker();
        broker.subscribe(consumer);
        return broker;
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "true", matchIfMissing = true)
    public AlertConsumer alertConsumer(NotificationAlertConsumer consumer) {
        return consumer;
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
    public TopicExchange weatherAlertsExchange(AppSettings settings) {
        return new TopicExchange(settings.getRabbitExchange(), true, false);
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
    public Queue weatherNotificationsQueue(AppSettings settings) {
        return new Queue(settings.getRabbitQueue(), true);
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
    public Binding weatherAlertBinding(Queue weatherNotificationsQueue,
                                       TopicExchange weatherAlertsExchange,
                                       AppSettings settings) {
        return BindingBuilder.bind(weatherNotificationsQueue)
                .to(weatherAlertsExchange)
                .with(settings.getRabbitRoutingKey());
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
    public AlertPublisher rabbitAlertPublisher(RabbitTemplate rabbitTemplate,
                                               AppSettings settings,
                                               ObjectMapper objectMapper) {
        return new RabbitAlertPublisher(rabbitTemplate, settings, objectMapper);
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
    public AlertConsumer rabbitAlertConsumer(NotificationAlertConsumer consumer) {
        return consumer;
    }

    @Bean
    @ConditionalOnProperty(name = "app.demo-mode", havingValue = "false")
    public RabbitAlertListener rabbitAlertListener(AlertConsumer alertConsumer, ObjectMapper objectMapper) {
        return new RabbitAlertListener(alertConsumer, objectMapper);
    }
}
