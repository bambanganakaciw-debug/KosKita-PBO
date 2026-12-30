package koskita.fitur3_pemesanan;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;
import koskita.fitur1_akun.Penyewa;

/**
 * Panel Kontrak Saya bagi Penyewa untuk melihat detail kontrak aktif,
 * sisa masa sewa, perpanjang/akhiri kontrak, serta status pengajuan pemesanan.
 *
 * @author Dedy Setia Wibowo (103032400075)
 */
public class KontrakSayaPanel extends JPanel {

    private final Penyewa penyewa;
    private final PemesananManager pemesananManager;
    private final Runnable onDataChanged;

    private final Theme.ImagePanel imgKamar = new Theme.ImagePanel(null, 12, "Belum Ada Kamar", Theme.PRIMARY);
    private final JLabel lblJudulKontrak = new JLabel("Belum Ada Kontrak Aktif");
    private final Theme.StatusBadge badgeStatus = new Theme.StatusBadge("NONAKTIF");
    private final JLabel lblInfoKamar = new JLabel("-");
    private final JLabel lblPeriode = new JLabel("-");
    private final JLabel lblSisaHari = new JLabel("-");
    private final JLabel lblHarga = new JLabel("-");
    private final Theme.RoundedButton btnPerpanjang = Theme.createPrimaryButton("Perpanjang Kontrak");
    private final Theme.RoundedButton btnAkhiri = Theme.createSoftDangerButton("Akhiri Kontrak");

    private final DefaultTableModel modelPemesanan;
    private final JTable tblPemesanan;

