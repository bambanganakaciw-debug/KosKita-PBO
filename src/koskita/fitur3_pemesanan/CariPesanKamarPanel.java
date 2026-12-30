package koskita.fitur3_pemesanan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import koskita.core.Theme;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur2_kamar.Kamar;
import koskita.fitur2_kamar.KamarManager;
import koskita.fitur2_kamar.StatusKamar;

/**
 * Halaman Cari & Pesan Kamar untuk Penyewa.
 * Menampilkan bar filter, grid 2 kolom kartu kamar berfoto dengan tombol hijau
 * Emerald (#156142) "Pesan Kamar", serta Form Pemesanan Kamar di sisi kanan.
 *
 * @author Dedy Setia Wibowo (103032400075)
 */
public class CariPesanKamarPanel extends JPanel {

    private final Penyewa penyewa;
    private final KamarManager kamarManager;
    private final PemesananManager pemesananManager;
    private final Runnable onDataChanged;

    // Filter controls
    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"Semua Tipe", "Standar", "Eksklusif"});
    private final JComboBox<String> cmbLantai = new JComboBox<>(new String[]{"Semua Lantai", "Lantai 1", "Lantai 2", "Lantai 3"});
    private final JComboBox<String> cmbHarga = new JComboBox<>(new String[]{
        "Semua Harga", "< Rp1.000.000", "Rp1.000.000 - Rp1.500.000", "> Rp1.500.000"
    });
    private final JCheckBox chkHanyaTersedia = new JCheckBox("Hanya Kamar Tersedia", true);

    // Left room grid
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 2, 16, 16));
    private final JLabel lblJumlahHasil = new JLabel("0 kamar ditemukan");

    // Right booking form
    private Kamar kamarTerpilih;
    private final JLabel lblKamarDipilih = new JLabel("Belum ada kamar dipilih");
    private final JLabel lblInfoKamar = new JLabel("Klik \"Pesan Kamar\" pada kartu kamar di sebelah kiri.");
    private final JLabel lblHargaPerBulan = new JLabel("Rp0 / bulan");
    private final JTextField txtTanggalMasuk = new JTextField(LocalDate.now().plusDays(1).toString());
    private final JComboBox<String> cmbDurasi = new JComboBox<>(new String[]{"1 Bulan", "3 Bulan", "6 Bulan", "12 Bulan"});
    private final JLabel lblEstimasiTotal = new JLabel("Rp0");
    private final Theme.RoundedButton btnAjukan = Theme.createBookingButton("Ajukan Pemesanan Kamar");

    public CariPesanKamarPanel(Penyewa penyewa, KamarManager kamarManager,
                               PemesananManager pemesananManager, Runnable onDataChanged) {
        this.penyewa = penyewa;
        this.kamarManager = kamarManager;
        this.pemesananManager = pemesananManager;
        this.onDataChanged = onDataChanged;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // Top: Header + Filter Bar
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel header = Theme.createPageHeader(
                "Cari & Pesan Kamar",
                "Temukan kamar kos sesuai kebutuhan Anda dan ajukan pemesanan secara langsung.",
                lblJumlahHasil
        );
        lblJumlahHasil.setFont(Theme.FONT_SMALL_BOLD);
        lblJumlahHasil.setForeground(Theme.TEXT_MUTED);
        header.setAlignmentX(LEFT_ALIGNMENT);

        Theme.RoundedPanel filterCard = new Theme.RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterCard.setBorder(new EmptyBorder(4, 10, 4, 10));
        filterCard.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleInput(txtCari);
        txtCari.setPreferredSize(new Dimension(165, 36));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari no. kamar...");
        Theme.styleInput(cmbTipe);
        cmbTipe.setPreferredSize(new Dimension(128, 36));
        Theme.styleInput(cmbLantai);
        cmbLantai.setPreferredSize(new Dimension(132, 36));
        Theme.styleInput(cmbHarga);
        cmbHarga.setPreferredSize(new Dimension(205, 36));
        chkHanyaTersedia.setOpaque(false);
        chkHanyaTersedia.setFont(Theme.FONT_SMALL_BOLD);
        chkHanyaTersedia.setForeground(Theme.TEXT_PRIMARY);

        filterCard.add(txtCari);
        filterCard.add(cmbTipe);
        filterCard.add(cmbLantai);
        filterCard.add(cmbHarga);
        filterCard.add(chkHanyaTersedia);

        topSection.add(header);
        topSection.add(filterCard);
        add(topSection, BorderLayout.NORTH);

        // Main Split: Left 2-col grid + Right booking card
        JPanel mainSplit = new JPanel(new BorderLayout(20, 0));
        mainSplit.setOpaque(false);

        Theme.ScrollablePanel gridWrapper = new Theme.ScrollablePanel();
        gridWrapper.setLayout(new BorderLayout());
        gridWrapper.setBorder(new EmptyBorder(0, 0, 0, 10));
        gridPanel.setOpaque(false);
        gridWrapper.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scrollGrid = new JScrollPane(gridWrapper);
        scrollGrid.setBorder(null);
        scrollGrid.setOpaque(false);
        scrollGrid.getViewport().setOpaque(false);
        scrollGrid.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(18);
        mainSplit.add(scrollGrid, BorderLayout.CENTER);

        mainSplit.add(buildFormPemesananCard(), BorderLayout.EAST);
        add(mainSplit, BorderLayout.CENTER);

        // Listeners
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        cmbTipe.addActionListener(e -> refreshData());
        cmbLantai.addActionListener(e -> refreshData());
        cmbHarga.addActionListener(e -> refreshData());
        chkHanyaTersedia.addActionListener(e -> refreshData());
        cmbDurasi.addActionListener(e -> updateEstimasiTotal());
    }

    private JPanel buildFormPemesananCard() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(340, 440));

        Theme.RoundedPanel card = new Theme.RoundedPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel lblFormTitle = new JLabel("Form Pemesanan Kamar");
        lblFormTitle.setFont(Theme.FONT_SECTION_TITLE);
        lblFormTitle.setForeground(Theme.TEXT_PRIMARY);
        lblFormTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblFormSub = new JLabel("Lengkapi rencana masuk dan durasi sewa.");
        lblFormSub.setFont(Theme.FONT_SMALL);
        lblFormSub.setForeground(Theme.TEXT_MUTED);
        lblFormSub.setAlignmentX(LEFT_ALIGNMENT);

        // Selected Room Box
        Theme.RoundedPanel selectedBox = new Theme.RoundedPanel(10, Theme.SUBTLE_BG, Theme.BORDER_COLOR);
        selectedBox.setLayout(new BoxLayout(selectedBox, BoxLayout.Y_AXIS));
        selectedBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        selectedBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        selectedBox.setAlignmentX(LEFT_ALIGNMENT);

        lblKamarDipilih.setFont(Theme.FONT_CARD_TITLE);
        lblKamarDipilih.setForeground(Theme.TEXT_PRIMARY);
        lblInfoKamar.setFont(Theme.FONT_TINY);
        lblInfoKamar.setForeground(Theme.TEXT_MUTED);
        lblHargaPerBulan.setFont(Theme.FONT_BODY_BOLD);
        lblHargaPerBulan.setForeground(Theme.BOOKING_GREEN);

        selectedBox.add(lblKamarDipilih);
        selectedBox.add(Box.createVerticalStrut(3));
        selectedBox.add(lblInfoKamar);
        selectedBox.add(Box.createVerticalStrut(4));
        selectedBox.add(lblHargaPerBulan);

        // Tanggal Masuk
        JLabel lblTgl = new JLabel("Rencana Tanggal Masuk (YYYY-MM-DD)");
        lblTgl.setFont(Theme.FONT_SMALL_BOLD);
        lblTgl.setForeground(Theme.TEXT_PRIMARY);
        lblTgl.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleInput(txtTanggalMasuk);
        txtTanggalMasuk.setPreferredSize(new Dimension(280, 34));
        txtTanggalMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtTanggalMasuk.setAlignmentX(LEFT_ALIGNMENT);

        // Durasi Sewa
        JLabel lblDurasi = new JLabel("Durasi Sewa");
        lblDurasi.setFont(Theme.FONT_SMALL_BOLD);
        lblDurasi.setForeground(Theme.TEXT_PRIMARY);
        lblDurasi.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleInput(cmbDurasi);
        cmbDurasi.setPreferredSize(new Dimension(280, 34));
        cmbDurasi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbDurasi.setAlignmentX(LEFT_ALIGNMENT);

        // Estimasi Total
        Theme.RoundedPanel estBox = new Theme.RoundedPanel(10, Theme.CARD_BG, Theme.BORDER_COLOR);
        estBox.setLayout(new BorderLayout());
        estBox.setBorder(new EmptyBorder(9, 12, 9, 12));
        estBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        estBox.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblEstTitle = new JLabel("Estimasi Total");
        lblEstTitle.setFont(Theme.FONT_SMALL_BOLD);
        lblEstTitle.setForeground(Theme.TEXT_MUTED);
        lblEstimasiTotal.setFont(Theme.FONT_SECTION_TITLE);
        lblEstimasiTotal.setForeground(Theme.TEXT_PRIMARY);
        estBox.add(lblEstTitle, BorderLayout.WEST);
        estBox.add(lblEstimasiTotal, BorderLayout.EAST);

        // Kotak info kuning lembut
        Theme.RoundedPanel infoBox = new Theme.RoundedPanel(10, Theme.INFO_BG, Theme.INFO_BORDER);
        infoBox.setLayout(new BorderLayout());
        infoBox.setBorder(new EmptyBorder(8, 10, 8, 10));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        infoBox.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblInfo = new JLabel("<html><b>Catatan:</b> Setelah pemesanan diajukan, kamar akan berstatus <b>DIPESAN</b> hingga pemilik melakukan konfirmasi kontrak.</html>");
        lblInfo.setFont(Theme.FONT_TINY);
        lblInfo.setForeground(Theme.INFO_TEXT);
        infoBox.add(lblInfo, BorderLayout.CENTER);

        // Tombol Hijau Emerald #156142
        btnAjukan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAjukan.setPreferredSize(new Dimension(280, 40));
        btnAjukan.setAlignmentX(LEFT_ALIGNMENT);
        btnAjukan.addActionListener(e -> prosesAjukanPemesanan());

        card.add(lblFormTitle);
        card.add(Box.createVerticalStrut(2));
        card.add(lblFormSub);
        card.add(Box.createVerticalStrut(10));
        card.add(selectedBox);
        card.add(Box.createVerticalStrut(10));
        card.add(lblTgl);
        card.add(Box.createVerticalStrut(4));
        card.add(txtTanggalMasuk);
        card.add(Box.createVerticalStrut(8));
        card.add(lblDurasi);
        card.add(Box.createVerticalStrut(4));
        card.add(cmbDurasi);
        card.add(Box.createVerticalStrut(10));
        card.add(estBox);
        card.add(Box.createVerticalStrut(10));
        card.add(infoBox);
        card.add(Box.createVerticalStrut(12));
        card.add(btnAjukan);

        Theme.ScrollablePanel formScrollInner = new Theme.ScrollablePanel();
        formScrollInner.setLayout(new BorderLayout());
        formScrollInner.add(card, BorderLayout.NORTH);

        JScrollPane spForm = new JScrollPane(formScrollInner);
        spForm.setBorder(null);
        spForm.setOpaque(false);
        spForm.getViewport().setOpaque(false);
        spForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        spForm.getVerticalScrollBar().setUnitIncrement(14);

        wrapper.add(spForm, BorderLayout.CENTER);
        return wrapper;
    }

    public void refreshData() {
        gridPanel.removeAll();

        String keyword = txtCari.getText().trim().toLowerCase();
        String tipe = (String) cmbTipe.getSelectedItem();
        String lantaiStr = (String) cmbLantai.getSelectedItem();
        String hargaStr = (String) cmbHarga.getSelectedItem();
        boolean onlyAvailable = chkHanyaTersedia.isSelected();

        ArrayList<Kamar> filtered = new ArrayList<>();
        for (Kamar k : kamarManager.getSemuaKamar()) {
            if (onlyAvailable && k.getStatus() != StatusKamar.TERSEDIA) {
                continue;
            }
            if (!keyword.isEmpty() && !k.getNomorKamar().toLowerCase().contains(keyword)) {
                continue;
            }
            if (tipe != null && !"Semua Tipe".equals(tipe) && !k.getTipe().equalsIgnoreCase(tipe)) {
                continue;
            }
            if (lantaiStr != null && !"Semua Lantai".equals(lantaiStr)) {
                int targetLantai = Integer.parseInt(lantaiStr.replace("Lantai ", ""));
                if (k.getLantai() != targetLantai) {
                    continue;
                }
            }
            double harga = k.hitungHargaBulanan();
            if ("< Rp1.000.000".equals(hargaStr) && harga >= 1_000_000) {
                continue;
            } else if ("Rp1.000.000 - Rp1.500.000".equals(hargaStr) && (harga < 1_000_000 || harga > 1_500_000)) {
                continue;
            } else if ("> Rp1.500.000".equals(hargaStr) && harga <= 1_500_000) {
                continue;
            }
            filtered.add(k);
        }

        lblJumlahHasil.setText(filtered.size() + " kamar ditemukan");

        if (filtered.isEmpty()) {
            Theme.RoundedPanel emptyCard = new Theme.RoundedPanel(new BorderLayout());
            emptyCard.setBorder(new EmptyBorder(36, 20, 36, 20));
            JLabel lblEmpty = new JLabel("Tidak ada kamar yang sesuai dengan filter pencarian.", JLabel.CENTER);
            lblEmpty.setFont(Theme.FONT_BODY);
            lblEmpty.setForeground(Theme.TEXT_MUTED);
            emptyCard.add(lblEmpty, BorderLayout.CENTER);
            gridPanel.setLayout(new BorderLayout());
            gridPanel.add(emptyCard, BorderLayout.CENTER);
        } else {
            gridPanel.setLayout(new GridLayout(0, 2, 16, 16));
            for (Kamar k : filtered) {
                gridPanel.add(createRoomCard(k));
            }
            if (filtered.size() == 1) {
                JPanel spacer = new JPanel();
                spacer.setOpaque(false);
                gridPanel.add(spacer);
            }
        }

        // Validasi kamar terpilih masih TERSEDIA
        if (kamarTerpilih != null && kamarTerpilih.getStatus() != StatusKamar.TERSEDIA) {
            pilihKamar(null);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createRoomCard(Kamar kamar) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(12, 12, 14, 12));

        // Foto Kamar
        Theme.ImagePanel img = new Theme.ImagePanel(
                kamar.getImagePath(), 12, "Kamar " + kamar.getNomorKamar(), Theme.PRIMARY_HOVER
        );
        img.setPreferredSize(new Dimension(260, 155));
        card.add(img, BorderLayout.NORTH);

        // Info Body
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel topRow = new JPanel(new BorderLayout(6, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNomor = new JLabel("Kamar " + kamar.getNomorKamar());
        lblNomor.setFont(Theme.FONT_SECTION_TITLE);
        lblNomor.setForeground(Theme.TEXT_PRIMARY);

        Theme.StatusBadge badgeStatus = new Theme.StatusBadge(kamar.getStatus().name());
        topRow.add(lblNomor, BorderLayout.WEST);
        topRow.add(badgeStatus, BorderLayout.EAST);

        JLabel lblMeta = new JLabel("Tipe " + kamar.getTipe() + "  •  Lantai " + kamar.getLantai());
        lblMeta.setFont(Theme.FONT_SMALL);
        lblMeta.setForeground(Theme.TEXT_MUTED);
        lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHarga = new JLabel(Theme.formatRupiah(kamar.hitungHargaBulanan()) + " / bulan");
        lblHarga.setFont(Theme.FONT_SECTION_TITLE);
        lblHarga.setForeground(Theme.TEXT_PRIMARY);
        lblHarga.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFas = new JLabel("<html>" + kamar.getRingkasanFasilitas() + "</html>");
        lblFas.setFont(Theme.FONT_TINY);
        lblFas.setForeground(Theme.TEXT_MUTED);
        lblFas.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(topRow);
        info.add(Box.createVerticalStrut(3));
        info.add(lblMeta);
        info.add(Box.createVerticalStrut(8));
        info.add(lblHarga);
        info.add(Box.createVerticalStrut(6));
        info.add(lblFas);
        card.add(info, BorderLayout.CENTER);

        // Action Buttons (Pesan Kamar #156142 + Detail)
        JPanel actions = new JPanel(new BorderLayout(8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(6, 0, 0, 0));

        Theme.RoundedButton btnPesan = Theme.createBookingButton("Pesan Kamar");
        btnPesan.setMargin(new Insets(8, 12, 8, 12));
        btnPesan.setEnabled(kamar.getStatus() == StatusKamar.TERSEDIA);
        btnPesan.addActionListener(e -> pilihKamar(kamar));

        Theme.RoundedButton btnDetail = Theme.createSecondaryButton("Detail");
        btnDetail.setMargin(new Insets(8, 12, 8, 12));
        btnDetail.addActionListener(e -> tampilkanDetailKamar(kamar));

        actions.add(btnPesan, BorderLayout.CENTER);
        actions.add(btnDetail, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void pilihKamar(Kamar kamar) {
        this.kamarTerpilih = kamar;
        if (kamar == null) {
            lblKamarDipilih.setText("Belum ada kamar dipilih");
            lblInfoKamar.setText("Klik \"Pesan Kamar\" pada kartu kamar di sebelah kiri.");
            lblHargaPerBulan.setText("Rp0 / bulan");
        } else {
            lblKamarDipilih.setText("Kamar " + kamar.getNomorKamar() + " (" + kamar.getTipe() + ")");
            lblInfoKamar.setText("Lantai " + kamar.getLantai() + " • " + kamar.getRingkasanFasilitas());
            lblHargaPerBulan.setText(Theme.formatRupiah(kamar.hitungHargaBulanan()) + " / bulan");
        }
        updateEstimasiTotal();
    }

    private int getSelectedDurasiBulan() {
        String s = (String) cmbDurasi.getSelectedItem();
        if (s == null) return 1;
        return Integer.parseInt(s.replace(" Bulan", "").trim());
    }

    private void updateEstimasiTotal() {
        if (kamarTerpilih == null) {
            lblEstimasiTotal.setText("Rp0");
            return;
        }
        double total = kamarTerpilih.hitungHargaBulanan() * getSelectedDurasiBulan();
        lblEstimasiTotal.setText(Theme.formatRupiah(total));
    }

    private void prosesAjukanPemesanan() {
        if (kamarTerpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih kamar terlebih dahulu dengan menekan tombol \"Pesan Kamar\".",
                    "Kamar Belum Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kamarTerpilih.getStatus() != StatusKamar.TERSEDIA) {
            JOptionPane.showMessageDialog(this,
                    "Maaf, Kamar " + kamarTerpilih.getNomorKamar() + " saat ini tidak tersedia.",
                    "Tidak Tersedia", JOptionPane.ERROR_MESSAGE);
            refreshData();
            return;
        }

        LocalDate rencanaMasuk;
        try {
            rencanaMasuk = LocalDate.parse(txtTanggalMasuk.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal masuk tidak valid. Gunakan format YYYY-MM-DD (contoh: " + LocalDate.now().plusDays(1) + ").",
                    "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int durasi = getSelectedDurasiBulan();
        int konf = JOptionPane.showConfirmDialog(this,
                "Ajukan pemesanan untuk Kamar " + kamarTerpilih.getNomorKamar()
                + "\nRencana Masuk: " + Theme.formatTanggal(rencanaMasuk)
                + "\nDurasi: " + durasi + " Bulan"
                + "\nEstimasi Total: " + Theme.formatRupiah(kamarTerpilih.hitungHargaBulanan() * durasi),
                "Konfirmasi Pemesanan", JOptionPane.YES_NO_OPTION);

        if (konf == JOptionPane.YES_OPTION) {
            Pemesanan hasil = pemesananManager.buatPemesanan(penyewa, kamarTerpilih, rencanaMasuk, durasi);
            if (hasil != null) {
                JOptionPane.showMessageDialog(this,
                        "Pemesanan " + hasil.getIdPemesanan() + " berhasil diajukan!\n"
                        + "Menunggu konfirmasi dari pemilik kos.",
                        "Pemesanan Terkirim", JOptionPane.INFORMATION_MESSAGE);
                pilihKamar(null);
                refreshData();
                if (onDataChanged != null) onDataChanged.run();
            }
        }
    }

    private void tampilkanDetailKamar(Kamar k) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Detail Kamar " + k.getNomorKamar(), true);
        dlg.setSize(460, 500);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        Theme.ImagePanel img = new Theme.ImagePanel(k.getImagePath(), 12, "Kamar " + k.getNomorKamar(), Theme.PRIMARY);
        img.setPreferredSize(new Dimension(410, 210));
        root.add(img, BorderLayout.NORTH);

        Theme.RoundedPanel info = new Theme.RoundedPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel rowTitle = new JPanel(new BorderLayout());
        rowTitle.setOpaque(false);
        JLabel lblJudul = new JLabel("Kamar " + k.getNomorKamar() + " — " + k.getTipe());
        lblJudul.setFont(Theme.FONT_SECTION_TITLE);
        rowTitle.add(lblJudul, BorderLayout.WEST);
        rowTitle.add(new Theme.StatusBadge(k.getStatus().name()), BorderLayout.EAST);

        JLabel lblHarga = new JLabel(Theme.formatRupiah(k.hitungHargaBulanan()) + " / bulan (Dasar: " + Theme.formatRupiah(k.getHargaDasar()) + ")");
        lblHarga.setFont(Theme.FONT_BODY_BOLD);
        lblHarga.setForeground(Theme.BOOKING_GREEN);

        JLabel lblLantai = new JLabel("Lokasi: Lantai " + k.getLantai());
        lblLantai.setFont(Theme.FONT_SMALL);
        lblLantai.setForeground(Theme.TEXT_MUTED);

        JLabel lblFas = new JLabel("<html><b>Fasilitas:</b> " + k.getRingkasanFasilitas() + "</html>");
        lblFas.setFont(Theme.FONT_BODY);

        JLabel lblDesk = new JLabel("<html><b>Deskripsi:</b> " + (k.getDeskripsi() == null || k.getDeskripsi().isBlank() ? "-" : k.getDeskripsi()) + "</html>");
        lblDesk.setFont(Theme.FONT_SMALL);
        lblDesk.setForeground(Theme.TEXT_MUTED);

        info.add(rowTitle);
        info.add(Box.createVerticalStrut(8));
        info.add(lblHarga);
        info.add(Box.createVerticalStrut(4));
        info.add(lblLantai);
        info.add(Box.createVerticalStrut(10));
        info.add(lblFas);
        info.add(Box.createVerticalStrut(8));
        info.add(lblDesk);
        root.add(info, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        foot.setOpaque(false);
        Theme.RoundedButton btnTutup = Theme.createSecondaryButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        foot.add(btnTutup);

        if (k.getStatus() == StatusKamar.TERSEDIA) {
            Theme.RoundedButton btnPilih = Theme.createBookingButton("Pilih Kamar Ini");
            btnPilih.addActionListener(e -> {
                pilihKamar(k);
                dlg.dispose();
            });
            foot.add(btnPilih);
        }
        root.add(foot, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }
}
