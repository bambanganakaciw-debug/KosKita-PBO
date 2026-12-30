package koskita.fitur5_keluhan;

import java.time.LocalDate;
import java.util.ArrayList;
import koskita.core.FileUtil;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.Pemilik;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur1_akun.User;

/**
 * Pengelola pengajuan dan tindak lanjut keluhan penyewa beserta persistensi lokal.
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public class KeluhanManager {

    private static final String FILE_NAME = "keluhan.dat";

    private final AuthService authService;
    private NotifikasiService notifikasiService;
    private ArrayList<Keluhan> daftarKeluhan;

    public KeluhanManager(AuthService authService) {
        this.authService = authService;
        this.daftarKeluhan = new ArrayList<>();
        muatData();
    }

    public void setNotifikasiService(NotifikasiService notifikasiService) {
        this.notifikasiService = notifikasiService;
    }

    public void sinkronkanReferensi() {
        for (Keluhan k : daftarKeluhan) {
            if (k.getPelapor() != null) {
                User live = authService.cariUserById(k.getPelapor().getIdUser());
                if (live instanceof Penyewa livePenyewa) {
                    k.setPelapor(livePenyewa);
                }
            }
        }
    }

    public Keluhan ajukan(Penyewa pelapor, String kategori, String deskripsi) {
        return ajukan(pelapor, kategori, deskripsi, LocalDate.now(), true);
    }

    public Keluhan ajukan(Penyewa pelapor, String kategori, String deskripsi, LocalDate tanggal, boolean kirimNotif) {
        if (pelapor == null || deskripsi == null || deskripsi.isBlank()) {
            return null;
        }
        String id = "KLH-" + String.format("%03d", daftarKeluhan.size() + 1);
        Keluhan keluhan = new Keluhan(id, pelapor, kategori, deskripsi.trim(), tanggal);
        daftarKeluhan.add(0, keluhan);
        simpanData();

        if (kirimNotif && notifikasiService != null) {
            Pemilik pemilik = authService.getPemilik();
            if (pemilik != null) {
                notifikasiService.kirim(pemilik,
                        "Keluhan Baru (" + id + ") — " + kategori,
                        pelapor.getNama() + " melaporkan: " + deskripsi.trim());
            }
        }
        return keluhan;
    }

    public boolean ubahStatus(String idKeluhan, StatusKeluhan statusBaru, String tanggapan) {
        Keluhan k = cariKeluhan(idKeluhan);
        if (k == null || statusBaru == null) {
            return false;
        }
        if (statusBaru == StatusKeluhan.DIPROSES) {
            k.prosesKeluhan(tanggapan);
        } else if (statusBaru == StatusKeluhan.SELESAI) {
            k.selesaikan(tanggapan);
        }
        simpanData();

        if (notifikasiService != null && k.getPelapor() != null) {
            notifikasiService.kirim(k.getPelapor(),
                    "Update Keluhan " + k.getIdKeluhan() + " (" + statusBaru.name() + ")",
                    "Keluhan \"" + k.getKategori() + "\" kini berstatus " + statusBaru.name()
                    + (k.getTanggapan().isEmpty() ? "." : ". Tanggapan: " + k.getTanggapan()));
        }
        return true;
    }

    public Keluhan cariKeluhan(String idKeluhan) {
        for (Keluhan k : daftarKeluhan) {
            if (k.getIdKeluhan().equalsIgnoreCase(idKeluhan)) {
                return k;
            }
        }
        return null;
    }

    public ArrayList<Keluhan> getByStatus(StatusKeluhan status) {
        ArrayList<Keluhan> hasil = new ArrayList<>();
        for (Keluhan k : daftarKeluhan) {
            if (k.getStatus() == status) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ArrayList<Keluhan> getByPenyewa(Penyewa penyewa) {
        ArrayList<Keluhan> hasil = new ArrayList<>();
        if (penyewa == null) return hasil;
        for (Keluhan k : daftarKeluhan) {
            if (k.getPelapor() != null && k.getPelapor().getIdUser().equals(penyewa.getIdUser())) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public int getJumlahPending() {
        int count = 0;
        for (Keluhan k : daftarKeluhan) {
            if (k.getStatus() != StatusKeluhan.SELESAI) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<Keluhan> getSemuaKeluhan() {
        return daftarKeluhan;
    }

    public void simpanData() {
        FileUtil.simpan(FILE_NAME, daftarKeluhan);
    }

    public void muatData() {
        this.daftarKeluhan = FileUtil.muat(FILE_NAME);
        sinkronkanReferensi();
    }
}
