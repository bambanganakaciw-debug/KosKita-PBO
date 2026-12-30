package koskita.fitur2_kamar;

import java.util.ArrayList;
import koskita.core.FileUtil;

/**
 * Pengelola data seluruh kamar kos (CRUD, pencarian, filter harga, dan persistensi lokal).
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public class KamarManager {

    private static final String FILE_NAME = "kamar.dat";

    private ArrayList<Kamar> daftarKamar;

    public KamarManager() {
        this.daftarKamar = new ArrayList<>();
        muatData();
    }

    public boolean tambahKamar(Kamar kamar) {
        if (kamar == null || kamar.getNomorKamar() == null || kamar.getNomorKamar().isBlank()) {
            return false;
        }
        if (cariKamar(kamar.getNomorKamar()) != null) {
            return false;
        }
        daftarKamar.add(kamar);
        simpanData();
        return true;
    }

    public boolean perbaruiKamar(String nomorLama, Kamar kamarBaru) {
        for (int i = 0; i < daftarKamar.size(); i++) {
            if (daftarKamar.get(i).getNomorKamar().equalsIgnoreCase(nomorLama)) {
                daftarKamar.set(i, kamarBaru);
                simpanData();
                return true;
            }
        }
        return false;
    }

    /**
     * Menghapus kamar berdasarkan nomor kamar.
     * Menolak penghapusan apabila kamar sedang DIPESAN atau TERISI.
     *
     * @param nomorKamar nomor kamar yang akan dihapus
     * @return true jika berhasil dihapus, false jika ditolak atau tidak ditemukan
     */
    public boolean hapusKamar(String nomorKamar) {
        Kamar target = cariKamar(nomorKamar);
        if (target == null) {
            return false;
        }
        if (target.getStatus() == StatusKamar.DIPESAN || target.getStatus() == StatusKamar.TERISI) {
            return false;
        }
        daftarKamar.remove(target);
        simpanData();
        return true;
    }

    public Kamar cariKamar(String nomorKamar) {
        if (nomorKamar == null) {
            return null;
        }
        for (Kamar k : daftarKamar) {
            if (k.getNomorKamar().equalsIgnoreCase(nomorKamar.trim())) {
                return k;
            }
        }
        return null;
    }

    public ArrayList<Kamar> getKamarTersedia() {
        ArrayList<Kamar> hasil = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            if (k.getStatus() == StatusKamar.TERSEDIA) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ArrayList<Kamar> filterHarga(double minHarga, double maxHarga) {
        ArrayList<Kamar> hasil = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            double harga = k.hitungHargaBulanan();
            if (harga >= minHarga && harga <= maxHarga) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ArrayList<Kamar> getByStatus(StatusKamar status) {
        ArrayList<Kamar> hasil = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            if (k.getStatus() == status) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ArrayList<Kamar> getSemuaKamar() {
        return daftarKamar;
    }

    public void simpanData() {
        FileUtil.simpan(FILE_NAME, daftarKamar);
    }

    public void muatData() {
        this.daftarKamar = FileUtil.muat(FILE_NAME);
    }
}
