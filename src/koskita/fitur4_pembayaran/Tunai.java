package koskita.fitur4_pembayaran;

import java.time.LocalDateTime;
import koskita.core.Theme;

/**
 * Metode pembayaran secara tunai dengan perhitungan uang kembalian otomatis.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class Tunai extends MetodePembayaran {

    private static final long serialVersionUID = 1L;

    private double uangDiterima;

    public Tunai(String idTransaksi, double uangDiterima) {
        super(idTransaksi);
        this.uangDiterima = uangDiterima;
    }

    @Override
    public boolean proses(Tagihan tagihan) {
        if (tagihan == null) {
            return false;
        }
        double total = tagihan.getTotal();
        if (uangDiterima < total) {
            return false;
        }
        this.jumlahBayar = total;
        this.waktuBayar = LocalDateTime.now();
        return true;
    }

    public double getKembalian() {
        return Math.max(0, uangDiterima - jumlahBayar);
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getRingkasanDetail() {
        return "Diterima: " + Theme.formatRupiah(uangDiterima)
                + " | Kembalian: " + Theme.formatRupiah(getKembalian());
    }
}
