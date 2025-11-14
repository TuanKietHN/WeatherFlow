package vn.weatherflow.service.cache;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface CacheService {
    
    /**
     * Clear all cached data
     */
    Completable clearAll();
    
    /**
     * Clear weather cache only
     */
    Completable clearWeatherCache();
    
    /**
     * Clear location cache only
     */
    Completable clearLocationCache();
    
    /**
     * Get cache size information
     */
    Single<CacheInfo> getCacheInfo();
    
    /**
     * Check if cache is enabled
     */
    Single<Boolean> isCacheEnabled();
    
    /**
     * Enable or disable caching
     */
    Completable setCacheEnabled(boolean enabled);
    
    /**
     * Cache information data class
     */
    class CacheInfo {
        private final long weatherCacheSize;
        private final long locationCacheSize;
        private final long totalCacheSize;
        private final boolean cacheEnabled;
        
        public CacheInfo(long weatherCacheSize, long locationCacheSize, boolean cacheEnabled) {
            this.weatherCacheSize = weatherCacheSize;
            this.locationCacheSize = locationCacheSize;
            this.totalCacheSize = weatherCacheSize + locationCacheSize;
            this.cacheEnabled = cacheEnabled;
        }
        
        public long getWeatherCacheSize() {
            return weatherCacheSize;
        }
        
        public long getLocationCacheSize() {
            return locationCacheSize;
        }
        
        public long getTotalCacheSize() {
            return totalCacheSize;
        }
        
        public boolean isCacheEnabled() {
            return cacheEnabled;
        }
    }
}
