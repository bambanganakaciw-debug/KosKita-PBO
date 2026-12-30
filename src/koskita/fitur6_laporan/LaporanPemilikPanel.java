package koskita.fitur6_laporan;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.time.YearMonth;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;
import koskita.fitur2_kamar.Kamar;
import koskita.fitur2_kamar.KamarManager;
import koskita.fitur4_pembayaran.PembayaranManager;
import koskita.fitur4_pembayaran.Tagihan;

/**
 * Panel Laporan Keuangan & Hunian untuk Pemilik Kos.
 * Menyediakan pilihan jenis laporan & periode, ringkasan KPI, JTable detail,
 * pratinjau teks ekspor, serta tombol Simpan .txt via JFileChooser.
 *
 * @author Hidayat Naufal Akhsan (103032400058)
 */
public class LaporanPemilikPanel extends JPanel {

    private final KamarManager kamarManager;
    private final PembayaranManager pembayaranManager;

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Laporan Keuangan", "Laporan Hunian"});
    private final JComboBox<String> cmbPeriode = new JComboBox<>();

    private final Theme.KpiCard kpi1 = new Theme.KpiCard("Ringkasan 1", "-", "-", true);
    private final Theme.KpiCard kpi2 = new Theme.KpiCard("Ringkasan 2", "-", "-", false);
    private final Theme.KpiCard kpi3 = new Theme.KpiCard("Ringkasan 3", "-", "-", false);

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea txtPreview = new JTextArea();

    private Laporan laporanAktif;

    public LaporanPemilikPanel(KamarManager kamarManager, PembayaranManager pembayaranManager) {
        this.kamarManager = kamarManager;
        this.pembayaranManager = pembayaranManager;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        Theme.RoundedButton btnSimpan = Theme.createPrimaryButton("Simpan Laporan (.txt)");
        btnSimpan.addActionListener(e -> simpanLaporanTxt());

        add(Theme.createPageHeader(
                "Laporan Keuangan & Hunian",
                "Analisis pemasukan, tunggakan, dan okupansi kamar lalu ekspor ke berkas teks.",
                btnSimpan
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        // Top controls + KPIs
        JPanel topBox = new JPanel(new BorderLayout(0, 14));
        topBox.setOpaque(false);

        Theme.RoundedPanel controlCard = new Theme.RoundedPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        controlCard.setBorder(new EmptyBorder(4, 10, 4, 10));

        Theme.styleInput(cmbJenis);
        cmbJenis.setPreferredSize(new java.awt.Dimension(175, 38));
        Theme.styleInput(cmbPeriode);
        cmbPeriode.setPreferredSize(new java.awt.Dimension(160, 38));
        cmbPeriode.setEditable(true);

        Theme.RoundedButton btnGenerate = Theme.createBookingButton("Generate Laporan");
        btnGenerate.addActionListener(e -> generateLaporan());

        controlCard.add(new JLabel("Jenis Laporan:"));
        controlCard.add(cmbJenis);
        controlCard.add(new JLabel("Periode:"));
        controlCard.add(cmbPeriode);
        controlCard.add(btnGenerate);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(kpi1);
        kpiRow.add(kpi2);
        kpiRow.add(kpi3);

        topBox.add(controlCard, BorderLayout.NORTH);
        topBox.add(kpiRow, BorderLayout.CENTER);
        center.add(topBox, BorderLayout.NORTH);

        // Tabs: Table view & Text preview
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BODY_BOLD);

        Theme.RoundedPanel tableWrap = new Theme.RoundedPanel(new BorderLayout());
        tableWrap.setBorder(new EmptyBorder(12, 14, 12, 14));
        Theme.styleTable(table);
        tableWrap.add(Theme.createCleanScrollPane(table), BorderLayout.CENTER);

        Theme.RoundedPanel textWrap = new Theme.RoundedPanel(new BorderLayout());
        textWrap.setBorder(new EmptyBorder(12, 14, 12, 14));
        txtPreview.setFont(Theme.FONT_MONO);
        txtPreview.setEditable(false);
        txtPreview.setBackground(Theme.SUBTLE_BG);
        txtPreview.setBorder(new EmptyBorder(12, 14, 12, 14));
        textWrap.add(Theme.createCleanScrollPane(txtPreview), BorderLayout.CENTER);

        tabs.addTab("Tampilan Tabel", tableWrap);
        tabs.addTab("Pratinjau Ekspor (.txt)", textWrap);

        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> generateLaporan());
    }

