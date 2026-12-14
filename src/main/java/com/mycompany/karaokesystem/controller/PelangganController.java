package com.mycompany.karaokesystem.controller;

import com.mycompany.karaokesystem.model.ManajemenKaraoke;
import com.mycompany.karaokesystem.model.Pelanggan;

import java.time.LocalDate;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;

public class PelangganController {

    @FXML private TextField tfId;
    @FXML private TextField tfNama;
    @FXML private TextField tfPetugas;

    @FXML private ComboBox<String> cbKategori;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox cbAktif;

    @FXML private TableView<Pelanggan> tabelPelanggan;
    @FXML private TableColumn<Pelanggan, String> kolomId;
    @FXML private TableColumn<Pelanggan, String> kolomNama;
    @FXML private TableColumn<Pelanggan, String> kolomKategori;
    @FXML private TableColumn<Pelanggan, String> kolomTanggal;
    @FXML private TableColumn<Pelanggan, Boolean> kolomStatus;

    @FXML private Label lblStatus;

    private ManajemenKaraoke model;

    @FXML
    private void initialize() {

        cbKategori.getItems().setAll(
                "Reguler",
                "Member VIP",
                "Korporat"
        );

        dpTanggal.setValue(LocalDate.now());
        cbAktif.setSelected(true);

        kolomId.setCellValueFactory(
                new PropertyValueFactory<>("idPelanggan")
        );

        kolomNama.setCellValueFactory(
                new PropertyValueFactory<>("nama")
        );

        kolomKategori.setCellValueFactory(
                new PropertyValueFactory<>("kategori")
        );

        kolomTanggal.setCellValueFactory(
                new PropertyValueFactory<>("tanggalDaftar")
        );

        kolomStatus.setCellValueFactory(
                new PropertyValueFactory<>("aktif")
        );

        tabelPelanggan.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, lama, baru) -> {

                    if (baru != null) {
                        tampilkanForm(baru);
                    }
                });

        tfId.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ENTER) {
                tfNama.requestFocus();
                event.consume();
            }
        });

        tabelPelanggan.setRowFactory(table -> {

            TableRow<Pelanggan> baris = new TableRow<>();

            baris.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !baris.isEmpty()) {

                    tampilkanForm(baris.getItem());

                    lblStatus.setText(
                            "Data pelanggan dipilih."
                    );
                }
            });

            return baris;
        });

    }

    public void setModel(ManajemenKaraoke model) {

        this.model = model;

        tampilkanData();
    }

    private void tampilkanData() {

        if (model == null) {
            return;
        }

        tabelPelanggan.setItems(
                FXCollections.observableArrayList(
                        model.getDaftarPelanggan()
                )
        );

        tabelPelanggan.refresh();

        lblStatus.setText(
                "Total pelanggan: "
                + model.getDaftarPelanggan().size()
        );
    }

    private void tampilkanForm(Pelanggan pelanggan) {

        tfId.setText(pelanggan.getIdPelanggan());
        tfNama.setText(pelanggan.getNama());

        cbKategori.setValue(
                pelanggan.getKategori()
        );

        try {

            if (pelanggan.getTanggalDaftar() != null
                    && !pelanggan.getTanggalDaftar().isEmpty()) {

                dpTanggal.setValue(
                        LocalDate.parse(
                                pelanggan.getTanggalDaftar()
                        )
                );
            }

        } catch (Exception e) {

            dpTanggal.setValue(LocalDate.now());

            tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Tanggal Tidak Valid",
                    "Tanggal pelanggan tidak dapat dibaca."
            );
        }

        taCatatan.setText(pelanggan.getCatatan());

        tfPetugas.setText(pelanggan.getPetugas());

        cbAktif.setSelected(
                pelanggan.isAktif()
        );
    }

    @FXML
    private void handleTambah(ActionEvent event) {

        try {

            validasiForm();

            String id = tfId.getText()
                    .trim().toUpperCase();

            Pelanggan pelanggan = new Pelanggan(
                    id,
                    tfNama.getText().trim(),
                    cbKategori.getValue(),
                    dpTanggal.getValue().toString(),
                    taCatatan.getText().trim(),
                    cbAktif.isSelected(),
                    tfPetugas.getText().trim().isEmpty()
                    ? "Tidak dicantumkan"
                    : tfPetugas.getText().trim()
            );

            model.tambahPelanggan(pelanggan);

            model.simpanDataKeFile();

            tampilkanData();

            bersihkanForm();

            lblStatus.setText(
                    "Pelanggan berhasil ditambahkan."
            );

            tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Pelanggan berhasil ditambahkan."
            );

        } catch (IllegalArgumentException e) {

            tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Validasi Input",
                    e.getMessage()
            );

        } catch (Exception e) {

            tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Gagal Menambahkan",
                    e.getMessage() == null
                    ? "Terjadi kesalahan pada sistem."
                    : e.getMessage()
            );
        }
    }

    @FXML
    private void handleUbah(ActionEvent event) {

        try {

            validasiForm();

            String id = tfId.getText()
                    .trim().toUpperCase();

            Pelanggan pelanggan =
                    model.cariPelanggan(id);

            pelanggan.setNama(
                    tfNama.getText().trim()
            );

            pelanggan.setKategori(
                    cbKategori.getValue()
            );

            pelanggan.setTanggalDaftar(
                    dpTanggal.getValue().toString()
            );

            pelanggan.setCatatan(
                    taCatatan.getText().trim()
            );

            pelanggan.setAktif(
                    cbAktif.isSelected()
            );

            pelanggan.setPetugas(
                    tfPetugas.getText().trim().isEmpty()
                    ? "Tidak dicantumkan"
                    : tfPetugas.getText().trim()
            );

            model.catatAktivitas(
                    "EDIT PELANGGAN | ID: " + id
                    + " | Nama: " + pelanggan.getNama()
            );

            model.simpanDataKeFile();

            tampilkanData();

            bersihkanForm();

            tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Data pelanggan berhasil diperbarui."
            );

        } catch (IllegalArgumentException e) {

            tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Validasi Input",
                    e.getMessage()
            );

        } catch (Exception e) {

            tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Gagal Mengubah",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleHapus(ActionEvent event) {

        try {

            String id = tfId.getText()
                    .trim().toUpperCase();

            if (id.isEmpty()) {

                tampilkanAlert(
                        Alert.AlertType.WARNING,
                        "Peringatan",
                        "Pilih pelanggan yang ingin dihapus."
                );

                return;
            }

            Alert konfirmasi = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            konfirmasi.setTitle("Konfirmasi Hapus");

            konfirmasi.setHeaderText(
                    "Apakah kamu yakin ingin menghapus pelanggan?"
            );

            konfirmasi.setContentText(
                    "ID Pelanggan: " + id
            );

            Optional<ButtonType> hasil =
                    konfirmasi.showAndWait();

            if (hasil.isPresent()
                    && hasil.get() == ButtonType.OK) {

                model.hapusPelanggan(id);

                tampilkanData();

                bersihkanForm();

                tampilkanAlert(
                        Alert.AlertType.INFORMATION,
                        "Berhasil",
                        "Pelanggan berhasil dihapus."
                );

            } else {

                lblStatus.setText(
                        "Penghapusan pelanggan dibatalkan."
                );
            }

        } catch (Exception e) {

            tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Gagal Menghapus",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleCari(ActionEvent event) {

        try {

            if (model == null) {
                throw new IllegalStateException(
                        "Model belum terhubung."
                );
            }

            TextInputDialog dialog =
                    new TextInputDialog();

            dialog.setTitle("Cari Pelanggan");

            dialog.setHeaderText(
                    "Pencarian Data Pelanggan"
            );

            dialog.setContentText(
                    "Masukkan ID pelanggan:"
            );

            Optional<String> hasil =
                    dialog.showAndWait();

            if (hasil.isEmpty()) {
                return;
            }

            String id = hasil.get()
                    .trim().toUpperCase();

            if (id.isEmpty()) {

                tampilkanAlert(
                        Alert.AlertType.WARNING,
                        "Peringatan",
                        "ID pelanggan tidak boleh kosong."
                );

                return;
            }

            Pelanggan pelanggan =
                    model.cariPelanggan(id);

            tampilkanForm(pelanggan);

            tabelPelanggan.getSelectionModel()
                    .select(pelanggan);

            lblStatus.setText(
                    "Pelanggan ditemukan: " + id
            );

            tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Pencarian Berhasil",
                    "Data pelanggan berhasil ditemukan."
            );

        } catch (Exception e) {

            tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Pencarian Gagal",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleBersihkan(ActionEvent event) {

        bersihkanForm();

        lblStatus.setText(
                "Form berhasil dibersihkan."
        );
    }

    private void validasiForm() {

        if (model == null) {

            throw new IllegalStateException(
                    "Model belum terhubung."
            );
        }

        String id = tfId.getText().trim();

        String nama = tfNama.getText().trim();

        if (id.isEmpty()
                || nama.isEmpty()
                || cbKategori.getValue() == null
                || dpTanggal.getValue() == null) {

            throw new IllegalArgumentException(
                    "ID, nama, kategori, dan tanggal wajib diisi."
            );
        }

        if (!id.matches("P\\d{3,6}")) {

            throw new IllegalArgumentException(
                    "Format ID tidak valid. Contoh: P001 atau P0001."
            );
        }

        if (nama.length() < 3
                || nama.length() > 60
                || !nama.matches("[\\p{L} .'-]+")) {

            throw new IllegalArgumentException(
                    "Nama harus 3 sampai 60 karakter "
                    + "dan hanya berisi huruf."
            );
        }

        if (dpTanggal.getValue().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Tanggal pendaftaran tidak boleh di masa depan."
            );
        }

    }

    private void bersihkanForm() {

        tfId.clear();

        tfNama.clear();

        tfPetugas.clear();

        cbKategori.setValue(null);

        dpTanggal.setValue(LocalDate.now());

        taCatatan.clear();

        cbAktif.setSelected(true);

        tabelPelanggan.getSelectionModel()
                .clearSelection();

    }

    private void tampilkanAlert(
            Alert.AlertType tipe,
            String judul,
            String pesan) {

        Alert alert = new Alert(tipe);

        alert.setTitle(judul);

        alert.setHeaderText(null);

        alert.setContentText(pesan);

        alert.showAndWait();
    }

}
