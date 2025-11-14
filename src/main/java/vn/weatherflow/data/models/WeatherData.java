package vn.weatherflow.data.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherData {
    private String locationName;
    private double latitude;
    private double longitude;
    private LocalDateTime timestamp;
    
    // Current conditions
    private double temperature;
    private double feelsLike;
    private double humidity;
    private double pressure;
    private double windSpeed;
    private double windDirection;
    private double visibility;
    private int cloudiness;
    
    // Weather description
    private String mainCondition;
    private String description;
    private String iconCode;
    
    // Additional metrics
    private double uvIndex;
    private double dewPoint;
    private double precipitation;
    
    // Air quality (if available)
    private AirQuality airQuality;
    
    // Location info
    private String country;
    private String timezone;
    private long timezoneOffset;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AirQuality {
        private int aqi; // Air Quality Index (1-5)
        private double co; // Carbon monoxide
        private double no2; // Nitrogen dioxide
        private double o3; // Ozone
        private double so2; // Sulfur dioxide
        private double pm25; // PM2.5
        private double pm10; // PM10
        private double nh3; // Ammonia
    }
}
