package koskita.fitur2_kamar;

import java.io.Serializable;

/**
 * Representasi fasilitas tambahan yang dapat melekat pada sebuah kamar kos.
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public class Fasilitas implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nama;
    private double biayaTambahan;

    public Fasilitas(String nama, double biayaTambahan) {
        this.nama = nama;
        this.biayaTambahan = biayaTambahan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getBiayaTambahan() {
        return biayaTambahan;
    }

    public void setBiayaTambahan(double biayaTambahan) {
        this.biayaTambahan = biayaTambahan;
    }

    @Override
    public String toString() {
        if (biayaTambahan > 0) {
            return nama + " (+Rp" + String.format("%,.0f", biayaTambahan) + ")";
        }
        return nama;
    }
}
