package com.mycompany.karaokesystem;

import com.mycompany.karaokesystem.model.KaraokeException;
import com.mycompany.karaokesystem.model.ManajemenKaraoke;
import com.mycompany.karaokesystem.model.Pelanggan;
import java.time.LocalDate;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class FormPelangganController {

    @FXML private TextField tfId;
    @FXML private TextField tfNama;
    @FXML private ComboBox<String> cbKategori;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox cbAktif;
    @FXML private Label lblStatus;
    @FXML private Label lblPetunjuk;

    private ManajemenKaraoke manajemen;
    private Runnable onDataSaved;

    @FXML
    private void initialize() {
        cbKategori.getItems().setAll(
                "Reguler", "Member VIP", "Korporat"
        );
        dpTanggal.setValue(LocalDate.now());
        cbAktif.setSelected(true);
        lblStatus.setText("Siap menerima data pelanggan baru.");
    }

    public void setManajemen(ManajemenKaraoke manajemen) {
        this.manajemen = manajemen;
    }

    public void setOnDataSaved(Runnable onDataSaved) {
        this.onDataSaved = onDataSaved;
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        try {
            if (manajemen == null) {
                throw new IllegalStateException(
                        "Manajemen belum terhubung."
                );
            }

            String id = tfId.getText().trim().toUpperCase();
            String nama = tfNama.getText().trim();
            String kategori = cbKategori.getValue();
            LocalDate tanggal = dpTanggal.getValue();
            String catatan = taCatatan.getText().trim();

            if (id.isEmpty() || nama.isEmpty()
                    || kategori == null || tanggal == null) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Data Belum Lengkap",
                        "ID, nama, kategori, dan tanggal wajib diisi.");
                return;
            }

            if (!id.matches("P\\d{3,6}")) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Format ID Salah",
                        "Gunakan format P004 atau P0004.");
                return;
            }

            if (nama.length() < 3 || nama.length() > 60
                    || !nama.matches("[\\p{L} .'-]+")) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Nama Tidak Valid",
                        "Nama harus 3 sampai 60 karakter.");
                return;
            }

            if (tanggal.isAfter(LocalDate.now())) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "Tanggal Tidak Valid",
                        "Tanggal tidak boleh di masa depan.");
                return;
            }

            boolean duplikat = manajemen.getDaftarPelanggan()
                    .stream()
                    .anyMatch(p -> p.getIdPelanggan()
                    .equalsIgnoreCase(id));

            if (duplikat) {
                tampilkanAlert(Alert.AlertType.WARNING,
                        "ID Sudah Terdaftar",
                        "Gunakan ID pelanggan yang berbeda.");
                return;
            }

            Alert konfirmasi = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            konfirmasi.setTitle("Konfirmasi");
            konfirmasi.setHeaderText("Simpan pelanggan baru?");
            konfirmasi.setContentText(
                    "ID: " + id
                    + "\nNama: " + nama
                    + "\nKategori: " + kategori
                    + "\nTanggal: " + tanggal
                    + "\nStatus: "
                    + (cbAktif.isSelected() ? "Aktif" : "Tidak Aktif")
                    + "\nCatatan: " + catatan
            );

            Optional<ButtonType> hasil = konfirmasi.showAndWait();

            if (hasil.isEmpty()
                    || hasil.get() != ButtonType.OK) {
                return;
            }

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Petugas");
            dialog.setHeaderText("Nama petugas pendaftaran");
            dialog.setContentText("Nama petugas:");

            Optional<String> hasilPetugas = dialog.showAndWait();

            if (hasilPetugas.isEmpty()) {
                return;
            }

            String petugas = hasilPetugas.get().trim();

            if (petugas.isEmpty()) {
                petugas = "Tidak dicantumkan";
            }

            Pelanggan pelangganBaru = new Pelanggan(
                    id,
                    nama,
                    kategori,
                    tanggal.toString(),
                    catatan,
                    cbAktif.isSelected(),
                    petugas
            );

            manajemen.tambahPelanggan(pelangganBaru);

            manajemen.catatAktivitas(
                    "PENDAFTARAN PELANGGAN"
                    + " | ID: " + id
                    + " | Nama: " + nama
                    + " | Kategori: " + kategori
                    + " | Tanggal: " + tanggal
                    + " | Status: " + cbAktif.isSelected()
                    + " | Catatan: " + catatan
                    + " | Petugas: " + petugas
            );

            manajemen.simpanDataKeFile();

            tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Data pelanggan berhasil disimpan."
            );

            if (onDataSaved != null) {
                onDataSaved.run();
            }

            bersihkanForm();

        } catch (KaraokeException e) {
            tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Gagal Menyimpan",
                    e.getMessage()
            );

        } catch (Exception e) {
            tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Sistem",
                    e.getMessage()
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void handleReset(ActionEvent event) {
        Alert konfirmasi = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        konfirmasi.setTitle("Reset Form");
        konfirmasi.setHeaderText("Kosongkan seluruh isian?");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();

        if (hasil.isPresent()
                && hasil.get() == ButtonType.OK) {
            bersihkanForm();
            lblStatus.setText("Form berhasil direset.");
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfId.clear();
            tfNama.clear();
            lblStatus.setText("Isian teks dibersihkan.");
            event.consume();
        }
    }

    @FXML
    private void handleInfoClick(MouseEvent event) {
        if (event.getClickCount() >= 2) {
            tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Petunjuk",
                    "ID harus unik. Nama minimal 3 karakter. "
                    + "Kategori dan tanggal wajib dipilih."
            );
        }
    }

    private void bersihkanForm() {
        tfId.clear();
        tfNama.clear();
        cbKategori.getSelectionModel().clearSelection();
        dpTanggal.setValue(LocalDate.now());
        taCatatan.clear();
        cbAktif.setSelected(true);
        tfId.requestFocus();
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
