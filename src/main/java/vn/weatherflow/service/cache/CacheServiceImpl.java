package vn.weatherflow.service.cache;

import vn.weatherflow.data.cache.WeatherCache;
import vn.weatherflow.data.database.SettingsRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;

@Slf4j
@Singleton
public class CacheServiceImpl implements CacheService {
    
    private final WeatherCache weatherCache;
    private final SettingsRepository settingsRepository;
    private boolean cacheEnabled;
    
    @Inject
    public CacheServiceImpl(WeatherCache weatherCache, SettingsRepository settingsRepository) {
        this.weatherCache = weatherCache;
        this.settingsRepository = settingsRepository;
        this.cacheEnabled = settingsRepository.getBooleanSetting("cache_enabled", true);
    }
    
    @Override
    public Completable clearAll() {
        return Completable.fromAction(() -> {
            log.info("Clearing all cache");
            weatherCache.clear();
            log.info("All cache cleared successfully");
        });
    }
    
    @Override
    public Completable clearWeatherCache() {
        return Completable.fromAction(() -> {
            log.info("Clearing weather cache");
            weatherCache.clear();
            log.info("Weather cache cleared successfully");
        });
    }
    
    @Override
    public Completable clearLocationCache() {
        return Completable.fromAction(() -> {
            log.info("Clearing location cache");
            // For now, weather cache handles location-based data
            weatherCache.clear();
            log.info("Location cache cleared successfully");
        });
    }
    
    @Override
    public Single<CacheInfo> getCacheInfo() {
        return Single.fromCallable(() -> {
            // Calculate cache sizes
            long weatherCacheSize = 0; // weatherCache.size(); // Would need size method in WeatherCache
            long locationCacheSize = 0; // Same as weather cache for now
            
            CacheInfo info = new CacheInfo(weatherCacheSize, locationCacheSize, cacheEnabled);
            log.debug("Cache info retrieved: weather={}, location={}, total={}, enabled={}", 
                     weatherCacheSize, locationCacheSize, 
                     weatherCacheSize + locationCacheSize, cacheEnabled);
            
            return info;
        });
    }
    
    @Override
    public Single<Boolean> isCacheEnabled() {
        return Single.fromCallable(() -> {
            log.debug("Cache enabled status: {}", cacheEnabled);
            return cacheEnabled;
        });
    }
    
    @Override
    public Completable setCacheEnabled(boolean enabled) {
        return Completable.fromAction(() -> {
            this.cacheEnabled = enabled;
            settingsRepository.setSetting("cache_enabled", String.valueOf(enabled));
            log.info("Cache enabled status changed to: {}", enabled);
            
            if (!enabled) {
                // Clear cache when disabled
                weatherCache.clear();
                log.info("Cache cleared due to disabling");
            }
        });
    }
}
