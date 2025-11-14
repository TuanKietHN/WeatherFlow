package vn.weatherflow.data.database;

import vn.weatherflow.data.models.WeatherData;
import vn.weatherflow.data.models.LocationData;
import vn.weatherflow.data.models.ForecastData;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class WeatherRepository {
    
    private final ConcurrentHashMap<String, WeatherData> weatherDataCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ForecastData> forecastDataCache = new ConcurrentHashMap<>();
    private final List<LocationData> recentLocations = new ArrayList<>();
    
    public WeatherRepository() {
        log.info("Initializing WeatherRepository");
    }
    
    public void saveWeatherData(WeatherData weatherData) {
        String key = generateLocationKey(weatherData.getLatitude(), weatherData.getLongitude());
        weatherDataCache.put(key, weatherData);
        log.debug("Saved weather data for location: {}", key);
    }
    
    public WeatherData getWeatherData(double latitude, double longitude) {
        String key = generateLocationKey(latitude, longitude);
        WeatherData data = weatherDataCache.get(key);
        log.debug("Retrieved weather data for location: {}. Found: {}", key, data != null);
        return data;
    }
    
    public WeatherData getWeatherData(LocationData location) {
        return getWeatherData(location.getLatitude(), location.getLongitude());
    }
    
    public void saveForecastData(ForecastData forecastData) {
        String key = generateLocationKey(forecastData.getLatitude(), forecastData.getLongitude());
        forecastDataCache.put(key, forecastData);
        log.debug("Saved forecast data for location: {}", key);
    }
    
    public ForecastData getForecastData(double latitude, double longitude) {
        String key = generateLocationKey(latitude, longitude);
        ForecastData data = forecastDataCache.get(key);
        log.debug("Retrieved forecast data for location: {}. Found: {}", key, data != null);
        return data;
    }
    
    public ForecastData getForecastData(LocationData location) {
        return getForecastData(location.getLatitude(), location.getLongitude());
    }
    
    public void addRecentLocation(LocationData location) {
        // Remove if already exists to update position
        recentLocations.removeIf(loc -> loc.getDisplayName().equals(location.getDisplayName()));
        
        // Add to beginning
        recentLocations.add(0, location);
        
        // Keep only last 10 locations
        if (recentLocations.size() > 10) {
            recentLocations.subList(10, recentLocations.size()).clear();
        }
        
        log.debug("Added recent location: {}. Total recent locations: {}", 
                 location.getDisplayName(), recentLocations.size());
    }
    
    public List<LocationData> getRecentLocations() {
        return new ArrayList<>(recentLocations);
    }
    
    public void clearRecentLocations() {
        recentLocations.clear();
        log.info("Cleared all recent locations");
    }
    
    public void clearAllData() {
        weatherDataCache.clear();
        forecastDataCache.clear();
        recentLocations.clear();
        log.info("Cleared all weather and forecast data");
    }
    
    public boolean hasWeatherData(LocationData location) {
        String key = generateLocationKey(location.getLatitude(), location.getLongitude());
        boolean exists = weatherDataCache.containsKey(key);
        log.debug("Weather data exists for location {}: {}", location.getDisplayName(), exists);
        return exists;
    }
    
    public boolean hasForecastData(LocationData location) {
        String key = generateLocationKey(location.getLatitude(), location.getLongitude());
        boolean exists = forecastDataCache.containsKey(key);
        log.debug("Forecast data exists for location {}: {}", location.getDisplayName(), exists);
        return exists;
    }
    
    public LocalDateTime getLastUpdateTime(LocationData location) {
        WeatherData data = getWeatherData(location);
        return data != null ? data.getTimestamp() : null;
    }
    
    public boolean isDataStale(LocationData location, long maxAgeMinutes) {
        LocalDateTime lastUpdate = getLastUpdateTime(location);
        if (lastUpdate == null) {
            return true; // No data available
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime staleTime = lastUpdate.plusMinutes(maxAgeMinutes);
        boolean isStale = now.isAfter(staleTime);
        
        log.debug("Data for location {} is {} (last update: {}, max age: {} minutes)", 
                 location.getDisplayName(), isStale ? "stale" : "fresh", lastUpdate, maxAgeMinutes);
        
        return isStale;
    }
    
    public List<WeatherData> getAllWeatherData() {
        return new ArrayList<>(weatherDataCache.values());
    }
    
    public List<ForecastData> getAllForecastData() {
        return new ArrayList<>(forecastDataCache.values());
    }
    
    public int getWeatherDataCount() {
        return weatherDataCache.size();
    }
    
    public int getForecastDataCount() {
        return forecastDataCache.size();
    }
    
    private String generateLocationKey(double latitude, double longitude) {
        // Round to 4 decimal places for consistent key generation
        return String.format("%.4f,%.4f", 
            Math.round(latitude * 10000.0) / 10000.0, 
            Math.round(longitude * 10000.0) / 10000.0);
    }
}
