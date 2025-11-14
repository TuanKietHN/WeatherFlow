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
public class ForecastData {
    private String locationName;
    private double latitude;
    private double longitude;
    private String timezone;
    private long timezoneOffset;
    
    private CurrentForecast current;
    private List<HourlyForecast> hourly;
    private List<DailyForecast> daily;
    private List<Alert> alerts;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentForecast {
        private LocalDateTime timestamp;
        private double temperature;
        private double feelsLike;
        private double humidity;
        private double pressure;
        private double windSpeed;
        private double windDirection;
        private int cloudiness;
        private double uvIndex;
        private double visibility;
        private String mainCondition;
        private String description;
        private String iconCode;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HourlyForecast {
        private LocalDateTime timestamp;
        private double temperature;
        private double feelsLike;
        private double humidity;
        private double pressure;
        private double windSpeed;
        private double windDirection;
        private int cloudiness;
        private double precipitationProbability;
        private double precipitation;
        private String mainCondition;
        private String description;
        private String iconCode;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyForecast {
        private LocalDateTime date;
        private LocalDateTime sunrise;
        private LocalDateTime sunset;
        private LocalDateTime moonrise;
        private LocalDateTime moonset;
        
        private TemperatureInfo temperature;
        private TemperatureInfo feelsLike;
        
        private double pressure;
        private double humidity;
        private double windSpeed;
        private double windDirection;
        private int cloudiness;
        
        private double precipitationProbability;
        private double precipitation;
        
        private String mainCondition;
        private String description;
        private String iconCode;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class TemperatureInfo {
            private double morning;
            private double day;
            private double evening;
            private double night;
            private double min;
            private double max;
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Alert {
        private String senderName;
        private String event;
        private LocalDateTime start;
        private LocalDateTime end;
        private String description;
        private List<String> tags;
    }
}
