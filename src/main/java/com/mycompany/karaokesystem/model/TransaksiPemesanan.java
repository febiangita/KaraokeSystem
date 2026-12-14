package com.mycompany.karaokesystem.model;

public class TransaksiPemesanan {

    private final Pelanggan pelanggan;
    private final RoomKaraoke room;
    private final int durasiJam;

    public TransaksiPemesanan(
            Pelanggan pelanggan,
            RoomKaraoke room,
            int durasiJam) {

        if (pelanggan == null || room == null) {
            throw new IllegalArgumentException(
                    "Pelanggan dan room wajib dipilih.");
        }

        if (durasiJam <= 0) {
            throw new IllegalArgumentException(
                    "Durasi harus lebih dari 0 jam.");
        }

        this.pelanggan = pelanggan;
        this.room = room;
        this.durasiJam = durasiJam;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public RoomKaraoke getRoom() {
        return room;
    }

    public int getDurasiJam() {
        return durasiJam;
    }

    public double hitungTotalBiaya() {
        return room.hitungBiaya(durasiJam);
    }

    public void prosesTransaksi() {

        System.out.println("\n=== ASSOCIATION ===");
        System.out.println("TRANSAKSI PEMESANAN");

        System.out.println(
                "Nama Pelanggan: " + pelanggan.getNama());

        System.out.println(
                "Nama Room: " + room.getNamaRoom());

        System.out.println(
                "Durasi: " + durasiJam + " jam");

        if (room instanceof DapatDipesan dapatDipesan) {
            dapatDipesan.pesanRoom(durasiJam);
            System.out.println("Transaksi berhasil.");
        } else {
            System.out.println("Room tidak dapat dipesan.");
        }
    }
}
