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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.Penyewa;

/**
 * Panel Keluhan & Kotak Masuk Notifikasi bagi Penyewa Kos.
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public class KeluhanNotifikasiPenyewaPanel extends JPanel {

    private final AuthService authService;
    private final Penyewa penyewa;
    private final KeluhanManager keluhanManager;
    private final Runnable onDataChanged;

    private final JComboBox<String> cmbKategori = new JComboBox<>(new String[]{
        "Air & Sanitasi", "Listrik", "AC / Elektronik", "WiFi & Internet", "Kebersihan", "Keamanan", "Lainnya"
    });
    private final JTextArea txtDeskripsi = new JTextArea(4, 24);
    private final DefaultTableModel modelKeluhan;
    private final JTable tblKeluhan;

    private final DefaultTableModel modelNotif;
    private final JTable tblNotif;

    public KeluhanNotifikasiPenyewaPanel(AuthService authService, Penyewa penyewa,
                                         KeluhanManager keluhanManager, Runnable onDataChanged) {
        this.authService = authService;
        this.penyewa = penyewa;
        this.keluhanManager = keluhanManager;
        this.onDataChanged = onDataChanged;

        modelKeluhan = new DefaultTableModel(
                new String[]{"ID", "Kategori", "Deskripsi", "Tgl Lapor", "Lama", "Status", "Tanggapan Pemilik"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblKeluhan = new JTable(modelKeluhan);

        modelNotif = new DefaultTableModel(
                new String[]{"Waktu", "Judul", "Pesan", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblNotif = new JTable(modelNotif);

        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(Theme.createPageHeader(
                "Keluhan & Notifikasi",
                "Sampaikan kendala fasilitas kamar dan pantau pengumuman penting dari pemilik kos.",
                null
        ), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BODY_BOLD);
        tabs.addTab("Keluhan Saya", buildKeluhanTab());
        tabs.addTab("Kotak Masuk Notifikasi", buildNotifTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildKeluhanTab() {
        JPanel wrap = new JPanel(new BorderLayout(18, 0));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(12, 0, 0, 0));

        // Left: Table of own complaints
        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblList = new JLabel("Riwayat Keluhan Anda");
        lblList.setFont(Theme.FONT_SECTION_TITLE);
        lblList.setForeground(Theme.TEXT_PRIMARY);
        tableCard.add(lblList, BorderLayout.NORTH);

        Theme.styleTable(tblKeluhan);
        tblKeluhan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKeluhan.getColumnModel().getColumn(5).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(tblKeluhan, true, 85, 130, 250, 112, 76, 120, 230);
        tableCard.add(Theme.createCleanScrollPane(tblKeluhan), BorderLayout.CENTER);
        wrap.add(tableCard, BorderLayout.CENTER);

        // Right: Form submit complaint
        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.setOpaque(false);
        formWrap.setPreferredSize(new Dimension(300, 420));

        Theme.RoundedPanel formCard = new Theme.RoundedPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel lblForm = new JLabel("Ajukan Keluhan Baru");
        lblForm.setFont(Theme.FONT_SECTION_TITLE);
        lblForm.setForeground(Theme.TEXT_PRIMARY);
        lblForm.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblKat = new JLabel("Kategori Keluhan");
        lblKat.setFont(Theme.FONT_SMALL_BOLD);
        lblKat.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleInput(cmbKategori);
        cmbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cmbKategori.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblDesk = new JLabel("Deskripsi Masalah");
        lblDesk.setFont(Theme.FONT_SMALL_BOLD);
        lblDesk.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleTextArea(txtDeskripsi);
        javax.swing.JScrollPane spDesk = Theme.createCleanScrollPane(txtDeskripsi);
        spDesk.setPreferredSize(new Dimension(290, 115));
        spDesk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        spDesk.setAlignmentX(LEFT_ALIGNMENT);

        Theme.RoundedButton btnKirim = Theme.createPrimaryButton("Kirim Keluhan");
        btnKirim.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnKirim.setAlignmentX(LEFT_ALIGNMENT);
        btnKirim.addActionListener(e -> ajukanKeluhan());

        formCard.add(lblForm);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(lblKat);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(cmbKategori);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(lblDesk);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(spDesk);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(btnKirim);

        formWrap.add(formCard, BorderLayout.NORTH);
        wrap.add(formWrap, BorderLayout.EAST);
        return wrap;
    }

    private JPanel buildNotifTab() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel lbl = new JLabel("Kotak Masuk Notifikasi & Pengumuman");
        lbl.setFont(Theme.FONT_SECTION_TITLE);
        lbl.setForeground(Theme.TEXT_PRIMARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        Theme.RoundedButton btnBacaSatu = Theme.createSecondaryButton("Tandai Dibaca");
        btnBacaSatu.addActionListener(e -> tandaiSatuDibaca());
        Theme.RoundedButton btnBacaSemua = Theme.createPrimaryButton("Tandai Semua Dibaca");
        btnBacaSemua.addActionListener(e -> tandaiSemuaDibaca());
        btns.add(btnBacaSatu);
        btns.add(btnBacaSemua);

        bar.add(lbl, BorderLayout.WEST);
        bar.add(btns, BorderLayout.EAST);
        card.add(bar, BorderLayout.NORTH);

        Theme.styleTable(tblNotif);
        tblNotif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNotif.getColumnModel().getColumn(3).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(tblNotif, true, 155, 250, 460, 120);

        card.add(Theme.createCleanScrollPane(tblNotif), BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        modelKeluhan.setRowCount(0);
        for (Keluhan k : keluhanManager.getByPenyewa(penyewa)) {
            modelKeluhan.addRow(new Object[]{
                k.getIdKeluhan(),
                k.getKategori(),
                k.getDeskripsi(),
                Theme.formatTanggal(k.getTanggalLapor()),
                k.getLamaProses() + " hari",
                k.getStatus().name(),
                k.getTanggapan().isEmpty() ? "Menunggu tanggapan" : k.getTanggapan()
            });
        }

        modelNotif.setRowCount(0);
        for (Notifikasi n : penyewa.getDaftarNotifikasi()) {
            modelNotif.addRow(new Object[]{
                Theme.formatWaktu(n.getWaktu()),
                n.getJudul(),
                n.getPesan(),
                n.isDibaca() ? "SELESAI" : "MENUNGGU"
            });
        }
    }

    private void ajukanKeluhan() {
        String kategori = (String) cmbKategori.getSelectedItem();
        String deskripsi = txtDeskripsi.getText().trim();
        if (deskripsi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tuliskan deskripsi keluhan terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Keluhan baru = keluhanManager.ajukan(penyewa, kategori, deskripsi);
        if (baru != null) {
            txtDeskripsi.setText("");
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                    "Keluhan " + baru.getIdKeluhan() + " berhasil dikirim kepada pemilik kos.",
                    "Keluhan Terkirim", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void tandaiSatuDibaca() {
        int row = tblNotif.getSelectedRow();
        if (row < 0 || row >= penyewa.getDaftarNotifikasi().size()) {
            JOptionPane.showMessageDialog(this, "Pilih notifikasi pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        penyewa.getDaftarNotifikasi().get(row).tandaiDibaca();
        authService.simpanData();
        refreshData();
        if (onDataChanged != null) onDataChanged.run();
    }

    private void tandaiSemuaDibaca() {
        penyewa.tandaiSemuaNotifDibaca();
        authService.simpanData();
        refreshData();
        if (onDataChanged != null) onDataChanged.run();
    }
}
