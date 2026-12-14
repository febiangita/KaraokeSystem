package com.mycompany.karaokesystem.view;

import javafx.scene.control.Alert;
import javafx.stage.Window;

public final class AlertHelper {

    private AlertHelper() {
    }

    public static void show(
            Window owner,
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);

        if (owner != null) {
            alert.initOwner(owner);
        }

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(
                message == null
                ? "Terjadi kesalahan."
                : message
        );

        alert.showAndWait();
    }
}
