package vn.weatherflow.service.theme;

import javafx.scene.Scene;
import vn.weatherflow.core.theme.ThemeManager.Theme;
import io.reactivex.rxjava3.core.Observable;

public interface ThemeService {
    
    /**
     * Get current theme
     */
    Theme getCurrentTheme();
    
    /**
     * Set theme
     */
    void setTheme(Theme theme);
    
    /**
     * Get available themes
     */
    Theme[] getAvailableThemes();
    
    /**
     * Apply theme to scene
     */
    void applyTheme(Scene scene);
    
    /**
     * Theme property for binding
     */
    Observable<Theme> themeProperty();
    
    /**
     * Save theme preference
     */
    void saveThemePreference(Theme theme);
    
    /**
     * Load theme preference
     */
    Theme loadThemePreference();
}
