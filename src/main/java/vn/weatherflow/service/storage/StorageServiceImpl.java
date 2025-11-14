package vn.weatherflow.service.storage;

import vn.weatherflow.data.models.LocationData;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Singleton
public class StorageServiceImpl implements StorageService {
    
    private final ConcurrentHashMap<String, String> settingsStorage = new ConcurrentHashMap<>();
    private final List<LocationData> favoriteLocationsStorage = new ArrayList<>();
    private String themePreference = "AUTO";
    
    @Inject
    public StorageServiceImpl() {
        log.info("Initializing StorageServiceImpl");
        initializeDefaultSettings();
    }
    
    private void initializeDefaultSettings() {
        // Default settings
        settingsStorage.put("theme", "AUTO");
        settingsStorage.put("temperature_unit", "CELSIUS");
        settingsStorage.put("wind_speed_unit", "KMH");
        settingsStorage.put("pressure_unit", "HPA");
        settingsStorage.put("auto_refresh", "true");
        settingsStorage.put("refresh_interval_minutes", "30");
        settingsStorage.put("notifications_enabled", "true");
        settingsStorage.put("location_service_enabled", "true");
        settingsStorage.put("cache_enabled", "true");
        settingsStorage.put("cache_duration_minutes", "30");
        
        // Default favorite locations
        favoriteLocationsStorage.add(LocationData.builder()
            .cityName("Hanoi")
            .country("Vietnam")
            .countryCode("VN")
            .latitude(21.0285)
            .longitude(105.8542)
            .timezone("Asia/Ho_Chi_Minh")
            .build());
            
        favoriteLocationsStorage.add(LocationData.builder()
            .cityName("London")
            .country("United Kingdom")
            .countryCode("GB")
            .latitude(51.5074)
            .longitude(-0.1278)
            .timezone("Europe/London")
            .build());
            
        favoriteLocationsStorage.add(LocationData.builder()
            .cityName("Tokyo")
            .country("Japan")
            .countryCode("JP")
            .latitude(35.6762)
            .longitude(139.6503)
            .timezone("Asia/Tokyo")
            .build());
    }
    
    @Override
    public Completable saveSettings(String key, String value) {
        return Completable.fromAction(() -> {
            settingsStorage.put(key, value);
            log.debug("Saved setting: {} = {}", key, value);
        });
    }
    
    @Override
    public Single<String> loadSettings(String key, String defaultValue) {
        return Single.fromCallable(() -> {
            String value = settingsStorage.get(key);
            String result = value != null ? value : defaultValue;
            log.debug("Loaded setting: {} = {} (default: {})", key, result, defaultValue);
            return result;
        });
    }
    
    @Override
    public Completable saveFavoriteLocations(List<LocationData> locations) {
        return Completable.fromAction(() -> {
            favoriteLocationsStorage.clear();
            favoriteLocationsStorage.addAll(locations);
            log.info("Saved {} favorite locations", locations.size());
        });
    }
    
    @Override
    public Single<List<LocationData>> loadFavoriteLocations() {
        return Single.fromCallable(() -> {
            List<LocationData> locations = new ArrayList<>(favoriteLocationsStorage);
            log.debug("Loaded {} favorite locations", locations.size());
            return locations;
        });
    }
    
    @Override
    public Completable saveThemePreference(String theme) {
        return Completable.fromAction(() -> {
            this.themePreference = theme;
            settingsStorage.put("theme", theme);
            log.info("Saved theme preference: {}", theme);
        });
    }
    
    @Override
    public Single<String> loadThemePreference(String defaultTheme) {
        return Single.fromCallable(() -> {
            String theme = settingsStorage.getOrDefault("theme", themePreference);
            log.debug("Loaded theme preference: {} (default: {})", theme, defaultTheme);
            return theme != null ? theme : defaultTheme;
        });
    }
    
    @Override
    public Completable clearAll() {
        return Completable.fromAction(() -> {
            settingsStorage.clear();
            favoriteLocationsStorage.clear();
            themePreference = "AUTO";
            initializeDefaultSettings();
            log.info("Cleared all storage data and reset to defaults");
        });
    }
    
    @Override
    public Single<Boolean> isStorageAvailable() {
        return Single.fromCallable(() -> {
            // In-memory storage is always available in this implementation
            boolean available = true;
            log.debug("Storage availability: {}", available);
            return available;
        });
    }
}
