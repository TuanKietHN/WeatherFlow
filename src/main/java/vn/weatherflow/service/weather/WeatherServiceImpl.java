package vn.weatherflow.service.weather;

import vn.weatherflow.data.models.WeatherData;
import vn.weatherflow.data.models.ForecastData;
import vn.weatherflow.data.models.LocationData;
import io.reactivex.rxjava3.core.Single;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import vn.weatherflow.core.config.AppConfig;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
public class WeatherServiceImpl implements WeatherService {
    
    private final ConcurrentHashMap<String, WeatherCacheEntry> weatherCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ForecastCacheEntry> forecastCache = new ConcurrentHashMap<>();
    private static final long CACHE_DURATION_MINUTES = 30;
    private final OkHttpClient http = new OkHttpClient();
    private final Gson gson = new Gson();
    private final AppConfig config = AppConfig.getInstance();
    
    @Override
    public Single<WeatherData> getCurrentWeather(LocationData location) {
        return getCurrentWeather(location.getLatitude(), location.getLongitude());
    }
    
    @Override
    public Single<WeatherData> getCurrentWeather(double latitude, double longitude) {
        String cacheKey = String.format("%.4f,%.4f", latitude, longitude);
        
        // Check cache first
        WeatherCacheEntry cached = weatherCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            log.info("Returning cached weather data for: {}", cacheKey);
            return Single.just(cached.getWeatherData());
        }
        
