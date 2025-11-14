package vn.weatherflow.presentation.views;

import io.github.palexdev.materialfx.controls.MFXScrollPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import lombok.extern.slf4j.Slf4j;
import vn.weatherflow.data.models.LocationData;
import vn.weatherflow.presentation.components.*;
import vn.weatherflow.service.animation.AnimationService;
import vn.weatherflow.service.weather.WeatherService;

import io.reactivex.rxjava3.core.Single;

@Slf4j
public class WeatherDashboardView {

    private final VBox view;
    private final WeatherService weatherService;
    private final AnimationService animationService;

    private LocationData currentLocation;

    // UI sections
    private TemperatureGauge gauge;
    private WeatherCard tempCard, humidCard, windCard, feelCard;
    private HBox hourlyRow;
    private VBox dailyColumn;

    private final Text locationText = new Text();

    public WeatherDashboardView(WeatherService weatherService, AnimationService animationService) {
        this.weatherService = weatherService;
        this.animationService = animationService;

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

        // ===== CURRENT WEATHER: GAUGE + INFO CARDS =====
        HBox topRow = new HBox(22);
        topRow.setAlignment(Pos.CENTER_LEFT);

        gauge = new TemperatureGauge();

        tempCard = new WeatherCard("mfx-thermometer", "Nhiệt độ");
        humidCard = new WeatherCard("mfx-water", "Độ ẩm");
        windCard = new WeatherCard("mfx-wind", "Gió");
        feelCard = new WeatherCard("mfx-emoticon-happy-outline", "Cảm giác");

        VBox cardsColumn = new VBox(15, tempCard, humidCard, windCard, feelCard);

        topRow.getChildren().addAll(gauge, cardsColumn);
        view.getChildren().add(topRow);

        // ===== HOURLY FORECAST =====
        Text hourlyTitle = new Text("Dự báo theo giờ");
        hourlyTitle.getStyleClass().add("section-title");

        hourlyRow = new HBox(15);
        hourlyRow.getStyleClass().add("hourly-row");
        hourlyRow.setPadding(new Insets(10));

        MFXScrollPane hourlyScroll = new MFXScrollPane(hourlyRow);
        hourlyScroll.setFitToHeight(true);
        hourlyScroll.setPrefHeight(150);
        hourlyScroll.getStyleClass().add("hourly-scroll");

        VBox hourlySection = new VBox(10, hourlyTitle, hourlyScroll);
        view.getChildren().add(hourlySection);

        // ===== DAILY FORECAST =====
        Text dailyTitle = new Text("Dự báo 7 ngày");
        dailyTitle.getStyleClass().add("section-title");

        dailyColumn = new VBox(12);

        VBox dailySection = new VBox(10, dailyTitle, dailyColumn);
        view.getChildren().add(dailySection);
    }

    // =====================================================================
    // UPDATE UI
    // =====================================================================

    public void updateLocation(LocationData location) {
        log.info("Updating dashboard for location: {}", location.getDisplayName());
        this.currentLocation = location;

        locationText.setText(location.getDisplayName());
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
                    gauge.setTemperature(data.getTemperature());
                    tempCard.setValue(data.getTemperature() + "°C");
                    humidCard.setValue(data.getHumidity() + "%");
                    windCard.setValue(data.getWindSpeed() + " km/h");
                    feelCard.setValue(data.getFeelsLike() + "°C");

                    animationService.fadeIn(gauge, 300);
                }, err -> {
                    tempCard.setValue("N/A");
                    humidCard.setValue("N/A");
                    windCard.setValue("N/A");
                    feelCard.setValue("N/A");
                });
    }

    // =====================================================================
    // FORECAST DATA
    // =====================================================================

    private void fetchForecast(LocationData loc) {
        weatherService.getForecast(loc, 7)
                .subscribe(fc -> {
                    buildHourlyDemo();
                    buildDailyDemo();
                }, err -> {
                    hourlyRow.getChildren().clear();
                    dailyColumn.getChildren().clear();
                });
    }

    // DEMO DATA (dùng tạm do chưa parse API)
    private void buildHourlyDemo() {
        hourlyRow.getChildren().clear();

        for (int i = 0; i < 10; i++) {
            ForecastHourCard card = new ForecastHourCard(
                    (i * 3) + "h",
                    "mfx-weather-partly-cloudy",
                    "27"
            );
            hourlyRow.getChildren().add(card);
        }
    }

    private void buildDailyDemo() {
        dailyColumn.getChildren().clear();

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

        for (int i = 0; i < 7; i++) {
            ForecastDailyCard card = new ForecastDailyCard(
                    days[i],
                    "mfx-weather-partly-cloudy",
                    "32° / 27°",
                    "Độ ẩm: 68%",
                    "Gió: 12 km/h"
            );
            dailyColumn.getChildren().add(card);
        }
    }

    public VBox getView() {
        return view;
    }
}
