package koskita.fitur2_kamar;

import java.util.ArrayList;
import java.util.List;

/**
 * Tipe kamar eksklusif dengan opsi AC (+Rp250.000) dan Water Heater (+Rp100.000).
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public class KamarEksklusif extends Kamar {

    private static final long serialVersionUID = 1L;
    public static final double BIAYA_AC = 250_000;
    public static final double BIAYA_WATER_HEATER = 100_000;

    private boolean adaAC;
    private boolean adaWaterHeater;

    public KamarEksklusif(String nomorKamar, int lantai, double hargaDasar, StatusKamar status,
                          boolean adaAC, boolean adaWaterHeater, String imagePath) {
        super(nomorKamar, lantai, hargaDasar, status, imagePath);
        this.adaAC = adaAC;
        this.adaWaterHeater = adaWaterHeater;
    }

    @Override
    public double hitungHargaBulanan() {
        double tambahan = 0;
        if (adaAC) {
            tambahan += BIAYA_AC;
        }
        if (adaWaterHeater) {
            tambahan += BIAYA_WATER_HEATER;
        }
        return hargaDasar + tambahan + hitungBiayaFasilitasTambahan();
    }

    @Override
    public String getTipe() {
        return "Eksklusif";
    }

    @Override
    public String getRingkasanFasilitas() {
        List<String> items = new ArrayList<>();
        items.add("KM Dalam");
        if (adaAC) {
            items.add("AC");
        }
        if (adaWaterHeater) {
            items.add("Water Heater");
        }
        for (Fasilitas f : getFasilitas()) {
            items.add(f.getNama());
        }
        return String.join(" • ", items);
    }

    public boolean isAdaAC() {
        return adaAC;
    }

    public void setAdaAC(boolean adaAC) {
        this.adaAC = adaAC;
    }

    public boolean isAdaWaterHeater() {
        return adaWaterHeater;
    }

    public void setAdaWaterHeater(boolean adaWaterHeater) {
        this.adaWaterHeater = adaWaterHeater;
    }
}
