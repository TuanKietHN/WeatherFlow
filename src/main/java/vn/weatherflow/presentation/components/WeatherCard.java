package vn.weatherflow.presentation.components;

import io.github.palexdev.materialfx.font.MFXFontIcon;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class WeatherCard extends VBox {

    private final Text title = new Text();
    private final Text value = new Text();
    private final MFXFontIcon icon;

    public WeatherCard(String iconCode, String titleText) {
        super(8);
        this.icon = new MFXFontIcon(iconCode, 28);

        setPadding(new Insets(15));
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("weather-card");

        title.setText(titleText);
        title.getStyleClass().add("weather-card-title");

        value.getStyleClass().add("weather-card-value");

        HBox row = new HBox(10, icon, title);
        row.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(row, value);
    }

    public void setValue(String v) {
        value.setText(v);
    }
}
