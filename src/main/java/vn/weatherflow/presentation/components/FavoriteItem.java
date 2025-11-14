package vn.weatherflow.presentation.components;

import io.github.palexdev.materialfx.font.MFXFontIcon;
import javafx.geometry.Insets;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class FavoriteItem extends HBox {

    private final Text cityText = new Text();

    public FavoriteItem(String cityName, Runnable onClick) {
        super(12);

        setPadding(new Insets(10, 12, 10, 12));
        getStyleClass().add("favorite-item");

        MFXFontIcon icon = new MFXFontIcon("mfx-map-marker", 22);

        cityText.setText(cityName);
        cityText.getStyleClass().add("fav-item-text");

        getChildren().addAll(icon, cityText);

        setOnMouseClicked(e -> onClick.run());
    }
}
