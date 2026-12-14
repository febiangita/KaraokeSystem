package com.mycompany.karaokesystem;

import com.mycompany.karaokesystem.controller.DashboardController;
import com.mycompany.karaokesystem.controller.LoginController;
import com.mycompany.karaokesystem.model.KaraokeException;
import com.mycompany.karaokesystem.model.ManajemenKaraoke;
import com.mycompany.karaokesystem.view.AlertHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class KaraokeFXApp extends Application {

    private static final String LOGIN_FXML =
            "/fxml/LoginView.fxml";

    private static final String DASHBOARD_FXML =
            "/fxml/DashboardView.fxml";

    private static final int LEBAR_AWAL = 1100;
    private static final int TINGGI_AWAL = 700;

    private ManajemenKaraoke model;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        model = new ManajemenKaraoke();

        try {
            boolean dataTersedia = model.muatDataDariFile();

            if (!dataTersedia) {
                model.isiDataAwal();
                model.simpanDataKeFile();
            }

        } catch (IOException | ClassNotFoundException | KaraokeException ex) {
            AlertHelper.show(
                    null,
                    Alert.AlertType.ERROR,
                    "Gagal Memuat Data",
                    ex.getMessage()
            );

            Platform.exit();
            return;
        }

        primaryStage.setTitle("Karaoke Management System");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        primaryStage.setOnCloseRequest(event -> {
            try {
                model.simpanDataKeFile();

            } catch (IOException ex) {
                event.consume();

                AlertHelper.show(
                        primaryStage,
                        Alert.AlertType.ERROR,
                        "Gagal Menyimpan Data",
                        ex.getMessage()
                );
            }
        });

        showLogin();
        primaryStage.show();
    }

    private void showLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(LOGIN_FXML)
            );

            Parent root = loader.load();

            LoginController controller = loader.getController();

            controller.setModel(model);
            controller.setOnLoginSuccess(this::showDashboard);

            Scene scene = new Scene(
                    root,
                    LEBAR_AWAL,
                    TINGGI_AWAL
            );

            primaryStage.setTitle(
                    "Karaoke Management System - Login"
            );

            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();

        } catch (IOException | RuntimeException ex) {
            AlertHelper.show(
                    primaryStage,
                    Alert.AlertType.ERROR,
                    "Gagal Membuka Login",
                    ex.getMessage()
            );
        }
    }

    private void showDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(DASHBOARD_FXML)
            );

            Parent root = loader.load();

            DashboardController controller = loader.getController();

            controller.setModel(model);
            controller.setOnLogout(this::showLogin);

            Scene scene = new Scene(
                    root,
                    LEBAR_AWAL,
                    TINGGI_AWAL
            );

            scene.getAccelerators().put(
                    new KeyCodeCombination(
                            KeyCode.S,
                            KeyCombination.SHORTCUT_DOWN
                    ),
                    controller::handleSaveData
            );

            primaryStage.setTitle(
                    "Karaoke Management System - Dashboard"
            );

            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();

        } catch (IOException | RuntimeException ex) {
            AlertHelper.show(
                    primaryStage,
                    Alert.AlertType.ERROR,
                    "Gagal Membuka Dashboard",
                    ex.getMessage()
            );
        }
    }
}
