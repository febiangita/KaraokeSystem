package com.mycompany.karaokesystem.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public final class DialogHelper {

    private DialogHelper() {
    }

    /**
     * Menampilkan dialog informasi.
     *
     * @param tipe jenis dialog
     * @param judul judul dialog
     * @param header teks header
     * @param pesan isi pesan
     */
    public static void tampilkanAlert(
            AlertType tipe,
            String judul,
            String header,
            String pesan) {

        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /**
     * Menampilkan dialog dengan judul dan pesan.
     *
     * @param tipe jenis dialog
     * @param judul judul dialog
     * @param pesan isi pesan
     */
    public static void tampilkanAlert(
            AlertType tipe,
            String judul,
            String pesan) {

        tampilkanAlert(tipe, judul, null, pesan);
    }

    /**
     * Menampilkan dialog konfirmasi.
     *
     * @param judul judul dialog
     * @param header teks header
     * @param pesan isi konfirmasi
     * @return true jika pengguna memilih OK
     */
    public static boolean tampilkanKonfirmasi(
            String judul,
            String header,
            String pesan) {

        Alert konfirmasi = new Alert(
            AlertType.CONFIRMATION
        );

        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);

        Optional<ButtonType> hasil =
            konfirmasi.showAndWait();

        return hasil.isPresent()
                && hasil.get() == ButtonType.OK;
    }

    /**
     * Menampilkan dialog input teks.
     *
     * @param judul judul dialog
     * @param header teks header
     * @param prompt petunjuk input
     * @param nilaiDefault nilai awal input
     * @return hasil input pengguna
     */
    public static Optional<String> tampilkanInputTeks(
            String judul,
            String header,
            String prompt,
            String nilaiDefault) {

        TextInputDialog dialog =
            new TextInputDialog(nilaiDefault);

        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);

        return dialog.showAndWait();
    }

    /**
     * Menampilkan dialog pilihan.
     *
     * @param <T> tipe data pilihan
     * @param judul judul dialog
     * @param header teks header
     * @param prompt petunjuk pilihan
     * @param nilaiDefault pilihan awal
     * @param opsi daftar pilihan
     * @return pilihan pengguna
     */
    public static <T> Optional<T> tampilkanPilihan(
            String judul,
            String header,
            String prompt,
            T nilaiDefault,
            List<T> opsi) {

        ChoiceDialog<T> dialog =
            new ChoiceDialog<>(nilaiDefault, opsi);

        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);

        return dialog.showAndWait();
    }
}
