package koskita.fitur2_kamar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;

/**
 * Panel CRUD manajemen kamar khusus Pemilik Kos.
 * Dilengkapi filter status, pencarian, preview foto kamar terpilih, serta validasi hapus kamar.
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public class ManajemenKamarPanel extends JPanel {

    private final KamarManager kamarManager;
    private final Runnable onDataChanged;

    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua Status", "TERSEDIA", "DIPESAN", "TERISI", "PERBAIKAN"});
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"Semua Tipe", "Standar", "Eksklusif"});

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final Theme.ImagePanel imgPreview = new Theme.ImagePanel("assets/kamar_standar_1.jpg", 12, "Pilih Kamar", Theme.PRIMARY);
    private final JLabel lblDetailJudul = new JLabel("Pilih kamar dari tabel");
    private final Theme.StatusBadge badgeDetail = new Theme.StatusBadge("TERSEDIA");
    private final JLabel lblDetailHarga = new JLabel("-");
    private final JLabel lblDetailFas = new JLabel("-");
    private final JLabel lblDetailDesk = new JLabel("-");

    public ManajemenKamarPanel(KamarManager kamarManager, Runnable onDataChanged) {
        this.kamarManager = kamarManager;
        this.onDataChanged = onDataChanged;

        String[] cols = {"No. Kamar", "Tipe", "Lantai", "Harga Dasar", "Harga Bulanan", "Fasilitas", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        Theme.RoundedButton btnTambah = Theme.createPrimaryButton("+ Tambah Kamar Baru");
        btnTambah.addActionListener(e -> bukaDialogTambah());

        add(Theme.createPageHeader(
                "Manajemen Kamar",
                "Tambah, perbarui, dan pantau ketersediaan seluruh unit kamar kos.",
                btnTambah
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);

        // Main table card
        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Filter & action bar (2 baris rapi agar tidak pernah bertabrakan)
        JPanel filterBar = new JPanel();
        filterBar.setOpaque(false);
        filterBar.setLayout(new BoxLayout(filterBar, BoxLayout.Y_AXIS));

        JPanel leftFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftFilters.setOpaque(false);
        leftFilters.setAlignmentX(LEFT_ALIGNMENT);
        Theme.styleInput(txtCari);
        txtCari.setPreferredSize(new Dimension(190, 36));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nomor kamar...");
        Theme.styleInput(cmbStatus);
        cmbStatus.setPreferredSize(new Dimension(145, 36));
        Theme.styleInput(cmbTipe);
        cmbTipe.setPreferredSize(new Dimension(125, 36));

        leftFilters.add(txtCari);
        leftFilters.add(cmbStatus);
        leftFilters.add(cmbTipe);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.setAlignmentX(LEFT_ALIGNMENT);
        Theme.RoundedButton btnEdit = Theme.createSecondaryButton("Edit");
        btnEdit.addActionListener(e -> bukaDialogEdit());
        Theme.RoundedButton btnPerbaikan = Theme.createSecondaryButton("Toggle Perbaikan");
        btnPerbaikan.addActionListener(e -> togglePerbaikan());
        Theme.RoundedButton btnHapus = Theme.createSoftDangerButton("Hapus");
        btnHapus.addActionListener(e -> hapusKamarTerpilih());

        rightActions.add(btnEdit);
        rightActions.add(btnPerbaikan);
        rightActions.add(btnHapus);

        filterBar.add(leftFilters);
        filterBar.add(Box.createVerticalStrut(8));
        filterBar.add(rightActions);
        tableCard.add(filterBar, BorderLayout.NORTH);

        // Table
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(6).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(table, true, 88, 98, 65, 118, 124, 240, 120);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updatePreviewPanel();
            }
        });

        tableCard.add(Theme.createCleanScrollPane(table), BorderLayout.CENTER);
        body.add(tableCard, BorderLayout.CENTER);

        // Right detail card
        Theme.RoundedPanel detailCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        detailCard.setPreferredSize(new Dimension(265, 420));
        detailCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel detailTop = new JPanel();
        detailTop.setOpaque(false);
        detailTop.setLayout(new BoxLayout(detailTop, BoxLayout.Y_AXIS));

        JLabel lblSection = new JLabel("Detail & Foto Kamar");
        lblSection.setFont(Theme.FONT_SECTION_TITLE);
        lblSection.setForeground(Theme.TEXT_PRIMARY);
        lblSection.setAlignmentX(LEFT_ALIGNMENT);

        imgPreview.setPreferredSize(new Dimension(248, 165));
        imgPreview.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        imgPreview.setAlignmentX(LEFT_ALIGNMENT);

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        lblDetailJudul.setFont(Theme.FONT_CARD_TITLE);
        lblDetailJudul.setForeground(Theme.TEXT_PRIMARY);
        titleRow.add(lblDetailJudul, BorderLayout.WEST);
        titleRow.add(badgeDetail, BorderLayout.EAST);

        lblDetailHarga.setFont(Theme.FONT_SECTION_TITLE);
        lblDetailHarga.setForeground(Theme.BOOKING_GREEN);
        lblDetailHarga.setAlignmentX(LEFT_ALIGNMENT);

        lblDetailFas.setFont(Theme.FONT_SMALL);
        lblDetailFas.setForeground(Theme.TEXT_MUTED);
        lblDetailFas.setAlignmentX(LEFT_ALIGNMENT);

        lblDetailDesk.setFont(Theme.FONT_SMALL);
        lblDetailDesk.setForeground(Theme.TEXT_PRIMARY);
        lblDetailDesk.setAlignmentX(LEFT_ALIGNMENT);

        detailTop.add(lblSection);
        detailTop.add(Box.createVerticalStrut(12));
        detailTop.add(imgPreview);
        detailTop.add(Box.createVerticalStrut(14));
        detailTop.add(titleRow);
        detailTop.add(Box.createVerticalStrut(6));
        detailTop.add(lblDetailHarga);
        detailTop.add(Box.createVerticalStrut(10));
        detailTop.add(lblDetailFas);
        detailTop.add(Box.createVerticalStrut(10));
        detailTop.add(lblDetailDesk);

        detailCard.add(detailTop, BorderLayout.NORTH);
        body.add(detailCard, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        // Filter listeners
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        cmbStatus.addActionListener(e -> refreshData());
        cmbTipe.addActionListener(e -> refreshData());
    }

    public void refreshData() {
        String selectedNomor = getSelectedNomorKamar();
        tableModel.setRowCount(0);

        String keyword = txtCari.getText().trim().toLowerCase();
        String filterStatus = (String) cmbStatus.getSelectedItem();
        String filterTipe = (String) cmbTipe.getSelectedItem();

        ArrayList<Kamar> list = kamarManager.getSemuaKamar();
        int rowToSelect = -1;
        for (Kamar k : list) {
            if (!keyword.isEmpty() && !k.getNomorKamar().toLowerCase().contains(keyword)) {
                continue;
            }
            if (filterStatus != null && !"Semua Status".equals(filterStatus)
                    && !k.getStatus().name().equals(filterStatus)) {
                continue;
            }
            if (filterTipe != null && !"Semua Tipe".equals(filterTipe)
                    && !k.getTipe().equalsIgnoreCase(filterTipe)) {
                continue;
            }
            tableModel.addRow(new Object[]{
                k.getNomorKamar(),
                k.getTipe(),
                "Lt. " + k.getLantai(),
                Theme.formatRupiah(k.getHargaDasar()),
                Theme.formatRupiah(k.hitungHargaBulanan()),
                k.getRingkasanFasilitas(),
                k.getStatus().name()
            });
            if (selectedNomor != null && selectedNomor.equalsIgnoreCase(k.getNomorKamar())) {
                rowToSelect = tableModel.getRowCount() - 1;
            }
        }

        if (rowToSelect >= 0) {
            table.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else if (tableModel.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
        updatePreviewPanel();
    }

    private String getSelectedNomorKamar() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            return null;
        }
        return String.valueOf(tableModel.getValueAt(row, 0));
    }

    private void updatePreviewPanel() {
        String nomor = getSelectedNomorKamar();
        Kamar k = nomor == null ? null : kamarManager.cariKamar(nomor);
        if (k == null) {
            lblDetailJudul.setText("Belum ada kamar dipilih");
            badgeDetail.setStatus("-");
            lblDetailHarga.setText("-");
            lblDetailFas.setText("-");
            lblDetailDesk.setText("-");
            imgPreview.setImagePath(null);
            return;
        }
        lblDetailJudul.setText("Kamar " + k.getNomorKamar() + " (" + k.getTipe() + ")");
        badgeDetail.setStatus(k.getStatus().name());
        lblDetailHarga.setText(Theme.formatRupiah(k.hitungHargaBulanan()) + " / bulan");
        lblDetailFas.setText("<html><b>Fasilitas:</b> " + k.getRingkasanFasilitas() + "</html>");
        lblDetailDesk.setText("<html><b>Deskripsi:</b> " + (k.getDeskripsi() == null || k.getDeskripsi().isBlank() ? "-" : k.getDeskripsi()) + "</html>");
        imgPreview.setImagePath(k.getImagePath());
    }

    public void bukaDialogTambah() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        TambahEditKamarDialog dlg = new TambahEditKamarDialog(owner, kamarManager, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void bukaDialogEdit() {
        String nomor = getSelectedNomorKamar();
        if (nomor == null) {
            JOptionPane.showMessageDialog(this, "Pilih kamar yang ingin diedit terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Kamar k = kamarManager.cariKamar(nomor);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        TambahEditKamarDialog dlg = new TambahEditKamarDialog(owner, kamarManager, k);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void togglePerbaikan() {
        String nomor = getSelectedNomorKamar();
        if (nomor == null) {
            JOptionPane.showMessageDialog(this, "Pilih kamar terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Kamar k = kamarManager.cariKamar(nomor);
        if (k.getStatus() == StatusKamar.DIPESAN || k.getStatus() == StatusKamar.TERISI) {
            JOptionPane.showMessageDialog(this,
                    "Status kamar yang sedang DIPESAN atau TERISI tidak dapat diubah ke PERBAIKAN secara langsung.",
                    "Aksi Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        k.setStatus(k.getStatus() == StatusKamar.PERBAIKAN ? StatusKamar.TERSEDIA : StatusKamar.PERBAIKAN);
        kamarManager.simpanData();
        refreshData();
        if (onDataChanged != null) onDataChanged.run();
    }

    private void hapusKamarTerpilih() {
        String nomor = getSelectedNomorKamar();
        if (nomor == null) {
            JOptionPane.showMessageDialog(this, "Pilih kamar yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Kamar k = kamarManager.cariKamar(nomor);
        if (k.getStatus() == StatusKamar.DIPESAN || k.getStatus() == StatusKamar.TERISI) {
            JOptionPane.showMessageDialog(this,
                    "Kamar " + nomor + " tidak dapat dihapus karena sedang berstatus " + k.getStatus().name() + ".",
                    "Hapus Ditolak", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus Kamar " + nomor + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (kamarManager.hapusKamar(nomor)) {
                refreshData();
                if (onDataChanged != null) onDataChanged.run();
            }
        }
    }
}
