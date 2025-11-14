package vn.weatherflow.service.storage;

import vn.weatherflow.data.models.LocationData;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

import java.util.List;

public interface StorageService {
    
    /**
     * Save application settings
     */
    Completable saveSettings(String key, String value);
    
    /**
     * Load application settings
     */
    Single<String> loadSettings(String key, String defaultValue);
    
    /**
     * Save favorite locations
     */
    Completable saveFavoriteLocations(List<LocationData> locations);
    
    /**
     * Load favorite locations
     */
    Single<List<LocationData>> loadFavoriteLocations();
    
    /**
     * Save theme preference
     */
    Completable saveThemePreference(String theme);
    
    /**
     * Load theme preference
     */
    Single<String> loadThemePreference(String defaultTheme);
    
    /**
     * Clear all stored data
     */
    Completable clearAll();
    
    /**
     * Check if storage is available
     */
    Single<Boolean> isStorageAvailable();
}
