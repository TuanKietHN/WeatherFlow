package vn.weatherflow.service.language;

import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class LanguageServiceImpl implements LanguageService {
    private String language = "en";
    private final Map<String, String> en = new HashMap<>();
    private final Map<String, String> vi = new HashMap<>();

    public LanguageServiceImpl() {
        en.put("refresh", "Refresh");
        en.put("hours_ahead", "Hours Ahead");
        en.put("days_ahead", "Days Ahead");
        en.put("alerts", "Alerts");
        en.put("select", "Select");
        en.put("capitals_title", "Capitals Weather");
        en.put("humidity", "Humidity");
        en.put("pressure", "Pressure");
        en.put("wind", "Wind");
        en.put("uv_index", "UV Index");
        en.put("cloudiness", "Cloudiness");
        en.put("weather_load_failed", "Failed to load weather");
        en.put("forecast_load_failed", "Failed to load forecast");
        en.put("temperature", "Temperature");
        en.put("feels_like", "Feels Like");
        en.put("visibility", "Visibility");
        en.put("dew_point", "Dew Point");
        en.put("air_quality", "Air Quality");
        en.put("sunrise", "Sunrise");
        en.put("sunset", "Sunset");
        en.put("moonrise", "Moonrise");
        en.put("moonset", "Moonset");
        en.put("settings", "Settings");
        en.put("favorites", "Favorites");
        en.put("current_location", "Current Location");
        en.put("search_city", "Search city...");
        en.put("add_favorite", "Add to Favorites");
        en.put("remove_favorite", "Remove");
        en.put("theme", "Theme");
        en.put("language", "Language");
        en.put("units", "Units");
        en.put("metric", "Metric (°C, km/h)");
        en.put("imperial", "Imperial (°F, mph)");
        en.put("clear_cache", "Clear Cache");
        en.put("about", "About");
        en.put("aqi_good", "Good");
        en.put("aqi_moderate", "Moderate");
        en.put("aqi_unhealthy_sensitive", "Unhealthy for Sensitive");
        en.put("aqi_unhealthy", "Unhealthy");
        en.put("aqi_hazardous", "Hazardous");

        vi.put("refresh", "Làm mới");
        vi.put("hours_ahead", "Giờ tới");
        vi.put("days_ahead", "Ngày tới");
        vi.put("alerts", "Cảnh báo");
        vi.put("select", "Chọn");
        vi.put("capitals_title", "Thời tiết thủ đô các nước lớn");
        vi.put("humidity", "Độ ẩm");
        vi.put("pressure", "Áp suất");
        vi.put("wind", "Gió");
        vi.put("uv_index", "Chỉ số UV");
        vi.put("cloudiness", "Độ che phủ mây");
        vi.put("weather_load_failed", "Không thể tải thời tiết");
        vi.put("forecast_load_failed", "Không thể tải dự báo");
        vi.put("temperature", "Nhiệt độ");
        vi.put("feels_like", "Cảm giác như");
        vi.put("visibility", "Tầm nhìn");
        vi.put("dew_point", "Điểm sương");
        vi.put("air_quality", "Chất lượng không khí");
        vi.put("sunrise", "Bình minh");
        vi.put("sunset", "Hoàng hôn");
        vi.put("moonrise", "Trăng mọc");
        vi.put("moonset", "Trăng lặn");
        vi.put("settings", "Cài đặt");
        vi.put("favorites", "Yêu thích");
        vi.put("current_location", "Vị trí hiện tại");
        vi.put("search_city", "Tìm thành phố...");
        vi.put("add_favorite", "Thêm yêu thích");
        vi.put("remove_favorite", "Xóa");
        vi.put("theme", "Giao diện");
        vi.put("language", "Ngôn ngữ");
        vi.put("units", "Đơn vị");
        vi.put("metric", "Hệ mét (°C, km/h)");
        vi.put("imperial", "Hệ Anh (°F, mph)");
        vi.put("clear_cache", "Xóa bộ nhớ đệm");
        vi.put("about", "Giới thiệu");
        vi.put("aqi_good", "Tốt");
        vi.put("aqi_moderate", "Vừa phải");
        vi.put("aqi_unhealthy_sensitive", "Không tốt cho nhóm nhạy cảm");
        vi.put("aqi_unhealthy", "Không tốt");
        vi.put("aqi_hazardous", "Nguy hiểm");
    }

    @Override
    public String getLanguage() {
        return language;
    }

    @Override
    public void setLanguage(String code) {
        this.language = (code == null ? "en" : code);
    }

    @Override
    public String tr(String key) {
        Map<String, String> m = "vi".equalsIgnoreCase(language) ? vi : en;
        return m.getOrDefault(key, key);
    }
}