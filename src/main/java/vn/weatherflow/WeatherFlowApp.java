package vn.weatherflow;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import com.google.inject.Guice;
import com.google.inject.Injector;
import vn.weatherflow.core.di.WeatherFlowModule;
import vn.weatherflow.presentation.views.MainView;
import vn.weatherflow.core.config.AppConfig;
import vn.weatherflow.core.theme.ThemeManager;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WeatherFlowApp extends Application {
    
    private Injector injector;
    private ThemeManager themeManager;
    
    @Override
    public void init() {
        log.info("Initializing WeatherFlow Application...");
        try {
            // Initialize configuration
            AppConfig.initialize();
            
            // Initialize dependency injection
            injector = Guice.createInjector(new WeatherFlowModule());
            
            // Initialize theme manager
            themeManager = injector.getInstance(ThemeManager.class);
            
            log.info("Application initialization completed successfully");
        } catch (Exception e) {
            log.error("Failed to initialize application", e);
            throw new RuntimeException("Application initialization failed", e);
        }
    }
    
    @Override
    public void start(Stage primaryStage) {
        log.info("Starting WeatherFlow Application...");
        
        try {
            // Configure primary stage
            primaryStage.setTitle("WeatherFlow - Beautiful Weather App");
            primaryStage.initStyle(StageStyle.DECORATED);
            primaryStage.setMinWidth(1200);
            primaryStage.setMinHeight(800);
            
            // Create main view
            MainView mainView = injector.getInstance(MainView.class);
            StackPane root = mainView.getView();
            
            // Create and configure scene
            Scene scene = new Scene(root, 1400, 900);
            themeManager.applyTheme(scene);
            
            // Configure stage
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            
            // Setup close handler
            primaryStage.setOnCloseRequest(event -> {
                log.info("Application shutdown requested");
                shutdown();
            });
            
            // Show the application
            primaryStage.show();
            
            log.info("WeatherFlow Application started successfully");
            
        } catch (Exception e) {
            e.printStackTrace(); // 👈 In stacktrace thật ra console
            log.error("Failed to start application", e);
            showErrorAndExit("Failed to start WeatherFlow", e.toString());
        }
    }
    
    @Override
    public void stop() {
        log.info("Application stop method called");
    }
    
    private void shutdown() {
        log.info("Shutting down WeatherFlow Application...");
        try {
            // Cleanup resources
            if (injector != null) {
                // Perform any necessary cleanup through DI container
            }
            
            // Exit JavaFX Platform
            Platform.exit();

            
        } catch (Exception e) {
            log.error("Error during shutdown", e);
        }
    }
    
    private void showErrorAndExit(String title, String message) {
        new Exception().printStackTrace();
        Platform.exit();
//        Platform.runLater(() -> {
//            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
//                javafx.scene.control.Alert.AlertType.ERROR
//            );
//            alert.setTitle(title);
//            alert.setHeaderText(null);
//            alert.setContentText(message);
//            alert.showAndWait();
//            Platform.exit();
//        });
    }
    
    public static void main(String[] args) {
        log.info("Launching WeatherFlow Application...");
        
        // Set system properties for better performance
        System.setProperty("prism.order", "d3d,sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("javafx.animation.pulse", "60");
        
        // Launch the application
        launch(args);
    }
}
