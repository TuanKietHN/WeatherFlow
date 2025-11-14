package vn.weatherflow.data.database;

import vn.weatherflow.data.models.LocationData;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class SettingsRepository {
    
    private final ConcurrentHashMap<String, String> settings = new ConcurrentHashMap<>();
    private final List<LocationData> favoriteLocations = new ArrayList<>();
    
    public SettingsRepository() {
        // Initialize default settings
        settings.put("theme", "AUTO");
        settings.put("temperature_unit", "CELSIUS");
        settings.put("wind_speed_unit", "KMH");
        settings.put("pressure_unit", "HPA");
        settings.put("auto_refresh", "true");
        settings.put("refresh_interval_minutes", "30");
        settings.put("notifications_enabled", "true");
        settings.put("location_service_enabled", "true");
        settings.put("cache_enabled", "true");
        settings.put("cache_duration_minutes", "30");
        settings.put("use_capital_when_no_permission", "true");
        
        // Add some default favorite locations
        favoriteLocations.add(LocationData.builder()
            .cityName("Hanoi")
            .country("Vietnam")
            .countryCode("VN")
            .latitude(21.0285)
            .longitude(105.8542)
            .timezone("Asia/Ho_Chi_Minh")
            .build());
            
        favoriteLocations.add(LocationData.builder()
            .cityName("London")
            .country("United Kingdom")
            .countryCode("GB")
            .latitude(51.5074)
            .longitude(-0.1278)
            .timezone("Europe/London")
            .build());
    }
    
    public String getSetting(String key, String defaultValue) {
        return settings.getOrDefault(key, defaultValue);
    }
    
    public String getSetting(String key) {
        return settings.get(key);
    }
    
    public void setSetting(String key, String value) {
        settings.put(key, value);
        log.debug("Setting updated: {} = {}", key, value);
    }
    
    public boolean getBooleanSetting(String key, boolean defaultValue) {
        String value = settings.get(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
    
    public int getIntSetting(String key, int defaultValue) {
        String value = settings.get(key);
        try {
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            log.warn("Invalid integer setting for key: {}. Using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    public double getDoubleSetting(String key, double defaultValue) {
        String value = settings.get(key);
        try {
            return value != null ? Double.parseDouble(value) : defaultValue;
        } catch (NumberFormatException e) {
            log.warn("Invalid double setting for key: {}. Using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    public List<LocationData> getFavoriteLocations() {
        return new ArrayList<>(favoriteLocations);
    }
    
    public void addFavoriteLocation(LocationData location) {
        if (!favoriteLocations.contains(location)) {
            favoriteLocations.add(location);
            log.info("Added favorite location: {}", location.getDisplayName());
        }
    }
    
    public void removeFavoriteLocation(LocationData location) {
        if (favoriteLocations.remove(location)) {
            log.info("Removed favorite location: {}", location.getDisplayName());
        }
    }
    
    public boolean isFavoriteLocation(LocationData location) {
        return favoriteLocations.contains(location);
    }
    
    public void clearAllSettings() {
        settings.clear();
        log.info("Cleared all settings");
    }
    
    public void resetToDefaults() {
        settings.clear();
        favoriteLocations.clear();
        
        // Re-initialize defaults
        settings.put("theme", "AUTO");
        settings.put("temperature_unit", "CELSIUS");
        settings.put("wind_speed_unit", "KMH");
        settings.put("pressure_unit", "HPA");
        settings.put("auto_refresh", "true");
        settings.put("refresh_interval_minutes", "30");
        settings.put("notifications_enabled", "true");
        settings.put("location_service_enabled", "true");
        settings.put("cache_enabled", "true");
        settings.put("cache_duration_minutes", "30");
        settings.put("use_capital_when_no_permission", "true");
        
        // Re-add default favorite locations
        favoriteLocations.add(LocationData.builder()
            .cityName("Hanoi")
            .country("Vietnam")
            .countryCode("VN")
            .latitude(21.0285)
            .longitude(105.8542)
            .timezone("Asia/Ho_Chi_Minh")
            .build());
            
        favoriteLocations.add(LocationData.builder()
            .cityName("London")
            .country("United Kingdom")
            .countryCode("GB")
            .latitude(51.5074)
            .longitude(-0.1278)
            .timezone("Europe/London")
            .build());
            
        log.info("Reset all settings to defaults");
    }
}
