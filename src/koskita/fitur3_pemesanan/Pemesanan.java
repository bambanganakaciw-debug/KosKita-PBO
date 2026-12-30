package koskita.fitur3_pemesanan;

import java.io.Serializable;
import java.time.LocalDate;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur2_kamar.Kamar;

/**
 * Model pengajuan pemesanan kamar oleh penyewa sebelum dikonfirmasi menjadi kontrak.
 *
 * @author Dedy Setia Wibowo (103032400075)
 */
public class Pemesanan implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_MENUNGGU = "MENUNGGU";
    public static final String STATUS_DIKONFIRMASI = "DIKONFIRMASI";
    public static final String STATUS_DITOLAK = "DITOLAK";
    public static final String STATUS_DIBATALKAN = "DIBATALKAN";

    private String idPemesanan;
    private Penyewa penyewa;
    private Kamar kamar;
    private LocalDate tanggalPesan;
    private LocalDate rencanaMasuk;
    private int durasiBulan;
    private String status;
    private String alasanTolak;

    public Pemesanan(String idPemesanan, Penyewa penyewa, Kamar kamar,
                     LocalDate rencanaMasuk, int durasiBulan) {
        this.idPemesanan = idPemesanan;
        this.penyewa = penyewa;
        this.kamar = kamar;
        this.tanggalPesan = LocalDate.now();
        this.rencanaMasuk = rencanaMasuk;
        this.durasiBulan = durasiBulan;
        this.status = STATUS_MENUNGGU;
        this.alasanTolak = "";
    }

    public void konfirmasi() {
        this.status = STATUS_DIKONFIRMASI;
        this.alasanTolak = "";
    }

    public void tolak(String alasan) {
        this.status = STATUS_DITOLAK;
        this.alasanTolak = alasan == null || alasan.isBlank() ? "Ditolak oleh pemilik kos" : alasan.trim();
    }

    public void batalkan() {
        this.status = STATUS_DIBATALKAN;
    }

    public double getEstimasiTotal() {
        if (kamar == null) {
            return 0;
        }
        return kamar.hitungHargaBulanan() * durasiBulan;
    }

    public String getIdPemesanan() {
        return idPemesanan;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    public Kamar getKamar() {
        return kamar;
    }

    public void setKamar(Kamar kamar) {
        this.kamar = kamar;
    }

    public LocalDate getTanggalPesan() {
        return tanggalPesan;
    }

    public LocalDate getRencanaMasuk() {
        return rencanaMasuk;
    }

    public int getDurasiBulan() {
        return durasiBulan;
    }

    public String getStatus() {
        return status;
    }

    public String getAlasanTolak() {
        return alasanTolak == null ? "" : alasanTolak;
    }
}
