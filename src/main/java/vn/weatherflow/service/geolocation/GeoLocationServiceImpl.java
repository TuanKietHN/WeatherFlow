package vn.weatherflow.service.geolocation;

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
import vn.weatherflow.service.geolocation.CapitalCityResolver;
import vn.weatherflow.data.database.SettingsRepository;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public class GeoLocationServiceImpl implements GeoLocationService {
    
    private LocationData lastKnownLocation;
    private final List<LocationData> favoriteLocations = new ArrayList<>();
    private final OkHttpClient http = new OkHttpClient();
    private final Gson gson = new Gson();
    private final AppConfig config = AppConfig.getInstance();
    private final CapitalCityResolver capitalResolver = new CapitalCityResolver();
    private final SettingsRepository settingsRepository;

    @javax.inject.Inject
    public GeoLocationServiceImpl(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }
    
    @Override
    public Single<LocationData> getCurrentLocation() {
        log.info("Attempting to get current location");
        return getLocationFromIP()
            .timeout(5, TimeUnit.SECONDS)
            .doOnSuccess(loc -> {
                lastKnownLocation = loc;
                log.info("Successfully determined current location: {}", loc.getDisplayName());
            })
            .flatMap(loc -> {
                boolean useCapital = settingsRepository.getBooleanSetting("use_capital_when_no_permission", true);
                boolean missingCity = loc.getCityName() == null || loc.getCityName().isEmpty();
                if (useCapital && missingCity && loc.getCountryCode() != null && !loc.getCountryCode().isEmpty()) {
                    return resolveCapitalWithGeocoding(loc.getCountryCode(), loc.getCountry()).onErrorReturnItem(loc);
                }
                return Single.just(loc);
            })
            .onErrorReturn(error -> {
                log.error("Failed to get current location, using fallback", error);
                return capitalResolver.resolve("VN", "Vietnam");
            });
    }

    private Single<LocationData> resolveCapitalWithGeocoding(String countryCode, String countryName) {
        LocationData known = capitalResolver.resolve(countryCode, countryName);
        if (!"VN".equals(known.getCountryCode()) || (countryCode != null && "VN".equals(countryCode))) {
            return Single.just(known);
        }
        String apiKey = config.getOpenWeatherApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            return Single.just(known);
        }
        return Single.fromCallable(() -> {
            okhttp3.HttpUrl url = okhttp3.HttpUrl.parse(config.getOpenWeatherBaseUrl()).newBuilder()
                .addPathSegments("geo/1.0/direct")
                .addQueryParameter("q", countryName)
                .addQueryParameter("limit", "1")
                .addQueryParameter("appid", apiKey)
                .build();
            okhttp3.Request request = new okhttp3.Request.Builder().url(url).build();
            try (okhttp3.Response response = http.newCall(request).execute()) {
                if (!response.isSuccessful()) return known;
                com.google.gson.JsonArray arr = gson.fromJson(response.body().charStream(), com.google.gson.JsonArray.class);
                if (arr.size() == 0) return known;
                com.google.gson.JsonObject o = arr.get(0).getAsJsonObject();
                String name = o.has("name") ? o.get("name").getAsString() : known.getCityName();
                double lat = o.has("lat") ? o.get("lat").getAsDouble() : known.getLatitude();
                double lon = o.has("lon") ? o.get("lon").getAsDouble() : known.getLongitude();
                String cc = o.has("country") ? o.get("country").getAsString() : countryCode;
                return LocationData.builder()
                    .cityName(name)
                    .country(countryName)
                    .countryCode(cc)
                    .latitude(lat)
                    .longitude(lon)
                    .timezone(ZoneId.systemDefault().getId())
                    .build();
            }
        });
    }
    
    @Override
    public Single<LocationData> getLocationFromIP() {
        log.info("Getting location from IP address");
        return getLocationFromIP(null); // Use current IP
    }
    
    @Override
    public Single<LocationData> getLocationFromIP(String ipAddress) {
        log.info("Getting location from IP address: {}", ipAddress != null ? ipAddress : "current");
        
        return Single.fromCallable(() -> {
            HttpUrl.Builder builder = HttpUrl.parse(config.getGeoIpApiUrl()).newBuilder();
            if (ipAddress != null && !ipAddress.isEmpty()) builder.addQueryParameter("ip", ipAddress);
            Request request = new Request.Builder().url(builder.build()).build();
            try (Response response = http.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new RuntimeException("HTTP " + response.code());
                JsonObject json = gson.fromJson(response.body().charStream(), JsonObject.class);
                String country = json.has("country_name") ? json.get("country_name").getAsString() : (json.has("country") ? json.get("country").getAsString() : "");
                String countryCode = json.has("country_code") ? json.get("country_code").getAsString() : (json.has("countryCode") ? json.get("countryCode").getAsString() : "");
                double lat = json.has("latitude") ? json.get("latitude").getAsDouble() : (json.has("lat") ? json.get("lat").getAsDouble() : 0.0);
                double lon = json.has("longitude") ? json.get("longitude").getAsDouble() : (json.has("lon") ? json.get("lon").getAsDouble() : 0.0);
                String city = json.has("city") ? json.get("city").getAsString() : "";
                String timezone = json.has("timezone") ? json.get("timezone").getAsString() : ZoneId.systemDefault().getId();
                LocationData location = LocationData.builder()
                    .cityName(city)
                    .country(country)
                    .countryCode(countryCode)
                    .latitude(lat)
                    .longitude(lon)
                    .timezone(timezone)
                    .build();
                lastKnownLocation = location;
                return location;
            }
        })
        .doOnError(error -> log.error("Failed to get location from IP", error));
    }
    
    @Override
    public Single<LocationData> getLocationFromCoordinates(double latitude, double longitude) {
        log.info("Getting location from coordinates: {}, {}", latitude, longitude);
        
        return Single.fromCallable(() -> {
            // Simulate reverse geocoding delay
            Thread.sleep(700);
            
            // Mock reverse geocoding
            LocationData location = LocationData.builder()
                .cityName("Mock City")
                .country("Mock Country")
                .countryCode("MC")
                .latitude(latitude)
                .longitude(longitude)
                .timezone(ZoneId.systemDefault().getId())
                .build();
            
            log.info("Successfully determined location from coordinates: {}", location.getDisplayName());
            return location;
        })
        .doOnError(error -> log.error("Failed to get location from coordinates", error));
    }
    
    @Override
    public Single<LocationData> searchLocation(String query) {
        log.info("Searching location for query: {}", query);
        return searchLocations(query, 1)
            .map(locations -> locations.isEmpty() ? null : locations.get(0))
            .doOnError(error -> log.error("Failed to search location for: {}", query, error));
    }
    
    @Override
    public Single<List<LocationData>> searchLocations(String query, int limit) {
        log.info("Searching locations for query: {} with limit: {}", query, limit);
        
        return Single.fromCallable(() -> {
            // Simulate search delay
            Thread.sleep(500);
            
            List<LocationData> results = new ArrayList<>();
            
            // Mock search results based on query
            if (query.toLowerCase().contains("hanoi")) {
                results.add(LocationData.builder()
                    .cityName("Hanoi")
                    .country("Vietnam")
                    .countryCode("VN")
                    .latitude(21.0285)
                    .longitude(105.8542)
                    .timezone("Asia/Ho_Chi_Minh")
                    .build());
            }
            
            if (query.toLowerCase().contains("london")) {
                results.add(LocationData.builder()
                    .cityName("London")
                    .country("United Kingdom")
                    .countryCode("GB")
                    .latitude(51.5074)
                    .longitude(-0.1278)
                    .timezone("Europe/London")
                    .build());
            }
            
            if (query.toLowerCase().contains("tokyo")) {
                results.add(LocationData.builder()
                    .cityName("Tokyo")
                    .country("Japan")
                    .countryCode("JP")
                    .latitude(35.6762)
                    .longitude(139.6503)
                    .timezone("Asia/Tokyo")
                    .build());
            }
            
            if (query.toLowerCase().contains("new york")) {
                results.add(LocationData.builder()
                    .cityName("New York")
                    .country("United States")
                    .countryCode("US")
                    .latitude(40.7128)
                    .longitude(-74.0060)
                    .timezone("America/New_York")
                    .build());
            }
            
            // If no specific matches, return a generic result
            if (results.isEmpty()) {
                results.add(LocationData.builder()
                    .cityName(query)
                    .country("Unknown")
                    .countryCode("XX")
                    .latitude(0.0)
                    .longitude(0.0)
                    .timezone("UTC")
                    .build());
            }
            
            log.info("Found {} location results for query: {}", results.size(), query);
            return results.subList(0, Math.min(results.size(), limit));
        })
        .doOnError(error -> log.error("Failed to search locations for: {}", query, error));
    }
    
    @Override
    public boolean isLocationServiceAvailable() {
        // Mock location service availability
        return true;
    }
    
    @Override
    public Single<Boolean> requestLocationPermission() {
        log.info("Requesting location permission");
        return Single.fromCallable(() -> {
            // Simulate permission request
            Thread.sleep(300);
            log.info("Location permission granted");
            return true;
        })
        .doOnError(error -> log.error("Failed to request location permission", error));
    }
    
    @Override
    public Single<LocationData> getLastKnownLocation() {
        log.info("Getting last known location");
        return Single.fromCallable(() -> {
            if (lastKnownLocation == null) {
                throw new RuntimeException("No last known location available");
            }
            log.info("Returning last known location: {}", lastKnownLocation.getDisplayName());
            return lastKnownLocation;
        })
        .doOnError(error -> log.error("Failed to get last known location", error));
    }
    
    @Override
    public Single<Boolean> saveFavoriteLocation(LocationData location) {
        log.info("Saving favorite location: {}", location.getDisplayName());
        return Single.fromCallable(() -> {
            favoriteLocations.removeIf(loc -> loc.getDisplayName().equals(location.getDisplayName()));
            favoriteLocations.add(location);
            log.info("Successfully saved favorite location: {}", location.getDisplayName());
            return true;
        })
        .doOnError(error -> log.error("Failed to save favorite location", error));
    }
    
    @Override
    public Single<List<LocationData>> getFavoriteLocations() {
        log.info("Getting favorite locations");
        return Single.fromCallable(() -> {
            log.info("Returning {} favorite locations", favoriteLocations.size());
            return (List<LocationData>) new ArrayList<>(favoriteLocations);
        })
        .doOnError(error -> log.error("Failed to get favorite locations", error));
    }
    
    @Override
    public Single<Boolean> removeFavoriteLocation(LocationData location) {
        log.info("Removing favorite location: {}", location.getDisplayName());
        return Single.fromCallable(() -> {
            boolean removed = favoriteLocations.removeIf(loc -> loc.getDisplayName().equals(location.getDisplayName()));
            if (removed) {
                log.info("Successfully removed favorite location: {}", location.getDisplayName());
            } else {
                log.warn("Favorite location not found: {}", location.getDisplayName());
            }
            return removed;
        })
        .doOnError(error -> log.error("Failed to remove favorite location", error));
    }
}
