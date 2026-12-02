package com.mycompany.karaokesystem;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.ArrayList;

public class KaraokeFXApp extends Application {

    private ManajemenKaraoke manajemen;
    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private BorderPane dashboardRoot;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        manajemen = new ManajemenKaraoke();

        if (!manajemen.muatDataDariFile()) {
            try {
                manajemen.isiDataAwal();
                manajemen.simpanDataKeFile();
            } catch (KaraokeException e) {
                tampilkanPesan("Error", e.getMessage());
            }
        }

        sceneLogin = new Scene(buatLogin(), 1100, 700);

        stage.setTitle("Karaoke Management System");
        stage.setScene(sceneLogin);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.centerOnScreen();
        stage.setOnCloseRequest(e -> manajemen.simpanDataKeFile());
        stage.show();
    }

    private VBox buatLogin() {
        Label judul = new Label("KARAOKE SYSTEM");
        judul.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        Label subjudul = new Label("Silakan masuk untuk mengelola karaoke");

        TextField username = new TextField();
        username.setPromptText("Masukkan username");

        PasswordField password = new PasswordField();
        password.setPromptText("Masukkan password");

        Button masuk = buatTombol("MASUK");
        Button reset = buatTombol("RESET");

        masuk.setOnAction(e -> prosesLogin(username, password));
        password.setOnAction(e -> prosesLogin(username, password));

        reset.setOnAction(e -> {
            username.clear();
            password.clear();
            username.requestFocus();
        });

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(14);

        form.add(new Label("Username"), 0, 0);
        form.add(username, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(password, 1, 1);

        HBox tombolLogin = new HBox(12, masuk, reset);
        tombolLogin.setAlignment(Pos.CENTER_RIGHT);
        form.add(tombolLogin, 1, 2);

        Label petunjuk = new Label("Akun demo: admin | Password: 1234");

        VBox kartu = new VBox(18, judul, subjudul, form, petunjuk);
        kartu.setPadding(new Insets(35));
        kartu.setMaxWidth(470);
        kartu.setStyle("-fx-background-color:white;-fx-background-radius:14;");

        VBox halaman = new VBox(kartu);
        halaman.setAlignment(Pos.CENTER);
        halaman.setPadding(new Insets(30));
        halaman.setStyle("-fx-background-color:#F4F6FA;");

        return halaman;
    }

    private void prosesLogin(TextField username, PasswordField password) {
        if (username.getText().trim().equalsIgnoreCase("admin")
                && password.getText().equals("1234")) {

            sceneDashboard = new Scene(buatDashboardUtama(), 1100, 700);
            stage.setTitle("Karaoke Management System - Dashboard");
            stage.setScene(sceneDashboard);
            stage.centerOnScreen();

        } else {
            tampilkanPesan("Login Gagal", "Username atau password salah.");
            password.clear();
            password.requestFocus();
        }
    }

    private BorderPane buatDashboardUtama() {
        dashboardRoot = new BorderPane();
        dashboardRoot.setStyle("-fx-background-color:#F4F6FA;");
        dashboardRoot.setTop(buatHeader());
        dashboardRoot.setLeft(buatSidebar());
        dashboardRoot.setCenter(halamanDashboard());

        return dashboardRoot;
    }

    private HBox buatHeader() {
        Label judul = new Label("KARAOKE MANAGEMENT SYSTEM");
        judul.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:white;");

        Label admin = new Label("Login sebagai: Admin");
        admin.setStyle("-fx-text-fill:white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(15, judul, spacer, admin);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 25, 18, 25));
        header.setStyle("-fx-background-color:#243B64;");

        return header;
    }

    private VBox buatSidebar() {
        Label logo = new Label("KARAOKE\nSYSTEM");
        logo.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:white;");

        Button home = buatTombol("Dashboard");
        Button room = buatTombol("Data Room");
        Button pelanggan = buatTombol("Data Pelanggan");
        Button pemesanan = buatTombol("Pemesanan");
        Button logout = buatTombol("Logout");

        home.setOnAction(e -> dashboardRoot.setCenter(halamanDashboard()));
        room.setOnAction(e -> dashboardRoot.setCenter(halamanRoom()));
        pelanggan.setOnAction(e -> dashboardRoot.setCenter(halamanPelanggan()));
        pemesanan.setOnAction(e -> dashboardRoot.setCenter(halamanPemesanan()));

        logout.setOnAction(e -> {
            stage.setTitle("Karaoke Management System");
            stage.setScene(sceneLogin);
            stage.centerOnScreen();
        });

        VBox sidebar = new VBox(22, logo, home, room, pelanggan, pemesanan, logout);
        sidebar.setPadding(new Insets(30, 20, 20, 20));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color:#243B64;");

        return sidebar;
    }

    private Button buatTombol(String teks) {
        Button tombol = new Button(teks);
        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.setStyle(gayaTombol(false));

        tombol.setOnMouseEntered(e -> tombol.setStyle(gayaTombol(true)));
        tombol.setOnMouseExited(e -> tombol.setStyle(gayaTombol(false)));

        return tombol;
    }

    private String gayaTombol(boolean hover) {
        return "-fx-background-color:"
                + (hover ? "#426FC2" : "#3157A4")
                + ";-fx-text-fill:white;-fx-font-size:14px;"
                + "-fx-padding:13 16 13 16;-fx-background-radius:8;";
    }

    private VBox halamanDashboard() {
        Label judul = new Label("Dashboard");
        judul.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        Label sambutan = new Label("Selamat datang di Manajemen Karaoke!");

        VBox cardRoom = buatCard("TOTAL ROOM",
                String.valueOf(manajemen.getJumlahRoom()));

        VBox cardPelanggan = buatCard("TOTAL PELANGGAN",
                String.valueOf(manajemen.getDaftarPelanggan().size()));

        HBox statistik = new HBox(20, cardRoom, cardPelanggan);

        Label informasi = new Label("Ringkasan Sistem");
        informasi.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        TextArea ringkasan = new TextArea(
                "Aplikasi Karaoke Management System\n\n"
                + "Fitur yang tersedia:\n"
                + "Pengelolaan room karaoke\n"
                + "Pengelolaan data pelanggan\n"
                + "Transaksi pemesanan room\n"
                + "Perhitungan biaya pemesanan\n"
                + "Pencatatan aktivitas dan penyimpanan data\n\n"
                + "Jumlah room: " + manajemen.getJumlahRoom()
                + "\nJumlah pelanggan: " + manajemen.getDaftarPelanggan().size()
        );

        ringkasan.setEditable(false);
        ringkasan.setWrapText(true);
        ringkasan.setPrefRowCount(6);

        VBox content = new VBox(22, judul, sambutan, statistik, informasi, ringkasan);
        content.setPadding(new Insets(35));

        return content;
    }

    private VBox buatCard(String nama, String jumlah) {
        Label labelNama = new Label(nama);
        labelNama.setStyle("-fx-font-size:14px;-fx-text-fill:#64748B;");

        Label labelJumlah = new Label(jumlah);
        labelJumlah.setStyle("-fx-font-size:32px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        VBox card = new VBox(15, labelNama, labelJumlah);
        card.setPadding(new Insets(25));
        card.setPrefSize(220, 130);
        card.setStyle("-fx-background-color:white;-fx-background-radius:12;");

        return card;
    }

    private VBox halamanRoom() {
        Label judul = new Label("Data Room Karaoke");
        judul.setStyle("-fx-font-size:26px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        TextField cari = new TextField();
        cari.setPromptText("Cari nama atau tipe room...");

        ListView<String> daftar = new ListView<>();
        ArrayList<RoomKaraoke> semuaRoom = manajemen.getDaftarRoom();

        Runnable refresh = () -> {
            String kataKunci = cari.getText().trim().toLowerCase();
            daftar.getItems().clear();

            for (RoomKaraoke room : semuaRoom) {
                String tipe = room instanceof RoomVIP ? "VIP"
                        : room instanceof RoomFamily ? "Family" : "Regular";

                String data = room.getNamaRoom()
                        + " | Tipe: " + tipe
                        + " | Kapasitas: " + room.getKapasitas()
                        + " orang | Harga: Rp"
                        + String.format("%.0f", room.getHargaPerJam());

                if (data.toLowerCase().contains(kataKunci)) {
                    daftar.getItems().add(data);
                }
            }
        };

        refresh.run();

        cari.setOnKeyReleased(e -> refresh.run());

        cari.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cari.clear();
                refresh.run();
            }
        });

        daftar.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2
                    && daftar.getSelectionModel().getSelectedItem() != null) {
                tampilkanPesan("Detail Room",
                        daftar.getSelectionModel().getSelectedItem());
            }
        });

        VBox content = new VBox(20, judul, cari, daftar);
        content.setPadding(new Insets(35));

        return content;
    }

    private VBox halamanPelanggan() {
        Label judul = new Label("Data Pelanggan");
        judul.setStyle("-fx-font-size:26px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        TextField cari = new TextField();
        cari.setPromptText("Cari ID atau nama pelanggan...");

        ListView<String> daftar = new ListView<>();
        ArrayList<Pelanggan> semuaPelanggan = manajemen.getDaftarPelanggan();

        Runnable refresh = () -> {
            String kataKunci = cari.getText().trim().toLowerCase();
            daftar.getItems().clear();

            for (Pelanggan pelanggan : semuaPelanggan) {
                String data = pelanggan.getIdPelanggan()
                        + " | " + pelanggan.getNama();

                if (data.toLowerCase().contains(kataKunci)) {
                    daftar.getItems().add(data);
                }
            }
        };

        refresh.run();

        cari.setOnKeyReleased(e -> refresh.run());

        cari.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cari.clear();
                refresh.run();
            }
        });

        daftar.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2
                    && daftar.getSelectionModel().getSelectedItem() != null) {
                tampilkanPesan("Detail Pelanggan",
                        daftar.getSelectionModel().getSelectedItem());
            }
        });

        VBox content = new VBox(20, judul, cari, daftar);
        content.setPadding(new Insets(35));

        return content;
    }

    private VBox halamanPemesanan() {
        Label judul = new Label("Form Pemesanan Room");
        judul.setStyle("-fx-font-size:26px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        ComboBox<String> pilihanPelanggan = new ComboBox<>();
        pilihanPelanggan.setPromptText("Pilih pelanggan");
        pilihanPelanggan.setPrefWidth(350);

        for (Pelanggan pelanggan : manajemen.getDaftarPelanggan()) {
            pilihanPelanggan.getItems().add(pelanggan.getIdPelanggan());
        }

        ComboBox<String> pilihanRoom = new ComboBox<>();
        pilihanRoom.setPromptText("Pilih room");
        pilihanRoom.setPrefWidth(350);

        for (RoomKaraoke room : manajemen.getDaftarRoom()) {
            pilihanRoom.getItems().add(room.getNamaRoom());
        }

        TextField durasi = new TextField();
        durasi.setPromptText("Masukkan durasi dalam jam");
        durasi.setMaxWidth(350);

        Button tombolPesan = buatTombol("PROSES PEMESANAN");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);

        form.add(new Label("Pilih Pelanggan"), 0, 0);
        form.add(pilihanPelanggan, 1, 0);
        form.add(new Label("Pilih Room"), 0, 1);
        form.add(pilihanRoom, 1, 1);
        form.add(new Label("Durasi (Jam)"), 0, 2);
        form.add(durasi, 1, 2);
        form.add(tombolPesan, 1, 3);

        tombolPesan.setOnAction(e -> {
            try {
                String id = pilihanPelanggan.getValue();
                String namaRoom = pilihanRoom.getValue();

                if (id == null || namaRoom == null
                        || durasi.getText().trim().isEmpty()) {
                    tampilkanPesan("Peringatan",
                            "Semua data pemesanan harus diisi.");
                    return;
                }

                int jam = Integer.parseInt(durasi.getText().trim());

                if (jam <= 0) {
                    tampilkanPesan("Peringatan",
                            "Durasi harus lebih dari 0 jam.");
                    return;
                }

                Pelanggan pelanggan = manajemen.cariPelanggan(id);
                RoomKaraoke room = manajemen.cariRoom(namaRoom);

                TransaksiPemesanan transaksi =
                        new TransaksiPemesanan(pelanggan, room, jam);

                transaksi.prosesTransaksi();

                double total = room.getHargaPerJam() * jam;

                manajemen.catatAktivitas(
                        "TRANSAKSI BERHASIL"
                        + " | ID Pelanggan: " + pelanggan.getIdPelanggan()
                        + " | Nama: " + pelanggan.getNama()
                        + " | Room: " + namaRoom
                        + " | Durasi: " + jam + " jam"
                        + " | Total Bayar: Rp" + total
                );

                tampilkanDetailPemesanan(pelanggan, room, jam, total);

                durasi.clear();
                pilihanPelanggan.setValue(null);
                pilihanRoom.setValue(null);

            } catch (NumberFormatException ex) {
                tampilkanPesan("Peringatan", "Durasi harus berupa angka.");
            } catch (KaraokeException ex) {
                tampilkanPesan("Error", ex.getMessage());
            }
        });

        VBox content = new VBox(20, judul, form);
        content.setPadding(new Insets(35));

        return content;
    }

    private void tampilkanDetailPemesanan(
            Pelanggan pelanggan,
            RoomKaraoke room,
            int jam,
            double total) {

        Stage popup = new Stage();
        popup.initOwner(stage);
        popup.setTitle("Detail Pemesanan");

        Label judul = new Label("TRANSAKSI BERHASIL!");
        judul.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#243B64;");

        Label detail = new Label(
                "ID Pelanggan : " + pelanggan.getIdPelanggan()
                + "\nNama         : " + pelanggan.getNama()
                + "\nNama Room    : " + room.getNamaRoom()
                + "\nKapasitas    : " + room.getKapasitas() + " orang"
                + "\nDurasi       : " + jam + " jam"
                + "\nHarga/Jam    : Rp"
                + String.format("%.0f", room.getHargaPerJam())
        );

        Label pembayaran = new Label(
                "TOTAL BAYAR : Rp" + String.format("%.0f", total)
        );

        pembayaran.setStyle("-fx-font-size:19px;-fx-font-weight:bold;-fx-text-fill:#3157A4;");

        Button selesai = buatTombol("SELESAI");
        selesai.setOnAction(e -> popup.close());

        VBox layout = new VBox(20, judul, detail, pembayaran, selesai);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.setStyle("-fx-background-color:white;");

        popup.setScene(new Scene(layout, 450, 350));
        popup.setResizable(false);
        popup.showAndWait();
    }

    private void tampilkanPesan(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(isi);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
