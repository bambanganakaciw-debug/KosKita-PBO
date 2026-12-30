package koskita.fitur4_pembayaran;

import java.time.LocalDate;
import java.util.ArrayList;
import koskita.core.FileUtil;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.Pemilik;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur3_pemesanan.PemesananManager;
import koskita.fitur5_keluhan.NotifikasiService;

/**
 * Pengelola tagihan bulanan, pencegahan duplikasi periode, proses pembayaran,
 * riwayat transaksi, dan persistensi lokal.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class PembayaranManager {

    private static final String FILE_NAME = "tagihan.dat";

    private final AuthService authService;
    private final PemesananManager pemesananManager;
    private NotifikasiService notifikasiService;

    private ArrayList<Tagihan> daftarTagihan;

    public PembayaranManager(AuthService authService, PemesananManager pemesananManager) {
        this.authService = authService;
        this.pemesananManager = pemesananManager;
        this.daftarTagihan = new ArrayList<>();
        muatData();
    }

    public void setNotifikasiService(NotifikasiService notifikasiService) {
        this.notifikasiService = notifikasiService;
    }

    public void sinkronkanReferensi() {
        for (Tagihan t : daftarTagihan) {
            if (t.getKontrak() != null) {
                Kontrak live = pemesananManager.cariKontrak(t.getKontrak().getIdKontrak());
                if (live != null) {
                    t.setKontrak(live);
                }
            }
        }
    }

    /**
     * Membuat tagihan bulanan baru untuk sebuah kontrak dengan pencegahan duplikat periode.
     *
     * @param kontrak    kontrak sewa aktif
     * @param periode    format YYYY-MM (contoh: 2026-12)
     * @param jatuhTempo tanggal jatuh tempo
     * @return objek Tagihan baru atau null jika periode sudah pernah dibuat
     */
    public Tagihan buatTagihanBulanan(Kontrak kontrak, String periode, LocalDate jatuhTempo) {
        if (kontrak == null || periode == null || periode.isBlank()) {
            return null;
        }
        String p = periode.trim();
        for (Tagihan existing : daftarTagihan) {
            if (existing.getKontrak() != null
                    && existing.getKontrak().getIdKontrak().equals(kontrak.getIdKontrak())
                    && existing.getPeriode().equalsIgnoreCase(p)) {
                return null; // cegah duplikat periode
            }
        }
        String id = "TGH-" + String.format("%03d", daftarTagihan.size() + 1);
        Tagihan baru = new Tagihan(id, kontrak, p, kontrak.getHargaPerBulan(), jatuhTempo);
        daftarTagihan.add(0, baru);
        simpanData();

        if (notifikasiService != null && kontrak.getPenyewa() != null) {
            notifikasiService.kirim(kontrak.getPenyewa(),
                    "Tagihan Baru Periode " + p,
                    "Tagihan sewa Kamar " + kontrak.getKamar().getNomorKamar()
                    + " periode " + p + " telah diterbitkan. Jatuh tempo: " + jatuhTempo + ".");
        }
        return baru;
    }

    public int generateTagihanMassal(String periode, LocalDate jatuhTempo) {
        int dibuat = 0;
        for (Kontrak k : pemesananManager.getKontrakAktif()) {
            if (buatTagihanBulanan(k, periode, jatuhTempo) != null) {
                dibuat++;
            }
        }
        return dibuat;
    }

    public boolean bayar(String idTagihan, MetodePembayaran metode) {
        Tagihan t = cariTagihan(idTagihan);
        if (t == null || t.isLunas() || metode == null) {
            return false;
        }
        if (!metode.proses(t)) {
            return false;
        }
        t.tandaiLunas(metode);
        simpanData();

        if (notifikasiService != null) {
            if (t.getKontrak() != null && t.getKontrak().getPenyewa() != null) {
                notifikasiService.kirim(t.getKontrak().getPenyewa(),
                        "Pembayaran Lunas (" + t.getIdTagihan() + ")",
                        "Pembayaran tagihan periode " + t.getPeriode() + " via " + metode.getNamaMetode() + " berhasil dicatat.");
            }
            Pemilik pemilik = authService.getPemilik();
            if (pemilik != null && t.getKontrak() != null) {
                notifikasiService.kirim(pemilik,
                        "Pembayaran Diterima (" + t.getIdTagihan() + ")",
                        t.getKontrak().getPenyewa().getNama() + " melunasi tagihan Kamar "
                        + t.getKontrak().getKamar().getNomorKamar() + " periode " + t.getPeriode() + ".");
            }
        }
        return true;
    }

    public String buatIdTransaksiBaru() {
        return "TRX-" + String.format("%04d", daftarTagihan.size() + 100 + (int) (Math.random() * 899));
    }

    public Tagihan cariTagihan(String idTagihan) {
        for (Tagihan t : daftarTagihan) {
            if (t.getIdTagihan().equalsIgnoreCase(idTagihan)) {
                return t;
            }
        }
        return null;
    }

    public ArrayList<Tagihan> getTagihanBelumLunas() {
        ArrayList<Tagihan> hasil = new ArrayList<>();
        for (Tagihan t : daftarTagihan) {
            if (!t.isLunas()) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public ArrayList<Tagihan> getTagihanBelumLunasByPenyewa(Penyewa penyewa) {
        ArrayList<Tagihan> hasil = new ArrayList<>();
        if (penyewa == null) return hasil;
        for (Tagihan t : daftarTagihan) {
            if (!t.isLunas() && isMilikPenyewa(t, penyewa)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public ArrayList<Tagihan> getRiwayat() {
        ArrayList<Tagihan> hasil = new ArrayList<>();
        for (Tagihan t : daftarTagihan) {
            if (t.isLunas()) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public ArrayList<Tagihan> getRiwayatByPenyewa(Penyewa penyewa) {
        ArrayList<Tagihan> hasil = new ArrayList<>();
        if (penyewa == null) return hasil;
        for (Tagihan t : daftarTagihan) {
            if (t.isLunas() && isMilikPenyewa(t, penyewa)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public ArrayList<Tagihan> getTagihanTerlambat() {
        ArrayList<Tagihan> hasil = new ArrayList<>();
        for (Tagihan t : daftarTagihan) {
            if (t.isTerlambat()) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public ArrayList<Tagihan> getTagihanByPenyewa(Penyewa penyewa) {
        ArrayList<Tagihan> hasil = new ArrayList<>();
        if (penyewa == null) return hasil;
        for (Tagihan t : daftarTagihan) {
            if (isMilikPenyewa(t, penyewa)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public double getTotalPendapatanPeriode(String periode) {
        double total = 0;
        for (Tagihan t : daftarTagihan) {
            if (t.isLunas() && (periode == null || periode.equalsIgnoreCase("SEMUA")
                    || t.getPeriode().equalsIgnoreCase(periode))) {
                total += t.getTotal();
            }
        }
        return total;
    }

    private boolean isMilikPenyewa(Tagihan t, Penyewa penyewa) {
        return t.getKontrak() != null
                && t.getKontrak().getPenyewa() != null
                && t.getKontrak().getPenyewa().getIdUser().equals(penyewa.getIdUser());
    }

    public ArrayList<Tagihan> getSemuaTagihan() {
        return daftarTagihan;
    }

    public void simpanData() {
        FileUtil.simpan(FILE_NAME, daftarTagihan);
    }

    public void muatData() {
        this.daftarTagihan = FileUtil.muat(FILE_NAME);
        sinkronkanReferensi();
    }
}
