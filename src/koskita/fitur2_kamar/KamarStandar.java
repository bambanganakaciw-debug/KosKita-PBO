package koskita.fitur2_kamar;

import java.util.ArrayList;
import java.util.List;

/**
 * Tipe kamar standar dengan opsi fasilitas Kamar Mandi Dalam (+Rp100.000).
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public class KamarStandar extends Kamar {

    private static final long serialVersionUID = 1L;
    public static final double BIAYA_KM_DALAM = 100_000;

    private boolean kamarMandiDalam;

    public KamarStandar(String nomorKamar, int lantai, double hargaDasar, StatusKamar status,
                        boolean kamarMandiDalam, String imagePath) {
        super(nomorKamar, lantai, hargaDasar, status, imagePath);
        this.kamarMandiDalam = kamarMandiDalam;
    }

    @Override
    public double hitungHargaBulanan() {
        double tambahan = kamarMandiDalam ? BIAYA_KM_DALAM : 0;
        return hargaDasar + tambahan + hitungBiayaFasilitasTambahan();
    }

    @Override
    public String getTipe() {
        return "Standar";
    }

    @Override
    public String getRingkasanFasilitas() {
        List<String> items = new ArrayList<>();
        items.add(kamarMandiDalam ? "KM Dalam" : "KM Luar");
        for (Fasilitas f : getFasilitas()) {
            items.add(f.getNama());
        }
        return String.join(" • ", items);
    }

    public boolean isKamarMandiDalam() {
        return kamarMandiDalam;
    }

    public void setKamarMandiDalam(boolean kamarMandiDalam) {
        this.kamarMandiDalam = kamarMandiDalam;
    }
}
