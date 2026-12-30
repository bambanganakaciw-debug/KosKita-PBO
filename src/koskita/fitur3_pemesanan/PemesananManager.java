package koskita.fitur3_pemesanan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.Consumer;
import koskita.core.FileUtil;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.Pemilik;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur1_akun.User;
import koskita.fitur2_kamar.Kamar;
import koskita.fitur2_kamar.KamarManager;
import koskita.fitur2_kamar.StatusKamar;
import koskita.fitur5_keluhan.NotifikasiService;

/**
 * Pengelola alur pemesanan kamar dan siklus hidup kontrak sewa (pengajuan,
 * konfirmasi, penolakan, perpanjangan, pengakhiran, dan persistensi lokal).
 *
 * @author Dedy Setia Wibowo (103032400075)
 */
public class PemesananManager {

    private static final String FILE_PEMESANAN = "pemesanan.dat";
    private static final String FILE_KONTRAK = "kontrak.dat";

    private final AuthService authService;
    private final KamarManager kamarManager;
    private NotifikasiService notifikasiService;
    private Consumer<Kontrak> onKontrakBaru;

    private ArrayList<Pemesanan> daftarPemesanan;
    private ArrayList<Kontrak> daftarKontrak;

    public PemesananManager(AuthService authService, KamarManager kamarManager) {
        this.authService = authService;
        this.kamarManager = kamarManager;
        this.daftarPemesanan = new ArrayList<>();
        this.daftarKontrak = new ArrayList<>();
        muatData();
    }

    public void setNotifikasiService(NotifikasiService notifikasiService) {
        this.notifikasiService = notifikasiService;
    }

    public void setOnKontrakBaru(Consumer<Kontrak> onKontrakBaru) {
        this.onKontrakBaru = onKontrakBaru;
    }

    /**
     * Mensinkronkan referensi objek Penyewa & Kamar pasca deserialisasi agar
     * merujuk ke instance kanonik dari AuthService dan KamarManager.
     */
    public void sinkronkanReferensi() {
        for (Pemesanan p : daftarPemesanan) {
            if (p.getPenyewa() != null) {
                User live = authService.cariUserById(p.getPenyewa().getIdUser());
                if (live instanceof Penyewa livePenyewa) {
                    p.setPenyewa(livePenyewa);
                }
            }
            if (p.getKamar() != null) {
                Kamar liveKamar = kamarManager.cariKamar(p.getKamar().getNomorKamar());
                if (liveKamar != null) {
                    p.setKamar(liveKamar);
                }
            }
        }
        for (Kontrak k : daftarKontrak) {
            if (k.getPenyewa() != null) {
                User live = authService.cariUserById(k.getPenyewa().getIdUser());
                if (live instanceof Penyewa livePenyewa) {
                    k.setPenyewa(livePenyewa);
                }
            }
            if (k.getKamar() != null) {
                Kamar liveKamar = kamarManager.cariKamar(k.getKamar().getNomorKamar());
                if (liveKamar != null) {
                    k.setKamar(liveKamar);
                }
            }
        }
    }

    public Pemesanan buatPemesanan(Penyewa penyewa, Kamar kamar, LocalDate rencanaMasuk, int durasiBulan) {
        if (penyewa == null || kamar == null || kamar.getStatus() != StatusKamar.TERSEDIA || durasiBulan <= 0) {
            return null;
        }
        String id = "PSN-" + String.format("%03d", daftarPemesanan.size() + 1);
        Pemesanan pemesanan = new Pemesanan(id, penyewa, kamar, rencanaMasuk, durasiBulan);
        kamar.setStatus(StatusKamar.DIPESAN);
        daftarPemesanan.add(0, pemesanan);
        kamarManager.simpanData();
        simpanData();

        if (notifikasiService != null) {
            Pemilik pemilik = authService.getPemilik();
            if (pemilik != null) {
                notifikasiService.kirim(pemilik,
                        "Pemesanan Baru — Kamar " + kamar.getNomorKamar(),
                        penyewa.getNama() + " mengajukan pemesanan Kamar " + kamar.getNomorKamar()
                        + " selama " + durasiBulan + " bulan.");
            }
            notifikasiService.kirim(penyewa,
                    "Pemesanan Diajukan (" + id + ")",
                    "Pengajuan pemesanan Kamar " + kamar.getNomorKamar() + " sedang menunggu konfirmasi pemilik.");
        }
        return pemesanan;
    }

    public Kontrak konfirmasiPemesanan(String idPemesanan) {
        Pemesanan p = cariPemesanan(idPemesanan);
        if (p == null || !Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
            return null;
        }
        p.konfirmasi();
        p.getKamar().setStatus(StatusKamar.TERISI);

        String idKontrak = "KTR-" + String.format("%03d", daftarKontrak.size() + 1);
        Kontrak kontrak = new Kontrak(
                idKontrak,
                p.getPenyewa(),
                p.getKamar(),
                p.getRencanaMasuk(),
                p.getDurasiBulan(),
                p.getKamar().hitungHargaBulanan()
        );
        daftarKontrak.add(0, kontrak);
        kamarManager.simpanData();
        simpanData();

        if (onKontrakBaru != null) {
            onKontrakBaru.accept(kontrak);
        }
        if (notifikasiService != null) {
            notifikasiService.kirim(p.getPenyewa(),
                    "Pemesanan Dikonfirmasi!",
                    "Selamat! Pemesanan Kamar " + p.getKamar().getNomorKamar()
                    + " telah dikonfirmasi. Kontrak " + idKontrak + " kini aktif.");
        }
        return kontrak;
    }

