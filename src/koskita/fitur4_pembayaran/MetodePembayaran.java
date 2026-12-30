package koskita.fitur4_pembayaran;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Kelas abstrak induk untuk berbagai metode pembayaran tagihan kos
 * (Tunai, TransferBank, EWallet).
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public abstract class MetodePembayaran implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String idTransaksi;
    protected LocalDateTime waktuBayar;
    protected double jumlahBayar;

    public MetodePembayaran(String idTransaksi) {
        this.idTransaksi = idTransaksi;
        this.waktuBayar = LocalDateTime.now();
    }

    public abstract boolean proses(Tagihan tagihan);

    public abstract String getNamaMetode();

    public abstract String getRingkasanDetail();

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDateTime getWaktuBayar() {
        return waktuBayar;
    }

    public void setWaktuBayar(LocalDateTime waktuBayar) {
        this.waktuBayar = waktuBayar;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }
}
