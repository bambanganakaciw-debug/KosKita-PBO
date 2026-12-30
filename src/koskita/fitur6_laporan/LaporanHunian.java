package koskita.fitur6_laporan;

import java.util.ArrayList;
import java.util.List;
import koskita.core.Theme;
import koskita.fitur2_kamar.Kamar;
import koskita.fitur2_kamar.StatusKamar;

/**
 * Laporan tingkat hunian kamar kos: menghitung jumlah kamar terisi, kosong,
 * dipesan, perbaikan, dan persentase okupansi.
 *
 * @author Hidayat Naufal Akhsan (103032400058)
 */
public class LaporanHunian extends Laporan {

    private final List<Kamar> daftarKamar;

    private int jumlahTerisi;
    private int jumlahKosong;
    private int jumlahDipesan;
    private int jumlahPerbaikan;

    public LaporanHunian(List<Kamar> daftarKamar, String periode) {
        super("Laporan Hunian KosKita", periode);
        this.daftarKamar = daftarKamar != null ? daftarKamar : new ArrayList<>();
    }

    @Override
    public void generate() {
        jumlahTerisi = 0;
        jumlahKosong = 0;
        jumlahDipesan = 0;
        jumlahPerbaikan = 0;

        for (Kamar k : daftarKamar) {
            if (k.getStatus() == StatusKamar.TERISI) {
                jumlahTerisi++;
            } else if (k.getStatus() == StatusKamar.TERSEDIA) {
                jumlahKosong++;
            } else if (k.getStatus() == StatusKamar.DIPESAN) {
                jumlahDipesan++;
            } else if (k.getStatus() == StatusKamar.PERBAIKAN) {
                jumlahPerbaikan++;
            }
        }
    }

    public double getPersentaseHunian() {
        if (daftarKamar.isEmpty()) {
            return 0;
        }
        return (jumlahTerisi * 100.0) / daftarKamar.size();
    }

    @Override
    public String exportTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================================\n");
        sb.append("                         LAPORAN HUNIAN KOSKITA                           \n");
        sb.append("==========================================================================\n");
        sb.append(String.format("%-20s : %s%n", "Periode Laporan", periode));
        sb.append(String.format("%-20s : %s%n", "Tanggal Cetak", Theme.formatTanggal(tanggalDibuat)));
        sb.append("--------------------------------------------------------------------------\n");
        sb.append(String.format("%-20s : %d kamar%n", "Total Unit Kamar", daftarKamar.size()));
        sb.append(String.format("%-20s : %d kamar (%.1f%%)%n", "Kamar Terisi", jumlahTerisi, getPersentaseHunian()));
        sb.append(String.format("%-20s : %d kamar%n", "Kamar Tersedia", jumlahKosong));
        sb.append(String.format("%-20s : %d kamar%n", "Kamar Dipesan", jumlahDipesan));
        sb.append(String.format("%-20s : %d kamar%n", "Dalam Perbaikan", jumlahPerbaikan));
        sb.append("--------------------------------------------------------------------------\n");
        sb.append(String.format("%-10s %-12s %-8s %-15s %-12s%n",
                "No.Kamar", "Tipe", "Lantai", "Harga/Bulan", "Status"));
        sb.append("--------------------------------------------------------------------------\n");
        for (Kamar k : daftarKamar) {
            sb.append(String.format("%-10s %-12s %-8s %-15s %-12s%n",
                    k.getNomorKamar(),
                    k.getTipe(),
                    "Lt." + k.getLantai(),
                    Theme.formatRupiah(k.hitungHargaBulanan()),
                    k.getStatus().name()));
        }
        sb.append("==========================================================================\n");
        return sb.toString();
    }

    public List<Kamar> getDaftarKamar() {
        return daftarKamar;
    }

    public int getJumlahTerisi() {
        return jumlahTerisi;
    }

    public int getJumlahKosong() {
        return jumlahKosong;
    }

    public int getJumlahDipesan() {
        return jumlahDipesan;
    }

    public int getJumlahPerbaikan() {
        return jumlahPerbaikan;
    }
}