    public boolean tolakPemesanan(String idPemesanan, String alasan) {
        Pemesanan p = cariPemesanan(idPemesanan);
        if (p == null || !Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
            return false;
        }
        p.tolak(alasan);
        if (p.getKamar().getStatus() == StatusKamar.DIPESAN) {
            p.getKamar().setStatus(StatusKamar.TERSEDIA);
        }
        kamarManager.simpanData();
        simpanData();

        if (notifikasiService != null) {
            notifikasiService.kirim(p.getPenyewa(),
                    "Pemesanan Ditolak (" + p.getIdPemesanan() + ")",
                    "Pemesanan Kamar " + p.getKamar().getNomorKamar() + " ditolak. Alasan: " + p.getAlasanTolak());
        }
        return true;
    }

    public boolean batalkanPemesanan(String idPemesanan) {
        Pemesanan p = cariPemesanan(idPemesanan);
        if (p == null || !Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
            return false;
        }
        p.batalkan();
        if (p.getKamar().getStatus() == StatusKamar.DIPESAN) {
            p.getKamar().setStatus(StatusKamar.TERSEDIA);
        }
        kamarManager.simpanData();
        simpanData();
        return true;
    }

    public boolean perpanjangKontrak(String idKontrak, int tambahanBulan) {
        Kontrak k = cariKontrak(idKontrak);
        if (k == null || !k.isAktif() || tambahanBulan <= 0) {
            return false;
        }
        k.perpanjang(tambahanBulan);
        simpanData();
        if (notifikasiService != null) {
            notifikasiService.kirim(k.getPenyewa(),
                    "Kontrak Diperpanjang",
                    "Kontrak " + k.getIdKontrak() + " (Kamar " + k.getKamar().getNomorKamar()
                    + ") berhasil diperpanjang " + tambahanBulan + " bulan.");
        }
        return true;
    }

    public boolean akhiriKontrak(String idKontrak) {
        Kontrak k = cariKontrak(idKontrak);
        if (k == null || !k.isAktif()) {
            return false;
        }
        k.akhiri();
        if (k.getKamar() != null) {
            k.getKamar().setStatus(StatusKamar.TERSEDIA);
            kamarManager.simpanData();
        }
        simpanData();
        if (notifikasiService != null) {
            notifikasiService.kirim(k.getPenyewa(),
                    "Kontrak Sewa Berakhir",
                    "Kontrak " + k.getIdKontrak() + " untuk Kamar " + k.getKamar().getNomorKamar() + " telah diakhiri.");
        }
        return true;
    }

    public void tambahKontrakLangsung(Kontrak kontrak) {
        if (kontrak != null) {
            daftarKontrak.add(kontrak);
            if (kontrak.isAktif() && kontrak.getKamar() != null) {
                kontrak.getKamar().setStatus(StatusKamar.TERISI);
                kamarManager.simpanData();
            }
            simpanData();
        }
    }

    public Pemesanan cariPemesanan(String idPemesanan) {
        for (Pemesanan p : daftarPemesanan) {
            if (p.getIdPemesanan().equalsIgnoreCase(idPemesanan)) {
                return p;
            }
        }
        return null;
    }

    public Kontrak cariKontrak(String idKontrak) {
        for (Kontrak k : daftarKontrak) {
            if (k.getIdKontrak().equalsIgnoreCase(idKontrak)) {
                return k;
            }
        }
        return null;
    }

    public ArrayList<Pemesanan> getPemesananMenunggu() {
        ArrayList<Pemesanan> hasil = new ArrayList<>();
        for (Pemesanan p : daftarPemesanan) {
            if (Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public ArrayList<Pemesanan> getPemesananByPenyewa(Penyewa penyewa) {
        ArrayList<Pemesanan> hasil = new ArrayList<>();
        if (penyewa == null) return hasil;
        for (Pemesanan p : daftarPemesanan) {
            if (p.getPenyewa() != null && p.getPenyewa().getIdUser().equals(penyewa.getIdUser())) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public ArrayList<Pemesanan> getSemuaPemesanan() {
        return daftarPemesanan;
    }

    public ArrayList<Kontrak> getKontrakAktif() {
        ArrayList<Kontrak> hasil = new ArrayList<>();
        for (Kontrak k : daftarKontrak) {
            if (k.isAktif()) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public Kontrak getKontrakAktifByPenyewa(Penyewa penyewa) {
        if (penyewa == null) return null;
        for (Kontrak k : daftarKontrak) {
            if (k.isAktif() && k.getPenyewa() != null
                    && k.getPenyewa().getIdUser().equals(penyewa.getIdUser())) {
                return k;
            }
        }
        return null;
    }

    public ArrayList<Kontrak> getKontrakByPenyewa(Penyewa penyewa) {
        ArrayList<Kontrak> hasil = new ArrayList<>();
        if (penyewa == null) return hasil;
        for (Kontrak k : daftarKontrak) {
            if (k.getPenyewa() != null && k.getPenyewa().getIdUser().equals(penyewa.getIdUser())) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ArrayList<Kontrak> getKontrakHampirHabis() {
        return getKontrakHampirHabis(30);
    }

    public ArrayList<Kontrak> getKontrakHampirHabis(int batasHari) {
        ArrayList<Kontrak> hasil = new ArrayList<>();
        for (Kontrak k : daftarKontrak) {
            if (k.isAktif() && k.getSisaHari() <= batasHari && k.getSisaHari() >= 0) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ArrayList<Kontrak> getSemuaKontrak() {
        return daftarKontrak;
    }

    public void simpanData() {
        FileUtil.simpan(FILE_PEMESANAN, daftarPemesanan);
        FileUtil.simpan(FILE_KONTRAK, daftarKontrak);
    }

    public void muatData() {
        this.daftarPemesanan = FileUtil.muat(FILE_PEMESANAN);
        this.daftarKontrak = FileUtil.muat(FILE_KONTRAK);
        sinkronkanReferensi();
    }
}
