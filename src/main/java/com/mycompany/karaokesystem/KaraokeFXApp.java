package com.mycompany.karaokesystem;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

public class KaraokeFXApp extends Application {

    private ManajemenKaraoke manajemen;
    private Stage stage;
    private Scene sceneLogin;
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

        stage.setOnCloseRequest(
                e -> manajemen.simpanDataKeFile()
        );

        stage.show();
    }

    // ================= LOGIN =================

    private VBox buatLogin() {

        Label judul = new Label("KARAOKE SYSTEM");
        judul.setStyle(
                "-fx-font-size:30px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        Label subjudul = new Label(
                "Silakan masuk untuk mengelola karaoke"
        );

        TextField username = new TextField();
        username.setPromptText("Masukkan username");

        PasswordField password = new PasswordField();
        password.setPromptText("Masukkan password");

        Button masuk = buatTombol("MASUK");
        Button reset = buatTombol("RESET");

        masuk.setOnAction(
                e -> prosesLogin(username, password)
        );

        password.setOnAction(
                e -> prosesLogin(username, password)
        );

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

        Label petunjuk = new Label(
                "Akun demo: admin | Password: 1234"
        );

        VBox kartu = new VBox(
                18, judul, subjudul, form, petunjuk
        );

        kartu.setPadding(new Insets(35));
        kartu.setMaxWidth(470);
        kartu.setStyle(
                "-fx-background-color:white;"
                + "-fx-background-radius:14;"
        );

        VBox halaman = new VBox(kartu);
        halaman.setAlignment(Pos.CENTER);
        halaman.setPadding(new Insets(30));
        halaman.setStyle("-fx-background-color:#F4F6FA;");

        return halaman;
    }

    private void prosesLogin(
            TextField username,
            PasswordField password) {

        if (username.getText().trim().equalsIgnoreCase("admin")
                && password.getText().equals("1234")) {

            dashboardRoot = buatDashboardUtama();

            Scene dashboard = new Scene(
                    dashboardRoot, 1100, 700
            );

            stage.setTitle(
                    "Karaoke Management System - Dashboard"
            );

            stage.setScene(dashboard);
            stage.centerOnScreen();

        } else {

            tampilkanPesan(
                    "Login Gagal",
                    "Username atau password salah."
            );

            password.clear();
            password.requestFocus();
        }
    }

    // ================= DASHBOARD =================

    private BorderPane buatDashboardUtama() {

        BorderPane root = new BorderPane();

        root.setStyle("-fx-background-color:#F4F6FA;");
        root.setTop(buatHeader());
        root.setLeft(buatSidebar());
        root.setCenter(halamanDashboard());

        return root;
    }

    private HBox buatHeader() {

        Label judul = new Label(
                "KARAOKE MANAGEMENT SYSTEM"
        );

        judul.setStyle(
                "-fx-font-size:18px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:white;"
        );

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
        logo.setStyle(
                "-fx-font-size:24px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:white;"
        );

        Button home = buatTombol("Dashboard");
        Button room = buatTombol("Data Room");
        Button pelanggan = buatTombol("Data Pelanggan");
        Button pemesanan = buatTombol("Pemesanan");
        Button logout = buatTombol("Logout");

        home.setOnAction(
                e -> dashboardRoot.setCenter(halamanDashboard())
        );

        room.setOnAction(
                e -> dashboardRoot.setCenter(halamanRoom())
        );

        pelanggan.setOnAction(
                e -> dashboardRoot.setCenter(halamanPelanggan())
        );

        pemesanan.setOnAction(
                e -> dashboardRoot.setCenter(halamanPemesanan())
        );

        logout.setOnAction(e -> {
            stage.setTitle("Karaoke Management System");
            stage.setScene(sceneLogin);
            stage.centerOnScreen();
        });

        VBox sidebar = new VBox(
                22, logo, home, room, pelanggan, pemesanan, logout
        );

        sidebar.setPadding(new Insets(30, 20, 20, 20));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color:#243B64;");

        return sidebar;
    }

    private Button buatTombol(String teks) {

        Button tombol = new Button(teks);
        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.setStyle(gayaTombol(false));

        tombol.setOnMouseEntered(
                e -> tombol.setStyle(gayaTombol(true))
        );

        tombol.setOnMouseExited(
                e -> tombol.setStyle(gayaTombol(false))
        );

        return tombol;
    }

    private String gayaTombol(boolean hover) {

        return "-fx-background-color:"
                + (hover ? "#426FC2" : "#3157A4")
                + ";-fx-text-fill:white;"
                + "-fx-font-size:14px;"
                + "-fx-padding:13 16 13 16;"
                + "-fx-background-radius:8;";
    }

    private VBox halamanDashboard() {

        Label judul = new Label("Dashboard");
        judul.setStyle(
                "-fx-font-size:28px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        Label sambutan = new Label(
                "Selamat datang di Manajemen Karaoke!"
        );

        VBox cardRoom = buatCard(
                "TOTAL ROOM",
                String.valueOf(manajemen.getJumlahRoom())
        );

        VBox cardPelanggan = buatCard(
                "TOTAL PELANGGAN",
                String.valueOf(
                        manajemen.getDaftarPelanggan().size()
                )
        );

        HBox statistik = new HBox(
                20, cardRoom, cardPelanggan
        );

        Label informasi = new Label("Ringkasan Sistem");
        informasi.setStyle(
                "-fx-font-size:20px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        TextArea ringkasan = new TextArea(
                "Aplikasi Karaoke Management System\n\n"
                + "Fitur yang tersedia:\n"
                + "Pengelolaan room karaoke\n"
                + "Pengelolaan data pelanggan\n"
                + "Transaksi pemesanan room\n"
                + "Perhitungan biaya pemesanan\n"
                + "Pencatatan aktivitas dan penyimpanan data\n\n"
                + "Jumlah room: " + manajemen.getJumlahRoom()
                + "\nJumlah pelanggan: "
                + manajemen.getDaftarPelanggan().size()
        );

        ringkasan.setEditable(false);
        ringkasan.setWrapText(true);

        VBox content = new VBox(
                22, judul, sambutan, statistik,
                informasi, ringkasan
        );

        content.setPadding(new Insets(35));

        return content;
    }

    private VBox buatCard(String nama, String jumlah) {

        Label labelNama = new Label(nama);
        labelNama.setStyle(
                "-fx-font-size:14px;"
                + "-fx-text-fill:#64748B;"
        );

        Label labelJumlah = new Label(jumlah);
        labelJumlah.setStyle(
                "-fx-font-size:32px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        VBox card = new VBox(15, labelNama, labelJumlah);
        card.setPadding(new Insets(25));
        card.setPrefSize(220, 130);
        card.setStyle(
                "-fx-background-color:white;"
                + "-fx-background-radius:12;"
        );

        return card;
    }

    // ================= DATA ROOM =================

    private VBox halamanRoom() {

        Label judul = new Label("Data Room Karaoke");
        judul.setStyle(
                "-fx-font-size:26px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        TextField cari = new TextField();
        cari.setPromptText("Cari nama atau tipe room...");

        ListView<String> daftar = new ListView<>();

        Runnable refresh = () -> {

            String kataKunci = cari.getText()
                    .trim().toLowerCase();

            daftar.getItems().clear();

            for (RoomKaraoke room : manajemen.getDaftarRoom()) {

                String tipe = room instanceof RoomVIP ? "VIP"
                        : room instanceof RoomFamily
                        ? "Family" : "Regular";

                String data = room.getNamaRoom()
                        + " | Tipe: " + tipe
                        + " | Kapasitas: " + room.getKapasitas()
                        + " orang | Harga: Rp"
                        + String.format(
                                "%.0f", room.getHargaPerJam()
                        );

                if (data.toLowerCase().contains(kataKunci)) {
                    daftar.getItems().add(data);
                }
            }
        };

        refresh.run();

        cari.textProperty().addListener(
                (obs, lama, baru) -> refresh.run()
        );

        cari.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cari.clear();
            }
        });

        daftar.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2
                    && daftar.getSelectionModel()
                    .getSelectedItem() != null) {

                tampilkanPesan(
                        "Detail Room",
                        daftar.getSelectionModel().getSelectedItem()
                );
            }
        });

        VBox content = new VBox(20, judul, cari, daftar);
        content.setPadding(new Insets(35));

        return content;
    }

    // ================= DATA PELANGGAN =================

    private VBox halamanPelanggan() {

        Label judul = new Label("DATA PELANGGAN");
        judul.setStyle(
                "-fx-font-size:26px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        Label keterangan = new Label(
                "Kelola seluruh informasi pelanggan Karaoke System"
        );

        TextField cari = new TextField();
        cari.setPromptText(
                "Cari ID, nama, kategori, atau petugas..."
        );

        TableView<Pelanggan> tabel = new TableView<>();

        tabel.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        TableColumn<Pelanggan, String> kolomId =
                new TableColumn<>("ID");

        kolomId.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getIdPelanggan()
                )
        );

        TableColumn<Pelanggan, String> kolomNama =
                new TableColumn<>("Nama");

        kolomNama.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getNama()
                )
        );

        TableColumn<Pelanggan, String> kolomKategori =
                new TableColumn<>("Kategori");

        kolomKategori.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getKategori()
                )
        );

        TableColumn<Pelanggan, String> kolomTanggal =
                new TableColumn<>("Tanggal");

        kolomTanggal.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getTanggalDaftar()
                )
        );

        TableColumn<Pelanggan, String> kolomCatatan =
                new TableColumn<>("Catatan");

        kolomCatatan.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getCatatan()
                )
        );

        TableColumn<Pelanggan, String> kolomStatus =
                new TableColumn<>("Status");

        kolomStatus.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().isAktif()
                        ? "Aktif" : "Tidak Aktif"
                )
        );

        TableColumn<Pelanggan, String> kolomPetugas =
                new TableColumn<>("Petugas");

        kolomPetugas.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getPetugas()
                )
        );

        tabel.getColumns().addAll(
                kolomId,
                kolomNama,
                kolomKategori,
                kolomTanggal,
                kolomCatatan,
                kolomStatus,
                kolomPetugas
        );

        tabel.setPrefHeight(430);

        Label total = new Label();

        Runnable tampilkanData = () -> {

            String keyword = cari.getText()
                    .trim().toLowerCase();

            ObservableList<Pelanggan> dataTampil =
                    FXCollections.observableArrayList();

            ArrayList<Pelanggan> semua =
                    manajemen.getDaftarPelanggan();

            for (Pelanggan p : semua) {

                String data = p.getIdPelanggan()
                        + " " + p.getNama()
                        + " " + p.getKategori()
                        + " " + p.getTanggalDaftar()
                        + " " + p.getCatatan()
                        + " " + p.getPetugas();

                if (data.toLowerCase().contains(keyword)) {
                    dataTampil.add(p);
                }
            }

            tabel.setItems(dataTampil);

            // Memaksa TableView membaca ulang data terbaru.
            tabel.refresh();

            total.setText(
                    "Total pelanggan: " + semua.size()
                    + " | Ditampilkan: " + dataTampil.size()
            );
        };

        Button tambah = buatTombol("TAMBAH PELANGGAN");
        Button edit = buatTombol("EDIT PELANGGAN");
        Button hapus = buatTombol("HAPUS PELANGGAN");
        Button refresh = buatTombol("REFRESH DATA");

        tambah.setOnAction(e -> bukaFormPelanggan());

        // EDIT PELANGGAN
        edit.setOnAction(e -> {

            Pelanggan terpilih =
                    tabel.getSelectionModel().getSelectedItem();

            if (terpilih == null) {
                tampilkanPesan(
                        "Peringatan",
                        "Pilih pelanggan yang ingin diedit."
                );
                return;
            }

            if (editPelanggan(terpilih)) {

                // Simpan perubahan ke file.
                manajemen.simpanDataKeFile();

                // Perbarui data dan tampilan tabel langsung.
                tampilkanData.run();
                tabel.refresh();

                tampilkanPesan(
                        "Berhasil",
                        "Data pelanggan berhasil diperbarui."
                );
            }
        });

        // HAPUS PELANGGAN
        hapus.setOnAction(e -> {

            Pelanggan terpilih =
                    tabel.getSelectionModel().getSelectedItem();

            if (terpilih == null) {
                tampilkanPesan(
                        "Peringatan",
                        "Pilih pelanggan yang ingin dihapus."
                );
                return;
            }

            Alert konfirmasi = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            konfirmasi.setTitle("Hapus Pelanggan");
            konfirmasi.setHeaderText(
                    "Hapus data pelanggan ini?"
            );

            konfirmasi.setContentText(
                    "ID: " + terpilih.getIdPelanggan()
                    + "\nNama: " + terpilih.getNama()
            );

            Optional<ButtonType> hasil =
                    konfirmasi.showAndWait();

            if (hasil.isPresent()
                    && hasil.get() == ButtonType.OK) {

                try {

                    manajemen.hapusPelanggan(
                            terpilih.getIdPelanggan()
                    );

                    manajemen.simpanDataKeFile();

                    tampilkanData.run();
                    tabel.refresh();

                    tampilkanPesan(
                            "Berhasil",
                            "Pelanggan berhasil dihapus."
                    );

                } catch (KaraokeException ex) {
                    tampilkanPesan("Gagal", ex.getMessage());
                }
            }
        });

        // REFRESH DATA
        refresh.setOnAction(e -> {
            cari.clear();
            tampilkanData.run();
            tabel.refresh();
        });

        cari.textProperty().addListener(
                (obs, lama, baru) -> tampilkanData.run()
        );

        // EDIT DENGAN DOUBLE CLICK
        tabel.setRowFactory(tv -> {

            TableRow<Pelanggan> baris = new TableRow<>();

            baris.setOnMouseClicked(e -> {

                if (e.getClickCount() == 2
                        && !baris.isEmpty()) {

                    Pelanggan pelanggan = baris.getItem();

                    if (editPelanggan(pelanggan)) {

                        manajemen.simpanDataKeFile();

                        tampilkanData.run();
                        tabel.refresh();
                    }
                }
            });

            return baris;
        });

        tampilkanData.run();

        HBox tombol = new HBox(
                10, tambah, edit, hapus, refresh
        );

        tombol.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(
                16,
                judul,
                keterangan,
                tombol,
                cari,
                tabel,
                total
        );

        content.setPadding(new Insets(30));

        return content;
    }

    // ================= FORM EDIT PELANGGAN =================

    private boolean editPelanggan(Pelanggan pelanggan) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Edit Pelanggan");

        dialog.setHeaderText(
                "Ubah informasi pelanggan "
                + pelanggan.getIdPelanggan()
        );

        ButtonType simpan = new ButtonType(
                "SIMPAN",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                simpan,
                ButtonType.CANCEL
        );

        TextField nama = new TextField(
                pelanggan.getNama()
        );

        ComboBox<String> kategori = new ComboBox<>();

        kategori.getItems().setAll(
                "Reguler",
                "Member VIP",
                "Korporat"
        );

        kategori.setValue(pelanggan.getKategori());

        DatePicker tanggal = new DatePicker();

        try {

            if (pelanggan.getTanggalDaftar() != null
                    && !pelanggan.getTanggalDaftar().isEmpty()) {

                tanggal.setValue(
                        LocalDate.parse(
                                pelanggan.getTanggalDaftar()
                        )
                );

            } else {
                tanggal.setValue(LocalDate.now());
            }

        } catch (Exception e) {
            tanggal.setValue(LocalDate.now());
        }

        TextArea catatan = new TextArea(
                pelanggan.getCatatan()
        );

        catatan.setPrefRowCount(3);
        catatan.setWrapText(true);

        CheckBox aktif = new CheckBox("Pelanggan Aktif");
        aktif.setSelected(pelanggan.isAktif());

        TextField petugas = new TextField(
                pelanggan.getPetugas()
        );

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(15));

        form.add(new Label("Nama"), 0, 0);
        form.add(nama, 1, 0);

        form.add(new Label("Kategori"), 0, 1);
        form.add(kategori, 1, 1);

        form.add(new Label("Tanggal"), 0, 2);
        form.add(tanggal, 1, 2);

        form.add(new Label("Catatan"), 0, 3);
        form.add(catatan, 1, 3);

        form.add(new Label("Status"), 0, 4);
        form.add(aktif, 1, 4);

        form.add(new Label("Petugas"), 0, 5);
        form.add(petugas, 1, 5);

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> hasil = dialog.showAndWait();

        if (hasil.isEmpty() || hasil.get() != simpan) {
            return false;
        }

        // VALIDASI NAMA
        String namaBaru = nama.getText().trim();

        if (namaBaru.length() < 3
                || namaBaru.length() > 60
                || !namaBaru.matches("[\\p{L} .'-]+")) {

            tampilkanPesan(
                    "Nama Tidak Valid",
                    "Nama harus 3 sampai 60 karakter."
            );

            return false;
        }

        // VALIDASI KATEGORI DAN TANGGAL
        if (kategori.getValue() == null
                || tanggal.getValue() == null) {

            tampilkanPesan(
                    "Data Belum Lengkap",
                    "Kategori dan tanggal wajib diisi."
            );

            return false;
        }

        if (tanggal.getValue().isAfter(LocalDate.now())) {

            tampilkanPesan(
                    "Tanggal Tidak Valid",
                    "Tanggal tidak boleh di masa depan."
            );

            return false;
        }

        // PERBARUI OBJEK PELANGGAN
        pelanggan.setNama(namaBaru);

        pelanggan.setKategori(
                kategori.getValue()
        );

        pelanggan.setTanggalDaftar(
                tanggal.getValue().toString()
        );

        pelanggan.setCatatan(
                catatan.getText().trim()
        );

        pelanggan.setAktif(
                aktif.isSelected()
        );

        pelanggan.setPetugas(
                petugas.getText().trim().isEmpty()
                ? "Tidak dicantumkan"
                : petugas.getText().trim()
        );

        manajemen.catatAktivitas(
                "EDIT PELANGGAN | ID: "
                + pelanggan.getIdPelanggan()
        );

        return true;
    }

    // ================= TAMBAH PELANGGAN =================

    private void bukaFormPelanggan() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/mycompany/karaokesystem/form-pelanggan.fxml"
                    )
            );

            Parent form = loader.load();

            FormPelangganController controller =
                    loader.getController();

            controller.setManajemen(manajemen);

            controller.setOnDataSaved(() -> {
                dashboardRoot.setCenter(halamanPelanggan());
            });

            dashboardRoot.setCenter(form);

        } catch (IOException ex) {

            tampilkanPesan(
                    "Gagal Membuka Form",
                    ex.getMessage()
            );

            ex.printStackTrace();
        }
    }

    // ================= PEMESANAN =================

    private VBox halamanPemesanan() {

        Label judul = new Label("Form Pemesanan Room");

        judul.setStyle(
                "-fx-font-size:26px;"
                + "-fx-font-weight:bold;"
                + "-fx-text-fill:#243B64;"
        );

        ComboBox<String> pilihanPelanggan =
                new ComboBox<>();

        pilihanPelanggan.setPromptText("Pilih pelanggan");
        pilihanPelanggan.setPrefWidth(350);

        for (Pelanggan p : manajemen.getDaftarPelanggan()) {

            pilihanPelanggan.getItems().add(
                    p.getIdPelanggan()
            );
        }

        ComboBox<String> pilihanRoom =
                new ComboBox<>();

        pilihanRoom.setPromptText("Pilih room");
        pilihanRoom.setPrefWidth(350);

        for (RoomKaraoke r : manajemen.getDaftarRoom()) {

            pilihanRoom.getItems().add(
                    r.getNamaRoom()
            );
        }

        TextField durasi = new TextField();

        durasi.setPromptText(
                "Masukkan durasi dalam jam"
        );

        durasi.setMaxWidth(350);

        Button tombolPesan = buatTombol(
                "PROSES PEMESANAN"
        );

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

                    tampilkanPesan(
                            "Peringatan",
                            "Semua data pemesanan harus diisi."
                    );

                    return;
                }

                int jam = Integer.parseInt(
                        durasi.getText().trim()
                );

                if (jam <= 0) {

                    tampilkanPesan(
                            "Peringatan",
                            "Durasi harus lebih dari 0 jam."
                    );

                    return;
                }

                Pelanggan pelanggan =
                        manajemen.cariPelanggan(id);

                RoomKaraoke room =
                        manajemen.cariRoom(namaRoom);

                TransaksiPemesanan transaksi =
                        new TransaksiPemesanan(
                                pelanggan,
                                room,
                                jam
                        );

                transaksi.prosesTransaksi();

                double total =
                        room.getHargaPerJam() * jam;

                manajemen.catatAktivitas(
                        "TRANSAKSI BERHASIL"
                        + " | ID Pelanggan: " + id
                        + " | Nama: " + pelanggan.getNama()
                        + " | Room: " + namaRoom
                        + " | Durasi: " + jam + " jam"
                        + " | Total Bayar: Rp" + total
                );

                manajemen.simpanDataKeFile();

                tampilkanPesan(
                        "Transaksi Berhasil",
                        "Nama: " + pelanggan.getNama()
                        + "\nRoom: " + namaRoom
                        + "\nDurasi: " + jam + " jam"
                        + "\nTotal Bayar: Rp"
                        + String.format("%.0f", total)
                );

                durasi.clear();
                pilihanPelanggan.setValue(null);
                pilihanRoom.setValue(null);

            } catch (NumberFormatException ex) {

                tampilkanPesan(
                        "Peringatan",
                        "Durasi harus berupa angka."
                );

            } catch (KaraokeException ex) {

                tampilkanPesan(
                        "Error",
                        ex.getMessage()
                );
            }
        });

        VBox content = new VBox(20, judul, form);
        content.setPadding(new Insets(35));

        return content;
    }

    // ================= ALERT =================

    private void tampilkanPesan(
            String judul,
            String isi) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.initOwner(stage);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(isi);
        alert.showAndWait();
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        launch(args);
    }
}
