package koskita.fitur4_pembayaran;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import koskita.core.Theme;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur6_laporan.Exportable;

/**
 * Model tagihan sewa bulanan yang dapat menghitung denda keterlambatan (Rp5.000/hari)
 * serta mengekspor struk pembayaran dalam format teks melalui interface Exportable.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class Tagihan implements Exportable, Serializable {

    private static final long serialVersionUID = 1L;
    public static final double DENDA_PER_HARI = 5_000;

    private String idTagihan;
    private Kontrak kontrak;
    private String periode; // format YYYY-MM, misal "2026-12"
    private double jumlah;
    private LocalDate jatuhTempo;
    private boolean lunas;
    private double dendaTercatat;
    private MetodePembayaran metodeBayar;

    public Tagihan(String idTagihan, Kontrak kontrak, String periode, double jumlah, LocalDate jatuhTempo) {
        this.idTagihan = idTagihan;
        this.kontrak = kontrak;
        this.periode = periode;
        this.jumlah = jumlah;
        this.jatuhTempo = jatuhTempo;
        this.lunas = false;
        this.dendaTercatat = 0;
        this.metodeBayar = null;
    }

    /**
     * Menghitung denda keterlambatan sebesar Rp5.000 per hari melewati jatuh tempo.
     *
     * @return nominal denda
     */
    public double hitungDenda() {
        if (lunas) {
            return dendaTercatat;
        }
        if (jatuhTempo == null) {
            return 0;
        }
        LocalDate hariIni = LocalDate.now();
        if (hariIni.isAfter(jatuhTempo)) {
            long telatHari = ChronoUnit.DAYS.between(jatuhTempo, hariIni);
            return telatHari * DENDA_PER_HARI;
        }
        return 0;
    }

    public double getTotal() {
        return jumlah + hitungDenda();
    }

    public void tandaiLunas(MetodePembayaran metode) {
        this.dendaTercatat = hitungDenda();
        this.lunas = true;
        this.metodeBayar = metode;
    }

    /**
     * Menandai tagihan historis sebagai lunas tepat waktu (tanpa denda).
     */
    public void tandaiLunasTepatWaktu(MetodePembayaran metode, java.time.LocalDateTime waktuBayar) {
        this.dendaTercatat = 0;
        this.lunas = true;
        this.metodeBayar = metode;
        if (metode != null) {
            metode.jumlahBayar = this.jumlah;
            metode.setWaktuBayar(waktuBayar);
        }
    }

    public boolean isTerlambat() {
        return !lunas && jatuhTempo != null && LocalDate.now().isAfter(jatuhTempo);
    }

    public String getStatusText() {
        if (lunas) {
            return "LUNAS";
        }
        return isTerlambat() ? "TERLAMBAT" : "BELUM LUNAS";
    }

    @Override
    public String exportTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("                STRUK PEMBAYARAN KOSKITA            \n");
        sb.append("           Aplikasi Manajemen Kos Desktop           \n");
        sb.append("====================================================\n");
        sb.append(String.format("%-18s : %s%n", "ID Tagihan", idTagihan));
        sb.append(String.format("%-18s : %s%n", "Periode", periode));
        sb.append(String.format("%-18s : %s%n", "Penyewa",
                kontrak != null && kontrak.getPenyewa() != null ? kontrak.getPenyewa().getNama() : "-"));
        sb.append(String.format("%-18s : %s%n", "Kamar",
                kontrak != null && kontrak.getKamar() != null
                        ? "Kamar " + kontrak.getKamar().getNomorKamar() + " (" + kontrak.getKamar().getTipe() + ")"
                        : "-"));
        sb.append(String.format("%-18s : %s%n", "Jatuh Tempo", Theme.formatTanggal(jatuhTempo)));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-18s : %s%n", "Biaya Sewa Pokok", Theme.formatRupiah(jumlah)));
        sb.append(String.format("%-18s : %s%n", "Denda Keterlambatan", Theme.formatRupiah(hitungDenda())));
        sb.append(String.format("%-18s : %s%n", "TOTAL TAGIHAN", Theme.formatRupiah(getTotal())));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-18s : %s%n", "Status", getStatusText()));
        if (metodeBayar != null) {
            sb.append(String.format("%-18s : %s%n", "ID Transaksi", metodeBayar.getIdTransaksi()));
            sb.append(String.format("%-18s : %s%n", "Metode Bayar", metodeBayar.getNamaMetode()));
            sb.append(String.format("%-18s : %s%n", "Detail", metodeBayar.getRingkasanDetail()));
            sb.append(String.format("%-18s : %s%n", "Waktu Bayar", Theme.formatWaktu(metodeBayar.getWaktuBayar())));
        }
        sb.append("====================================================\n");
        sb.append("    Terima kasih telah melakukan pembayaran tepat   \n");
        sb.append("         waktu. Simpan struk ini sebagai bukti.     \n");
        sb.append("====================================================\n");
        return sb.toString();
    }

    public String getIdTagihan() {
        return idTagihan;
    }

    public Kontrak getKontrak() {
        return kontrak;
    }

    public void setKontrak(Kontrak kontrak) {
        this.kontrak = kontrak;
    }

    public String getPeriode() {
        return periode;
    }

    public double getJumlah() {
        return jumlah;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public boolean isLunas() {
        return lunas;
    }

    public MetodePembayaran getMetodeBayar() {
        return metodeBayar;
    }
}
