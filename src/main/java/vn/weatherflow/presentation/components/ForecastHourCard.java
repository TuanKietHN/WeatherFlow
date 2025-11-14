package vn.weatherflow.presentation.components;

import io.github.palexdev.materialfx.font.MFXFontIcon;

import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class ForecastHourCard extends VBox {

    private final Text hourText = new Text();
    private final Text tempText = new Text();
    private final MFXFontIcon icon;

    public ForecastHourCard(String hour, String iconCode, String temp) {
        super(6);

        this.icon = new MFXFontIcon(iconCode, 26);

        setAlignment(Pos.CENTER);
        getStyleClass().add("forecast-hour-card");

        hourText.setText(hour);
        hourText.getStyleClass().add("forecast-hour-text");

        tempText.setText(temp + "°");
        tempText.getStyleClass().add("forecast-temp-text");

        getChildren().addAll(hourText, icon, tempText);
    }
}
