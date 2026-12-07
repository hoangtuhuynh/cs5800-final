package org.cs5800.weatheralert.config;

import org.cs5800.weatheralert.gateway.CachingWeatherProviderProxy;
import org.cs5800.weatheralert.gateway.OpenMeteoWeatherAdapter;
import org.cs5800.weatheralert.gateway.WeatherProvider;
import org.cs5800.weatheralert.patterns.TemperatureThresholdObserver;
import org.cs5800.weatheralert.patterns.TemperatureThresholdSubject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class WeatherConfig {

    @Bean
    @Primary
    public WeatherProvider cachingWeatherProvider(OpenMeteoWeatherAdapter adapter, AppSettings settings) {
        return new CachingWeatherProviderProxy(adapter, settings.getWeatherCacheTtlMs());
    }

    @Bean
    public Object observerWiring(TemperatureThresholdSubject subject,
                                 TemperatureThresholdObserver observer) {
        subject.attach(observer);
        return new Object();
    }
}
