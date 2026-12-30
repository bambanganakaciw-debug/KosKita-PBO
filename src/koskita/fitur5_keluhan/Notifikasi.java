package koskita.fitur5_keluhan;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Model notifikasi atau pengumuman yang dikirim kepada pengguna (Pemilik / Penyewa).
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public class Notifikasi implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idNotif;
    private String judul;
    private String pesan;
    private LocalDateTime waktu;
    private boolean dibaca;

    public Notifikasi(String idNotif, String judul, String pesan) {
        this.idNotif = idNotif;
        this.judul = judul;
        this.pesan = pesan;
        this.waktu = LocalDateTime.now();
        this.dibaca = false;
    }

    public Notifikasi(String idNotif, String judul, String pesan, LocalDateTime waktu, boolean dibaca) {
        this.idNotif = idNotif;
        this.judul = judul;
        this.pesan = pesan;
        this.waktu = waktu;
        this.dibaca = dibaca;
    }

    public void tandaiDibaca() {
        this.dibaca = true;
    }

    public String getIdNotif() {
        return idNotif;
    }

    public String getJudul() {
        return judul;
    }

    public String getPesan() {
        return pesan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public boolean isDibaca() {
        return dibaca;
    }

    @Override
    public String toString() {
        return "[" + (dibaca ? "Dibaca" : "Baru") + "] " + judul + " - " + pesan;
    }
}
