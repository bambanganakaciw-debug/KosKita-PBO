package koskita.fitur5_keluhan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import koskita.core.Theme;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur1_akun.User;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur4_pembayaran.Tagihan;

/**
 * Layanan pengiriman notifikasi individual, pengingat jatuh tempo tagihan (H-3),
 * pengingat kontrak hampir habis (H-30), dan broadcast pengumuman ke seluruh penyewa.
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public class NotifikasiService {

    private final AuthService authService;

    public NotifikasiService(AuthService authService) {
        this.authService = authService;
    }

    public void kirim(User penerima, String judul, String pesan) {
        if (penerima == null) {
            return;
        }
        String id = "NTF-" + System.currentTimeMillis() + "-" + (penerima.getDaftarNotifikasi().size() + 1);
        Notifikasi notif = new Notifikasi(id, judul, pesan);
        penerima.terimaNotifikasi(notif);
        authService.simpanData();
    }

    /**
     * Mengirim pengingat otomatis untuk tagihan belum lunas yang jatuh tempo dalam H-3 hari atau terlambat.
     * Mencegah duplikasi pengingat dengan judul sama.
     *
     * @param daftarTagihan seluruh daftar tagihan
     * @return jumlah pengingat yang dikirim
     */
    public int ingatkanJatuhTempo(List<Tagihan> daftarTagihan) {
        int terkirim = 0;
        LocalDate today = LocalDate.now();
        for (Tagihan t : daftarTagihan) {
            if (t.isLunas() || t.getKontrak() == null || t.getKontrak().getPenyewa() == null) {
                continue;
            }
            long selisih = ChronoUnit.DAYS.between(today, t.getJatuhTempo());
            if (selisih <= 3) {
                Penyewa penyewa = t.getKontrak().getPenyewa();
                String judul = "Pengingat Tagihan " + t.getIdTagihan() + " (" + t.getPeriode() + ")";
                if (!sudahAdaNotif(penyewa, judul)) {
                    String statusHari = selisih < 0
                            ? "sudah melewati jatuh tempo " + Math.abs(selisih) + " hari (denda berjalan " + Theme.formatRupiah(t.hitungDenda()) + ")."
                            : "akan jatuh tempo pada " + Theme.formatTanggal(t.getJatuhTempo()) + " (H-" + selisih + ").";
                    kirim(penyewa, judul, "Tagihan Kamar " + t.getKontrak().getKamar().getNomorKamar()
                            + " sebesar " + Theme.formatRupiah(t.getTotal()) + " " + statusHari);
                    terkirim++;
                }
            }
        }
        return terkirim;
    }

    /**
     * Mengirim pengingat otomatis untuk kontrak aktif yang masa berlakunya kurang dari atau sama dengan 30 hari (H-30).
     *
     * @param daftarKontrak seluruh daftar kontrak
     * @return jumlah pengingat yang dikirim
     */
    public int ingatkanKontrakHabis(List<Kontrak> daftarKontrak) {
        int terkirim = 0;
        for (Kontrak k : daftarKontrak) {
            if (!k.isAktif() || k.getPenyewa() == null) {
                continue;
            }
            long sisa = k.getSisaHari();
            if (sisa >= 0 && sisa <= 30) {
                Penyewa penyewa = k.getPenyewa();
                String judul = "Pengingat Kontrak Hampir Habis (" + k.getIdKontrak() + ")";
                if (!sudahAdaNotif(penyewa, judul)) {
                    kirim(penyewa, judul,
                            "Masa sewa Kamar " + k.getKamar().getNomorKamar()
                            + " akan berakhir pada " + Theme.formatTanggal(k.getTanggalSelesai())
                            + " (sisa " + sisa + " hari). Silakan perpanjang melalui menu Kontrak Saya.");
                    terkirim++;
                }
            }
        }
        return terkirim;
    }

    public int broadcast(List<Penyewa> daftarPenyewa, String judul, String pesan) {
        int count = 0;
        for (Penyewa p : daftarPenyewa) {
            String id = "BRD-" + System.currentTimeMillis() + "-" + count;
            p.terimaNotifikasi(new Notifikasi(id, "[Pengumuman] " + judul, pesan));
            count++;
        }
        authService.simpanData();
        return count;
    }

    private boolean sudahAdaNotif(User user, String judul) {
        for (Notifikasi n : user.getDaftarNotifikasi()) {
            if (n.getJudul().equalsIgnoreCase(judul)) {
                return true;
            }
        }
        return false;
    }
}
