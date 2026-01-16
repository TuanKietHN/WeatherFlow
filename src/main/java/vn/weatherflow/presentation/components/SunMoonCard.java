package vn.weatherflow.presentation.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;
import vn.weatherflow.service.language.LanguageService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * SunMoonCard - Displays sunrise/sunset times with visual progress arc
 */
public class SunMoonCard extends VBox {

    private final Arc dayProgressArc = new Arc();
    private final Circle sunIndicator = new Circle(8);
    private final Text sunriseText = new Text();
    private final Text sunsetText = new Text();
    private final Text dayLengthText = new Text();
    private final FontIcon sunriseIcon = new FontIcon("fas-sun");
    private final FontIcon sunsetIcon = new FontIcon("fas-moon");
    private final LanguageService languageService;

    private LocalDateTime sunrise;
    private LocalDateTime sunset;

    public SunMoonCard(LanguageService languageService) {
        super(12);
        this.languageService = languageService;

        setPadding(new Insets(20));
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().addAll("sun-moon-card", "glass-card");
        setPrefWidth(320);
        setMinHeight(200);

        // Title
        HBox titleBox = new HBox(8);
        titleBox.setAlignment(Pos.CENTER);
        FontIcon titleIcon = new FontIcon("fas-sun");
        titleIcon.setIconSize(20);
        titleIcon.setIconColor(Color.web("#FFB74D"));
        Text title = new Text(languageService.tr("sunrise") + " / " + languageService.tr("sunset"));
        title.getStyleClass().add("section-title");
        titleBox.getChildren().addAll(titleIcon, title);

        // Sun/Moon arc visualization
        StackPane arcContainer = createArcVisualization();

        // Time displays
        HBox timesBox = new HBox(40);
        timesBox.setAlignment(Pos.CENTER);

        VBox sunriseBox = new VBox(4);
        sunriseBox.setAlignment(Pos.CENTER);
        sunriseIcon.setIconSize(28);
        sunriseIcon.setIconColor(Color.web("#FFB74D"));
        sunriseText.getStyleClass().add("sun-time-text");
        Text sunriseLabel = new Text(languageService.tr("sunrise"));
        sunriseLabel.getStyleClass().add("sun-time-label");
        sunriseBox.getChildren().addAll(sunriseIcon, sunriseText, sunriseLabel);

        VBox sunsetBox = new VBox(4);
        sunsetBox.setAlignment(Pos.CENTER);
        sunsetIcon.setIconSize(28);
        sunsetIcon.setIconColor(Color.web("#5C6BC0"));
        sunsetText.getStyleClass().add("sun-time-text");
        Text sunsetLabel = new Text(languageService.tr("sunset"));
        sunsetLabel.getStyleClass().add("sun-time-label");
        sunsetBox.getChildren().addAll(sunsetIcon, sunsetText, sunsetLabel);

        timesBox.getChildren().addAll(sunriseBox, sunsetBox);

        // Day length
        dayLengthText.getStyleClass().add("day-length-text");

        getChildren().addAll(titleBox, arcContainer, timesBox, dayLengthText);
    }

    private StackPane createArcVisualization() {
        StackPane container = new StackPane();
        container.setPrefSize(280, 80);
        container.setAlignment(Pos.CENTER);

        // Horizon line
        Line horizon = new Line(0, 60, 280, 60);
        horizon.setStroke(Color.gray(0.5, 0.5));
        horizon.setStrokeWidth(2);
        horizon.getStrokeDashArray().addAll(5.0, 5.0);

        // Background arc (full day path)
        Arc bgArc = new Arc(140, 60, 120, 50, 0, 180);
        bgArc.setFill(null);
        bgArc.setStroke(Color.gray(0.3, 0.3));
        bgArc.setStrokeWidth(3);
        bgArc.setType(ArcType.OPEN);

        // Day progress arc
        dayProgressArc.setCenterX(140);
        dayProgressArc.setCenterY(60);
        dayProgressArc.setRadiusX(120);
        dayProgressArc.setRadiusY(50);
        dayProgressArc.setStartAngle(180);
        dayProgressArc.setLength(0);
        dayProgressArc.setStrokeWidth(4);
        dayProgressArc.setFill(null);
        dayProgressArc.setType(ArcType.OPEN);
        dayProgressArc.setStroke(new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FFB74D")),
                new Stop(0.5, Color.web("#FFD54F")),
                new Stop(1, Color.web("#5C6BC0"))));

        // Sun/Moon indicator
        sunIndicator.setFill(Color.web("#FFD54F"));
        sunIndicator.setEffect(new javafx.scene.effect.Glow(0.6));
        sunIndicator.setTranslateX(-120); // Start position (sunrise)
        sunIndicator.setTranslateY(0);

        container.getChildren().addAll(bgArc, dayProgressArc, horizon, sunIndicator);
        return container;
    }

    /**
     * Update the sun/moon display
     */
    public void update(LocalDateTime sunrise, LocalDateTime sunset) {
        this.sunrise = sunrise;
        this.sunset = sunset;

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        sunriseText.setText(sunrise.format(timeFormatter));
        sunsetText.setText(sunset.format(timeFormatter));

        // Calculate day length
        long dayMinutes = ChronoUnit.MINUTES.between(sunrise, sunset);
        long hours = dayMinutes / 60;
        long minutes = dayMinutes % 60;
        dayLengthText.setText(String.format("☀ %dh %dm", hours, minutes));

        // Calculate current progress
        LocalDateTime now = LocalDateTime.now();
        updateProgress(now);
    }

    /**
     * Update the progress indicator based on current time
     */
    public void updateProgress(LocalDateTime now) {
        if (sunrise == null || sunset == null)
            return;

        double progress = 0;
        boolean isDaytime = now.isAfter(sunrise) && now.isBefore(sunset);

        if (now.isBefore(sunrise)) {
            progress = 0;
        } else if (now.isAfter(sunset)) {
            progress = 1;
        } else {
            long totalMinutes = ChronoUnit.MINUTES.between(sunrise, sunset);
            long elapsedMinutes = ChronoUnit.MINUTES.between(sunrise, now);
            progress = (double) elapsedMinutes / totalMinutes;
        }

        // Animate arc
        double targetAngle = -progress * 180;
        Timeline arcTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(dayProgressArc.lengthProperty(), dayProgressArc.getLength())),
                new KeyFrame(Duration.millis(500), new KeyValue(dayProgressArc.lengthProperty(), targetAngle)));
        arcTimeline.play();

        // Move sun indicator along the arc
        double angle = Math.PI * progress;
        double x = -120 * Math.cos(angle);
        double y = -50 * Math.sin(angle);

        Timeline sunTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(sunIndicator.translateXProperty(), sunIndicator.getTranslateX()),
                        new KeyValue(sunIndicator.translateYProperty(), sunIndicator.getTranslateY())),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(sunIndicator.translateXProperty(), x),
                        new KeyValue(sunIndicator.translateYProperty(), y)));
        sunTimeline.play();

        // Change indicator color based on day/night
        if (isDaytime) {
            sunIndicator.setFill(Color.web("#FFD54F"));
        } else {
            sunIndicator.setFill(Color.web("#5C6BC0"));
        }
    }
}
