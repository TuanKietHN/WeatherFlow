package vn.weatherflow.data.cache;

import vn.weatherflow.data.models.WeatherData;
import vn.weatherflow.data.models.LocationData;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
public class WeatherCache {
    
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static final long DEFAULT_TTL_MINUTES = 30;
    
    public void put(String key, WeatherData data) {
        put(key, data, DEFAULT_TTL_MINUTES);
    }
    
    public void put(String key, WeatherData data, long ttlMinutes) {
        cache.put(key, new CacheEntry(data, ttlMinutes));
        log.debug("Cached weather data for key: {} with TTL: {} minutes", key, ttlMinutes);
    }
    
    public WeatherData get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry != null && !entry.isExpired()) {
            log.debug("Cache hit for key: {}", key);
            return entry.getData();
        }
        
        if (entry != null && entry.isExpired()) {
            cache.remove(key);
            log.debug("Cache entry expired for key: {}", key);
        }
        
        log.debug("Cache miss for key: {}", key);
        return null;
    }
    
    public boolean containsKey(String key) {
        CacheEntry entry = cache.get(key);
        boolean contains = entry != null && !entry.isExpired();
        if (entry != null && entry.isExpired()) {
            cache.remove(key);
        }
        return contains;
    }
    
    public void remove(String key) {
        cache.remove(key);
        log.debug("Removed cache entry for key: {}", key);
    }
    
    public void clear() {
        cache.clear();
        log.info("Cleared all weather cache entries");
    }
    
    public String generateCacheKey(LocationData location) {
        return String.format("%.4f,%.4f", location.getLatitude(), location.getLongitude());
    }
    
    public String generateCacheKey(double latitude, double longitude) {
        return String.format("%.4f,%.4f", latitude, longitude);
    }
    
    private static class CacheEntry {
        private final WeatherData data;
        private final long expiryTime;
        
        public CacheEntry(WeatherData data, long ttlMinutes) {
            this.data = data;
            this.expiryTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(ttlMinutes);
        }
        
        public WeatherData getData() {
            return data;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }
}
