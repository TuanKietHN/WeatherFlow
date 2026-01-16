package vn.weatherflow.service.animation;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

public interface AnimationService {
    
    /**
     * Fade in animation
     */
    void fadeIn(Node node, long duration);
    
    /**
     * Fade out animation with callback
     */
    void fadeOut(Node node, long duration, Runnable onFinished);
    
    /**
     * Scale in animation
     */
    void scaleIn(Node node, long duration);
    
    /**
     * Scale out animation
     */
    void scaleOut(Node node, long duration);
    
    /**
     * Slide up animation
     */
    void slideUp(Node node, long duration);
    
    /**
     * Slide down animation
     */
    void slideDown(Node node, long duration);
    
    /**
     * Shake animation for error indication
     */
    void shake(Node node);
    
    /**
     * Pulse animation
     */
    void pulse(Node node);
    
    /**
     * Bounce animation
     */
    void bounce(Node node);

    void playWeatherScene(String condition, double windSpeed, Pane layer);
    void playWeatherScene(String condition, double windSpeed, double precipitationProbability, Pane layer);
    void playWeatherScene(String condition, double windSpeed, double precipitationProbability, double cloudiness, Pane layer);

    void clearWeatherScene(Pane layer);
}
