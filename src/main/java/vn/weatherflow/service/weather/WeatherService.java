package vn.weatherflow.service.weather;

import vn.weatherflow.data.models.WeatherData;
import vn.weatherflow.data.models.ForecastData;
import vn.weatherflow.data.models.LocationData;
import io.reactivex.rxjava3.core.Single;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface WeatherService {
    
    /**
     * Get current weather for a specific location
     */
    Single<WeatherData> getCurrentWeather(LocationData location);
    
    /**
     * Get current weather by coordinates
     */
    Single<WeatherData> getCurrentWeather(double latitude, double longitude);
    
    /**
     * Get current weather by city name
     */
    Single<WeatherData> getCurrentWeather(String cityName);
    
    /**
     * Get weather forecast for a location
     */
    Single<ForecastData> getForecast(LocationData location, int days);
    
    /**
     * Get weather forecast by coordinates
     */
    Single<ForecastData> getForecast(double latitude, double longitude, int days);
    
    /**
     * Refresh weather data (force update from API)
     */
    Single<WeatherData> refreshWeather(LocationData location);
    
    /**
     * Search for locations by name
     */
    Single<LocationData> searchLocation(String query);
    
    /**
     * Get multiple locations by name
     */
    Single<List<LocationData>> searchLocations(String query, int limit);
    
    /**
     * Check if weather data is cached and valid
     */
    boolean isCached(LocationData location);
    
    /**
     * Clear weather cache
     */
    CompletableFuture<Void> clearCache();
}
