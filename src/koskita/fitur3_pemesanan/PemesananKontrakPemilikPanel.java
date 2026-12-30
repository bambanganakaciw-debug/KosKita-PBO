package koskita.fitur3_pemesanan;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;

/**
 * Panel Pemilik Kos untuk mengelola pengajuan pemesanan (Konfirmasi / Tolak)
 * serta kontrak aktif dan riwayat kontrak penyewa.
 *
 * @author Dedy Setia Wibowo (103032400075)
 */
public class PemesananKontrakPemilikPanel extends JPanel {

    private final PemesananManager pemesananManager;
    private final Runnable onDataChanged;

    private final JComboBox<String> cmbFilterPemesanan = new JComboBox<>(new String[]{
        "Semua Status", "MENUNGGU", "DIKONFIRMASI", "DITOLAK", "DIBATALKAN"
    });
    private final DefaultTableModel modelPemesanan;
    private final JTable tblPemesanan;

    private final DefaultTableModel modelKontrak;
    private final JTable tblKontrak;

    public PemesananKontrakPemilikPanel(PemesananManager pemesananManager, Runnable onDataChanged) {
        this.pemesananManager = pemesananManager;
        this.onDataChanged = onDataChanged;

        modelPemesanan = new DefaultTableModel(
                new String[]{"ID", "Penyewa", "Kamar", "Tgl Pesan", "Rencana Masuk", "Durasi", "Estimasi Total", "Status", "Catatan"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblPemesanan = new JTable(modelPemesanan);

        modelKontrak = new DefaultTableModel(
                new String[]{"ID Kontrak", "Penyewa", "Kamar", "Mulai", "Selesai", "Sisa Hari", "Harga/Bulan", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblKontrak = new JTable(modelKontrak);

        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(Theme.createPageHeader(
                "Pemesanan & Kontrak",
                "Konfirmasi pengajuan kamar baru dan kelola masa aktif kontrak seluruh penyewa.",
                null
        ), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BODY_BOLD);
        tabs.addTab("Daftar Pemesanan", buildTabPemesanan());
        tabs.addTab("Kontrak Sewa", buildTabKontrak());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTabPemesanan() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        Theme.styleInput(cmbFilterPemesanan);
        cmbFilterPemesanan.setPreferredSize(new java.awt.Dimension(150, 36));
        cmbFilterPemesanan.addActionListener(e -> refreshData());
        left.add(cmbFilterPemesanan);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        Theme.RoundedButton btnKonf = Theme.createBookingButton("Konfirmasi Pemesanan");
        btnKonf.addActionListener(e -> prosesKonfirmasi());
        Theme.RoundedButton btnTolak = Theme.createSoftDangerButton("Tolak Pemesanan");
        btnTolak.addActionListener(e -> prosesTolak());

        right.add(btnKonf);
        right.add(btnTolak);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        card.add(bar, BorderLayout.NORTH);

        Theme.styleTable(tblPemesanan);
        tblPemesanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPemesanan.getColumnModel().getColumn(7).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(tblPemesanan, true, 90, 160, 95, 110, 120, 82, 130, 132, 200);

        card.add(Theme.createCleanScrollPane(tblPemesanan), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTabKontrak() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setOpaque(false);

        Theme.RoundedButton btnPerpanjang = Theme.createPrimaryButton("Perpanjang Kontrak");
        btnPerpanjang.addActionListener(e -> prosesPerpanjang());

        Theme.RoundedButton btnAkhiri = Theme.createSoftDangerButton("Akhiri Kontrak");
        btnAkhiri.addActionListener(e -> prosesAkhiri());

        bar.add(btnPerpanjang);
        bar.add(btnAkhiri);
        card.add(bar, BorderLayout.NORTH);

        Theme.styleTable(tblKontrak);
        tblKontrak.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKontrak.getColumnModel().getColumn(7).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(tblKontrak, true, 98, 165, 98, 110, 110, 90, 125, 128);

        card.add(Theme.createCleanScrollPane(tblKontrak), BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        modelPemesanan.setRowCount(0);
        String filter = (String) cmbFilterPemesanan.getSelectedItem();
        for (Pemesanan p : pemesananManager.getSemuaPemesanan()) {
            if (filter != null && !"Semua Status".equals(filter) && !p.getStatus().equalsIgnoreCase(filter)) {
                continue;
            }
            modelPemesanan.addRow(new Object[]{
                p.getIdPemesanan(),
                p.getPenyewa() != null ? p.getPenyewa().getNama() : "-",
                p.getKamar() != null ? "Kamar " + p.getKamar().getNomorKamar() : "-",
                Theme.formatTanggal(p.getTanggalPesan()),
                Theme.formatTanggal(p.getRencanaMasuk()),
                p.getDurasiBulan() + " Bulan",
                Theme.formatRupiah(p.getEstimasiTotal()),
                p.getStatus(),
                p.getAlasanTolak().isEmpty() ? "-" : p.getAlasanTolak()
            });
        }

        modelKontrak.setRowCount(0);
        for (Kontrak k : pemesananManager.getSemuaKontrak()) {
            String statusText = k.isAktif() ? (k.getSisaHari() <= 30 ? "HAMPIR HABIS" : "AKTIF") : "BERAKHIR";
            modelKontrak.addRow(new Object[]{
                k.getIdKontrak(),
                k.getPenyewa() != null ? k.getPenyewa().getNama() : "-",
                k.getKamar() != null ? "Kamar " + k.getKamar().getNomorKamar() : "-",
                Theme.formatTanggal(k.getTanggalMulai()),
                Theme.formatTanggal(k.getTanggalSelesai()),
                k.isAktif() ? k.getSisaHari() + " hari" : "-",
                Theme.formatRupiah(k.getHargaPerBulan()),
                statusText
            });
        }
    }

    private void prosesKonfirmasi() {
        int row = tblPemesanan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pemesanan yang ingin dikonfirmasi.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(modelPemesanan.getValueAt(row, 0));
        Pemesanan p = pemesananManager.cariPemesanan(id);
        if (p == null || !Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
            JOptionPane.showMessageDialog(this, "Hanya pemesanan berstatus MENUNGGU yang dapat dikonfirmasi.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Konfirmasi pemesanan " + id + " dan aktifkan kontrak sewa untuk " + p.getPenyewa().getNama() + "?",
                "Konfirmasi Pemesanan", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            Kontrak kontrak = pemesananManager.konfirmasiPemesanan(id);
            if (kontrak != null) {
                JOptionPane.showMessageDialog(this,
                        "Pemesanan dikonfirmasi! Kontrak " + kontrak.getIdKontrak() + " aktif dan tagihan bulan pertama telah dibuat.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
                if (onDataChanged != null) onDataChanged.run();
            }
        }
    }

    private void prosesTolak() {
        int row = tblPemesanan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pemesanan yang ingin ditolak.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(modelPemesanan.getValueAt(row, 0));
        Pemesanan p = pemesananManager.cariPemesanan(id);
        if (p == null || !Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
            JOptionPane.showMessageDialog(this, "Hanya pemesanan berstatus MENUNGGU yang dapat ditolak.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String alasan = JOptionPane.showInputDialog(this, "Masukkan alasan penolakan:", "Tolak Pemesanan", JOptionPane.QUESTION_MESSAGE);
        if (alasan != null) {
            pemesananManager.tolakPemesanan(id, alasan);
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void prosesPerpanjang() {
        int row = tblKontrak.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kontrak yang ingin diperpanjang.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(modelKontrak.getValueAt(row, 0));
        Kontrak k = pemesananManager.cariKontrak(id);
        if (k == null || !k.isAktif()) {
            JOptionPane.showMessageDialog(this, "Hanya kontrak aktif yang dapat diperpanjang.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] opsi = {"1 Bulan", "3 Bulan", "6 Bulan", "12 Bulan"};
        String pilih = (String) JOptionPane.showInputDialog(this,
                "Pilih tambahan durasi untuk Kontrak " + id + ":",
                "Perpanjang Kontrak", JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[1]);
        if (pilih != null) {
            int bulan = Integer.parseInt(pilih.replace(" Bulan", "").trim());
            pemesananManager.perpanjangKontrak(id, bulan);
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void prosesAkhiri() {
        int row = tblKontrak.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kontrak yang ingin diakhiri.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(modelKontrak.getValueAt(row, 0));
        Kontrak k = pemesananManager.cariKontrak(id);
        if (k == null || !k.isAktif()) {
            JOptionPane.showMessageDialog(this, "Kontrak ini sudah tidak aktif.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Akhiri kontrak " + id + "? Status Kamar " + k.getKamar().getNomorKamar() + " akan kembali menjadi TERSEDIA.",
                "Konfirmasi Akhiri Kontrak", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            pemesananManager.akhiriKontrak(id);
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }
}
