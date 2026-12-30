package koskita.fitur5_keluhan;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;
import koskita.fitur1_akun.AuthService;

/**
 * Panel Pemilik Kos untuk menanggapi keluhan penyewa (Proses / Selesai)
 * dan mengirim pengumuman broadcast ke seluruh penyewa aktif.
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public class KeluhanPemilikPanel extends JPanel {

    private final AuthService authService;
    private final KeluhanManager keluhanManager;
    private final NotifikasiService notifikasiService;
    private final Runnable onDataChanged;

    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Semua Status", "MENUNGGU", "DIPROSES", "SELESAI"});
    private final DefaultTableModel model;
    private final JTable table;

    private final JLabel lblKeluhanTerpilih = new JLabel("Pilih keluhan dari tabel untuk memberi tanggapan.");
    private final JTextArea txtTanggapan = new JTextArea(4, 24);

    private final JTextField txtJudulBroadcast = new JTextField();
    private final JTextArea txtPesanBroadcast = new JTextArea(4, 24);

    public KeluhanPemilikPanel(AuthService authService, KeluhanManager keluhanManager,
                               NotifikasiService notifikasiService, Runnable onDataChanged) {
        this.authService = authService;
        this.keluhanManager = keluhanManager;
        this.notifikasiService = notifikasiService;
        this.onDataChanged = onDataChanged;

        model = new DefaultTableModel(
                new String[]{"ID", "Pelapor", "Kategori", "Deskripsi", "Tgl Lapor", "Lama", "Status", "Tanggapan"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);

        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(Theme.createPageHeader(
                "Keluhan & Notifikasi",
                "Tindak lanjuti laporan keluhan penghuni dan kirim pengumuman ke seluruh penyewa.",
                null
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);

        // Left: Complaints table
        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        Theme.styleInput(cmbFilter);
        cmbFilter.setPreferredSize(new java.awt.Dimension(150, 36));
        cmbFilter.addActionListener(e -> refreshData());
        bar.add(new JLabel("Filter Status:"));
        bar.add(cmbFilter);
        tableCard.add(bar, BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(6).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(table, true, 85, 155, 130, 260, 112, 76, 120, 230);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiPanelTanggapan();
            }
        });
        tableCard.add(Theme.createCleanScrollPane(table), BorderLayout.CENTER);
        body.add(tableCard, BorderLayout.CENTER);

        // Right column: Response card + Broadcast card
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setPreferredSize(new Dimension(300, 520));
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        // Card 1: Tindak Lanjut Keluhan
        Theme.RoundedPanel respCard = new Theme.RoundedPanel();
        respCard.setLayout(new BoxLayout(respCard, BoxLayout.Y_AXIS));
        respCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        respCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblRespTitle = new JLabel("Tindak Lanjut Keluhan");
        lblRespTitle.setFont(Theme.FONT_SECTION_TITLE);
        lblRespTitle.setForeground(Theme.TEXT_PRIMARY);
        lblRespTitle.setAlignmentX(LEFT_ALIGNMENT);

        lblKeluhanTerpilih.setFont(Theme.FONT_SMALL);
        lblKeluhanTerpilih.setForeground(Theme.TEXT_MUTED);
        lblKeluhanTerpilih.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleTextArea(txtTanggapan);
        javax.swing.JScrollPane spTang = Theme.createCleanScrollPane(txtTanggapan);
        spTang.setPreferredSize(new Dimension(290, 90));
        spTang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        spTang.setAlignmentX(LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        Theme.RoundedButton btnProses = Theme.createPrimaryButton("Proses");
        btnProses.addActionListener(e -> updateKeluhan(StatusKeluhan.DIPROSES));
        Theme.RoundedButton btnSelesai = Theme.createBookingButton("Tandai Selesai");
        btnSelesai.addActionListener(e -> updateKeluhan(StatusKeluhan.SELESAI));
        btnRow.add(btnProses);
        btnRow.add(btnSelesai);

        respCard.add(lblRespTitle);
        respCard.add(Box.createVerticalStrut(6));
        respCard.add(lblKeluhanTerpilih);
        respCard.add(Box.createVerticalStrut(10));
        respCard.add(spTang);
        respCard.add(Box.createVerticalStrut(10));
        respCard.add(btnRow);

        // Card 2: Broadcast Pengumuman
        Theme.RoundedPanel broadCard = new Theme.RoundedPanel();
        broadCard.setLayout(new BoxLayout(broadCard, BoxLayout.Y_AXIS));
        broadCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        broadCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblBroadTitle = new JLabel("Broadcast Pengumuman");
        lblBroadTitle.setFont(Theme.FONT_SECTION_TITLE);
        lblBroadTitle.setForeground(Theme.TEXT_PRIMARY);
        lblBroadTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblBroadSub = new JLabel("Kirim notifikasi ke semua akun penyewa.");
        lblBroadSub.setFont(Theme.FONT_TINY);
        lblBroadSub.setForeground(Theme.TEXT_MUTED);
        lblBroadSub.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleInput(txtJudulBroadcast);
        txtJudulBroadcast.putClientProperty("JTextField.placeholderText", "Judul pengumuman...");
        txtJudulBroadcast.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtJudulBroadcast.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleTextArea(txtPesanBroadcast);
        javax.swing.JScrollPane spBroad = Theme.createCleanScrollPane(txtPesanBroadcast);
        spBroad.setPreferredSize(new Dimension(290, 90));
        spBroad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        spBroad.setAlignmentX(LEFT_ALIGNMENT);

        Theme.RoundedButton btnKirimBroadcast = Theme.createPrimaryButton("Kirim Broadcast");
        btnKirimBroadcast.setAlignmentX(LEFT_ALIGNMENT);
        btnKirimBroadcast.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnKirimBroadcast.addActionListener(e -> kirimBroadcast());

        broadCard.add(lblBroadTitle);
        broadCard.add(Box.createVerticalStrut(3));
        broadCard.add(lblBroadSub);
        broadCard.add(Box.createVerticalStrut(10));
        broadCard.add(txtJudulBroadcast);
        broadCard.add(Box.createVerticalStrut(8));
        broadCard.add(spBroad);
        broadCard.add(Box.createVerticalStrut(10));
        broadCard.add(btnKirimBroadcast);

        rightCol.add(respCard);
        rightCol.add(Box.createVerticalStrut(16));
        rightCol.add(broadCard);
        rightCol.add(Box.createVerticalGlue());

        body.add(rightCol, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
    }

    public void refreshData() {
        model.setRowCount(0);
        String filter = (String) cmbFilter.getSelectedItem();
        for (Keluhan k : keluhanManager.getSemuaKeluhan()) {
            if (filter != null && !"Semua Status".equals(filter) && !k.getStatus().name().equals(filter)) {
                continue;
            }
            model.addRow(new Object[]{
                k.getIdKeluhan(),
                k.getPelapor() != null ? k.getPelapor().getNama() : "-",
                k.getKategori(),
                k.getDeskripsi(),
                Theme.formatTanggal(k.getTanggalLapor()),
                k.getLamaProses() + " hari",
                k.getStatus().name(),
                k.getTanggapan().isEmpty() ? "-" : k.getTanggapan()
            });
        }
        isiPanelTanggapan();
    }

    private void isiPanelTanggapan() {
        int row = table.getSelectedRow();
        if (row < 0) {
            lblKeluhanTerpilih.setText("Pilih keluhan dari tabel untuk memberi tanggapan.");
            txtTanggapan.setText("");
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        Keluhan k = keluhanManager.cariKeluhan(id);
        if (k != null) {
            lblKeluhanTerpilih.setText("<html><b>" + k.getIdKeluhan() + "</b> — " + k.getKategori()
                    + " (" + k.getPelapor().getNama() + ")</html>");
            txtTanggapan.setText(k.getTanggapan());
        }
    }

    private void updateKeluhan(StatusKeluhan statusBaru) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih keluhan pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        String tanggapan = txtTanggapan.getText().trim();
        if (tanggapan.isEmpty()) {
            tanggapan = statusBaru == StatusKeluhan.DIPROSES
                    ? "Keluhan sedang ditangani oleh teknisi kos."
                    : "Keluhan telah selesai ditangani.";
        }
        keluhanManager.ubahStatus(id, statusBaru, tanggapan);
        refreshData();
        if (onDataChanged != null) onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Status keluhan " + id + " diperbarui ke " + statusBaru.name() + ".",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void kirimBroadcast() {
        String judul = txtJudulBroadcast.getText().trim();
        String pesan = txtPesanBroadcast.getText().trim();
        if (judul.isEmpty() || pesan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul dan isi pengumuman wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int terkirim = notifikasiService.broadcast(authService.getSemuaPenyewa(), judul, pesan);
        txtJudulBroadcast.setText("");
        txtPesanBroadcast.setText("");
        if (onDataChanged != null) onDataChanged.run();
        JOptionPane.showMessageDialog(this,
                "Pengumuman berhasil dikirim ke " + terkirim + " penyewa.",
                "Broadcast Terkirim", JOptionPane.INFORMATION_MESSAGE);
    }
}
