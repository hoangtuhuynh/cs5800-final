package org.cs5800.weatheralert;

import org.cs5800.weatheralert.config.AppSettings;
import org.cs5800.weatheralert.messaging.AlertPublisher;
import org.cs5800.weatheralert.messaging.InMemoryMessageBroker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "app.demo-mode=true")
class WeatherAlertApplicationTest {

    @Autowired
    private AppSettings settings;

    @Autowired
    private AlertPublisher alertPublisher;

    @Test
    void contextLoadsInDemoModeWithInMemoryBroker() {
        assertTrue(settings.isDemoMode());
        assertInstanceOf(InMemoryMessageBroker.class, alertPublisher);
    }
}
