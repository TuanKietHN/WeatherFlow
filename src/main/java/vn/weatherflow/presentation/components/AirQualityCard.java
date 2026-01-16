package vn.weatherflow.presentation.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;
import vn.weatherflow.data.models.WeatherData;
import vn.weatherflow.service.language.LanguageService;

/**
 * AirQualityCard - Displays Air Quality Index (AQI) with visual indicators
 * AQI Levels: 1=Good, 2=Moderate, 3=Unhealthy for Sensitive, 4=Unhealthy,
 * 5=Hazardous
 */
public class AirQualityCard extends VBox {

    private final Arc progressArc = new Arc();
    private final Text aqiValue = new Text("--");
    private final Text aqiLabel = new Text();
    private final FontIcon statusIcon = new FontIcon("fas-lungs");
    private final LanguageService languageService;

    // Pollutant displays
    private final Text pm25Text = new Text("PM2.5: --");
    private final Text pm10Text = new Text("PM10: --");
    private final Text o3Text = new Text("O₃: --");
    private final Text no2Text = new Text("NO₂: --");
    private final Text coText = new Text("CO: --");
    private final Text so2Text = new Text("SO₂: --");

    public AirQualityCard(LanguageService languageService) {
        super(12);
        this.languageService = languageService;

        setPadding(new Insets(20));
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().addAll("air-quality-card", "glass-card");
        setPrefWidth(320);
        setMinHeight(280);

        // Title
        Text title = new Text(languageService.tr("air_quality"));
        title.getStyleClass().add("section-title");

        // AQI Gauge Container
        StackPane gaugeContainer = createGauge();

        // Pollutants Grid
        GridPane pollutantsGrid = new GridPane();
        pollutantsGrid.setHgap(20);
        pollutantsGrid.setVgap(8);
        pollutantsGrid.setAlignment(Pos.CENTER);

        pm25Text.getStyleClass().add("pollutant-text");
        pm10Text.getStyleClass().add("pollutant-text");
        o3Text.getStyleClass().add("pollutant-text");
        no2Text.getStyleClass().add("pollutant-text");
        coText.getStyleClass().add("pollutant-text");
        so2Text.getStyleClass().add("pollutant-text");

        pollutantsGrid.add(pm25Text, 0, 0);
        pollutantsGrid.add(pm10Text, 1, 0);
        pollutantsGrid.add(o3Text, 0, 1);
        pollutantsGrid.add(no2Text, 1, 1);
        pollutantsGrid.add(coText, 0, 2);
        pollutantsGrid.add(so2Text, 1, 2);

        getChildren().addAll(title, gaugeContainer, pollutantsGrid);
    }

    private StackPane createGauge() {
        StackPane container = new StackPane();
        container.setPrefSize(180, 120);
        container.setAlignment(Pos.CENTER);

        // Background arc
        Arc bgArc = new Arc(90, 90, 70, 70, 0, 180);
        bgArc.setFill(null);
        bgArc.setStroke(Color.gray(0.3, 0.4));
        bgArc.setStrokeWidth(12);
        bgArc.setType(ArcType.OPEN);
        bgArc.setStrokeLineCap(StrokeLineCap.ROUND);

        // Progress arc
        progressArc.setCenterX(90);
        progressArc.setCenterY(90);
        progressArc.setRadiusX(70);
        progressArc.setRadiusY(70);
        progressArc.setStartAngle(180);
        progressArc.setLength(0);
        progressArc.setStrokeWidth(12);
        progressArc.setFill(null);
        progressArc.setStrokeLineCap(StrokeLineCap.ROUND);
        progressArc.setStroke(getGradientForAqi(1));

        // Center content
        VBox centerBox = new VBox(4);
        centerBox.setAlignment(Pos.CENTER);

        statusIcon.setIconSize(24);
        statusIcon.getStyleClass().add("aqi-icon");

        aqiValue.getStyleClass().add("aqi-value");
        aqiLabel.getStyleClass().add("aqi-label");

        centerBox.getChildren().addAll(statusIcon, aqiValue, aqiLabel);

        container.getChildren().addAll(bgArc, progressArc, centerBox);
        return container;
    }

    /**
     * Update the AQI display with weather data
     */
    public void updateAirQuality(WeatherData.AirQuality airQuality) {
        if (airQuality == null) {
            aqiValue.setText("--");
            aqiLabel.setText(languageService.tr("no_data"));
            return;
        }

        int aqi = airQuality.getAqi();
        aqiValue.setText(String.valueOf(aqi));
        aqiLabel.setText(getAqiLabel(aqi));

        // Update pollutant values
        pm25Text.setText(String.format("PM2.5: %.1f", airQuality.getPm25()));
        pm10Text.setText(String.format("PM10: %.1f", airQuality.getPm10()));
        o3Text.setText(String.format("O₃: %.1f", airQuality.getO3()));
        no2Text.setText(String.format("NO₂: %.1f", airQuality.getNo2()));
        coText.setText(String.format("CO: %.1f", airQuality.getCo()));
        so2Text.setText(String.format("SO₂: %.1f", airQuality.getSo2()));

        // Update gauge
        progressArc.setStroke(getGradientForAqi(aqi));
        double targetAngle = (aqi / 5.0) * -180;

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progressArc.lengthProperty(), progressArc.getLength())),
                new KeyFrame(Duration.millis(500), new KeyValue(progressArc.lengthProperty(), targetAngle)));
        timeline.play();

        // Update icon color
        statusIcon.setIconColor(getColorForAqi(aqi));
        aqiValue.setFill(getColorForAqi(aqi));
    }

    private String getAqiLabel(int aqi) {
        return switch (aqi) {
            case 1 -> languageService.tr("aqi_good");
            case 2 -> languageService.tr("aqi_moderate");
            case 3 -> languageService.tr("aqi_unhealthy_sensitive");
            case 4 -> languageService.tr("aqi_unhealthy");
            case 5 -> languageService.tr("aqi_hazardous");
            default -> "Unknown";
        };
    }

    private Color getColorForAqi(int aqi) {
        return switch (aqi) {
            case 1 -> Color.web("#4CAF50"); // Green - Good
            case 2 -> Color.web("#FFEB3B"); // Yellow - Moderate
            case 3 -> Color.web("#FF9800"); // Orange - Unhealthy for Sensitive
            case 4 -> Color.web("#F44336"); // Red - Unhealthy
            case 5 -> Color.web("#9C27B0"); // Purple - Hazardous
            default -> Color.GRAY;
        };
    }

    private Paint getGradientForAqi(int aqi) {
        Color color = getColorForAqi(aqi);
        return new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, color.deriveColor(0, 1, 1.2, 1)),
                new Stop(1, color.deriveColor(0, 1, 0.8, 1)));
    }
}
