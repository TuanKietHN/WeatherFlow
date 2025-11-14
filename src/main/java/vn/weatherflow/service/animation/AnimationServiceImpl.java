package vn.weatherflow.service.animation;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;

@Slf4j
@Singleton
public class AnimationServiceImpl implements AnimationService {
    
    @Inject
    public AnimationServiceImpl() {
        log.info("AnimationService initialized");
    }
    
    @Override
    public void fadeIn(Node node, long duration) {
        log.debug("Fade in animation for node: {}", node);
        
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(duration), node);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.play();
    }
    
    @Override
    public void fadeOut(Node node, long duration, Runnable onFinished) {
        log.debug("Fade out animation for node: {}", node);
        
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(duration), node);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.0);
        if (onFinished != null) {
            fadeTransition.setOnFinished(event -> onFinished.run());
        }
        fadeTransition.play();
    }
    
    @Override
    public void scaleIn(Node node, long duration) {
        log.debug("Scale in animation for node: {}", node);
        
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(duration), node);
        scaleTransition.setFromX(0.0);
        scaleTransition.setFromY(0.0);
        scaleTransition.setToX(1.0);
        scaleTransition.setToY(1.0);
        scaleTransition.play();
    }
    
    @Override
    public void scaleOut(Node node, long duration) {
        log.debug("Scale out animation for node: {}", node);
        
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(duration), node);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(0.0);
        scaleTransition.setToY(0.0);
        scaleTransition.play();
    }
    
    @Override
    public void slideUp(Node node, long duration) {
        log.debug("Slide up animation for node: {}", node);
        
        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(duration), node);
        translateTransition.setFromY(100);
        translateTransition.setToY(0);
        translateTransition.play();
    }
    
    @Override
    public void slideDown(Node node, long duration) {
        log.debug("Slide down animation for node: {}", node);
        
        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(duration), node);
        translateTransition.setFromY(-100);
        translateTransition.setToY(0);
        translateTransition.play();
    }
    
    @Override
    public void shake(Node node) {
        log.debug("Shake animation for node: {}", node);
        
        Timeline timeline = new Timeline();
        KeyFrame kf1 = new KeyFrame(Duration.millis(0), new KeyValue(node.translateXProperty(), 0));
        KeyFrame kf2 = new KeyFrame(Duration.millis(50), new KeyValue(node.translateXProperty(), -10));
        KeyFrame kf3 = new KeyFrame(Duration.millis(100), new KeyValue(node.translateXProperty(), 10));
        KeyFrame kf4 = new KeyFrame(Duration.millis(150), new KeyValue(node.translateXProperty(), -10));
        KeyFrame kf5 = new KeyFrame(Duration.millis(200), new KeyValue(node.translateXProperty(), 10));
        KeyFrame kf6 = new KeyFrame(Duration.millis(250), new KeyValue(node.translateXProperty(), 0));
        
        timeline.getKeyFrames().addAll(kf1, kf2, kf3, kf4, kf5, kf6);
        timeline.play();
    }
    
    @Override
    public void pulse(Node node) {
        log.debug("Pulse animation for node: {}", node);
        
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(1000), node);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.1);
        scaleTransition.setToY(1.1);
        scaleTransition.setCycleCount(Timeline.INDEFINITE);
        scaleTransition.setAutoReverse(true);
        scaleTransition.play();
    }
    
    @Override
    public void bounce(Node node) {
        log.debug("Bounce animation for node: {}", node);
        
        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(500), node);
        translateTransition.setFromY(0);
        translateTransition.setToY(-20);
        translateTransition.setCycleCount(Timeline.INDEFINITE);
        translateTransition.setAutoReverse(true);
        translateTransition.play();
    }
}
