package koskita.fitur5_keluhan;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import koskita.fitur1_akun.Penyewa;

/**
 * Model keluhan fasilitas atau layanan yang diajukan oleh penyewa kos.
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public class Keluhan implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idKeluhan;
    private Penyewa pelapor;
    private String kategori;
    private String deskripsi;
    private LocalDate tanggalLapor;
    private LocalDate tanggalSelesai;
    private StatusKeluhan status;
    private String tanggapan;

    public Keluhan(String idKeluhan, Penyewa pelapor, String kategori, String deskripsi) {
        this(idKeluhan, pelapor, kategori, deskripsi, LocalDate.now());
    }

    public Keluhan(String idKeluhan, Penyewa pelapor, String kategori, String deskripsi, LocalDate tanggalLapor) {
        this.idKeluhan = idKeluhan;
        this.pelapor = pelapor;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.tanggalLapor = tanggalLapor != null ? tanggalLapor : LocalDate.now();
        this.status = StatusKeluhan.MENUNGGU;
        this.tanggapan = "";
    }

    public void prosesKeluhan(String tanggapan) {
        this.status = StatusKeluhan.DIPROSES;
        if (tanggapan != null && !tanggapan.isBlank()) {
            this.tanggapan = tanggapan.trim();
        }
    }

    public void selesaikan(String tanggapan) {
        this.status = StatusKeluhan.SELESAI;
        this.tanggalSelesai = LocalDate.now();
        if (tanggapan != null && !tanggapan.isBlank()) {
            this.tanggapan = tanggapan.trim();
        }
    }

    public long getLamaProses() {
        LocalDate akhir = tanggalSelesai != null ? tanggalSelesai : LocalDate.now();
        long hari = ChronoUnit.DAYS.between(tanggalLapor, akhir);
        return Math.max(0, hari);
    }

    public String getIdKeluhan() {
        return idKeluhan;
    }

    public Penyewa getPelapor() {
        return pelapor;
    }

    public void setPelapor(Penyewa pelapor) {
        this.pelapor = pelapor;
    }

    public String getKategori() {
        return kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public LocalDate getTanggalLapor() {
        return tanggalLapor;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public StatusKeluhan getStatus() {
        return status;
    }

    public String getTanggapan() {
        return tanggapan == null ? "" : tanggapan;
    }
}
