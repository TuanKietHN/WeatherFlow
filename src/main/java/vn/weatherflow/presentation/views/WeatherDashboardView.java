package vn.weatherflow.presentation.views;

import io.github.palexdev.materialfx.controls.MFXScrollPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import eu.hansolo.tilesfx.Tile;
import eu.hansolo.tilesfx.TileBuilder;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import lombok.extern.slf4j.Slf4j;
import vn.weatherflow.data.models.LocationData;
import vn.weatherflow.presentation.components.*;
import vn.weatherflow.service.animation.AnimationService;
import vn.weatherflow.service.weather.WeatherService;
import vn.weatherflow.service.language.LanguageService;
import vn.weatherflow.core.config.AppConfig;
import vn.weatherflow.data.models.ForecastData;

import io.reactivex.rxjava3.core.Single;

@Slf4j
public class WeatherDashboardView {

    private final VBox view;
    private final WeatherService weatherService;
    private final AnimationService animationService;
    private final LanguageService languageService;

    private LocationData currentLocation;

    // UI sections
    private TemperatureGauge gauge;
    private WeatherCard tempCard, humidCard, windCard, feelCard;
    private HBox hourlyRow;
    private VBox dailyColumn;
    private Pane weatherLayer;
    private VBox alertsBox;
    private AirQualityCard airQualityCard;
    private SunMoonCard sunMoonCard;

    // KPI Tiles
    private Tile humidityTile;
    private Tile pressureTile;
    private Tile windTile;
    private Tile uvTile;
    private Tile cloudTile;

    // Current weather display
    private final Text locationText = new Text();
    private final Text tempText = new Text();
    private final Text descText = new Text();
    private final FontIcon conditionIcon = new FontIcon();
    private final HBox currentBox = new HBox(20);
    private final HBox kpiBox = new HBox(10);

    public WeatherDashboardView(WeatherService weatherService, AnimationService animationService,
            LanguageService languageService) {
        this.weatherService = weatherService;
        this.animationService = animationService;
        this.languageService = languageService;

        view = new VBox(25);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_LEFT);
        view.getStyleClass().add("dashboard-root");

