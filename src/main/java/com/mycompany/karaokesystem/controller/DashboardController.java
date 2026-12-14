package com.mycompany.karaokesystem.controller;

import com.mycompany.karaokesystem.model.KaraokeException;
import com.mycompany.karaokesystem.model.ManajemenKaraoke;
import com.mycompany.karaokesystem.model.Pelanggan;
import com.mycompany.karaokesystem.model.RoomFamily;
import com.mycompany.karaokesystem.model.RoomKaraoke;
import com.mycompany.karaokesystem.model.RoomVIP;
import com.mycompany.karaokesystem.model.TransaksiPemesanan;
import com.mycompany.karaokesystem.view.AlertHelper;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public class DashboardController {

    private static final String FXML_PELANGGAN =
            "/com/mycompany/karaokesystem/form-pelanggan.fxml";

    private static final String WARNA_UTAMA = "#243B64";
    private static final String WARNA_LATAR = "#F4F6FA";

    @FXML
    private BorderPane dashboardRoot;

    private ManajemenKaraoke model;
    private Runnable onLogout;

    public void setModel(ManajemenKaraoke model) {
        if (model == null) {
            throw new IllegalArgumentException("Model tidak boleh null.");
        }

        this.model = model;
        showDashboard();
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    @FXML
    private void initialize() {
        dashboardRoot.setStyle(
                "-fx-background-color: " + WARNA_LATAR + ";"
        );
    }

    @FXML
    private void handleDashboard() {
        showDashboard();
    }

    @FXML
    private void handleRooms() {
        showRooms();
    }

    @FXML
    private void handleCustomers() {
        showCustomers();
    }

    @FXML
    private void handleBookings() {
        showBookings();
    }

    @FXML
    public void handleSaveData() {
        if (model == null) {
            showMessage(
                    Alert.AlertType.ERROR,
                    "Model Belum Siap",
                    "Data aplikasi belum terhubung."
            );
            return;
        }

        try {
            model.simpanDataKeFile();

            showMessage(
                    Alert.AlertType.INFORMATION,
                    "Data Tersimpan",
                    "Data karaoke berhasil disimpan."
            );

        } catch (IOException ex) {
            showMessage(
                    Alert.AlertType.ERROR,
                    "Gagal Menyimpan",
                    ex.getMessage()
            );
        }
    }

    @FXML
    private void handleLogout() {
        if (onLogout != null) {
            onLogout.run();
        }
    }

    private void showDashboard() {
        requireModel();

        Label title = heading("Dashboard");

        Label welcome = new Label(
                "Selamat datang di Manajemen Karaoke System!"
        );

        HBox statistics = new HBox(
                20,
                createCard(
                        "TOTAL ROOM",
                        String.valueOf(model.getJumlahRoom())
                ),
                createCard(
                        "TOTAL PELANGGAN",
                        String.valueOf(model.getJumlahPelanggan())
                )
        );

        statistics.setAlignment(Pos.CENTER_LEFT);

        Label summaryTitle = heading("Ringkasan Sistem");

        TextArea summary = new TextArea(
                "Aplikasi Karaoke Management System\n\n"
                + "Fitur yang tersedia:\n"
                + "Pengelolaan room karaoke\n"
                + "Pengelolaan data pelanggan\n"
                + "Transaksi pemesanan room\n"
                + "Perhitungan biaya pemesanan\n"
                + "Pencatatan aktivitas dan penyimpanan data\n\n"
                + "Jumlah room: " + model.getJumlahRoom()
                + "\nJumlah pelanggan: "
                + model.getJumlahPelanggan()
        );

        summary.setEditable(false);
        summary.setWrapText(true);
        summary.setPrefRowCount(9);

        VBox content = new VBox(
                22,
                title,
                welcome,
                statistics,
                summaryTitle,
                summary
        );

        content.setPadding(new Insets(35));
        dashboardRoot.setCenter(content);
    }

    private void showRooms() {
        requireModel();

        Label title = heading("Data Room Karaoke");

        TextField search = new TextField();
        search.setPromptText("Cari nama atau tipe room...");

        ListView<String> roomList = new ListView<>();

        Runnable refresh = () -> {
            String keyword = search.getText() == null
                    ? ""
                    : search.getText().trim().toLowerCase(Locale.ROOT);

            roomList.getItems().clear();

            for (RoomKaraoke room : model.getDaftarRoom()) {

                String type = getRoomType(room);

                String row = room.getNamaRoom()
                        + " | Tipe: " + type
                        + " | Kapasitas: " + room.getKapasitas()
                        + " orang"
                        + " | Harga: Rp"
                        + String.format(
                                Locale.US,
                                "%.0f",
                                room.getHargaPerJam()
                        );

                if (row.toLowerCase(Locale.ROOT).contains(keyword)) {
                    roomList.getItems().add(row);
                }
            }
        };

        refresh.run();

        search.textProperty().addListener(
                (observable, oldValue, newValue) -> refresh.run()
        );

        search.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                search.clear();
            }
        });

        roomList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2
                    && roomList.getSelectionModel().getSelectedItem() != null) {

                showMessage(
                        Alert.AlertType.INFORMATION,
                        "Detail Room",
                        roomList.getSelectionModel().getSelectedItem()
                );
            }
        });

        VBox content = new VBox(20, title, search, roomList);

        content.setPadding(new Insets(35));
        VBox.setVgrow(roomList, Priority.ALWAYS);

        dashboardRoot.setCenter(content);
    }

    private void showCustomers() {
        requireModel();

        try {
            URL location = getClass().getResource(FXML_PELANGGAN);

            if (location == null) {
                throw new IOException(
                        "File form-pelanggan.fxml tidak ditemukan."
                );
            }

            FXMLLoader loader = new FXMLLoader(location);

            Parent page = loader.load();

            PelangganController controller = loader.getController();

            controller.setModel(model);

            dashboardRoot.setCenter(page);

        } catch (IOException | RuntimeException ex) {
            showMessage(
                    Alert.AlertType.ERROR,
                    "Gagal Membuka Data Pelanggan",
                    ex.getMessage()
            );
        }
    }

    private void showBookings() {
        requireModel();

        Label title = heading("Form Pemesanan Room");

        ComboBox<String> customerChoice = new ComboBox<>();

        customerChoice.setPromptText("Pilih pelanggan");
        customerChoice.setPrefWidth(350);

        for (Pelanggan pelanggan : model.getDaftarPelanggan()) {
            customerChoice.getItems().add(
                    pelanggan.getIdPelanggan()
                    + " - "
                    + pelanggan.getNama()
            );
        }

        ComboBox<String> roomChoice = new ComboBox<>();

        roomChoice.setPromptText("Pilih room");
        roomChoice.setPrefWidth(350);

        for (RoomKaraoke room : model.getDaftarRoom()) {
            roomChoice.getItems().add(room.getNamaRoom());
        }

        TextField durationField = new TextField();

        durationField.setPromptText(
                "Masukkan durasi dalam jam"
        );

        durationField.setMaxWidth(350);

        Button submit = createButton("PROSES PEMESANAN");

        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);

        form.add(new Label("Pilih Pelanggan"), 0, 0);
        form.add(customerChoice, 1, 0);

        form.add(new Label("Pilih Room"), 0, 1);
        form.add(roomChoice, 1, 1);

        form.add(new Label("Durasi (Jam)"), 0, 2);
        form.add(durationField, 1, 2);

        form.add(submit, 1, 3);

        submit.setOnAction(event ->
                processBooking(
                        customerChoice,
                        roomChoice,
                        durationField
                )
        );

        VBox content = new VBox(20, title, form);

        content.setPadding(new Insets(35));

        dashboardRoot.setCenter(content);
    }

    private void processBooking(
            ComboBox<String> customerChoice,
            ComboBox<String> roomChoice,
            TextField durationField
    ) {

        String selectedCustomer = customerChoice.getValue();
        String selectedRoom = roomChoice.getValue();

        String durationText = durationField.getText() == null
                ? ""
                : durationField.getText().trim();

        if (selectedCustomer == null
                || selectedRoom == null
                || durationText.isEmpty()) {

            showMessage(
                    Alert.AlertType.WARNING,
                    "Data Belum Lengkap",
                    "Pilih pelanggan, room, dan durasi pemesanan."
            );

            return;
        }

        try {
            int hours = Integer.parseInt(durationText);

            if (hours <= 0) {
                throw new IllegalArgumentException(
                        "Durasi harus lebih dari 0 jam."
                );
            }

            String customerId = selectedCustomer.split(" - ", 2)[0];

            Pelanggan customer = model.cariPelanggan(customerId);

            RoomKaraoke room = model.cariRoom(selectedRoom);

            TransaksiPemesanan transaction =
                    new TransaksiPemesanan(
                            customer,
                            room,
                            hours
                    );

            double total = transaction.hitungTotalBiaya();

            model.catatAktivitas(
                    "TRANSAKSI BERHASIL"
                    + " | ID Pelanggan: " + customerId
                    + " | Nama: " + customer.getNama()
                    + " | Room: " + selectedRoom
                    + " | Durasi: " + hours + " jam"
                    + " | Total Bayar: Rp" + total
            );

            model.simpanDataKeFile();

            showMessage(
                    Alert.AlertType.INFORMATION,
                    "Transaksi Berhasil",
                    "Nama: " + customer.getNama()
                    + "\nRoom: " + selectedRoom
                    + "\nDurasi: " + hours + " jam"
                    + "\nTotal Bayar: Rp"
                    + String.format(Locale.US, "%.0f", total)
            );

            durationField.clear();
            customerChoice.setValue(null);
            roomChoice.setValue(null);

        } catch (NumberFormatException ex) {
            showMessage(
                    Alert.AlertType.WARNING,
                    "Format Durasi Salah",
                    "Durasi harus berupa angka bulat."
            );

        } catch (IllegalArgumentException | KaraokeException ex) {
            showMessage(
                    Alert.AlertType.WARNING,
                    "Pemesanan Tidak Valid",
                    ex.getMessage()
            );

        } catch (IOException ex) {
            showMessage(
                    Alert.AlertType.ERROR,
                    "Gagal Menyimpan Transaksi",
                    ex.getMessage()
            );
        }
    }

    private VBox createCard(String name, String value) {
        Label title = new Label(name);

        title.setStyle(
                "-fx-font-size:14px;"
                + "-fx-text-fill:#64748B;"
        );

        Label number = new Label(value);

        number.setStyle(
                "-fx-font-size:32px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:" + WARNA_UTAMA + ";"
        );

        VBox card = new VBox(15, title, number);

        card.setPadding(new Insets(25));
        card.setPrefSize(220, 130);

        card.setStyle(
                "-fx-background-color:white;"
                + "-fx-background-radius:12;"
        );

        return card;
    }

    private Label heading(String text) {
        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size:26px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:" + WARNA_UTAMA + ";"
        );

        return label;
    }

    private Button createButton(String text) {
        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle(buttonStyle(false));

        button.setOnMouseEntered(
                event -> button.setStyle(buttonStyle(true))
        );

        button.setOnMouseExited(
                event -> button.setStyle(buttonStyle(false))
        );

        return button;
    }

    private String buttonStyle(boolean hover) {
        return "-fx-background-color:"
                + (hover ? "#426FC2" : "#3157A4")
                + ";-fx-text-fill:white;"
                + "-fx-font-size:14px;"
                + "-fx-padding:13 16 13 16;"
                + "-fx-background-radius:8;";
    }

    private String getRoomType(RoomKaraoke room) {
        if (room instanceof RoomVIP) {
            return "VIP";
        }

        if (room instanceof RoomFamily) {
            return "Family";
        }

        return "Regular";
    }

    private void requireModel() {
        if (model == null) {
            throw new IllegalStateException(
                    "Model belum dihubungkan ke dashboard."
            );
        }
    }

    private void showMessage(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Window owner = dashboardRoot == null
                || dashboardRoot.getScene() == null
                ? null
                : dashboardRoot.getScene().getWindow();

        AlertHelper.show(owner, type, title, message);
    }
}
