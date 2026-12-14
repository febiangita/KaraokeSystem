package com.mycompany.karaokesystem.model;

import java.io.Serializable;
import java.io.IOException;
import java.io.ObjectInputStream;

public class Pelanggan implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idPelanggan;
    private String nama;
    private String kategori;
    private String tanggalDaftar;
    private String catatan;
    private boolean aktif;
    private String petugas;

    public Pelanggan(String idPelanggan, String nama) {
        this(idPelanggan, nama, "Reguler", "", "",
                true, "Admin");
    }

    public Pelanggan(String idPelanggan, String nama,
            String kategori, String tanggalDaftar,
            String catatan, boolean aktif, String petugas) {

        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.kategori = kategori;
        this.tanggalDaftar = tanggalDaftar;
        this.catatan = catatan;
        this.aktif = aktif;
        this.petugas = petugas;
    }

    private void readObject(ObjectInputStream in)
            throws IOException, ClassNotFoundException {

        in.defaultReadObject();

        if (kategori == null) {
            kategori = "Reguler";
            aktif = true;
        }

        if (tanggalDaftar == null) {
            tanggalDaftar = "";
        }

        if (catatan == null) {
            catatan = "";
        }

        if (petugas == null) {
            petugas = "Admin";
        }
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public String getCatatan() {
        return catatan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public String getPetugas() {
        return petugas;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public void setPetugas(String petugas) {
        this.petugas = petugas;
    }

    public void tampilkanInfo() {
        System.out.println("ID: " + idPelanggan);
        System.out.println("Nama: " + nama);
        System.out.println("Kategori: " + kategori);
        System.out.println("Tanggal: " + tanggalDaftar);
        System.out.println("Catatan: " + catatan);
        System.out.println("Status: " + (aktif ? "Aktif" : "Tidak Aktif"));
        System.out.println("Petugas: " + petugas);
    }
}
