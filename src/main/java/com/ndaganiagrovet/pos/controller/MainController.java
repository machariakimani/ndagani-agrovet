package com.ndaganiagrovet.pos.controller;

import com.ndaganiagrovet.pos.model.User;
import com.ndaganiagrovet.pos.security.SessionManager;
import com.ndaganiagrovet.pos.util.SceneNavigator;
import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;

/**
 * Controller for the main role-aware application shell.
 * Configures menu visibility and access permissions based on the authenticated user's role.
 */
public class MainController {

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private Menu salesMenu;

    @FXML
    private Menu inventoryMenu;

    @FXML
    private Menu syncMenu;

    @FXML
    private Menu adminMenu;

    @FXML
    private MenuItem posMenuItem;

    @FXML
    private MenuItem stockMenuItem;

    @FXML
    private MenuItem syncMenuItem;

    @FXML
    private MenuItem backOfficeMenuItem;

    @FXML
    private MenuItem adminSettingsMenuItem;

    @FXML
    private Label userInfoLabel;

    @FXML
    private Label roleInfoLabel;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label permissionsSummaryLabel;

    @FXML
    private Label actionStatusLabel;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            Platform.runLater(() -> SceneNavigator.navigateTo("/fxml/login.fxml", "Ndagani Agrovet POS - Login"));
            return;
        }

        userInfoLabel.setText("User: " + currentUser.getUsername());
        roleInfoLabel.setText("Role: " + currentUser.getRole().name());
        welcomeLabel.setText("Welcome, " + currentUser.getUsername());

        applyRolePermissions();
        if (SessionManager.canSell()) {
            loadPosView();
        }
    }

    private void applyRolePermissions() {
        boolean canSell = SessionManager.canSell();
        boolean canViewStock = SessionManager.canViewStock();
        boolean canSync = SessionManager.canSyncHeadOffice();
        boolean canBackOffice = SessionManager.canOpenBackOffice();
        boolean canAdmin = SessionManager.canManageAdmin();

        salesMenu.setVisible(canSell);
        posMenuItem.setDisable(!canSell);

        inventoryMenu.setVisible(canViewStock);
        stockMenuItem.setDisable(!canViewStock);

        syncMenu.setVisible(canSync);
        syncMenuItem.setDisable(!canSync);

        adminMenu.setVisible(canBackOffice || canAdmin);
        backOfficeMenuItem.setVisible(canBackOffice);
        backOfficeMenuItem.setDisable(!canBackOffice);
        adminSettingsMenuItem.setVisible(canAdmin);
        adminSettingsMenuItem.setDisable(!canAdmin);

        StringBuilder summary = new StringBuilder("Authorized modules for your role: Point of Sale");
        if (canViewStock) {
            summary.append(", Stock Levels");
        }
        if (canSync) {
            summary.append(", Head Office Sync");
        }
        if (canBackOffice) {
            summary.append(", Back-Office");
        }
        if (canAdmin) {
            summary.append(", Admin Functions");
        }
        summary.append(".");
        permissionsSummaryLabel.setText(summary.toString());
        actionStatusLabel.setText("Select an authorized menu item above to continue.");
    }

    @FXML
    private void handleOpenPos() {
        if (!SessionManager.canSell()) {
            actionStatusLabel.setText("Access denied: You do not have permission to access Point of Sale.");
            return;
        }
        loadPosView();
    }

    private void loadPosView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/pos.fxml"));
            Parent posRoot = loader.load();
            mainBorderPane.setCenter(posRoot);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to load Point of Sale screen: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleViewStock() {
        if (!SessionManager.canViewStock()) {
            actionStatusLabel.setText("Access denied: Stock levels are restricted to Supervisors and Admins.");
            return;
        }
        actionStatusLabel.setText("Stock Levels view will be available once Inventory/Back-Office is implemented.");
    }

    @FXML
    private void handleSyncHeadOffice() {
        if (!SessionManager.canSyncHeadOffice()) {
            actionStatusLabel.setText("Access denied: Head Office synchronization is restricted to Supervisors and Admins.");
            return;
        }
        actionStatusLabel.setText("Head Office RMI synchronization will be implemented in Task Six.");
    }

    @FXML
    private void handleOpenBackOffice() {
        if (!SessionManager.canOpenBackOffice()) {
            actionStatusLabel.setText("Access denied: Back-Office access is restricted to Supervisors and Admins.");
            return;
        }
        actionStatusLabel.setText("Swing Back-Office application will be implemented in Task Five.");
    }

    @FXML
    private void handleAdminFunctions() {
        if (!SessionManager.canManageAdmin()) {
            actionStatusLabel.setText("Access denied: Administrative functions are restricted to Admins.");
            return;
        }
        actionStatusLabel.setText("Administrative management functions are authorized for your ADMIN account.");
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneNavigator.navigateTo("/fxml/login.fxml", "Ndagani Agrovet POS - Login");
    }

    @FXML
    private void handleExit() {
        SessionManager.logout();
        Platform.exit();
    }
}
