
package com.mycompany.karaokesystem.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Mengelola seluruh data operasional Karaoke Management System.
 * Kelas ini menangani room, pelanggan, fasilitas, transaksi data,
 * pencatatan aktivitas, serta penyimpanan dan pemuatan data.
 *
 * Kelas ini merupakan bagian Model dalam arsitektur MVC.
 *
 * @author Tim Pengembang Karaoke System
 * @version 1.0
 */
public class ManajemenKaraoke implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_FILE_DATA = "data_karaoke.dat";
    private static final String DEFAULT_FILE_LOG = "log_karaoke.txt";
    private static final String NAMA_FASILITAS_DEFAULT = "Fasilitas Karaoke";
    private static final String DESKRIPSI_FASILITAS_DEFAULT =
            "Sound System, Mikrofon, TV, Sofa, dan Ruangan Nyaman";

    private ArrayList<RoomKaraoke> daftarRoom;
    private HashMap<String, Pelanggan> daftarPelanggan;
    private FasilitasKaraoke fasilitas;
    private String fileData;
    private String fileLog;

    /**
     * Membuat objek manajemen karaoke menggunakan lokasi file default.
     */
    public ManajemenKaraoke() {
        this(DEFAULT_FILE_DATA, DEFAULT_FILE_LOG);
    }

    /**
     * Membuat objek manajemen karaoke dengan lokasi penyimpanan tertentu.
     *
     * @param fileData lokasi file penyimpanan data karaoke
     * @param fileLog lokasi file pencatatan aktivitas
     * @throws IllegalArgumentException jika lokasi file kosong atau null
     */
    public ManajemenKaraoke(String fileData, String fileLog) {
        if (fileData == null || fileData.isBlank()
                || fileLog == null || fileLog.isBlank()) {
            throw new IllegalArgumentException("Lokasi file tidak boleh kosong.");
        }

        this.fileData = fileData;
        this.fileLog = fileLog;
        this.daftarRoom = new ArrayList<>();
        this.daftarPelanggan = new HashMap<>();
        this.fasilitas = new FasilitasKaraoke(
                NAMA_FASILITAS_DEFAULT,
                DESKRIPSI_FASILITAS_DEFAULT
        );
    }

    /**
     * Memulihkan kondisi objek setelah proses deserialisasi.
     *
     * @param input objek input untuk membaca data tersimpan
     * @throws IOException jika terjadi kesalahan pembacaan data
     * @throws ClassNotFoundException jika kelas objek tidak ditemukan
     */
    private void readObject(ObjectInputStream input)
            throws IOException, ClassNotFoundException {

        input.defaultReadObject();

        if (fileData == null || fileData.isBlank()) {
            fileData = DEFAULT_FILE_DATA;
        }

        if (fileLog == null || fileLog.isBlank()) {
            fileLog = DEFAULT_FILE_LOG;
        }

        if (daftarRoom == null) {
            daftarRoom = new ArrayList<>();
        }

        if (daftarPelanggan == null) {
            daftarPelanggan = new HashMap<>();
        }

        if (fasilitas == null) {
            fasilitas = new FasilitasKaraoke(
                    NAMA_FASILITAS_DEFAULT,
                    DESKRIPSI_FASILITAS_DEFAULT
            );
        }
    }

    /**
     * Menampilkan informasi fasilitas karaoke.
     */
    public void tampilkanFasilitas() {
        fasilitas.tampilkanFasilitas();
    }

    /**
     * Menambahkan room baru ke dalam daftar room.
     *
     * @param room objek room yang akan ditambahkan
     * @throws KaraokeException jika room tidak valid atau duplikat
     * @throws IOException jika pencatatan aktivitas gagal
     */
    public void tambahRoom(RoomKaraoke room)
            throws KaraokeException, IOException {

        if (room == null) {
            throw new KaraokeException("Room tidak valid.");
        }

        String nama = room.getNamaRoom().trim();

        if (nama.isEmpty()) {
            throw new KaraokeException("Nama room tidak boleh kosong.");
        }

        boolean duplikat = daftarRoom.stream()
                .anyMatch(item ->
                        item.getNamaRoom().equalsIgnoreCase(nama));

        if (duplikat) {
            throw new KaraokeException("Nama room sudah digunakan.");
        }

        daftarRoom.add(room);
        catatAktivitas("Menambahkan room: " + nama);
    }

    /**
     * Menampilkan seluruh data room yang tersedia.
     */
    public void lihatSemuaRoom() {
        if (daftarRoom.isEmpty()) {
            System.out.println("Belum ada data room.");
            return;
        }

        System.out.println("\n=== DAFTAR ROOM KARAOKE ===");

        System.out.printf(
                "%-15s %-15s %-10s %-13s %-20s%n",
                "Nama Room",
                "Tipe",
                "Kapasitas",
                "Harga/Jam",
                "Fasilitas"
        );

        for (RoomKaraoke room : daftarRoom) {
            room.tampilkanInfo();
        }

        System.out.println("Total Room: " + daftarRoom.size());
    }

    /**
     * Mengambil jumlah seluruh room yang terdaftar.
     *
     * @return jumlah room
     */
    public int getJumlahRoom() {
        return daftarRoom.size();
    }

    /**
     * Mengambil jumlah seluruh pelanggan yang terdaftar.
     *
     * @return jumlah pelanggan
     */
    public int getJumlahPelanggan() {
        return daftarPelanggan.size();
    }

    /**
     * Mengambil data room berdasarkan posisi dalam daftar.
     *
     * @param index posisi room dalam daftar
     * @return objek room pada posisi yang diminta
     * @throws KaraokeException jika posisi room tidak tersedia
     */
    public RoomKaraoke getRoom(int index)
            throws KaraokeException {

        if (index < 0 || index >= daftarRoom.size()) {
            throw new KaraokeException("Nomor room tidak tersedia.");
        }

        return daftarRoom.get(index);
    }

    /**
     * Mencari room berdasarkan nama room.
     *
     * @param nama nama room yang dicari
     * @return objek room yang ditemukan
     * @throws KaraokeException jika nama kosong atau room tidak ditemukan
     */
    public RoomKaraoke cariRoom(String nama)
            throws KaraokeException {

        if (nama == null || nama.isBlank()) {
            throw new KaraokeException("Nama room tidak boleh kosong.");
        }

        for (RoomKaraoke room : daftarRoom) {
            if (room.getNamaRoom().equalsIgnoreCase(nama.trim())) {
                return room;
            }
        }

        throw new KaraokeException(
                "Room '" + nama + "' tidak ditemukan."
        );
    }

    /**
     * Menambahkan pelanggan baru ke dalam sistem.
     *
     * @param pelanggan data pelanggan yang akan ditambahkan
     * @throws KaraokeException jika data tidak valid atau ID sudah terdaftar
     * @throws IOException jika pencatatan aktivitas gagal
     */
    public void tambahPelanggan(Pelanggan pelanggan)
            throws KaraokeException, IOException {

        validasiPelanggan(pelanggan);

        String id = pelanggan.getIdPelanggan().toUpperCase();

        if (daftarPelanggan.containsKey(id)) {
            throw new KaraokeException("ID pelanggan sudah terdaftar.");
        }

        daftarPelanggan.put(id, pelanggan);

        catatAktivitas(
                "Menambahkan pelanggan: "
                + pelanggan.getNama()
                + " (ID: " + id + ")"
        );
    }

    /**
     * Memperbarui informasi pelanggan yang sudah terdaftar.
     *
     * @param pelanggan data pelanggan terbaru
     * @throws KaraokeException jika data tidak valid atau ID tidak ditemukan
     * @throws IOException jika pencatatan aktivitas gagal
     */
    public void perbaruiPelanggan(Pelanggan pelanggan)
            throws KaraokeException, IOException {

        validasiPelanggan(pelanggan);

        String id = pelanggan.getIdPelanggan().toUpperCase();

        if (!daftarPelanggan.containsKey(id)) {
            throw new KaraokeException(
                    "Pelanggan dengan ID " + id + " tidak ditemukan."
            );
        }

        daftarPelanggan.put(id, pelanggan);

        catatAktivitas(
                "Memperbarui pelanggan: "
                + pelanggan.getNama()
                + " (ID: " + id + ")"
        );
    }

    /**
     * Memeriksa kelengkapan dan format data pelanggan.
     *
     * @param pelanggan objek pelanggan yang akan diperiksa
     * @throws KaraokeException jika terdapat data yang tidak valid
     */
    private void validasiPelanggan(Pelanggan pelanggan)
            throws KaraokeException {

        if (pelanggan == null) {
            throw new KaraokeException("Data pelanggan tidak valid.");
        }

        if (pelanggan.getIdPelanggan() == null
                || !pelanggan.getIdPelanggan().matches("P\\d{3,6}")) {
            throw new KaraokeException(
                    "Format ID pelanggan tidak valid. Contoh: P001."
            );
        }

        if (pelanggan.getNama() == null
                || pelanggan.getNama().isBlank()) {
            throw new KaraokeException("Nama pelanggan wajib diisi.");
        }

        if (pelanggan.getKategori() == null
                || pelanggan.getKategori().isBlank()) {
            throw new KaraokeException("Kategori pelanggan wajib dipilih.");
        }
    }

    /**
     * Menghapus pelanggan berdasarkan ID.
     *
     * @param id ID pelanggan yang akan dihapus
     * @throws KaraokeException jika ID kosong atau pelanggan tidak ditemukan
     * @throws IOException jika pencatatan aktivitas gagal
     */
    public void hapusPelanggan(String id)
            throws KaraokeException, IOException {

        if (id == null || id.isBlank()) {
            throw new KaraokeException("ID pelanggan tidak boleh kosong.");
        }

        String key = id.trim().toUpperCase();

        Pelanggan pelanggan = daftarPelanggan.remove(key);

        if (pelanggan == null) {
            throw new KaraokeException(
                    "Pelanggan dengan ID " + key + " tidak ditemukan."
            );
        }

        catatAktivitas(
                "Menghapus pelanggan: "
                + pelanggan.getNama()
                + " (ID: " + key + ")"
        );
    }

    /**
     * Mencari pelanggan berdasarkan ID.
     *
     * @param id ID pelanggan yang dicari
     * @return objek pelanggan yang ditemukan
     * @throws KaraokeException jika ID kosong atau pelanggan tidak ditemukan
     */
    public Pelanggan cariPelanggan(String id)
            throws KaraokeException {

        if (id == null || id.isBlank()) {
            throw new KaraokeException("ID pelanggan tidak boleh kosong.");
        }

        Pelanggan pelanggan = daftarPelanggan.get(
                id.trim().toUpperCase()
        );

        if (pelanggan == null) {
            throw new KaraokeException(
                    "Pelanggan dengan ID " + id + " tidak ditemukan."
            );
        }

        return pelanggan;
    }

    /**
     * Mencari pelanggan berdasarkan kata kunci nama atau ID.
     *
     * @param kataKunci kata kunci pencarian
     * @return daftar pelanggan yang sesuai dengan kata kunci
     */
    public List<Pelanggan> cariPelangganNama(String kataKunci) {

        String keyword = kataKunci == null
                ? ""
                : kataKunci.trim().toLowerCase();

        List<Pelanggan> hasil = new ArrayList<>();

        for (Pelanggan pelanggan : daftarPelanggan.values()) {
            String data = pelanggan.getIdPelanggan()
                    + " "
                    + pelanggan.getNama();

            if (data.toLowerCase().contains(keyword)) {
                hasil.add(pelanggan);
            }
        }

        return Collections.unmodifiableList(hasil);
    }

    /**
     * Menampilkan seluruh data pelanggan yang terdaftar.
     */
    public void lihatSemuaPelanggan() {

        if (daftarPelanggan.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }

        System.out.println("\n=== DAFTAR PELANGGAN ===");

        for (Map.Entry<String, Pelanggan> data
                : daftarPelanggan.entrySet()) {

            data.getValue().tampilkanInfo();
            System.out.println("-------------------------");
        }

        System.out.println(
                "Total Pelanggan: " + daftarPelanggan.size()
        );
    }

    /**
     * Mengisi sistem dengan data room dan pelanggan awal.
     *
     * @throws KaraokeException jika data awal tidak valid
     * @throws IOException jika pencatatan aktivitas gagal
     */
    public void isiDataAwal()
            throws KaraokeException, IOException {

        if (!daftarRoom.isEmpty() || !daftarPelanggan.isEmpty()) {
            return;
        }

        tambahRoom(new RoomRegular(
                "Regular A", 3, 50000, "Sound System"
        ));

        tambahRoom(new RoomRegular(
                "Regular B", 4, 60000, "Sound System"
        ));

        tambahRoom(new RoomVIP(
                "VIP A", 6, 100000, "Sound System + TV"
        ));

        tambahRoom(new RoomVIP(
                "VIP B", 8, 125000, "Sound System + TV"
        ));

        tambahRoom(new RoomFamily(
                "Family A", 10, 150000, "TV + Sofa"
        ));

        tambahPelanggan(new Pelanggan("P001", "Andi"));
        tambahPelanggan(new Pelanggan("P002", "Budi"));
        tambahPelanggan(new Pelanggan("P003", "Citra"));
    }

    /**
     * Mencatat aktivitas aplikasi ke dalam file log.
     *
     * @param aktivitas deskripsi aktivitas yang dilakukan
     * @throws IOException jika file log gagal ditulis
     */
    public void catatAktivitas(String aktivitas)
            throws IOException {

        String waktu = new SimpleDateFormat(
                "dd-MM-yyyy HH:mm:ss"
        ).format(new Date());

        try (FileWriter writer = new FileWriter(fileLog, true)) {
            writer.write(
                    "[" + waktu + "] "
                    + aktivitas
                    + System.lineSeparator()
            );
        }
    }

    /**
     * Membaca dan menampilkan riwayat aktivitas dari file log.
     *
     * @throws IOException jika file log gagal dibaca
     */
    public void bacaLogTransaksi()
            throws IOException {

        File file = new File(fileLog);

        if (!file.exists()) {
            System.out.println("File log belum tersedia.");
            return;
        }

        try (Scanner pembaca = new Scanner(file)) {

            System.out.println("\n=== RIWAYAT AKTIVITAS KARAOKE ===");

            if (!pembaca.hasNextLine()) {
                System.out.println("Belum ada aktivitas.");
            }

            while (pembaca.hasNextLine()) {
                System.out.println(pembaca.nextLine());
            }
        }
    }

    /**
     * Menyimpan seluruh data sistem ke dalam file menggunakan serialisasi.
     *
     * @throws IOException jika proses penyimpanan gagal
     */
    public void simpanDataKeFile()
            throws IOException {

        File file = new File(fileData);

        File parent = file.getAbsoluteFile().getParentFile();

        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException(
                    "Folder penyimpanan tidak dapat dibuat: " + parent
            );
        }

        try (
                FileOutputStream fileKeluar = new FileOutputStream(file);
                ObjectOutputStream objekKeluar =
                        new ObjectOutputStream(fileKeluar)
        ) {
            objekKeluar.writeObject(this);
            objekKeluar.flush();
        }
    }

    /**
     * Memuat data sistem dari file yang telah disimpan sebelumnya.
     *
     * @return true jika data berhasil dimuat, false jika file tidak tersedia
     * @throws IOException jika terjadi kesalahan pembacaan file
     * @throws ClassNotFoundException jika kelas objek tersimpan tidak ditemukan
     */
    public boolean muatDataDariFile()
            throws IOException, ClassNotFoundException {

        File file = new File(fileData);

        if (!file.exists()) {
            return false;
        }

        try (
                FileInputStream fileMasuk = new FileInputStream(file);
                ObjectInputStream objekMasuk =
                        new ObjectInputStream(fileMasuk)
        ) {
            Object objek = objekMasuk.readObject();

            if (!(objek instanceof ManajemenKaraoke dataTersimpan)) {
                throw new IOException(
                        "Format file data karaoke tidak dikenali."
                );
            }

            this.daftarRoom = dataTersimpan.daftarRoom == null
                    ? new ArrayList<>()
                    : new ArrayList<>(dataTersimpan.daftarRoom);

            this.daftarPelanggan = dataTersimpan.daftarPelanggan == null
                    ? new HashMap<>()
                    : new HashMap<>(dataTersimpan.daftarPelanggan);

            this.fasilitas = dataTersimpan.fasilitas == null
                    ? new FasilitasKaraoke(
                            NAMA_FASILITAS_DEFAULT,
                            DESKRIPSI_FASILITAS_DEFAULT
                    )
                    : dataTersimpan.fasilitas;

            RoomKaraoke.setJumlahRoom(daftarRoom.size());

            return true;
        }
    }

    /**
     * Mengambil daftar room dalam bentuk koleksi yang tidak dapat dimodifikasi.
     *
     * @return daftar room yang terdaftar
     */
    public List<RoomKaraoke> getDaftarRoom() {
        return Collections.unmodifiableList(
                new ArrayList<>(daftarRoom)
        );
    }

    /**
     * Mengambil daftar pelanggan dalam bentuk koleksi yang tidak dapat dimodifikasi.
     *
     * @return daftar pelanggan yang terdaftar
     */
    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(
                new ArrayList<>(daftarPelanggan.values())
        );
    }
}