    public KontrakSayaPanel(Penyewa penyewa, PemesananManager pemesananManager, Runnable onDataChanged) {
        this.penyewa = penyewa;
        this.pemesananManager = pemesananManager;
        this.onDataChanged = onDataChanged;

        modelPemesanan = new DefaultTableModel(
                new String[]{"ID Pemesanan", "Kamar", "Tgl Pesan", "Rencana Masuk", "Durasi", "Estimasi Total", "Status", "Catatan"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblPemesanan = new JTable(modelPemesanan);

        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(Theme.createPageHeader(
                "Kontrak Saya",
                "Informasi masa sewa kamar aktif dan riwayat pengajuan pemesanan Anda.",
                null
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        // Active Contract Card
        Theme.RoundedPanel kontrakCard = new Theme.RoundedPanel(new BorderLayout(20, 0));
        kontrakCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        imgKamar.setPreferredSize(new Dimension(240, 165));
        kontrakCard.add(imgKamar, BorderLayout.WEST);

        JPanel infoCenter = new JPanel();
        infoCenter.setOpaque(false);
        infoCenter.setLayout(new BoxLayout(infoCenter, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        lblJudulKontrak.setFont(Theme.FONT_SECTION_TITLE);
        lblJudulKontrak.setForeground(Theme.TEXT_PRIMARY);
        titleRow.add(lblJudulKontrak);
        titleRow.add(badgeStatus);

        JPanel metaGrid = new JPanel(new GridLayout(2, 2, 16, 8));
        metaGrid.setOpaque(false);
        metaGrid.setAlignmentX(LEFT_ALIGNMENT);

        lblInfoKamar.setFont(Theme.FONT_BODY);
        lblPeriode.setFont(Theme.FONT_BODY);
        lblSisaHari.setFont(Theme.FONT_BODY_BOLD);
        lblHarga.setFont(Theme.FONT_BODY_BOLD);
        lblHarga.setForeground(Theme.BOOKING_GREEN);

        metaGrid.add(lblInfoKamar);
        metaGrid.add(lblPeriode);
        metaGrid.add(lblSisaHari);
        metaGrid.add(lblHarga);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnPerpanjang.addActionListener(e -> prosesPerpanjang());
        btnAkhiri.addActionListener(e -> prosesAkhiri());
        btnRow.add(btnPerpanjang);
        btnRow.add(btnAkhiri);

        infoCenter.add(titleRow);
        infoCenter.add(Box.createVerticalStrut(12));
        infoCenter.add(metaGrid);
        infoCenter.add(Box.createVerticalStrut(16));
        infoCenter.add(btnRow);

        kontrakCard.add(infoCenter, BorderLayout.CENTER);
        content.add(kontrakCard, BorderLayout.NORTH);

        // Booking requests table card
        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel tblHeader = new JPanel(new BorderLayout());
        tblHeader.setOpaque(false);
        JLabel lblTbl = new JLabel("Riwayat Pengajuan Pemesanan");
        lblTbl.setFont(Theme.FONT_SECTION_TITLE);
        lblTbl.setForeground(Theme.TEXT_PRIMARY);

        Theme.RoundedButton btnBatalkan = Theme.createSoftDangerButton("Batalkan Pemesanan");
        btnBatalkan.addActionListener(e -> prosesBatalkan());

        tblHeader.add(lblTbl, BorderLayout.WEST);
        tblHeader.add(btnBatalkan, BorderLayout.EAST);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        Theme.styleTable(tblPemesanan);
        tblPemesanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPemesanan.getColumnModel().getColumn(6).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(tblPemesanan, true, 108, 98, 110, 120, 84, 130, 132, 200);
        tableCard.add(Theme.createCleanScrollPane(tblPemesanan), BorderLayout.CENTER);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refreshData() {
        Kontrak aktif = pemesananManager.getKontrakAktifByPenyewa(penyewa);
        if (aktif == null) {
            imgKamar.setImagePath(null);
            lblJudulKontrak.setText("Belum Ada Kontrak Aktif");
            badgeStatus.setStatus("NONAKTIF");
            lblInfoKamar.setText("Kamar: -");
            lblPeriode.setText("Periode: -");
            lblSisaHari.setText("Sisa Masa Sewa: -");
            lblHarga.setText("Tarif Bulanan: -");
            btnPerpanjang.setEnabled(false);
            btnAkhiri.setEnabled(false);
        } else {
            imgKamar.setImagePath(aktif.getKamar().getImagePath());
            lblJudulKontrak.setText("Kontrak " + aktif.getIdKontrak() + " — Kamar " + aktif.getKamar().getNomorKamar());
            long sisa = aktif.getSisaHari();
            badgeStatus.setStatus(sisa <= 30 ? "HAMPIR HABIS" : "AKTIF");
            lblInfoKamar.setText("Tipe: " + aktif.getKamar().getTipe() + " • Lantai " + aktif.getKamar().getLantai());
            lblPeriode.setText("Masa Sewa: " + Theme.formatTanggal(aktif.getTanggalMulai())
                    + " s.d. " + Theme.formatTanggal(aktif.getTanggalSelesai()));
            lblSisaHari.setText("Sisa Waktu: " + Math.max(0, sisa) + " hari (" + aktif.getDurasiBulan() + " bulan)");
            lblHarga.setText("Tarif: " + Theme.formatRupiah(aktif.getHargaPerBulan()) + " / bulan");
            btnPerpanjang.setEnabled(true);
            btnAkhiri.setEnabled(true);
        }

        modelPemesanan.setRowCount(0);
        for (Pemesanan p : pemesananManager.getPemesananByPenyewa(penyewa)) {
            modelPemesanan.addRow(new Object[]{
                p.getIdPemesanan(),
                p.getKamar() != null ? "Kamar " + p.getKamar().getNomorKamar() : "-",
                Theme.formatTanggal(p.getTanggalPesan()),
                Theme.formatTanggal(p.getRencanaMasuk()),
                p.getDurasiBulan() + " Bulan",
                Theme.formatRupiah(p.getEstimasiTotal()),
                p.getStatus(),
                p.getAlasanTolak().isEmpty() ? "-" : p.getAlasanTolak()
            });
        }
    }

    private void prosesPerpanjang() {
        Kontrak aktif = pemesananManager.getKontrakAktifByPenyewa(penyewa);
        if (aktif == null) return;
        String[] opsi = {"1 Bulan", "3 Bulan", "6 Bulan", "12 Bulan"};
        String pilih = (String) JOptionPane.showInputDialog(this,
                "Pilih durasi perpanjangan kontrak Kamar " + aktif.getKamar().getNomorKamar() + ":",
                "Perpanjang Kontrak", JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[1]);
        if (pilih != null) {
            int bulan = Integer.parseInt(pilih.replace(" Bulan", "").trim());
            pemesananManager.perpanjangKontrak(aktif.getIdKontrak(), bulan);
            JOptionPane.showMessageDialog(this, "Kontrak berhasil diperpanjang selama " + bulan + " bulan.",
                    "Perpanjangan Berhasil", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void prosesAkhiri() {
        Kontrak aktif = pemesananManager.getKontrakAktifByPenyewa(penyewa);
        if (aktif == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Yakin ingin mengakhiri kontrak Kamar " + aktif.getKamar().getNomorKamar() + "?",
                "Konfirmasi Akhiri Kontrak", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            pemesananManager.akhiriKontrak(aktif.getIdKontrak());
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void prosesBatalkan() {
        int row = tblPemesanan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pemesanan yang ingin dibatalkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(modelPemesanan.getValueAt(row, 0));
        Pemesanan p = pemesananManager.cariPemesanan(id);
        if (p == null || !Pemesanan.STATUS_MENUNGGU.equals(p.getStatus())) {
            JOptionPane.showMessageDialog(this, "Hanya pemesanan berstatus MENUNGGU yang dapat dibatalkan.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Batalkan pengajuan pemesanan " + id + "?",
                "Batalkan Pemesanan", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            pemesananManager.batalkanPemesanan(id);
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }
}
