package vn.weatherflow.service.notification;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Optional;

@Slf4j
@Singleton
public class NotificationServiceImpl implements NotificationService {
    
    private boolean notificationsEnabled = true;
    
    @Inject
    public NotificationServiceImpl() {
        log.info("NotificationService initialized");
    }
    
    @Override
    public void showInfo(String title, String message) {
        log.info("Info notification: {} - {}", title, message);
        if (notificationsEnabled) {
            Platform.runLater(() -> showAlert(Alert.AlertType.INFORMATION, title, message));
        }
    }
    
    @Override
    public void showWarning(String title, String message) {
        log.warn("Warning notification: {} - {}", title, message);
        if (notificationsEnabled) {
            Platform.runLater(() -> showAlert(Alert.AlertType.WARNING, title, message));
        }
    }
    
    @Override
    public void showError(String title, String message) {
        log.error("Error notification: {} - {}", title, message);
        if (notificationsEnabled) {
            Platform.runLater(() -> showAlert(Alert.AlertType.ERROR, title, message));
        }
    }
    
    @Override
    public void showSuccess(String title, String message) {
        log.info("Success notification: {} - {}", title, message);
        if (notificationsEnabled) {
            Platform.runLater(() -> showAlert(Alert.AlertType.INFORMATION, title, message));
        }
    }
    
    @Override
    public boolean showConfirmation(String title, String message) {
        log.info("Confirmation dialog: {} - {}", title, message);
        
        if (!notificationsEnabled) {
            return true; // Default to yes if notifications are disabled
        }
        
        final Optional<ButtonType>[] result = new Optional[1];
        
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            result[0] = alert.showAndWait();
        });
        
        // Wait for result (this is a simplified implementation)
        // In a real app, you'd want to handle this asynchronously
        try {
            Thread.sleep(100); // Give JavaFX time to show the dialog
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return result[0] != null && result[0].get() == ButtonType.OK;
    }
    
    @Override
    public void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @Override
    public void setNotificationsEnabled(boolean enabled) {
        this.notificationsEnabled = enabled;
        log.info("Notifications {}", enabled ? "enabled" : "disabled");
    }
    
    @Override
    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }
}