        buildDashboardUI();
    }

    private void buildDashboardUI() {
        // ===== TITLE =====
        locationText.getStyleClass().add("dashboard-location");
        view.getChildren().add(locationText);

        // ===== WEATHER LAYER FOR ANIMATIONS =====
        weatherLayer = new Pane();
        weatherLayer.setPickOnBounds(false);
        weatherLayer.setMouseTransparent(true);
        weatherLayer.setPrefHeight(200);
        weatherLayer.setPrefWidth(800);
        weatherLayer.setMinHeight(200);
        weatherLayer.getStyleClass().add("weather-animation-layer");

        // ===== CURRENT WEATHER DISPLAY =====
        locationText.getStyleClass().add("location-text");
        tempText.getStyleClass().add("temp-text");
        descText.getStyleClass().add("desc-text");
        conditionIcon.setIconLiteral("fas-question");
        conditionIcon.setIconSize(48);
        currentBox.getChildren().addAll(tempText, conditionIcon, descText);
        currentBox.setAlignment(Pos.CENTER_LEFT);

        // ===== TEMPERATURE GAUGE =====
        gauge = new TemperatureGauge();
        gauge.getStyleClass().add("temperature-gauge");

        // ===== WEATHER CARDS GRID =====
        tempCard = new WeatherCard("fas-thermometer-half", languageService.tr("temperature"));
        humidCard = new WeatherCard("fas-tint", languageService.tr("humidity"));
        windCard = new WeatherCard("fas-wind", languageService.tr("wind"));
        feelCard = new WeatherCard("fas-user", languageService.tr("feels_like"));

        GridPane cardsGrid = new GridPane();
        cardsGrid.setHgap(15);
        cardsGrid.setVgap(15);
        cardsGrid.add(tempCard, 0, 0);
        cardsGrid.add(humidCard, 1, 0);
        cardsGrid.add(windCard, 0, 1);
        cardsGrid.add(feelCard, 1, 1);
        cardsGrid.getStyleClass().add("weather-cards-grid");

        // Layout: Gauge on left, Cards on right
        HBox gaugeAndCards = new HBox(30);
        gaugeAndCards.setAlignment(Pos.CENTER_LEFT);
        gaugeAndCards.getChildren().addAll(gauge, cardsGrid);

        // ===== KPI TILES =====
        humidityTile = TileBuilder.create().skinType(Tile.SkinType.NUMBER)
                .title(languageService.tr("humidity") + " (%)").value(0).prefSize(140, 140).build();
        pressureTile = TileBuilder.create().skinType(Tile.SkinType.NUMBER)
                .title(languageService.tr("pressure") + " (hPa)").value(0).prefSize(140, 140).build();
        String windUnit = AppConfig.getInstance().isMetric() ? "km/h" : "mph";
        windTile = TileBuilder.create().skinType(Tile.SkinType.NUMBER)
                .title(languageService.tr("wind") + " (" + windUnit + ")").unit(windUnit).value(0).prefSize(140, 140)
                .build();
        uvTile = TileBuilder.create().skinType(Tile.SkinType.NUMBER).title(languageService.tr("uv_index")).value(0)
                .prefSize(140, 140).build();
        cloudTile = TileBuilder.create().skinType(Tile.SkinType.NUMBER).title(languageService.tr("cloudiness") + " (%)")
                .value(0).prefSize(140, 140).build();
        kpiBox.getStyleClass().add("glass-card");
        kpiBox.setAlignment(Pos.CENTER);
        kpiBox.getChildren().addAll(humidityTile, pressureTile, windTile, uvTile, cloudTile);

        // ===== HOURLY FORECAST =====
        Text hourlyTitle = new Text(languageService.tr("hours_ahead"));
        hourlyTitle.getStyleClass().add("section-title");

        hourlyRow = new HBox(15);
        hourlyRow.getStyleClass().add("hourly-row");
        hourlyRow.setPadding(new Insets(10));

        MFXScrollPane hourlyScroll = new MFXScrollPane(hourlyRow);
        hourlyScroll.setFitToHeight(true);
        hourlyScroll.setPrefHeight(150);
        hourlyScroll.getStyleClass().add("hourly-scroll");

        VBox hourlySection = new VBox(10, hourlyTitle, hourlyScroll);

        // ===== DAILY FORECAST =====
        Text dailyTitle = new Text(languageService.tr("days_ahead"));
        dailyTitle.getStyleClass().add("section-title");

        dailyColumn = new VBox(12);

        VBox dailySection = new VBox(10, dailyTitle, dailyColumn);

        // ===== AIR QUALITY & SUN/MOON CARDS =====
        airQualityCard = new AirQualityCard(languageService);
        sunMoonCard = new SunMoonCard(languageService);

        HBox additionalCardsBox = new HBox(20);
        additionalCardsBox.setAlignment(Pos.CENTER_LEFT);
        additionalCardsBox.getChildren().addAll(airQualityCard, sunMoonCard);

        // ===== ALERTS BOX =====
        alertsBox = new VBox(8);
        alertsBox.getStyleClass().add("alerts-box");

        // ===== ADD ALL SECTIONS TO VIEW =====
        view.getChildren().addAll(weatherLayer, currentBox, gaugeAndCards, kpiBox, additionalCardsBox, hourlySection,
                dailySection,
                alertsBox);
    }

    // =====================================================================
    // UPDATE UI
    // =====================================================================

    public void updateLocation(LocationData location) {
        log.info("Updating dashboard for location: {}", location.getDisplayName());
        this.currentLocation = location;

        locationText.setText(location.getDisplayName());

        // Auto-switch language based on country code
        if (location.getCountryCode() != null && location.getCountryCode().equalsIgnoreCase("VN")) {
            languageService.setLanguage("vi");
        } else {
            languageService.setLanguage("en");
        }

        // Play animations
        animationService.slideUp(currentBox, 250);
        animationService.scaleIn(kpiBox, 250);

        fetchCurrentWeather(location);
        fetchForecast(location);
    }

    public Single<Boolean> refreshData() {
        if (currentLocation != null) {
            fetchCurrentWeather(currentLocation);
            fetchForecast(currentLocation);
        }
        return Single.just(true);
    }

    // =====================================================================
    // CURRENT WEATHER
    // =====================================================================

    private void fetchCurrentWeather(LocationData loc) {
        weatherService.getCurrentWeather(loc)
                .subscribe(data -> {
                    // Update main display
                    tempText.setText(String.format("%.1f°", data.getTemperature()));
                    descText.setText(data.getDescription());
                    conditionIcon.setIconLiteral(iconForCondition(data.getMainCondition()));

                    // Update gauge and cards
                    gauge.setTemperature(data.getTemperature());
                    String tempUnit = AppConfig.getInstance().isMetric() ? "°C" : "°F";
                    tempCard.setValue(data.getTemperature() + tempUnit);
                    humidCard.setValue(data.getHumidity() + "%");

                    // Convert wind speed based on metric setting
                    double windSpeed = AppConfig.getInstance().isMetric() ? data.getWindSpeed() * 3.6
                            : data.getWindSpeed();
                    windCard.setValue(
                            String.format("%.1f %s", windSpeed, AppConfig.getInstance().isMetric() ? "km/h" : "mph"));
                    feelCard.setValue(data.getFeelsLike() + tempUnit);

                    // Update KPI tiles
                    humidityTile.setValue(data.getHumidity());
                    pressureTile.setValue(data.getPressure());
                    windTile.setValue(windSpeed);
                    cloudTile.setValue(data.getCloudiness());
                    cloudTile.setValueColor(data.getCloudiness() >= 70 ? Color.ORANGE : Color.DODGERBLUE);

                    // Play weather animation
                    animationService.playWeatherScene(data.getMainCondition(), windSpeed, 0.0, data.getCloudiness(),
                            weatherLayer);

                    // Update air quality if available
                    if (data.getAirQuality() != null) {
                        airQualityCard.updateAirQuality(data.getAirQuality());
                        animationService.fadeIn(airQualityCard, 300);
                    }

                    // Fade in animations
                    animationService.fadeIn(currentBox, 250);
                    animationService.fadeIn(gauge, 300);
                }, err -> {
                    log.error("Failed to load current weather", err);
                    tempText.setText("N/A");
                    descText.setText(languageService.tr("weather_load_failed"));
                    animationService.clearWeatherScene(weatherLayer);
                    animationService.fadeIn(currentBox, 250);
                });
    }

    // =====================================================================
    // FORECAST DATA
    // =====================================================================

    private void fetchForecast(LocationData loc) {
        weatherService.getForecast(loc, 7)
                .subscribe(fc -> {
                    hourlyRow.getChildren().clear();
                    dailyColumn.getChildren().clear();

                    Text hTitle = new Text(languageService.tr("hours_ahead"));
                    hTitle.getStyleClass().add("section-title");
                    Text dTitle = new Text(languageService.tr("days_ahead"));
                    dTitle.getStyleClass().add("section-title");

                    // Add titles if not already added
                    if (hourlyRow.getParent() != null && hourlyRow.getParent() instanceof VBox) {
                        VBox parent = (VBox) hourlyRow.getParent();
                        if (parent.getChildren().size() == 1) {
                            parent.getChildren().add(0, hTitle);
                        }
                    }
                    if (dailyColumn.getParent() != null && dailyColumn.getParent() instanceof VBox) {
                        VBox parent = (VBox) dailyColumn.getParent();
                        if (parent.getChildren().size() == 1) {
                            parent.getChildren().add(0, dTitle);
                        }
                    }

                    // Process hourly forecast
                    if (fc.getHourly() != null) {
                        fc.getHourly().forEach(h -> {
                            HBox row = new HBox(10);
                            row.getStyleClass().add("forecast-hour-card");
                            String time = String.format("%02d:00", h.getTimestamp().getHour());
                            Text t = new Text(time);
                            Text tv = new Text(String.format("%.0f°", h.getTemperature()));
                            Text td = new Text(h.getDescription());
                            double hw = AppConfig.getInstance().isMetric() ? h.getWindSpeed() * 3.6 : h.getWindSpeed();
                            Text th = new Text(String.format("RH %.0f%% • Wind %.0f%s", h.getHumidity(), hw,
                                    AppConfig.getInstance().isMetric() ? " km/h" : " mph"));
                            FontIcon ii = new FontIcon(iconForCondition(h.getMainCondition()));
                            row.getChildren().addAll(t, tv, td, th, ii);
                            hourlyRow.getChildren().add(row);
                            animationService.fadeIn(row, 200);
                        });

                        // Update weather animation with first hour data
                        try {
                            double pop = fc.getHourly().get(0).getPrecipitationProbability();
                            double wv = AppConfig.getInstance().isMetric() ? fc.getHourly().get(0).getWindSpeed() * 3.6
                                    : fc.getHourly().get(0).getWindSpeed();
                            animationService.playWeatherScene(fc.getHourly().get(0).getMainCondition(), wv, pop,
                                    fc.getHourly().get(0).getCloudiness(), weatherLayer);

                            // Update UV index if available
                            if (fc.getCurrent() != null) {
                                uvTile.setValue(fc.getCurrent().getUvIndex());
                                // UV color coding
                                Color uvColor = fc.getCurrent().getUvIndex() >= 6 ? Color.RED
                                        : fc.getCurrent().getUvIndex() >= 3 ? Color.ORANGE : Color.GREEN;
                                uvTile.setValueColor(uvColor);
                            }
                        } catch (Exception ignore) {
                        }
                    }

                    // Process daily forecast
                    if (fc.getDaily() != null && !fc.getDaily().isEmpty()) {
                        // Update SunMoonCard with today's sunrise/sunset
                        ForecastData.DailyForecast today = fc.getDaily().get(0);
                        if (today.getSunrise() != null && today.getSunset() != null) {
                            sunMoonCard.update(today.getSunrise(), today.getSunset());
                            animationService.fadeIn(sunMoonCard, 300);
                        }

                        fc.getDaily().forEach(d -> {
                            HBox row = new HBox(10);
                            row.getStyleClass().add("forecast-daily-card");
                            String day = d.getDate().getDayOfWeek().toString();
                            double min = d.getTemperature() != null ? d.getTemperature().getMin() : 0;
                            double max = d.getTemperature() != null ? d.getTemperature().getMax() : 0;
                            Text dt = new Text(day);
                            Text tv = new Text(String.format("%.0f°/%.0f°", min, max));
                            Text dd = new Text(d.getDescription());
                            Text th = new Text(String.format("RH %.0f%% • Wind %.0f%s", d.getHumidity(),
                                    (AppConfig.getInstance().isMetric() ? d.getWindSpeed() * 3.6 : d.getWindSpeed()),
                                    AppConfig.getInstance().isMetric() ? " km/h" : " mph"));
                            FontIcon di = new FontIcon(iconForCondition(d.getMainCondition()));

                            // Sunrise/sunset display
                            HBox sunMoon = new HBox(6);
                            FontIcon sunI = new FontIcon("fas-sun");
                            Text sunT = new Text(formatTime(d.getSunrise()));
                            FontIcon moonI = new FontIcon("fas-moon");
                            Text moonT = new Text(formatTime(d.getSunset()));
                            sunMoon.getChildren().addAll(sunI, sunT, moonI, moonT);

                            VBox dailyInfo = new VBox(6);
                            dailyInfo.getChildren().addAll(new HBox(6, dt, di), new HBox(6, tv, dd), new HBox(6, th),
                                    sunMoon);
                            row.getChildren().add(dailyInfo);
                            dailyColumn.getChildren().add(row);
                            animationService.fadeIn(row, 200);
                        });
                    }

                    // Process alerts
                    alertsBox.getChildren().clear();
                    if (fc.getAlerts() != null && !fc.getAlerts().isEmpty()) {
                        Text aTitle = new Text(languageService.tr("alerts"));
                        aTitle.getStyleClass().add("section-title");
                        alertsBox.getChildren().add(aTitle);
                        fc.getAlerts().forEach(al -> {
                            HBox row = new HBox(8);
                            FontIcon warn = new FontIcon("fas-exclamation-triangle");
                            Color sev = alertColor(al);
                            warn.setIconColor(sev);
                            String evLabel = languageService.getLanguage().equals("vi") ? "Sự kiện" : "Event";
                            String stLabel = languageService.getLanguage().equals("vi") ? "Bắt đầu" : "Start";
                            String enLabel = languageService.getLanguage().equals("vi") ? "Kết thúc" : "End";
                            Text t = new Text(String.format("%s: %s", evLabel, al.getEvent()));
                            Text time = new Text(String.format("%s: %s • %s: %s", stLabel, formatDate(al.getStart()),
                                    enLabel, formatDate(al.getEnd())));
                            t.setFill(sev);
                            time.setFill(sev);
                            row.getChildren().addAll(warn, t, time);
                            alertsBox.getChildren().add(row);
                        });
                    }

                }, err -> {
                    log.error("Failed to load forecast", err);
                    hourlyRow.getChildren().clear();
                    dailyColumn.getChildren().clear();
                    Text errorText = new Text(languageService.tr("forecast_load_failed"));
                    errorText.getStyleClass().add("error-text");
                    hourlyRow.getChildren().add(errorText);
                    dailyColumn.getChildren().add(new Text(errorText.getText()));
                });
    }

    // DEMO DATA (dùng tạm do chưa parse API)
    private void buildHourlyDemo() {
        hourlyRow.getChildren().clear();

        for (int i = 0; i < 10; i++) {
            ForecastHourCard card = new ForecastHourCard(
                    (i * 3) + "h",
                    "mfx-weather-partly-cloudy",
                    "27");
            hourlyRow.getChildren().add(card);
        }
    }

    private void buildDailyDemo() {
        dailyColumn.getChildren().clear();

        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };

        for (int i = 0; i < 7; i++) {
            ForecastDailyCard card = new ForecastDailyCard(
                    days[i],
                    "mfx-weather-partly-cloudy",
                    "32° / 27°",
                    "Độ ẩm: 68%",
                    "Gió: 12 km/h");
            dailyColumn.getChildren().add(card);
        }
    }

    public VBox getView() {
        return view;
    }

    // =====================================================================
    // HELPER METHODS
    // =====================================================================

    private String iconForCondition(String c) {
        if (c == null)
            return "fas-question";
        String s = c.toLowerCase();
        if (s.contains("clear"))
            return "fas-sun";
        if (s.contains("cloud"))
            return "fas-cloud";
        if (s.contains("rain") || s.contains("drizzle"))
            return "fas-cloud-showers-heavy";
        if (s.contains("snow"))
            return "fas-snowflake";
        if (s.contains("thunder"))
            return "fas-bolt";
        if (s.contains("mist") || s.contains("fog") || s.contains("haze"))
            return "fas-smog";
        return "fas-cloud";
    }

    private Color alertColor(ForecastData.Alert al) {
        String e = al.getEvent() == null ? "" : al.getEvent().toLowerCase();
        java.util.List<String> tags = al.getTags() == null ? java.util.Collections.emptyList() : al.getTags();
        boolean extreme = tags.stream().anyMatch(t -> t.equalsIgnoreCase("Extreme")) || e.contains("hurricane")
                || e.contains("typhoon") || e.contains("flood") || e.contains("storm") || e.contains("heat");
        boolean high = e.contains("wind") || e.contains("snow") || e.contains("rain");
        if (extreme)
            return Color.RED;
        if (high)
            return Color.ORANGE;
        return Color.YELLOW;
    }

    private String formatDate(java.time.LocalDateTime dt) {
        java.time.format.DateTimeFormatter fmt = languageService.getLanguage().equals("vi")
                ? java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                : java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");
        return dt.atZone(java.time.ZoneId.systemDefault()).format(fmt);
    }

    private String formatTime(java.time.LocalDateTime dt) {
        java.time.format.DateTimeFormatter fmt = languageService.getLanguage().equals("vi")
                ? java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                : java.time.format.DateTimeFormatter.ofPattern("HH:mm");
        return dt.atZone(java.time.ZoneId.systemDefault()).format(fmt);
    }
}
