package com.mycompany.karaokesystem.controller;

import com.mycompany.karaokesystem.model.ManajemenKaraoke;
import com.mycompany.karaokesystem.view.AlertHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Window;

public class LoginController {

    private static final String USERNAME_ADMIN = "admin";
    private static final String PASSWORD_ADMIN = "1234";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblStatus;

    private ManajemenKaraoke model;
    private Runnable onLoginSuccess;

    public void setModel(ManajemenKaraoke model) {
        this.model = model;
    }

    public void setOnLoginSuccess(Runnable callback) {
        this.onLoginSuccess = callback;
    }

    @FXML
    private void initialize() {
        lblStatus.setText("Masukkan akun petugas untuk melanjutkan.");
    }

    @FXML
    private void handleLogin() {
        if (model == null) {
            AlertHelper.show(owner(), Alert.AlertType.ERROR,
                    "Kesalahan Sistem", "Model aplikasi belum terhubung.");
            return;
        }

        String username = tfUsername.getText() == null
                ? "" : tfUsername.getText().trim();

        String password = pfPassword.getText() == null
                ? "" : pfPassword.getText();

        if (USERNAME_ADMIN.equalsIgnoreCase(username)
                && PASSWORD_ADMIN.equals(password)) {

            lblStatus.setText("Login berhasil.");

            if (onLoginSuccess != null) {
                onLoginSuccess.run();
            }

            return;
        }

        lblStatus.setText("Username atau password tidak sesuai.");

        AlertHelper.show(owner(), Alert.AlertType.WARNING,
                "Login Gagal", "Username atau password salah.");

        pfPassword.clear();
        pfPassword.requestFocus();
    }

    @FXML
    private void handleReset() {
        tfUsername.clear();
        pfPassword.clear();
        lblStatus.setText("Form login telah dibersihkan.");
        tfUsername.requestFocus();
    }

    private Window owner() {
        return tfUsername == null || tfUsername.getScene() == null
                ? null : tfUsername.getScene().getWindow();
    }
}
