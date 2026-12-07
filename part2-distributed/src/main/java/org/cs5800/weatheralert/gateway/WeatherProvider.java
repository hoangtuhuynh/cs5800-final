package org.cs5800.weatheralert.gateway;

/**
 * Port for weather data sources. Open-Meteo is adapted to this interface.
 */
public interface WeatherProvider {

    WeatherSnapshot fetchCurrent(String city, double latitude, double longitude);
}
