package koskita.fitur6_laporan;

import java.util.ArrayList;
import java.util.List;
import koskita.core.Theme;
import koskita.fitur4_pembayaran.Tagihan;

/**
 * Laporan keuangan kos berdasarkan periode tagihan: menghitung total pemasukan,
 * total tunggakan, jumlah tagihan lunas, dan belum lunas.
 *
 * @author Hidayat Naufal Akhsan (103032400058)
 */
public class LaporanKeuangan extends Laporan {

    private final List<Tagihan> sumberTagihan;
    private final List<Tagihan> tagihanTerfilter = new ArrayList<>();

    private double totalPemasukan;
    private double totalTunggakan;
    private int jumlahLunas;
    private int jumlahBelumLunas;

    public LaporanKeuangan(List<Tagihan> sumberTagihan, String periode) {
        super("Laporan Keuangan KosKita", periode);
        this.sumberTagihan = sumberTagihan != null ? sumberTagihan : new ArrayList<>();
    }

    @Override
    public void generate() {
        tagihanTerfilter.clear();
        totalPemasukan = 0;
        totalTunggakan = 0;
        jumlahLunas = 0;
        jumlahBelumLunas = 0;

        boolean semua = "SEMUA".equalsIgnoreCase(periode) || "Semua Periode".equalsIgnoreCase(periode);
        for (Tagihan t : sumberTagihan) {
            if (!semua && !t.getPeriode().equalsIgnoreCase(periode)) {
                continue;
            }
            tagihanTerfilter.add(t);
            if (t.isLunas()) {
                totalPemasukan += t.getTotal();
                jumlahLunas++;
            } else {
                totalTunggakan += t.getTotal();
                jumlahBelumLunas++;
            }
        }
    }

    @Override
    public String exportTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================================\n");
        sb.append("                        LAPORAN KEUANGAN KOSKITA                          \n");
        sb.append("==========================================================================\n");
        sb.append(String.format("%-20s : %s%n", "Periode Laporan", periode));
        sb.append(String.format("%-20s : %s%n", "Tanggal Cetak", Theme.formatTanggal(tanggalDibuat)));
        sb.append("--------------------------------------------------------------------------\n");
        sb.append(String.format("%-20s : %s (%d tagihan)%n", "Total Pemasukan", Theme.formatRupiah(totalPemasukan), jumlahLunas));
        sb.append(String.format("%-20s : %s (%d tagihan)%n", "Total Tunggakan", Theme.formatRupiah(totalTunggakan), jumlahBelumLunas));
        sb.append("--------------------------------------------------------------------------\n");
        sb.append(String.format("%-10s %-18s %-8s %-10s %-14s %-12s%n",
                "ID", "Penyewa", "Kamar", "Periode", "Total", "Status"));
        sb.append("--------------------------------------------------------------------------\n");
        for (Tagihan t : tagihanTerfilter) {
            String penyewa = t.getKontrak() != null && t.getKontrak().getPenyewa() != null
                    ? t.getKontrak().getPenyewa().getNama() : "-";
            String kamar = t.getKontrak() != null && t.getKontrak().getKamar() != null
                    ? t.getKontrak().getKamar().getNomorKamar() : "-";
            sb.append(String.format("%-10s %-18s %-8s %-10s %-14s %-12s%n",
                    t.getIdTagihan(),
                    penyewa.length() > 17 ? penyewa.substring(0, 17) : penyewa,
                    kamar,
                    t.getPeriode(),
                    Theme.formatRupiah(t.getTotal()),
                    t.getStatusText()));
        }
        sb.append("==========================================================================\n");
        return sb.toString();
    }

    public List<Tagihan> getTagihanTerfilter() {
        return tagihanTerfilter;
    }

    public double getTotalPemasukan() {
        return totalPemasukan;
    }

    public double getTotalTunggakan() {
        return totalTunggakan;
    }

    public int getJumlahLunas() {
        return jumlahLunas;
    }

    public int getJumlahBelumLunas() {
        return jumlahBelumLunas;
    }
}
