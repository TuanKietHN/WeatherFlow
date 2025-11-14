package vn.weatherflow.presentation.components;

import io.github.palexdev.materialfx.font.MFXFontIcon;;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class ForecastDailyCard extends HBox {

    private final Text dayText = new Text();
    private final Text tempHighLow = new Text();
    private final Text humidity = new Text();
    private final Text wind = new Text();

    private final MFXFontIcon icon;

    public ForecastDailyCard(
            String day,
            String iconCode,
            String highLow,
            String humidityText,
            String windText
    ) {
        super(12);
        this.icon = new MFXFontIcon(iconCode, 32);

        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(14));
        getStyleClass().add("forecast-daily-card");

        dayText.setText(day);
        dayText.getStyleClass().add("daily-day");

        tempHighLow.setText(highLow);
        tempHighLow.getStyleClass().add("daily-temp");

        humidity.setText(humidityText);
        humidity.getStyleClass().add("daily-sub");

        wind.setText(windText);
        wind.getStyleClass().add("daily-sub");

        VBox infoBox = new VBox(4, dayText, tempHighLow, humidity, wind);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(icon, infoBox);
    }
}
