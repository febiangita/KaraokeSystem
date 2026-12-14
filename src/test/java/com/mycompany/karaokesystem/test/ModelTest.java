package com.mycompany.karaokesystem.test;

import com.mycompany.karaokesystem.model.ManajemenKaraoke;
import com.mycompany.karaokesystem.model.KaraokeException;
import com.mycompany.karaokesystem.model.RoomRegular;
import com.mycompany.karaokesystem.model.Pelanggan;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModelTest {

    public static void main(String[] args) throws Exception {
        testDataAwal();
        testTambahRoom();
        testDuplikatRoom();
        testTambahPelanggan();
        testValidasiPelanggan();
        testEnkapsulasi();
        testPenyimpananData();

        System.out.println();
        System.out.println("================================");
        System.out.println("7 PENGUJIAN MODEL BERHASIL!");
        System.out.println("================================");
    }

    private static ManajemenKaraoke buatModel(Path folder) {
        return new ManajemenKaraoke(
                folder.resolve("data.dat").toString(),
                folder.resolve("log.txt").toString()
        );
    }

    private static void testDataAwal() throws Exception {
        Path folder = Files.createTempDirectory("test-awal");
        ManajemenKaraoke model = buatModel(folder);

        assert model.getJumlahRoom() == 0;
        assert model.getJumlahPelanggan() == 0;

        System.out.println("[PASS] Test 1 - Data awal kosong");
    }

    private static void testTambahRoom() throws Exception {
        Path folder = Files.createTempDirectory("test-room");
        ManajemenKaraoke model = buatModel(folder);

        model.tambahRoom(
                new RoomRegular("Regular Test", 3, 50000, "Sound System")
        );

        assert model.getJumlahRoom() == 1;
        assert model.cariRoom("Regular Test") != null;
        assert model.cariRoom("regular test") != null;

        System.out.println("[PASS] Test 2 - Tambah dan cari room");
    }

    private static void testDuplikatRoom() throws Exception {
        Path folder = Files.createTempDirectory("test-duplikat");
        ManajemenKaraoke model = buatModel(folder);

        model.tambahRoom(
                new RoomRegular("Regular Test", 3, 50000, "Sound System")
        );

        boolean ditolak = false;

        try {
            model.tambahRoom(
                    new RoomRegular("Regular Test", 4, 60000, "Sound System")
            );
        } catch (KaraokeException ex) {
            ditolak = true;
        }

        assert ditolak;
        assert model.getJumlahRoom() == 1;

        System.out.println("[PASS] Test 3 - Penolakan room duplikat");
    }

    private static void testTambahPelanggan() throws Exception {
        Path folder = Files.createTempDirectory("test-pelanggan");
        ManajemenKaraoke model = buatModel(folder);

        model.tambahPelanggan(new Pelanggan("P001", "Andi"));

        assert model.getJumlahPelanggan() == 1;
        assert model.cariPelanggan("P001") != null;
        assert model.cariPelanggan("p001").getNama().equals("Andi");

        System.out.println("[PASS] Test 4 - Tambah dan cari pelanggan");
    }

    private static void testValidasiPelanggan() throws Exception {
        Path folder = Files.createTempDirectory("test-validasi");
        ManajemenKaraoke model = buatModel(folder);

        boolean ditolak = false;

        try {
            model.tambahPelanggan(new Pelanggan("ABC", "Budi"));
        } catch (KaraokeException ex) {
            ditolak = true;
        }

        assert ditolak;
        assert model.getJumlahPelanggan() == 0;

        System.out.println("[PASS] Test 5 - Validasi ID pelanggan");
    }

    private static void testEnkapsulasi() throws Exception {
        Path folder = Files.createTempDirectory("test-enkapsulasi");
        ManajemenKaraoke model = buatModel(folder);

        model.tambahRoom(
                new RoomRegular("Regular Test", 3, 50000, "Sound System")
        );

        model.tambahPelanggan(new Pelanggan("P001", "Andi"));

        boolean roomDitolak = false;
        boolean pelangganDitolak = false;

        try {
            model.getDaftarRoom().clear();
        } catch (UnsupportedOperationException ex) {
            roomDitolak = true;
        }

        try {
            model.getDaftarPelanggan().clear();
        } catch (UnsupportedOperationException ex) {
            pelangganDitolak = true;
        }

        assert roomDitolak;
        assert pelangganDitolak;
        assert model.getJumlahRoom() == 1;
        assert model.getJumlahPelanggan() == 1;

        System.out.println("[PASS] Test 6 - Enkapsulasi koleksi");
    }

    private static void testPenyimpananData() throws Exception {
        Path folder = Files.createTempDirectory("test-simpan");
        ManajemenKaraoke model = buatModel(folder);

        model.tambahRoom(
                new RoomRegular("Regular Test", 3, 50000, "Sound System")
        );

        model.tambahPelanggan(new Pelanggan("P001", "Andi"));

        model.simpanDataKeFile();

        ManajemenKaraoke modelBaru = buatModel(folder);
        boolean berhasil = modelBaru.muatDataDariFile();

        assert berhasil;
        assert modelBaru.getJumlahRoom() == 1;
        assert modelBaru.getJumlahPelanggan() == 1;
        assert modelBaru.cariRoom("Regular Test") != null;
        assert modelBaru.cariPelanggan("P001") != null;

        System.out.println("[PASS] Test 7 - Penyimpanan dan pemuatan data");
    }
}
