package vn.weatherflow.service.geolocation;

import vn.weatherflow.data.models.LocationData;
import io.reactivex.rxjava3.core.Single;

import java.util.List;

public interface GeoLocationService {
    
    /**
     * Get current location using system location services
     */
    Single<LocationData> getCurrentLocation();
    
    /**
     * Get location from IP address
     */
    Single<LocationData> getLocationFromIP();
    
    /**
     * Get location from IP address string
     */
    Single<LocationData> getLocationFromIP(String ipAddress);
    
    /**
     * Get location by coordinates (reverse geocoding)
     */
    Single<LocationData> getLocationFromCoordinates(double latitude, double longitude);
    
    /**
     * Search for locations by name
     */
    Single<LocationData> searchLocation(String query);
    
    /**
     * Get multiple location search results
     */
    Single<List<LocationData>> searchLocations(String query, int limit);
    
    /**
     * Check if location services are available
     */
    boolean isLocationServiceAvailable();
    
    /**
     * Request location permission (if needed)
     */
    Single<Boolean> requestLocationPermission();
    
    /**
     * Get last known location
     */
    Single<LocationData> getLastKnownLocation();
    
    /**
     * Save location as favorite
     */
    Single<Boolean> saveFavoriteLocation(LocationData location);
    
    /**
     * Get favorite locations
     */
    Single<List<LocationData>> getFavoriteLocations();
    
    /**
     * Remove favorite location
     */
    Single<Boolean> removeFavoriteLocation(LocationData location);
}
