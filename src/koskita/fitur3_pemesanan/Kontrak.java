package koskita.fitur3_pemesanan;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur2_kamar.Kamar;

/**
 * Model kontrak sewa kamar aktif maupun riwayat kontrak antara Penyewa dan Pemilik.
 *
 * @author Dedy Setia Wibowo (103032400075)
 */
public class Kontrak implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idKontrak;
    private Penyewa penyewa;
    private Kamar kamar;
    private LocalDate tanggalMulai;
    private int durasiBulan;
    private double hargaPerBulan;
    private boolean aktif;

    public Kontrak(String idKontrak, Penyewa penyewa, Kamar kamar,
                   LocalDate tanggalMulai, int durasiBulan, double hargaPerBulan) {
        this.idKontrak = idKontrak;
        this.penyewa = penyewa;
        this.kamar = kamar;
        this.tanggalMulai = tanggalMulai;
        this.durasiBulan = durasiBulan;
        this.hargaPerBulan = hargaPerBulan;
        this.aktif = true;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalMulai.plusMonths(durasiBulan);
    }

    public long getSisaHari() {
        if (!aktif) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), getTanggalSelesai());
    }

    public void perpanjang(int tambahanBulan) {
        if (tambahanBulan > 0 && aktif) {
            this.durasiBulan += tambahanBulan;
        }
    }

    public void akhiri() {
        this.aktif = false;
    }

    public String getIdKontrak() {
        return idKontrak;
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

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public int getDurasiBulan() {
        return durasiBulan;
    }

    public double getHargaPerBulan() {
        return hargaPerBulan;
    }

    public boolean isAktif() {
        return aktif;
    }

    @Override
    public String toString() {
        return idKontrak + " - Kamar " + (kamar != null ? kamar.getNomorKamar() : "-")
                + " (" + (penyewa != null ? penyewa.getNama() : "-") + ")";
    }
}
