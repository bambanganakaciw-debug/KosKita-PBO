package koskita.fitur4_pembayaran;

import java.time.LocalDateTime;

/**
 * Metode pembayaran menggunakan dompet digital (E-Wallet seperti GoPay, OVO, DANA, ShopeePay).
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class EWallet extends MetodePembayaran {

    private static final long serialVersionUID = 1L;

    private String provider;
    private String noHp;

    public EWallet(String idTransaksi, String provider, String noHp) {
        super(idTransaksi);
        this.provider = provider;
        this.noHp = noHp;
    }

    @Override
    public boolean proses(Tagihan tagihan) {
        if (tagihan == null || provider == null || provider.isBlank()
                || noHp == null || noHp.isBlank()) {
            return false;
        }
        this.jumlahBayar = tagihan.getTotal();
        this.waktuBayar = LocalDateTime.now();
        return true;
    }

    public String getProvider() {
        return provider;
    }

    public String getNoHp() {
        return noHp;
    }

    @Override
    public String getNamaMetode() {
        return "E-Wallet (" + provider + ")";
    }

    @Override
    public String getRingkasanDetail() {
        return provider + " | No. HP: " + noHp;
    }
}
