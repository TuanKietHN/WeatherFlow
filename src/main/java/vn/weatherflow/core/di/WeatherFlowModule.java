package vn.weatherflow.core.di;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import vn.weatherflow.core.config.AppConfig;
import vn.weatherflow.core.theme.ThemeManager;
import vn.weatherflow.data.cache.WeatherCache;
import vn.weatherflow.data.database.SettingsRepository;
import vn.weatherflow.data.database.WeatherRepository;
import vn.weatherflow.service.animation.AnimationService;
import vn.weatherflow.service.animation.AnimationServiceImpl;
import vn.weatherflow.service.cache.CacheService;
import vn.weatherflow.service.cache.CacheServiceImpl;
import vn.weatherflow.service.geolocation.GeoLocationService;
import vn.weatherflow.service.geolocation.GeoLocationServiceImpl;
import vn.weatherflow.service.notification.NotificationService;
import vn.weatherflow.service.notification.NotificationServiceImpl;
import vn.weatherflow.service.storage.StorageService;
import vn.weatherflow.service.storage.StorageServiceImpl;
import vn.weatherflow.service.theme.ThemeService;
import vn.weatherflow.service.theme.ThemeServiceImpl;
import vn.weatherflow.service.weather.WeatherService;
import vn.weatherflow.service.weather.WeatherServiceImpl;
import vn.weatherflow.service.language.LanguageService;
import vn.weatherflow.service.language.LanguageServiceImpl;

public class WeatherFlowModule extends AbstractModule {
    
    @Override
    protected void configure() {
        // Configuration
        bind(AppConfig.class).toInstance(AppConfig.getInstance());
        
        // Core Services
        bind(ThemeManager.class).in(Singleton.class);
        
        // Service Layer
        bind(WeatherService.class).to(WeatherServiceImpl.class).in(Singleton.class);
        bind(GeoLocationService.class).to(GeoLocationServiceImpl.class).in(Singleton.class);
        bind(ThemeService.class).to(ThemeServiceImpl.class).in(Singleton.class);
        bind(StorageService.class).to(StorageServiceImpl.class).in(Singleton.class);
        bind(CacheService.class).to(CacheServiceImpl.class).in(Singleton.class);
        bind(AnimationService.class).to(AnimationServiceImpl.class).in(Singleton.class);
        bind(NotificationService.class).to(NotificationServiceImpl.class).in(Singleton.class);
        bind(LanguageService.class).to(LanguageServiceImpl.class).in(Singleton.class);
        
        // Data Layer
        bind(WeatherRepository.class).in(Singleton.class);
        bind(SettingsRepository.class).in(Singleton.class);
        bind(WeatherCache.class).in(Singleton.class);
    }
}
