package koskita.fitur6_laporan;

/**
 * Interface untuk objek yang dapat diekspor ke representasi teks terformat
 * (misalnya struk pembayaran dan laporan).
 *
 * @author Hidayat Naufal Akhsan (103032400058)
 */
public interface Exportable {

    /**
     * Menghasilkan representasi teks terformat untuk ditampilkan atau disimpan ke file .txt.
     *
     * @return string hasil ekspor
     */
    String exportTeks();
}
