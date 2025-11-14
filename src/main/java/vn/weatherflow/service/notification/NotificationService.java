package vn.weatherflow.service.notification;

import javafx.scene.control.Alert;

public interface NotificationService {
    
    /**
     * Show information notification
     */
    void showInfo(String title, String message);
    
    /**
     * Show warning notification
     */
    void showWarning(String title, String message);
    
    /**
     * Show error notification
     */
    void showError(String title, String message);
    
    /**
     * Show success notification
     */
    void showSuccess(String title, String message);
    
    /**
     * Show confirmation dialog
     */
    boolean showConfirmation(String title, String message);
    
    /**
     * Show custom alert
     */
    void showAlert(Alert.AlertType type, String title, String message);
    
    /**
     * Enable/disable notifications
     */
    void setNotificationsEnabled(boolean enabled);
    
    /**
     * Check if notifications are enabled
     */
    boolean isNotificationsEnabled();
}
