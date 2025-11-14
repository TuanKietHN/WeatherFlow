package vn.weatherflow.service.theme;

import vn.weatherflow.core.config.AppConfig;
import vn.weatherflow.core.theme.ThemeManager;
import vn.weatherflow.core.theme.ThemeManager.Theme;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import javafx.scene.Scene;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;

@Slf4j
@Singleton
public class ThemeServiceImpl implements ThemeService {
    
    private final ThemeManager themeManager;
    private final AppConfig config;
    private final BehaviorSubject<Theme> themeSubject;
    
    @Inject
    public ThemeServiceImpl(ThemeManager themeManager, AppConfig config) {
        this.themeManager = themeManager;
        this.config = config;
        this.themeSubject = BehaviorSubject.createDefault(themeManager.getCurrentTheme());
        
        // Load saved theme preference
        Theme savedTheme = loadThemePreference();
        if (savedTheme != null) {
            setTheme(savedTheme);
        }
    }
    
    @Override
    public Theme getCurrentTheme() {
        return themeManager.getCurrentTheme();
    }
    
    @Override
    public void setTheme(Theme theme) {
        log.info("Setting theme to: {}", theme.getDisplayName());
        themeManager.setTheme(theme);
        themeSubject.onNext(theme);
        saveThemePreference(theme);
    }
    
    @Override
    public Theme[] getAvailableThemes() {
        return Theme.values();
    }
    
    @Override
    public void applyTheme(Scene scene) {
        themeManager.applyTheme(scene);
    }
    
    @Override
    public Observable<Theme> themeProperty() {
        return themeSubject.distinctUntilChanged();
    }
    
    @Override
    public void saveThemePreference(Theme theme) {
        log.debug("Saving theme preference: {}", theme.name());
        // TODO: Implement preference saving to database/file
    }
    
    @Override
    public Theme loadThemePreference() {
        log.debug("Loading theme preference");
        // TODO: Implement preference loading from database/file
        return null;
    }
}
