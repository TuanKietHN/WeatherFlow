package vn.weatherflow.service.animation;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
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

    @Override
    public void playWeatherScene(String condition, double windSpeed, Pane layer) {
        playWeatherScene(condition, windSpeed, 0.3, layer);
    }

    @Override
    public void playWeatherScene(String condition, double windSpeed, double precipitationProbability, Pane layer) {
        clearWeatherScene(layer);
        String c = condition == null ? "" : condition.toLowerCase();
        double w = layer.getWidth() > 0 ? layer.getWidth() : (layer.getPrefWidth() > 0 ? layer.getPrefWidth() : 600);
        double h = layer.getHeight() > 0 ? layer.getHeight() : (layer.getPrefHeight() > 0 ? layer.getPrefHeight() : 200);
        if (c.contains("clear")) {
            Circle sun = new Circle(Math.min(h, w) * 0.15, Color.web("#FFD54F"));
            sun.setTranslateX(w * 0.1);
            sun.setTranslateY(h * 0.4);
            layer.getChildren().add(sun);
            ScaleTransition st = new ScaleTransition(Duration.millis(2000), sun);
            st.setFromX(0.9);
            st.setFromY(0.9);
            st.setToX(1.1);
            st.setToY(1.1);
            st.setCycleCount(Timeline.INDEFINITE);
            st.setAutoReverse(true);
            st.play();
        } else if (c.contains("cloud") || c.contains("overcast")) {
            double cloudFactor = Math.max(0.1, Math.min(1.0, precipitationProbability));
            Rectangle cloud1 = new Rectangle(w * (0.2 + 0.15 * cloudFactor), h * (0.25 + 0.15 * cloudFactor), Color.web("#CFD8DC"));
            cloud1.setArcWidth(25);
            cloud1.setArcHeight(25);
            cloud1.setTranslateY(h * 0.2);
            Rectangle cloud2 = new Rectangle(w * (0.26 + 0.12 * cloudFactor), h * (0.3 + 0.1 * cloudFactor), Color.web("#B0BEC5"));
            cloud2.setArcWidth(30);
            cloud2.setArcHeight(30);
            cloud2.setTranslateY(h * 0.5);
            layer.getChildren().addAll(cloud1, cloud2);
            TranslateTransition t1 = new TranslateTransition(Duration.millis(8000 - 3000 * cloudFactor), cloud1);
            t1.setFromX(-w * 0.3);
            t1.setToX(w * 0.6);
            t1.setCycleCount(Timeline.INDEFINITE);
            t1.play();
            TranslateTransition t2 = new TranslateTransition(Duration.millis(12000 - 5000 * cloudFactor), cloud2);
            t2.setFromX(w * 0.5);
            t2.setToX(-w * 0.5);
            t2.setCycleCount(Timeline.INDEFINITE);
            t2.play();
        } else if (c.contains("rain") || c.contains("drizzle")) {
            double factor = Math.max(0.1, Math.min(1.0, precipitationProbability));
            int drops = Math.max(20, (int)((w / 18) * factor));
            for (int i = 0; i < drops; i++) {
                Line drop = new Line(0, 0, 0, 12);
                drop.setStroke(Color.web("#90CAF9"));
                drop.setStrokeWidth(2);
                drop.setTranslateX(Math.random() * w);
                drop.setTranslateY(-Math.random() * h);
                layer.getChildren().add(drop);
                TranslateTransition tt = new TranslateTransition(Duration.millis(1000 + Math.random() * 600), drop);
                tt.setFromY(drop.getTranslateY());
                tt.setToY(h);
                tt.setCycleCount(Timeline.INDEFINITE);
                tt.play();
            }
        } else if (c.contains("snow")) {
            double factor = Math.max(0.1, Math.min(1.0, precipitationProbability));
            int flakes = Math.max(15, (int)((w / 28) * factor));
            for (int i = 0; i < flakes; i++) {
                Circle snow = new Circle(3, Color.web("#FFFFFF"));
                snow.setTranslateX(Math.random() * w);
                snow.setTranslateY(-Math.random() * h);
                layer.getChildren().add(snow);
                TranslateTransition tt = new TranslateTransition(Duration.millis(2000 + Math.random() * 1200), snow);
                tt.setFromY(snow.getTranslateY());
                tt.setToY(h);
                tt.setCycleCount(Timeline.INDEFINITE);
                tt.setAutoReverse(true);
                tt.play();
            }
        } else if (c.contains("thunder")) {
            Rectangle flash = new Rectangle(w, h, Color.web("#FFFF8D"));
            flash.setOpacity(0);
            layer.getChildren().add(flash);
            Timeline tl = new Timeline(
                new KeyFrame(Duration.millis(0), new KeyValue(flash.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(50), new KeyValue(flash.opacityProperty(), 0.7)),
                new KeyFrame(Duration.millis(150), new KeyValue(flash.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(300), new KeyValue(flash.opacityProperty(), 0.6)),
                new KeyFrame(Duration.millis(400), new KeyValue(flash.opacityProperty(), 0))
            );
            tl.setCycleCount(Timeline.INDEFINITE);
            tl.play();
        } else if (c.contains("mist") || c.contains("fog") || c.contains("haze")) {
            Rectangle fog = new Rectangle(w, h, Color.web("#ECEFF1", 0.3));
            layer.getChildren().add(fog);
            FadeTransition ft = new FadeTransition(Duration.millis(4000), fog);
            ft.setFromValue(0.2);
            ft.setToValue(0.5);
            ft.setCycleCount(Timeline.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();
        }
        if (windSpeed > 10) {
            for (Node n : layer.getChildren()) {
                TranslateTransition tt = new TranslateTransition(Duration.millis(2000), n);
                tt.setFromX(n.getTranslateX());
                tt.setToX(n.getTranslateX() + (windSpeed > 20 ? 30 : 15));
                tt.setCycleCount(Timeline.INDEFINITE);
                tt.setAutoReverse(true);
                tt.play();
            }
        }
    }

    @Override
    public void playWeatherScene(String condition, double windSpeed, double precipitationProbability, double cloudiness, Pane layer) {
        clearWeatherScene(layer);
        String c = condition == null ? "" : condition.toLowerCase();
        double w = layer.getWidth() > 0 ? layer.getWidth() : (layer.getPrefWidth() > 0 ? layer.getPrefWidth() : 600);
        double h = layer.getHeight() > 0 ? layer.getHeight() : (layer.getPrefHeight() > 0 ? layer.getPrefHeight() : 200);
        if (c.contains("clear")) {
            Circle sun = new Circle(Math.min(h, w) * 0.15, Color.web("#FFD54F"));
            sun.setTranslateX(w * 0.1);
            sun.setTranslateY(h * 0.4);
            layer.getChildren().add(sun);
            ScaleTransition st = new ScaleTransition(Duration.millis(2000), sun);
            st.setFromX(0.9);
            st.setFromY(0.9);
            st.setToX(1.1);
            st.setToY(1.1);
            st.setCycleCount(Timeline.INDEFINITE);
            st.setAutoReverse(true);
            st.play();
        } else if (c.contains("cloud") || c.contains("overcast")) {
            double cloudFactor = Math.max(0.1, Math.min(1.0, cloudiness / 100.0));
            Rectangle cloud1 = new Rectangle(w * (0.2 + 0.15 * cloudFactor), h * (0.25 + 0.15 * cloudFactor), Color.web("#CFD8DC"));
            cloud1.setArcWidth(25);
            cloud1.setArcHeight(25);
            cloud1.setTranslateY(h * 0.2);
            Rectangle cloud2 = new Rectangle(w * (0.26 + 0.12 * cloudFactor), h * (0.3 + 0.1 * cloudFactor), Color.web("#B0BEC5"));
            cloud2.setArcWidth(30);
            cloud2.setArcHeight(30);
            cloud2.setTranslateY(h * 0.5);
            layer.getChildren().addAll(cloud1, cloud2);
            TranslateTransition t1 = new TranslateTransition(Duration.millis(8000 - 3000 * cloudFactor), cloud1);
            t1.setFromX(-w * 0.3);
            t1.setToX(w * 0.6);
            t1.setCycleCount(Timeline.INDEFINITE);
            t1.play();
            TranslateTransition t2 = new TranslateTransition(Duration.millis(12000 - 5000 * cloudFactor), cloud2);
            t2.setFromX(w * 0.5);
            t2.setToX(-w * 0.5);
            t2.setCycleCount(Timeline.INDEFINITE);
            t2.play();
        } else if (c.contains("rain") || c.contains("drizzle")) {
            double factor = Math.max(0.1, Math.min(1.0, precipitationProbability));
            int drops = Math.max(20, (int)((w / 18) * factor));
            for (int i = 0; i < drops; i++) {
                Line drop = new Line(0, 0, 0, 12);
                drop.setStroke(Color.web("#90CAF9"));
                drop.setStrokeWidth(2);
                drop.setTranslateX(Math.random() * w);
                drop.setTranslateY(-Math.random() * h);
                layer.getChildren().add(drop);
                TranslateTransition tt = new TranslateTransition(Duration.millis(1000 + Math.random() * 600), drop);
                tt.setFromY(drop.getTranslateY());
                tt.setToY(h);
                tt.setCycleCount(Timeline.INDEFINITE);
                tt.play();
            }
        } else if (c.contains("snow")) {
            double factor = Math.max(0.1, Math.min(1.0, precipitationProbability));
            int flakes = Math.max(15, (int)((w / 28) * factor));
            for (int i = 0; i < flakes; i++) {
                Circle snow = new Circle(3, Color.web("#FFFFFF"));
                snow.setTranslateX(Math.random() * w);
                snow.setTranslateY(-Math.random() * h);
                layer.getChildren().add(snow);
                TranslateTransition tt = new TranslateTransition(Duration.millis(2000 + Math.random() * 1200), snow);
                tt.setFromY(snow.getTranslateY());
                tt.setToY(h);
                tt.setCycleCount(Timeline.INDEFINITE);
                tt.setAutoReverse(true);
                tt.play();
            }
        } else if (c.contains("thunder")) {
            Rectangle flash = new Rectangle(w, h, Color.web("#FFFF8D"));
            flash.setOpacity(0);
            layer.getChildren().add(flash);
            Timeline tl = new Timeline(
                new KeyFrame(Duration.millis(0), new KeyValue(flash.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(50), new KeyValue(flash.opacityProperty(), 0.7)),
                new KeyFrame(Duration.millis(150), new KeyValue(flash.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(300), new KeyValue(flash.opacityProperty(), 0.6)),
                new KeyFrame(Duration.millis(400), new KeyValue(flash.opacityProperty(), 0))
            );
            tl.setCycleCount(Timeline.INDEFINITE);
            tl.play();
        } else if (c.contains("mist") || c.contains("fog") || c.contains("haze")) {
            Rectangle fog = new Rectangle(w, h, Color.web("#ECEFF1", 0.3));
            layer.getChildren().add(fog);
            FadeTransition ft = new FadeTransition(Duration.millis(4000), fog);
            ft.setFromValue(0.2);
            ft.setToValue(0.5);
            ft.setCycleCount(Timeline.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();
        }
        if (windSpeed > 10) {
            for (Node n : layer.getChildren()) {
                TranslateTransition tt = new TranslateTransition(Duration.millis(2000), n);
                tt.setFromX(n.getTranslateX());
                tt.setToX(n.getTranslateX() + (windSpeed > 20 ? 30 : 15));
                tt.setCycleCount(Timeline.INDEFINITE);
                tt.setAutoReverse(true);
                tt.play();
            }
        }
    }

    @Override
    public void clearWeatherScene(Pane layer) {
        layer.getChildren().clear();
    }
}