        return fetchCurrentWeather(latitude, longitude)
            .doOnSuccess(weatherData -> {
                weatherCache.put(cacheKey, new WeatherCacheEntry(weatherData));
                log.info("Cached weather data for: {}", cacheKey);
            })
            .doOnError(error -> log.error("Failed to get weather data for: {}", cacheKey, error));
    }
    
    @Override
    public Single<WeatherData> getCurrentWeather(String cityName) {
        log.info("Getting current weather for city: {}", cityName);
        // Simulate coordinate lookup
        double[] coords = getCoordinatesForCity(cityName);
        return getCurrentWeather(coords[0], coords[1]);
    }
    
    @Override
    public Single<ForecastData> getForecast(LocationData location, int days) {
        return getForecast(location.getLatitude(), location.getLongitude(), days);
    }
    
    @Override
    public Single<ForecastData> getForecast(double latitude, double longitude, int days) {
        String cacheKey = String.format("%.4f,%.4f,%d", latitude, longitude, days);
        ForecastCacheEntry cached = forecastCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            log.info("Returning cached forecast data for: {}", cacheKey);
            return Single.just(cached.getForecastData());
        }
        Single<ForecastData> source;
        if (config.useOneCall() && config.getOpenWeatherApiKey() != null && !config.getOpenWeatherApiKey().isEmpty()) {
            source = fetchOneCallForecast(latitude, longitude, days)
                .onErrorResumeNext(err -> {
                    log.warn("One Call failed, fallback to 2.5 forecast: {}", err.getMessage());
                    return fetchForecast(latitude, longitude, days);
                });
        } else {
            source = fetchForecast(latitude, longitude, days);
        }
        return source
            .doOnSuccess(forecastData -> {
                forecastCache.put(cacheKey, new ForecastCacheEntry(forecastData));
                log.info("Cached forecast data for: {}", cacheKey);
            })
            .doOnError(error -> log.error("Failed to get forecast data for: {}", cacheKey, error));
    }
    
    @Override
    public Single<WeatherData> refreshWeather(LocationData location) {
        String cacheKey = String.format("%.4f,%.4f", location.getLatitude(), location.getLongitude());
        weatherCache.remove(cacheKey);
        return getCurrentWeather(location);
    }
    
    @Override
    public Single<LocationData> searchLocation(String query) {
        log.info("Searching location for query: {}", query);
        return simulateLocationSearch(query)
            .firstElement()
            .toSingle()
            .doOnError(error -> log.error("Failed to search location for: {}", query, error));
    }
    
    @Override
    public Single<List<LocationData>> searchLocations(String query, int limit) {
        log.info("Searching locations for query: {} with limit: {}", query, limit);
        return simulateLocationSearch(query)
            .take(limit)
            .toList()
            .doOnError(error -> log.error("Failed to search locations for: {}", query, error));
    }
    
    @Override
    public boolean isCached(LocationData location) {
        String cacheKey = String.format("%.4f,%.4f", location.getLatitude(), location.getLongitude());
        WeatherCacheEntry cached = weatherCache.get(cacheKey);
        return cached != null && !cached.isExpired();
    }
    
    @Override
    public CompletableFuture<Void> clearCache() {
        log.info("Clearing weather and forecast cache");
        weatherCache.clear();
        forecastCache.clear();
        return CompletableFuture.completedFuture(null);
    }
    
    private Single<WeatherData> fetchCurrentWeather(double latitude, double longitude) {
        return Single.fromCallable(() -> {
            String apiKey = config.getOpenWeatherApiKey();
            String units = config.isMetric() ? "metric" : "imperial";
            String lang = config.getDefaultLanguage();
            HttpUrl url = HttpUrl.parse(config.getOpenWeatherBaseUrl()).newBuilder()
                .addPathSegments("data/2.5/weather")
                .addQueryParameter("lat", String.valueOf(latitude))
                .addQueryParameter("lon", String.valueOf(longitude))
                .addQueryParameter("appid", apiKey)
                .addQueryParameter("units", units)
                .addQueryParameter("lang", lang)
                .build();
            Request request = new Request.Builder().url(url).build();
            try (Response response = http.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new RuntimeException("HTTP " + response.code());
                JsonObject json = gson.fromJson(response.body().charStream(), JsonObject.class);
                JsonObject main = json.getAsJsonObject("main");
                JsonObject wind = json.getAsJsonObject("wind");
                JsonObject sys = json.getAsJsonObject("sys");
                JsonObject weather0 = json.getAsJsonArray("weather").get(0).getAsJsonObject();
                WeatherData data = WeatherData.builder()
                    .locationName(json.get("name").getAsString())
                    .latitude(latitude)
                    .longitude(longitude)
                    .timestamp(LocalDateTime.now())
                    .temperature(main.get("temp").getAsDouble())
                    .feelsLike(main.get("feels_like").getAsDouble())
                    .humidity(main.get("humidity").getAsDouble())
                    .pressure(main.get("pressure").getAsDouble())
                    .windSpeed(wind.has("speed") ? wind.get("speed").getAsDouble() : 0.0)
                    .windDirection(wind.has("deg") ? wind.get("deg").getAsDouble() : 0.0)
                    .visibility(json.has("visibility") ? json.get("visibility").getAsDouble() / 1000.0 : 0.0)
                    .cloudiness(json.getAsJsonObject("clouds").get("all").getAsInt())
                    .mainCondition(weather0.get("main").getAsString())
                    .description(weather0.get("description").getAsString())
                    .iconCode(weather0.get("icon").getAsString())
                    .country(sys.get("country").getAsString())
                    .timezone(json.has("timezone") ? json.get("timezone").getAsLong() + "" : "")
                    .build();
                return data;
            }
        });
    }
    
    private Single<ForecastData> fetchForecast(double latitude, double longitude, int days) {
        return Single.fromCallable(() -> {
            String apiKey = config.getOpenWeatherApiKey();
            String units = config.isMetric() ? "metric" : "imperial";
            String lang = config.getDefaultLanguage();
            HttpUrl url = HttpUrl.parse(config.getOpenWeatherBaseUrl()).newBuilder()
                .addPathSegments("data/2.5/forecast")
                .addQueryParameter("lat", String.valueOf(latitude))
                .addQueryParameter("lon", String.valueOf(longitude))
                .addQueryParameter("appid", apiKey)
                .addQueryParameter("units", units)
                .addQueryParameter("lang", lang)
                .build();
            Request request = new Request.Builder().url(url).build();
            try (Response response = http.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new RuntimeException("HTTP " + response.code());
                JsonObject json = gson.fromJson(response.body().charStream(), JsonObject.class);
                ForecastData data = ForecastData.builder()
                    .locationName(json.getAsJsonObject("city").get("name").getAsString())
                    .latitude(latitude)
                    .longitude(longitude)
                    .build();
                return data;
            }
        });
    }

    private Single<ForecastData> fetchOneCallForecast(double latitude, double longitude, int days) {
        return Single.fromCallable(() -> {
            String apiKey = config.getOpenWeatherApiKey();
            String units = config.isMetric() ? "metric" : "imperial";
            String lang = config.getDefaultLanguage();
            HttpUrl url = HttpUrl.parse(config.getOpenWeatherBaseUrl()).newBuilder()
                .addPathSegments("data/3.0/onecall")
                .addQueryParameter("lat", String.valueOf(latitude))
                .addQueryParameter("lon", String.valueOf(longitude))
                .addQueryParameter("appid", apiKey)
                .addQueryParameter("units", units)
                .addQueryParameter("lang", lang)
                .build();
            Request request = new Request.Builder().url(url).build();
            try (Response response = http.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new RuntimeException("HTTP " + response.code());
                JsonObject json = gson.fromJson(response.body().charStream(), JsonObject.class);
                ForecastData data = ForecastData.builder()
                    .locationName("OneCall")
                    .latitude(latitude)
                    .longitude(longitude)
                    .timezone(json.has("timezone") ? json.get("timezone").getAsString() : null)
                    .timezoneOffset(json.has("timezone_offset") ? json.get("timezone_offset").getAsLong() : 0)
                    .build();
                return data;
            }
        });
    }
    
    private io.reactivex.rxjava3.core.Observable<LocationData> simulateLocationSearch(String query) {
        return io.reactivex.rxjava3.core.Observable.fromArray(
            LocationData.builder()
                .cityName(query)
                .country("Mock Country")
                .countryCode("MC")
                .latitude(40.7128)
                .longitude(-74.0060)
                .timezone("America/New_York")
                .build()
        );
    }
    
    private double[] getCoordinatesForCity(String cityName) {
        // Mock coordinate mapping
        if (cityName.toLowerCase().contains("hanoi")) {
            return new double[]{21.0285, 105.8542};
        } else if (cityName.toLowerCase().contains("london")) {
            return new double[]{51.5074, -0.1278};
        } else if (cityName.toLowerCase().contains("tokyo")) {
            return new double[]{35.6762, 139.6503};
        } else {
            return new double[]{40.7128, -74.0060}; // Default to New York
        }
    }
    
    private static class WeatherCacheEntry {
        private final WeatherData weatherData;
        private final long timestamp;
        
        public WeatherCacheEntry(WeatherData weatherData) {
            this.weatherData = weatherData;
            this.timestamp = System.currentTimeMillis();
        }
        
        public WeatherData getWeatherData() {
            return weatherData;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > TimeUnit.MINUTES.toMillis(CACHE_DURATION_MINUTES);
        }
    }
    
    private static class ForecastCacheEntry {
        private final ForecastData forecastData;
        private final long timestamp;
        
        public ForecastCacheEntry(ForecastData forecastData) {
            this.forecastData = forecastData;
            this.timestamp = System.currentTimeMillis();
        }
        
        public ForecastData getForecastData() {
            return forecastData;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > TimeUnit.MINUTES.toMillis(CACHE_DURATION_MINUTES);
        }
    }
}