    public void refreshData() {
        Object prevPeriode = cmbPeriode.getSelectedItem();
        Set<String> periodes = new LinkedHashSet<>();
        periodes.add("SEMUA");
        periodes.add(YearMonth.now().toString());
        for (Tagihan t : pembayaranManager.getSemuaTagihan()) {
            if (t.getPeriode() != null && !t.getPeriode().isBlank()) {
                periodes.add(t.getPeriode());
            }
        }
        cmbPeriode.removeAllItems();
        for (String p : periodes) {
            cmbPeriode.addItem(p);
        }
        if (prevPeriode != null && periodes.contains(prevPeriode.toString())) {
            cmbPeriode.setSelectedItem(prevPeriode);
        }
        generateLaporan();
    }

    private void generateLaporan() {
        String jenis = (String) cmbJenis.getSelectedItem();
        String periode = cmbPeriode.getSelectedItem() == null ? "SEMUA" : cmbPeriode.getSelectedItem().toString().trim();

        if ("Laporan Keuangan".equals(jenis)) {
            LaporanKeuangan lk = new LaporanKeuangan(pembayaranManager.getSemuaTagihan(), periode);
            lk.generate();
            laporanAktif = lk;

            kpi1.update(Theme.formatRupiah(lk.getTotalPemasukan()), "Total Pemasukan (" + lk.getJumlahLunas() + " lunas)");
            kpi2.update(Theme.formatRupiah(lk.getTotalTunggakan()), "Total Tunggakan (" + lk.getJumlahBelumLunas() + " belum lunas)");
            kpi3.update(lk.getTagihanTerfilter().size() + " Tagihan", "Periode: " + lk.getPeriode());

            model.setDataVector(new Object[0][0],
                    new String[]{"ID Tagihan", "Penyewa", "Kamar", "Periode", "Pokok", "Denda", "Total", "Status"});
            for (Tagihan t : lk.getTagihanTerfilter()) {
                model.addRow(new Object[]{
                    t.getIdTagihan(),
                    t.getKontrak() != null && t.getKontrak().getPenyewa() != null ? t.getKontrak().getPenyewa().getNama() : "-",
                    t.getKontrak() != null && t.getKontrak().getKamar() != null ? "Kamar " + t.getKontrak().getKamar().getNomorKamar() : "-",
                    t.getPeriode(),
                    Theme.formatRupiah(t.getJumlah()),
                    Theme.formatRupiah(t.hitungDenda()),
                    Theme.formatRupiah(t.getTotal()),
                    t.getStatusText()
                });
            }
            table.getColumnModel().getColumn(7).setCellRenderer(new Theme.StatusPillRenderer());
            Theme.setColumnWidths(table, true, 98, 170, 98, 98, 118, 100, 120, 128);
        } else {
            LaporanHunian lh = new LaporanHunian(kamarManager.getSemuaKamar(), periode);
            lh.generate();
            laporanAktif = lh;

            kpi1.update(String.format("%.1f%%", lh.getPersentaseHunian()), "Okupansi (" + lh.getJumlahTerisi() + " terisi)");
            kpi2.update(lh.getJumlahKosong() + " Kamar", "Tersedia untuk dipesan");
            kpi3.update((lh.getJumlahDipesan() + lh.getJumlahPerbaikan()) + " Kamar",
                    "Dipesan: " + lh.getJumlahDipesan() + " • Perbaikan: " + lh.getJumlahPerbaikan());

            model.setDataVector(new Object[0][0],
                    new String[]{"No. Kamar", "Tipe", "Lantai", "Harga Bulanan", "Fasilitas", "Status"});
            for (Kamar k : lh.getDaftarKamar()) {
                model.addRow(new Object[]{
                    k.getNomorKamar(),
                    k.getTipe(),
                    "Lt. " + k.getLantai(),
                    Theme.formatRupiah(k.hitungHargaBulanan()),
                    k.getRingkasanFasilitas(),
                    k.getStatus().name()
                });
            }
            table.getColumnModel().getColumn(5).setCellRenderer(new Theme.StatusPillRenderer());
            Theme.setColumnWidths(table, true, 98, 115, 80, 130, 320, 122);
        }

        txtPreview.setText(laporanAktif.exportTeks());
        txtPreview.setCaretPosition(0);
    }

    private void simpanLaporanTxt() {
        if (laporanAktif == null) {
            generateLaporan();
        }
        String defaultName = laporanAktif.getJudul().replace(" ", "_") + "_" + laporanAktif.getPeriode() + ".txt";
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName));
        fc.setFileFilter(new FileNameExtensionFilter("Text File (*.txt)", "txt"));

        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            try {
                laporanAktif.simpanKeFile(file.getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                        "Laporan berhasil disimpan ke:\n" + file.getAbsolutePath(),
                        "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan laporan: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
