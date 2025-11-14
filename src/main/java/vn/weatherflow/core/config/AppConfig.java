package vn.weatherflow.core.config;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
public class AppConfig {
    
    private static AppConfig instance;
    
    private final Config config;
    
    // API Configuration
    private final String openWeatherApiKey;
    private final String openWeatherBaseUrl;
    private final String geoIpApiUrl;
    private final boolean useOneCall;
    
    // Application Settings
    private final String appName;
    private final String appVersion;
    private final String defaultTheme;
    private final String defaultLanguage;
    
    // Cache Settings
    private final long cacheExpiryMinutes;
    private final int maxCacheSize;
    
    // Update Settings
    private final long updateIntervalMinutes;
    private final boolean autoUpdate;
    
    // UI Settings
    private final boolean enableAnimations;
    private final boolean enableNotifications;
    private final String temperatureUnit;
    private final String windSpeedUnit;
    
    private AppConfig() {
        log.info("Loading application configuration...");
        
        // Load configuration from application.conf
        this.config = ConfigFactory.load();
        
        // API Configuration
        this.openWeatherApiKey = config.hasPath("api.openweather.key") ? config.getString("api.openweather.key") : "";
        this.openWeatherBaseUrl = config.hasPath("api.openweather.base-url") ? config.getString("api.openweather.base-url") : "https://api.openweathermap.org";
        this.useOneCall = config.hasPath("api.openweather.use-onecall") && config.getBoolean("api.openweather.use-onecall");
        this.geoIpApiUrl = config.hasPath("api.geoip.url") ? config.getString("api.geoip.url") : "https://ip-api.com/json/";
        
        // Application Settings
        this.appName = config.hasPath("app.name") ? config.getString("app.name") : "WeatherFlow";
        this.appVersion = config.hasPath("app.version") ? config.getString("app.version") : "1.0.0";
        this.defaultTheme = config.hasPath("app.theme.default") ? config.getString("app.theme.default") : "DARK";
        this.defaultLanguage = config.hasPath("app.language.default") ? config.getString("app.language.default") : "vi";
        
        // Cache Settings
        this.cacheExpiryMinutes = config.hasPath("cache.expiry-minutes") ? config.getLong("cache.expiry-minutes") : 30;
        this.maxCacheSize = config.hasPath("cache.max-size") ? config.getInt("cache.max-size") : 1000;
        
        // Update Settings
        this.updateIntervalMinutes = config.hasPath("update.interval-minutes") ? config.getLong("update.interval-minutes") : 30;
        this.autoUpdate = config.hasPath("update.auto-update") && config.getBoolean("update.auto-update");
        
        // UI Settings
        this.enableAnimations = config.hasPath("ui.enable-animations") ? config.getBoolean("ui.enable-animations") : true;
        this.enableNotifications = config.hasPath("ui.enable-notifications") ? config.getBoolean("ui.enable-notifications") : true;
        this.temperatureUnit = config.hasPath("ui.units.temperature") ? config.getString("ui.units.temperature") : "metric";
        this.windSpeedUnit = config.hasPath("ui.units.wind-speed") ? config.getString("ui.units.wind-speed") : "kmh";
        log.info("Loaded API key = {}", openWeatherApiKey);

        log.info("Configuration loaded successfully");
    }
    
    public static void initialize() {
        if (instance == null) {
            instance = new AppConfig();
        }
    }
    
    public static AppConfig getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AppConfig not initialized. Call initialize() first.");
        }
        return instance;
    }
    
    public boolean isMetric() {
        return "metric".equalsIgnoreCase(temperatureUnit);
    }
    
    public boolean isImperial() {
        return "imperial".equalsIgnoreCase(temperatureUnit);
    }

    public boolean useOneCall() { return useOneCall; }
}
