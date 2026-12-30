package koskita.fitur6_laporan;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Kelas abstrak induk untuk laporan manajemen kos (LaporanKeuangan & LaporanHunian).
 * Mengimplementasikan Exportable untuk ekspor teks dan penyimpanan file .txt.
 *
 * @author Hidayat Naufal Akhsan (103032400058)
 */
public abstract class Laporan implements Exportable {

    protected String judul;
    protected String periode;
    protected LocalDate tanggalDibuat;

    public Laporan(String judul, String periode) {
        this.judul = judul;
        this.periode = (periode == null || periode.isBlank()) ? "SEMUA" : periode.trim();
        this.tanggalDibuat = LocalDate.now();
    }

    public abstract void generate();

    public void simpanKeFile(String path) throws IOException {
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(path), StandardCharsets.UTF_8)) {
            writer.write(exportTeks());
        }
    }

    public String getJudul() {
        return judul;
    }

    public String getPeriode() {
        return periode;
    }

    public LocalDate getTanggalDibuat() {
        return tanggalDibuat;
    }
}
