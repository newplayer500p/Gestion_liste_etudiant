package org.example.controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.utils.AppProperties;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;

    private String adminUser;
    private String adminPass;

    public void initialize() {
        adminUser = AppProperties.getAdminUser();
        adminPass = AppProperties.getAdminPass();

        if (adminUser == null || adminPass == null) {
            showAlert("Configuration manquante",
                    "Les identifiants d'administration ne sont pas configurés.\n" +
                            "Vérifie application.properties (admin.username / admin.password).");
            if (loginButton != null)
                loginButton.setDisable(true);
        }
    }

    @FXML
    private void handleLogin() {
        String u = usernameField.getText().trim();
        String pw = passwordField.getText().trim();

        String configuredUser = adminUser == null ? "" : adminUser;
        String configuredPass = adminPass == null ? "" : adminPass;

        if (u.equals(configuredUser) && pw.equals(configuredPass)) {
            try {
                Stage stage = (Stage) usernameField.getScene().getWindow();

                // Charger la nouvelle scène
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
                Parent newRoot = loader.load();
                Scene newScene = new Scene(newRoot);

                // Ajouter le CSS à la nouvelle scène
                newScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

                // Animation de transition
                Parent currentRoot = stage.getScene().getRoot();

                // Fade out de l'écran actuel
                FadeTransition fadeOut = new FadeTransition(Duration.millis(200), currentRoot);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);

                fadeOut.setOnFinished(event -> {
                    // Changer la scène
                    stage.setScene(newScene);
                    stage.setTitle("Dashboard - Administration");

                    // Fade in de la nouvelle scène
                    newRoot.setOpacity(0.0);
                    FadeTransition fadeIn = new FadeTransition(Duration.millis(300), newRoot);
                    fadeIn.setFromValue(0.0);
                    fadeIn.setToValue(1.0);
                    fadeIn.play();
                });

                fadeOut.play();

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Impossible d'ouvrir le dashboard");
            }
        } else {
            showAlert("Échec connexion", "Nom d'utilisateur ou mot de passe incorrect.");
        }
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}