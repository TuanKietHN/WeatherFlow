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
import com.google.gson.JsonArray;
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
            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("API key missing");
            }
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
                long timezoneOffset = json.has("timezone") ? json.get("timezone").getAsLong() : 0;
                java.time.ZoneOffset zoneOffset = java.time.ZoneOffset.ofTotalSeconds((int) timezoneOffset);
                LocalDateTime localTimestamp = LocalDateTime.ofEpochSecond(json.get("dt").getAsLong(), 0, zoneOffset);
                
                WeatherData data = WeatherData.builder()
                    .locationName(json.get("name").getAsString())
                    .latitude(latitude)
                    .longitude(longitude)
                    .timestamp(localTimestamp)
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
                    .timezone(json.has("timezone") ? json.get("timezone").getAsString() : "")
                    .timezoneOffset(timezoneOffset)
                    .build();
                return data;
            }
        });
    }
    
    private Single<ForecastData> fetchForecast(double latitude, double longitude, int days) {
        return Single.fromCallable(() -> {
            String apiKey = config.getOpenWeatherApiKey();
            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("API key missing");
            }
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
                
                ForecastData.ForecastDataBuilder builder = ForecastData.builder()
                    .locationName(json.getAsJsonObject("city").get("name").getAsString())
                    .latitude(latitude)
                    .longitude(longitude)
                    .timezone(json.getAsJsonObject("city").has("timezone") ? 
                             json.getAsJsonObject("city").get("timezone").getAsString() : null)
                    .timezoneOffset(json.getAsJsonObject("city").has("timezone") ? 
                                   json.getAsJsonObject("city").get("timezone").getAsLong() : 0);

                // Parse hourly forecasts from list (limit to 12)
                java.util.List<ForecastData.HourlyForecast> hourlyList = new java.util.ArrayList<>();
                if (json.has("list")) {
                    JsonArray arr = json.getAsJsonArray("list");
                    int limit = Math.min(arr.size(), 12);
                    for (int i = 0; i < limit; i++) {
                        JsonObject item = arr.get(i).getAsJsonObject();
                        JsonObject main = item.getAsJsonObject("main");
                        JsonObject wind = item.has("wind") ? item.getAsJsonObject("wind") : new JsonObject();
                        JsonObject clouds = item.has("clouds") ? item.getAsJsonObject("clouds") : new JsonObject();
                        JsonArray weather = item.getAsJsonArray("weather");
                        JsonObject weatherObj = weather.size() > 0 ? weather.get(0).getAsJsonObject() : new JsonObject();
                        
                        ForecastData.HourlyForecast hf = ForecastData.HourlyForecast.builder()
                            .timestamp(java.time.LocalDateTime.ofEpochSecond(item.get("dt").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .temperature(main.get("temp").getAsDouble())
                            .feelsLike(main.get("feels_like").getAsDouble())
                            .humidity(main.get("humidity").getAsDouble())
                            .pressure(main.get("pressure").getAsDouble())
                            .windSpeed(wind.has("speed") ? wind.get("speed").getAsDouble() : 0)
                            .windDirection(wind.has("deg") ? wind.get("deg").getAsDouble() : 0)
                            .cloudiness(clouds.has("all") ? clouds.get("all").getAsInt() : 0)
                            .precipitationProbability(item.has("pop") ? item.get("pop").getAsDouble() : 0)
                            .mainCondition(weatherObj.has("main") ? weatherObj.get("main").getAsString() : "Unknown")
                            .description(weatherObj.has("description") ? weatherObj.get("description").getAsString() : "")
                            .iconCode(weatherObj.has("icon") ? weatherObj.get("icon").getAsString() : "01d")
                            .build();
                        hourlyList.add(hf);
                    }
                }
                builder.hourly(hourlyList);

                // Group hourly data by day to create daily forecasts
                java.util.List<ForecastData.DailyForecast> dailyList = new java.util.ArrayList<>();
                java.util.Map<String, java.util.List<ForecastData.HourlyForecast>> dailyGroups = new java.util.HashMap<>();
                
                // Group hourly forecasts by date
                for (ForecastData.HourlyForecast hf : hourlyList) {
                    String dateKey = hf.getTimestamp().toLocalDate().toString();
                    dailyGroups.computeIfAbsent(dateKey, k -> new java.util.ArrayList<>()).add(hf);
                }
                
                // Create daily forecasts (limit to requested days)
                int dailyCount = 0;
                for (String dateKey : dailyGroups.keySet()) {
                    if (dailyCount >= days) break;
                    
                    java.util.List<ForecastData.HourlyForecast> dayForecasts = dailyGroups.get(dateKey);
                    if (dayForecasts.isEmpty()) continue;
                    
                    // Calculate min/max temperature for the day
                    double minTemp = dayForecasts.stream().mapToDouble(ForecastData.HourlyForecast::getTemperature).min().orElse(0);
                    double maxTemp = dayForecasts.stream().mapToDouble(ForecastData.HourlyForecast::getTemperature).max().orElse(0);
                    double avgTemp = dayForecasts.stream().mapToDouble(ForecastData.HourlyForecast::getTemperature).average().orElse(0);
                    
                    // Use midday forecast as representative
                    ForecastData.HourlyForecast midday = dayForecasts.get(dayForecasts.size() / 2);
                    
                    ForecastData.DailyForecast.TemperatureInfo tempInfo = ForecastData.DailyForecast.TemperatureInfo.builder()
                        .morning(minTemp)
                        .day(avgTemp)
                        .evening(maxTemp)
                        .night(minTemp)
                        .min(minTemp)
                        .max(maxTemp)
                        .build();
                    
                    ForecastData.DailyForecast df = ForecastData.DailyForecast.builder()
                        .date(midday.getTimestamp().toLocalDate().atStartOfDay())
                        .sunrise(java.time.LocalDateTime.now()) // Will be calculated separately if needed
                        .sunset(java.time.LocalDateTime.now()) // Will be calculated separately if needed
                        .temperature(tempInfo)
                        .feelsLike(tempInfo) // Simplified: use same as temperature
                        .pressure(midday.getPressure())
                        .humidity(midday.getHumidity())
                        .windSpeed(midday.getWindSpeed())
                        .windDirection(midday.getWindDirection())
                        .cloudiness(midday.getCloudiness())
                        .precipitationProbability(dayForecasts.stream().mapToDouble(ForecastData.HourlyForecast::getPrecipitationProbability).max().orElse(0))
                        .precipitation(0) // Not available in 2.5 API
                        .mainCondition(midday.getMainCondition())
                        .description(midday.getDescription())
                        .iconCode(midday.getIconCode())
                        .build();
                    
                    dailyList.add(df);
                    dailyCount++;
                }
                builder.daily(dailyList);
                
                return builder.build();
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
                ForecastData.ForecastDataBuilder builder = ForecastData.builder()
                    .locationName("OneCall")
                    .latitude(latitude)
                    .longitude(longitude)
                    .timezone(json.has("timezone") ? json.get("timezone").getAsString() : null)
                    .timezoneOffset(json.has("timezone_offset") ? json.get("timezone_offset").getAsLong() : 0);

                // Current
                if (json.has("current")) {
                    JsonObject cur = json.getAsJsonObject("current");
                    ForecastData.CurrentForecast current = ForecastData.CurrentForecast.builder()
                        .timestamp(java.time.LocalDateTime.ofEpochSecond(cur.get("dt").getAsLong(), 0, java.time.ZoneOffset.UTC))
                        .temperature(cur.get("temp").getAsDouble())
                        .feelsLike(cur.get("feels_like").getAsDouble())
                        .humidity(cur.get("humidity").getAsDouble())
                        .pressure(cur.get("pressure").getAsDouble())
                        .windSpeed(cur.get("wind_speed").getAsDouble())
                        .windDirection(cur.has("wind_deg") ? cur.get("wind_deg").getAsDouble() : 0)
                        .cloudiness(cur.get("clouds").getAsInt())
                        .uvIndex(cur.has("uvi") ? cur.get("uvi").getAsDouble() : 0)
                        .visibility(cur.has("visibility") ? cur.get("visibility").getAsDouble() / 1000.0 : 0)
                        .mainCondition(cur.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString())
                        .description(cur.getAsJsonArray("weather").get(0).getAsJsonObject().get("description").getAsString())
                        .iconCode(cur.getAsJsonArray("weather").get(0).getAsJsonObject().get("icon").getAsString())
                        .build();
                    builder.current(current);
                }

                // Hourly (limit to 12)
                java.util.List<ForecastData.HourlyForecast> hourlyList = new java.util.ArrayList<>();
                if (json.has("hourly")) {
                    JsonArray arr = json.getAsJsonArray("hourly");
                    int limit = Math.min(arr.size(), 12);
                    for (int i = 0; i < limit; i++) {
                        JsonObject h = arr.get(i).getAsJsonObject();
                        ForecastData.HourlyForecast hf = ForecastData.HourlyForecast.builder()
                            .timestamp(java.time.LocalDateTime.ofEpochSecond(h.get("dt").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .temperature(h.get("temp").getAsDouble())
                            .feelsLike(h.get("feels_like").getAsDouble())
                            .humidity(h.get("humidity").getAsDouble())
                            .pressure(h.get("pressure").getAsDouble())
                            .windSpeed(h.get("wind_speed").getAsDouble())
                            .windDirection(h.has("wind_deg") ? h.get("wind_deg").getAsDouble() : 0)
                            .cloudiness(h.get("clouds").getAsInt())
                            .precipitationProbability(h.has("pop") ? h.get("pop").getAsDouble() : 0)
                            .mainCondition(h.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString())
                            .description(h.getAsJsonArray("weather").get(0).getAsJsonObject().get("description").getAsString())
                            .iconCode(h.getAsJsonArray("weather").get(0).getAsJsonObject().get("icon").getAsString())
                            .build();
                        hourlyList.add(hf);
                    }
                }
                builder.hourly(hourlyList);

                // Daily (limit to days)
                java.util.List<ForecastData.DailyForecast> dailyList = new java.util.ArrayList<>();
                if (json.has("daily")) {
                    JsonArray arr = json.getAsJsonArray("daily");
                    int limit = Math.min(arr.size(), days);
                    for (int i = 0; i < limit; i++) {
                        JsonObject d = arr.get(i).getAsJsonObject();
                        ForecastData.DailyForecast.TemperatureInfo tempInfo = ForecastData.DailyForecast.TemperatureInfo.builder()
                            .morning(d.getAsJsonObject("temp").get("morn").getAsDouble())
                            .day(d.getAsJsonObject("temp").get("day").getAsDouble())
                            .evening(d.getAsJsonObject("temp").get("eve").getAsDouble())
                            .night(d.getAsJsonObject("temp").get("night").getAsDouble())
                            .min(d.getAsJsonObject("temp").get("min").getAsDouble())
                            .max(d.getAsJsonObject("temp").get("max").getAsDouble())
                            .build();
                        ForecastData.DailyForecast df = ForecastData.DailyForecast.builder()
                            .date(java.time.LocalDateTime.ofEpochSecond(d.get("dt").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .sunrise(java.time.LocalDateTime.ofEpochSecond(d.get("sunrise").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .sunset(java.time.LocalDateTime.ofEpochSecond(d.get("sunset").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .temperature(tempInfo)
                            .feelsLike(ForecastData.DailyForecast.TemperatureInfo.builder()
                                .morning(d.getAsJsonObject("feels_like").get("morn").getAsDouble())
                                .day(d.getAsJsonObject("feels_like").get("day").getAsDouble())
                                .evening(d.getAsJsonObject("feels_like").get("eve").getAsDouble())
                                .night(d.getAsJsonObject("feels_like").get("night").getAsDouble())
                                .build())
                            .pressure(d.get("pressure").getAsDouble())
                            .humidity(d.get("humidity").getAsDouble())
                            .windSpeed(d.get("wind_speed").getAsDouble())
                            .windDirection(d.has("wind_deg") ? d.get("wind_deg").getAsDouble() : 0)
                            .cloudiness(d.get("clouds").getAsInt())
                            .precipitationProbability(d.has("pop") ? d.get("pop").getAsDouble() : 0)
                            .precipitation(d.has("rain") ? d.get("rain").getAsDouble() : 0)
                            .mainCondition(d.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString())
                            .description(d.getAsJsonArray("weather").get(0).getAsJsonObject().get("description").getAsString())
                            .iconCode(d.getAsJsonArray("weather").get(0).getAsJsonObject().get("icon").getAsString())
                            .build();
                        dailyList.add(df);
                    }
                }
                builder.daily(dailyList);

                java.util.List<ForecastData.Alert> alerts = new java.util.ArrayList<>();
                if (json.has("alerts")) {
                    JsonArray arr = json.getAsJsonArray("alerts");
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject a = arr.get(i).getAsJsonObject();
                        java.util.List<String> tagList = new java.util.ArrayList<>();
                        if (a.has("tags")) {
                            JsonArray tagsArr = a.getAsJsonArray("tags");
                            for (int t = 0; t < tagsArr.size(); t++) tagList.add(tagsArr.get(t).getAsString());
                        }
                        ForecastData.Alert alert = ForecastData.Alert.builder()
                            .senderName(a.has("sender_name") ? a.get("sender_name").getAsString() : "")
                            .event(a.has("event") ? a.get("event").getAsString() : "")
                            .start(java.time.LocalDateTime.ofEpochSecond(a.get("start").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .end(java.time.LocalDateTime.ofEpochSecond(a.get("end").getAsLong(), 0, java.time.ZoneOffset.UTC))
                            .description(a.has("description") ? a.get("description").getAsString() : "")
                            .tags(tagList)
                            .build();
                        alerts.add(alert);
                    }
                }
                builder.alerts(alerts);

                return builder.build();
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
