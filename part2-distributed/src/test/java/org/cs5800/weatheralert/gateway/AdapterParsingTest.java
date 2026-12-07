package org.cs5800.weatheralert.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdapterParsingTest {

    private final OpenMeteoWeatherAdapter adapter =
            new OpenMeteoWeatherAdapter(new ObjectMapper(), "https://api.open-meteo.com/v1/forecast");

    @Test
    void parsesSampleOpenMeteoJson() {
        String json = """
                {
                  "latitude": 42.36,
                  "longitude": -71.06,
                  "current": {
                    "time": "2024-06-01T12:00",
                    "temperature_2m": 22.5
                  }
                }
                """;

        WeatherSnapshot snapshot = adapter.parseResponse("Boston", 42.36, -71.06, json);

        assertEquals("Boston", snapshot.city());
        assertEquals(22.5, snapshot.temperatureC());
        assertEquals("open-meteo", snapshot.source());
        assertEquals(42.36, snapshot.latitude());
    }

    @Test
    void rejectsMissingCurrentNode() {
        String json = "{\"latitude\":1.0}";
        assertThrows(IllegalArgumentException.class,
                () -> adapter.parseResponse("X", 1, 1, json));
    }
}
