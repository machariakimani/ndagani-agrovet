package com.ndaganiagrovet.pos.controller;

import com.ndaganiagrovet.pos.model.User;
import com.ndaganiagrovet.pos.security.SessionManager;
import com.ndaganiagrovet.pos.service.AuthService;
import com.ndaganiagrovet.pos.util.SceneNavigator;
import java.sql.SQLException;
import java.util.Optional;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;

/**
 * Controller for the JavaFX login screen.
 * Enforces credential verification and a 30-second lockout after 3 consecutive failed attempts.
 */
public class LoginController {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCKOUT_SECONDS = 30;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label statusLabel;

    private final AuthService authService = new AuthService();
    private int failedAttempts = 0;
    private boolean lockedOut = false;

    @FXML
    private void handleLogin() {
        if (lockedOut) {
            return;
        }

        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        try {
            Optional<User> authenticatedUser = authService.authenticate(username, password);
            if (authenticatedUser.isPresent()) {
                failedAttempts = 0;
                clearError();
                SessionManager.login(authenticatedUser.get());
                SceneNavigator.navigateTo("/fxml/main.fxml", "Ndagani Agrovet POS - Main");
            } else {
                handleFailedAttempt();
            }
        } catch (SQLException e) {
            showError("Database connection error: " + e.getMessage());
        }
    }

    private void handleFailedAttempt() {
        failedAttempts++;
        passwordField.clear();

        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            startLockout();
        } else {
            int remaining = MAX_FAILED_ATTEMPTS - failedAttempts;
            showError("Invalid username or password. " + remaining + " attempt(s) remaining before lockout.");
        }
    }

    private void startLockout() {
        lockedOut = true;
        loginButton.setDisable(true);
        showError("Too many failed login attempts. Login is disabled for " + LOCKOUT_SECONDS + " seconds.");

        PauseTransition pause = new PauseTransition(Duration.seconds(LOCKOUT_SECONDS));
        pause.setOnFinished(event -> {
            lockedOut = false;
            failedAttempts = 0;
            loginButton.setDisable(false);
            showError("Lockout ended. You may try logging in again.");
        });
        pause.play();
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }

    private void clearError() {
        statusLabel.setText("");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
    }
}
