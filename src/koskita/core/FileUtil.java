package koskita.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Utilitas generic untuk menyimpan dan memuat koleksi data lokal berbasis
 * Java Serialization (ObjectOutputStream / ObjectInputStream) ke folder data/.
 *
 * @author Kelompok 7 - PBO 2026 (Integrasi Bersama)
 */
public final class FileUtil {

    public static final String DATA_DIR = "data";

    private FileUtil() {
    }

    /**
     * Memastikan direktori data/ tersedia sebelum operasi I/O.
     */
    public static void pastikanFolderData() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Mengecek apakah file data utama masih kosong / belum pernah dibuat.
     *
     * @return true jika data awal perlu di-seed
     */
    public static boolean dataBelumAda() {
        File usersFile = new File(DATA_DIR, "users.dat");
        File kamarFile = new File(DATA_DIR, "kamar.dat");
        return !usersFile.exists() || !kamarFile.exists();
    }

    /**
     * Menyimpan ArrayList objek Serializable ke file lokal dalam folder data/.
     *
     * @param <T>      tipe objek Serializable
     * @param namaFile nama file (contoh: "users.dat")
     * @param data     daftar objek yang akan disimpan
     */
    public static <T> void simpan(String namaFile, ArrayList<T> data) {
        pastikanFolderData();
        File file = new File(DATA_DIR, namaFile);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("[FileUtil] Gagal menyimpan " + namaFile + ": " + e.getMessage());
        }
    }

    /**
     * Memuat ArrayList objek Serializable dari file lokal dalam folder data/.
     * Jika file belum ada atau rusak, mengembalikan ArrayList kosong secara aman.
     *
     * @param <T>      tipe objek Serializable
     * @param namaFile nama file (contoh: "users.dat")
     * @return ArrayList hasil deserialisasi atau ArrayList kosong
     */
    @SuppressWarnings("unchecked")
    public static <T> ArrayList<T> muat(String namaFile) {
        File file = new File(DATA_DIR, namaFile);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList<?>) {
                return (ArrayList<T>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[FileUtil] Gagal memuat " + namaFile + ": " + e.getMessage());
        }
        return new ArrayList<>();
    }
}
