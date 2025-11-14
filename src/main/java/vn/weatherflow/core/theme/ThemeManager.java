package vn.weatherflow.core.theme;

import javafx.scene.Scene;
import javafx.scene.paint.Color;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ThemeManager {
    
    public enum Theme {
        LIGHT("Light Theme", "/styles/light-theme.css"),
        DARK("Dark Theme", "/styles/dark-theme.css"),
        AUTO("Auto Theme", "/styles/auto-theme.css"),
        NATURE("Nature Theme", "/styles/nature-theme.css"),
        OCEAN("Ocean Theme", "/styles/ocean-theme.css"),
        SUNSET("Sunset Theme", "/styles/sunset-theme.css");
        
        private final String displayName;
        private final String stylesheet;
        
        Theme(String displayName, String stylesheet) {
            this.displayName = displayName;
            this.stylesheet = stylesheet;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getStylesheet() {
            return stylesheet;
        }
    }
    
    private Theme currentTheme;
    private final Map<String, Color> themeColors;
    
    public ThemeManager() {
        this.currentTheme = Theme.LIGHT;
        this.themeColors = new HashMap<>();
        initializeThemeColors();
    }
    
    private void initializeThemeColors() {
        // Default colors for Dark theme
        themeColors.put("primary", Color.web("#2196F3"));
        themeColors.put("secondary", Color.web("#03DAC6"));
        themeColors.put("background", Color.web("#121212"));
        themeColors.put("surface", Color.web("#1E1E1E"));
        themeColors.put("text-primary", Color.web("#FFFFFF"));
        themeColors.put("text-secondary", Color.web("#B0B0B0"));
        themeColors.put("accent", Color.web("#FF6B6B"));
        themeColors.put("success", Color.web("#4CAF50"));
        themeColors.put("warning", Color.web("#FFC107"));
        themeColors.put("error", Color.web("#F44336"));
    }
    
    public void applyTheme(Scene scene) {
        if (scene == null) {
            log.warn("Cannot apply theme to null scene");
            return;
        }
        
        log.info("Applying {} theme", currentTheme.getDisplayName());
        
        // Remove existing theme stylesheets
        scene.getStylesheets().clear();
        
        // Add base stylesheet (safe when resource missing)
        java.net.URL baseUrl = getClass().getResource("/styles/base.css");
        if (baseUrl != null) {
            scene.getStylesheets().add(baseUrl.toExternalForm());
        } else {
            log.warn("Base stylesheet not found: /styles/base.css");
        }
        
        // Add theme-specific stylesheet
        java.net.URL themeUrl = getClass().getResource(currentTheme.getStylesheet());
        if (themeUrl != null) {
            scene.getStylesheets().add(themeUrl.toExternalForm());
        } else {
            log.warn("Theme stylesheet not found: {}", currentTheme.getStylesheet());
        }
        
        // No inline CSS variables (JavaFX doesn’t support); color rules are in theme css
    }
    
    private void applyThemeColors(Scene scene) {
        StringBuilder inlineStyles = new StringBuilder();
        for (Map.Entry<String, Color> entry : themeColors.entrySet()) {
            Color color = entry.getValue();
            String hexColor = String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
            inlineStyles.append(String.format("--color-%s: %s;", entry.getKey(), hexColor));
        }
        if (scene.getRoot() != null) {
            scene.getRoot().setStyle(inlineStyles.toString());
        }
    }
    
    public void setTheme(Theme theme) {
        if (theme != currentTheme) {
            log.info("Changing theme from {} to {}", currentTheme.getDisplayName(), theme.getDisplayName());
            this.currentTheme = theme;
            updateThemeColors();
        }
    }
    
    public Theme getCurrentTheme() {
        return currentTheme;
    }
    
    public void setThemeColor(String colorName, Color color) {
        themeColors.put(colorName, color);
    }
    
    public Color getThemeColor(String colorName) {
        return themeColors.getOrDefault(colorName, Color.BLACK);
    }
    
    private void updateThemeColors() {
        switch (currentTheme) {
            case LIGHT:
                updateLightThemeColors();
                break;
            case DARK:
                updateDarkThemeColors();
                break;
            case NATURE:
                updateNatureThemeColors();
                break;
            case OCEAN:
                updateOceanThemeColors();
                break;
            case SUNSET:
                updateSunsetThemeColors();
                break;
            case AUTO:
                updateAutoThemeColors();
                break;
        }
    }
    
    private void updateLightThemeColors() {
        themeColors.put("primary", Color.web("#1976D2"));
        themeColors.put("secondary", Color.web("#388E3C"));
        themeColors.put("background", Color.web("#FFFFFF"));
        themeColors.put("surface", Color.web("#F5F5F5"));
        themeColors.put("text-primary", Color.web("#212121"));
        themeColors.put("text-secondary", Color.web("#757575"));
    }
    
    private void updateDarkThemeColors() {
        themeColors.put("primary", Color.web("#2196F3"));
        themeColors.put("secondary", Color.web("#03DAC6"));
        themeColors.put("background", Color.web("#121212"));
        themeColors.put("surface", Color.web("#1E1E1E"));
        themeColors.put("text-primary", Color.web("#FFFFFF"));
        themeColors.put("text-secondary", Color.web("#B0B0B0"));
    }
    
    private void updateNatureThemeColors() {
        themeColors.put("primary", Color.web("#4CAF50"));
        themeColors.put("secondary", Color.web("#8BC34A"));
        themeColors.put("background", Color.web("#F1F8E9"));
        themeColors.put("surface", Color.web("#DCEDC8"));
        themeColors.put("text-primary", Color.web("#33691E"));
        themeColors.put("text-secondary", Color.web("#689F38"));
    }
    
    private void updateOceanThemeColors() {
        themeColors.put("primary", Color.web("#00BCD4"));
        themeColors.put("secondary", Color.web("#0097A7"));
        themeColors.put("background", Color.web("#E0F7FA"));
        themeColors.put("surface", Color.web("#B2EBF2"));
        themeColors.put("text-primary", Color.web("#006064"));
        themeColors.put("text-secondary", Color.web("#00838F"));
    }
    
    private void updateSunsetThemeColors() {
        themeColors.put("primary", Color.web("#FF5722"));
        themeColors.put("secondary", Color.web("#FF9800"));
        themeColors.put("background", Color.web("#FFF3E0"));
        themeColors.put("surface", Color.web("#FFE0B2"));
        themeColors.put("text-primary", Color.web("#BF360C"));
        themeColors.put("text-secondary", Color.web("#E65100"));
    }
    
    private void updateAutoThemeColors() {
        // Auto theme could change based on time of day or system preference
        updateDarkThemeColors(); // Default to dark for now
    }
}
