package koskita.fitur2_kamar;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Kelas abstrak induk untuk kamar kos (KamarStandar dan KamarEksklusif).
 * Menerapkan konsep inheritance & polymorphism pada hitungHargaBulanan() dan getTipe().
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public abstract class Kamar implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String nomorKamar;
    protected int lantai;
    protected double hargaDasar;
    protected StatusKamar status;
    protected ArrayList<Fasilitas> fasilitas;
    protected String imagePath;
    protected String deskripsi;

    public Kamar(String nomorKamar, int lantai, double hargaDasar, StatusKamar status, String imagePath) {
        this.nomorKamar = nomorKamar;
        this.lantai = lantai;
        this.hargaDasar = hargaDasar;
        this.status = status != null ? status : StatusKamar.TERSEDIA;
        this.fasilitas = new ArrayList<>();
        this.imagePath = imagePath;
        this.deskripsi = "";
    }

    public abstract double hitungHargaBulanan();

    public abstract String getTipe();

    public abstract String getRingkasanFasilitas();

    public double hitungBiayaFasilitasTambahan() {
        double total = 0;
        if (fasilitas != null) {
            for (Fasilitas f : fasilitas) {
                total += f.getBiayaTambahan();
            }
        }
        return total;
    }

    public void tambahFasilitas(Fasilitas f) {
        if (fasilitas == null) {
            fasilitas = new ArrayList<>();
        }
        if (f != null) {
            fasilitas.add(f);
        }
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public int getLantai() {
        return lantai;
    }

    public void setLantai(int lantai) {
        this.lantai = lantai;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(double hargaDasar) {
        this.hargaDasar = hargaDasar;
    }

    public StatusKamar getStatus() {
        return status;
    }

    public void setStatus(StatusKamar status) {
        this.status = status;
    }

    public ArrayList<Fasilitas> getFasilitas() {
        if (fasilitas == null) {
            fasilitas = new ArrayList<>();
        }
        return fasilitas;
    }

    public void setFasilitas(ArrayList<Fasilitas> fasilitas) {
        this.fasilitas = fasilitas != null ? fasilitas : new ArrayList<>();
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    @Override
    public String toString() {
        return "Kamar " + nomorKamar + " (" + getTipe() + " - Lt." + lantai + ")";
    }
}
