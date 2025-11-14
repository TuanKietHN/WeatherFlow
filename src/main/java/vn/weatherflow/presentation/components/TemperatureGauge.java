package vn.weatherflow.presentation.components;

import io.github.palexdev.materialfx.font.MFXFontIcon;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class TemperatureGauge extends StackPane {

    private final Arc progressArc = new Arc();
    private final Text tempText = new Text();
    private final Text label = new Text("Nhiệt độ");
    private final MFXFontIcon icon = new MFXFontIcon("mfx-thermometer", 32);

    private double currentTemp = 0;

    public TemperatureGauge() {
        setPrefSize(200, 200);
        setAlignment(Pos.CENTER);
        getStyleClass().add("temp-gauge");

        // Background circle
        Arc bgArc = new Arc(100, 100, 80, 80, 135, 270);
        bgArc.setFill(null);
        bgArc.setStroke(Color.gray(0.3, 0.3));
        bgArc.setStrokeWidth(15);
        bgArc.setType(ArcType.OPEN);

        // Progress arc
        progressArc.setCenterX(100);
        progressArc.setCenterY(100);
        progressArc.setRadiusX(80);
        progressArc.setRadiusY(80);
        progressArc.setStartAngle(135);
        progressArc.setLength(0);
        progressArc.setStrokeWidth(15);
        progressArc.setFill(null);
        progressArc.setStrokeLineCap(StrokeLineCap.ROUND);
        progressArc.setStroke(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff9a9e")),
                new Stop(1, Color.web("#fad0c4"))
        ));

        tempText.getStyleClass().add("gauge-temp");
        tempText.setText("0°");

        label.getStyleClass().add("gauge-label");

        VBox centerBox = new VBox(icon, tempText, label);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setSpacing(6);

        getChildren().addAll(bgArc, progressArc, centerBox);
    }

    public void setTemperature(double temp) {
        double normalized = Math.min(Math.max(temp, 0), 50);
        double angle = (normalized / 50) * 270;

        currentTemp = temp;
        tempText.setText(String.format("%.1f°", temp));

        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progressArc.lengthProperty(), progressArc.getLength())),
                new KeyFrame(Duration.seconds(0.5), new KeyValue(progressArc.lengthProperty(), -angle))
        );
        t.play();
    }
}
