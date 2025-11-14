package vn.weatherflow.data.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationData {
    private String cityName;
    private String country;
    private String countryCode;
    private String region;
    private String regionCode;
    
    private double latitude;
    private double longitude;
    private String timezone;
    private long timezoneOffset;
    
    // Additional location info
    private String zipCode;
    private String isp;
    private String org;
    private String as;
    
    // Reverse geocoding info
    private String displayName;
    private String addressType;
    
    // User preferences
    private boolean isFavorite;
    private int displayOrder;
    private String customName;
    
    public String getDisplayName() {
        if (customName != null && !customName.isEmpty()) {
            return customName;
        }
        if (displayName != null && !displayName.isEmpty()) {
            return displayName;
        }
        return String.format("%s, %s", cityName, country);
    }
    
    public String getCoordinatesString() {
        return String.format("%.4f, %.4f", latitude, longitude);
    }
    
    @Override
    public String toString() {
        return getDisplayName();
    }
}
