package koskita.core;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.Pemilik;
import koskita.fitur1_akun.PengaturanAkunPanel;
import koskita.fitur2_kamar.Kamar;
import koskita.fitur2_kamar.KamarManager;
import koskita.fitur2_kamar.ManajemenKamarPanel;
import koskita.fitur2_kamar.StatusKamar;
import koskita.fitur2_kamar.TambahEditKamarDialog;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur3_pemesanan.Pemesanan;
import koskita.fitur3_pemesanan.PemesananKontrakPemilikPanel;
import koskita.fitur3_pemesanan.PemesananManager;
import koskita.fitur4_pembayaran.PembayaranManager;
import koskita.fitur4_pembayaran.Tagihan;
import koskita.fitur4_pembayaran.TagihanPemilikPanel;
import koskita.fitur5_keluhan.Keluhan;
import koskita.fitur5_keluhan.KeluhanManager;
import koskita.fitur5_keluhan.KeluhanPemilikPanel;
import koskita.fitur5_keluhan.NotifikasiService;
import koskita.fitur5_keluhan.StatusKeluhan;
import koskita.fitur6_laporan.LaporanPemilikPanel;

/**
 * Frame utama Dashboard Pemilik Kos dengan palet cerah Ocean Teal (#256D78),
 * sidebar aktif soft-teal (#E6F2F4), 4 KPI card, tabel Daftar Kamar & Status Hunian
 * ber-aksi langsung (Detail / Konfirmasi / Tolak), serta panel kanan untuk
 * Pemesanan Menunggu dan Keluhan Terbaru dengan tombol aksi cepat (Proses / Selesai).
 *
 * @author Kelompok 7 - PBO 2026 (Integrasi Bersama)
 */
public class DashboardPemilikFrame extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_KAMAR = "KAMAR";
    private static final String CARD_PEMESANAN = "PEMESANAN";
    private static final String CARD_TAGIHAN = "TAGIHAN";
    private static final String CARD_KELUHAN = "KELUHAN";
    private static final String CARD_LAPORAN = "LAPORAN";
    private static final String CARD_PENGATURAN = "PENGATURAN";

    private final Pemilik pemilik;
    private final AuthService authService;
    private final KamarManager kamarManager;
    private final PemesananManager pemesananManager;
    private final PembayaranManager pembayaranManager;
    private final KeluhanManager keluhanManager;
    private final NotifikasiService notifikasiService;
    private final Runnable onLogout;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContent = new JPanel(cardLayout);
    private final Map<String, NavItemButton> navButtons = new LinkedHashMap<>();

    private JLabel lblNamaProfil;
    private JLabel lblSubProfil;
    private JLabel badgeKeluhanSidebar;
    private Theme.DashboardTopBar topBar;

    // Dashboard KPI cards
    private final Theme.KpiCard kpiPendapatan = new Theme.KpiCard("Total Pendapatan Bulan Ini", "Rp 0", "-", true);
    private final Theme.KpiCard kpiHunian = new Theme.KpiCard("Tingkat Hunian", "0 / 0 Kamar", "-", false);
    private final Theme.KpiCard kpiTagihan = new Theme.KpiCard("Tagihan Belum Lunas", "0 Tagihan", "-", false);
    private final Theme.KpiCard kpiKeluhan = new Theme.KpiCard("Keluhan Pending", "0 Keluhan", "-", false);

    private String filterStatusKamar = "SEMUA";
    private final Map<String, Theme.RoundedButton> filterPills = new LinkedHashMap<>();
    private final ArrayList<Kamar> displayedRooms = new ArrayList<>();
    private final DefaultTableModel modelKamarDash;
    private final JTable tblKamarDash;
    private final JLabel lblFooterKamar = new JLabel("Menampilkan 0 kamar");
    private final JPanel panelPemesananMenunggu = new JPanel();
    private final JPanel panelKeluhanTerbaru = new JPanel();

    // Child feature panels
    private ManajemenKamarPanel manajemenKamarPanel;
    private PemesananKontrakPemilikPanel pemesananKontrakPanel;
    private TagihanPemilikPanel tagihanPemilikPanel;
    private KeluhanPemilikPanel keluhanPemilikPanel;
    private LaporanPemilikPanel laporanPemilikPanel;
    private PengaturanAkunPanel pengaturanAkunPanel;

    public DashboardPemilikFrame(Pemilik pemilik, AuthService authService, KamarManager kamarManager,
                                 PemesananManager pemesananManager, PembayaranManager pembayaranManager,
                                 KeluhanManager keluhanManager, NotifikasiService notifikasiService,
                                 Runnable onLogout) {
        this.pemilik = pemilik;
        this.authService = authService;
        this.kamarManager = kamarManager;
        this.pemesananManager = pemesananManager;
        this.pembayaranManager = pembayaranManager;
        this.keluhanManager = keluhanManager;
        this.notifikasiService = notifikasiService;
        this.onLogout = onLogout;

        modelKamarDash = new DefaultTableModel(
                new String[]{"No. Kamar", "Tipe Kamar", "Lantai", "Harga Bulanan", "Status", "Penyewa", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 6;
            }
        };
        tblKamarDash = new JTable(modelKamarDash);

        initUI();
        refreshAll();
        navigateTo(CARD_DASHBOARD);
    }

    private void initUI() {
        setTitle("KosKita - Aplikasi Manajemen Kos (Dashboard Pemilik) | Kelompok 7 - Telkom University");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 820);
        setMinimumSize(new Dimension(1180, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS_BG);

        root.add(buildSidebar(), BorderLayout.WEST);

        manajemenKamarPanel = new ManajemenKamarPanel(kamarManager, this::refreshAll);
        pemesananKontrakPanel = new PemesananKontrakPemilikPanel(pemesananManager, this::refreshAll);
        tagihanPemilikPanel = new TagihanPemilikPanel(pemesananManager, pembayaranManager, notifikasiService, this::refreshAll);
        keluhanPemilikPanel = new KeluhanPemilikPanel(authService, keluhanManager, notifikasiService, this::refreshAll);
        laporanPemilikPanel = new LaporanPemilikPanel(kamarManager, pembayaranManager);
        pengaturanAkunPanel = new PengaturanAkunPanel(authService, pemilik, this::refreshProfileHeader);

        mainContent.setBackground(Theme.CANVAS_BG);
        mainContent.add(buildDashboardHome(), CARD_DASHBOARD);
        mainContent.add(manajemenKamarPanel, CARD_KAMAR);
        mainContent.add(pemesananKontrakPanel, CARD_PEMESANAN);
        mainContent.add(tagihanPemilikPanel, CARD_TAGIHAN);
        mainContent.add(keluhanPemilikPanel, CARD_KELUHAN);
        mainContent.add(laporanPemilikPanel, CARD_LAPORAN);
        mainContent.add(pengaturanAkunPanel, CARD_PENGATURAN);

        root.add(mainContent, BorderLayout.CENTER);
        setContentPane(root);

        // Shortcut Ctrl+F
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), "focusSearch");
        getRootPane().getActionMap().put("focusSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navigateTo(CARD_DASHBOARD);
                topBar.getSearchField().requestFocusInWindow();
            }
        });
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(248, 800));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_COLOR));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(18, 16, 12, 16));

        // Brand Header (BorderLayout agar teks KosKita tidak pernah wrap/hilang)
        JPanel brandRow = new JPanel(new BorderLayout(10, 0));
        brandRow.setOpaque(false);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        brandRow.setAlignmentX(LEFT_ALIGNMENT);
        Theme.KosKitaLogo logo = new Theme.KosKitaLogo(38);
        JPanel bText = new JPanel();
        bText.setOpaque(false);
        bText.setLayout(new BoxLayout(bText, BoxLayout.Y_AXIS));
        JLabel lblBrand = new JLabel("KosKita");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(new Color(0x1D, 0x24, 0x30));
        JLabel lblTag = new JLabel("Manajemen Kos Berbasis Desktop");
        lblTag.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblTag.setForeground(Theme.TEXT_MUTED);
        bText.add(lblBrand);
        bText.add(lblTag);
        brandRow.add(logo, BorderLayout.WEST);
        brandRow.add(bText, BorderLayout.CENTER);

        JSeparator sep1 = new JSeparator();
        sep1.setForeground(Theme.ROW_DIVIDER);
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep1.setAlignmentX(LEFT_ALIGNMENT);

        // Profil pemilik bersih (BorderLayout agar tidak pernah wrap)
        JPanel profRow = new JPanel(new BorderLayout(10, 0));
        profRow.setOpaque(false);
        profRow.setBorder(new EmptyBorder(4, 0, 4, 0));
        profRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        profRow.setAlignmentX(LEFT_ALIGNMENT);
        Theme.AvatarCircle avatar = new Theme.AvatarCircle(pemilik.getNama(), 38);
        JPanel profText = new JPanel();
        profText.setOpaque(false);
        profText.setLayout(new BoxLayout(profText, BoxLayout.Y_AXIS));
        lblNamaProfil = new JLabel(pemilik.getNama());
        lblNamaProfil.setFont(Theme.FONT_SMALL_BOLD);
        lblNamaProfil.setForeground(Theme.TEXT_PRIMARY);
        lblSubProfil = new JLabel("Pemilik Utama");
        lblSubProfil.setFont(Theme.FONT_TINY);
        lblSubProfil.setForeground(Theme.TEXT_MUTED);
        profText.add(Box.createVerticalStrut(3));
        profText.add(lblNamaProfil);
        profText.add(Box.createVerticalStrut(2));
        profText.add(lblSubProfil);
        profRow.add(avatar, BorderLayout.WEST);
        profRow.add(profText, BorderLayout.CENTER);

        JLabel lblMenu = new JLabel("MENU UTAMA");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenu.setForeground(Theme.TEXT_MUTED);
        lblMenu.setBorder(new EmptyBorder(0, 10, 0, 0));
        lblMenu.setAlignmentX(LEFT_ALIGNMENT);

        top.add(brandRow);
        top.add(Box.createVerticalStrut(14));
        top.add(sep1);
        top.add(Box.createVerticalStrut(12));
        top.add(profRow);
        top.add(Box.createVerticalStrut(18));
        top.add(lblMenu);
        top.add(Box.createVerticalStrut(8));

        addNavItem(top, CARD_DASHBOARD, "Dashboard", "home", null);
        addNavItem(top, CARD_KAMAR, "Manajemen Kamar", "rooms", null);
        addNavItem(top, CARD_PEMESANAN, "Pemesanan & Kontrak", "doc", null);
        addNavItem(top, CARD_TAGIHAN, "Tagihan & Pembayaran", "card", null);

        badgeKeluhanSidebar = createBadgeLabel("0");
        addNavItem(top, CARD_KELUHAN, "Keluhan & Notifikasi", "bell", badgeKeluhanSidebar);
        addNavItem(top, CARD_LAPORAN, "Laporan Keuangan & Hunian", "chart", null);

        sidebar.add(top, BorderLayout.NORTH);

        // Bottom: Garis pemisah tipis + Pengaturan & Keluar
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(8, 16, 16, 16));

        JSeparator sep2 = new JSeparator();
        sep2.setForeground(Theme.ROW_DIVIDER);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep2.setAlignmentX(LEFT_ALIGNMENT);

        bottom.add(sep2);
        bottom.add(Box.createVerticalStrut(10));
        addNavItem(bottom, CARD_PENGATURAN, "Pengaturan", "settings", null);

        NavItemButton btnKeluar = new NavItemButton("Keluar", "logout", null, true);
        btnKeluar.addActionListener(e -> prosesLogout());
        bottom.add(btnKeluar);

        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavItem(JPanel container, String key, String label, String iconType, JLabel badge) {
        NavItemButton btn = new NavItemButton(label, iconType, badge, false);
        btn.addActionListener(e -> navigateTo(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JLabel createBadgeLabel(String text) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(Color.WHITE);
        badge.setPreferredSize(new Dimension(20, 20));
        badge.setOpaque(false);
        return badge;
    }

    private JPanel buildDashboardHome() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.CANVAS_BG);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));

        topBar = new Theme.DashboardTopBar(
                "Dashboard Pemilik",
                "Kelola data kamar, penyewa, tagihan, dan keluhan secara terpusat",
                "Cari data kamar, penyewa...",
                null,
                () -> navigateTo(CARD_KELUHAN)
        );
        topBar.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshDashboardKamarTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshDashboardKamarTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshDashboardKamarTable(); }
        });
        panel.add(topBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        // 4 KPI Cards (Card 1 Teal + Cards 2-4 Putih)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiPendapatan);
        kpiGrid.add(kpiHunian);
        kpiGrid.add(kpiTagihan);
        kpiGrid.add(kpiKeluhan);
        body.add(kpiGrid, BorderLayout.NORTH);

        // Main 2 Columns
        JPanel bottomCols = new JPanel(new BorderLayout(16, 0));
        bottomCols.setOpaque(false);

        // Left Card: Daftar Kamar & Status Hunian
        Theme.RoundedPanel kamarCard = new Theme.RoundedPanel(new BorderLayout(0, 10));
        kamarCard.setBorder(new EmptyBorder(16, 16, 12, 16));

        JPanel kamarHeader = new JPanel(new BorderLayout(0, 12));
        kamarHeader.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel lblKamar = new JLabel("Daftar Kamar & Status Hunian");
        lblKamar.setFont(Theme.FONT_SECTION_TITLE);
        lblKamar.setForeground(Theme.TEXT_PRIMARY);

        Theme.RoundedButton btnTambah = Theme.createPrimaryButton("+ Tambah Kamar Baru");
        btnTambah.setMargin(new Insets(7, 14, 7, 14));
        btnTambah.addActionListener(e -> manajemenKamarPanel.bukaDialogTambah());

        titleRow.add(lblKamar, BorderLayout.WEST);
        titleRow.add(btnTambah, BorderLayout.EAST);

        JPanel pillBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pillBar.setOpaque(false);
        for (String statusKey : new String[]{"SEMUA", "TERSEDIA", "TERISI", "DIPESAN", "PERBAIKAN"}) {
            Theme.RoundedButton pill = Theme.createSecondaryButton(statusKey);
            pill.setFont(Theme.FONT_SMALL_BOLD);
            pill.setMargin(new Insets(5, 13, 5, 13));
            pill.setRadius(18);
            pill.addActionListener(e -> {
                filterStatusKamar = statusKey;
                updateFilterPillStyles();
                refreshDashboardKamarTable();
            });
            filterPills.put(statusKey, pill);
            pillBar.add(pill);
        }

        kamarHeader.add(titleRow, BorderLayout.NORTH);
        kamarHeader.add(pillBar, BorderLayout.SOUTH);
        kamarCard.add(kamarHeader, BorderLayout.NORTH);

        Theme.styleTable(tblKamarDash);
        tblKamarDash.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKamarDash.getColumnModel().getColumn(4).setCellRenderer(new Theme.StatusPillRenderer());
        tblKamarDash.getColumnModel().getColumn(6).setCellRenderer(new RoomActionCellRenderer());
        tblKamarDash.getColumnModel().getColumn(6).setCellEditor(new RoomActionCellEditor());
        Theme.setColumnWidths(tblKamarDash, true, 78, 122, 62, 118, 112, 150, 156);

        kamarCard.add(Theme.createBorderlessScrollPane(tblKamarDash), BorderLayout.CENTER);

        JPanel kFooter = new JPanel(new BorderLayout());
        kFooter.setOpaque(false);
        kFooter.setBorder(new EmptyBorder(8, 6, 0, 6));
        lblFooterKamar.setFont(Theme.FONT_SMALL);
        lblFooterKamar.setForeground(Theme.TEXT_MUTED);
        JButton lnkKelolaKamar = createTextLink("Kelola Semua Kamar >", () -> navigateTo(CARD_KAMAR));
        kFooter.add(lblFooterKamar, BorderLayout.WEST);
        kFooter.add(lnkKelolaKamar, BorderLayout.EAST);
        kamarCard.add(kFooter, BorderLayout.SOUTH);

        bottomCols.add(kamarCard, BorderLayout.CENTER);

        // Right Unified White Card: Pemesanan Menunggu + Keluhan Terbaru
        Theme.RoundedPanel rightCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        rightCard.setPreferredSize(new Dimension(345, 440));
        rightCard.setBorder(new EmptyBorder(16, 16, 16, 10));

        Theme.ScrollablePanel rightInner = new Theme.ScrollablePanel();
        rightInner.setLayout(new BoxLayout(rightInner, BoxLayout.Y_AXIS));
        rightInner.setBorder(new EmptyBorder(0, 0, 0, 8));

        // Section 1: Pemesanan Menunggu
        JPanel pHead = new JPanel(new BorderLayout());
        pHead.setOpaque(false);
        pHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        pHead.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblPesan = new JLabel("Pemesanan Menunggu");
        lblPesan.setFont(Theme.FONT_SECTION_TITLE);
        lblPesan.setForeground(Theme.TEXT_PRIMARY);
        JButton lnkPesan = createTextLink("Kelola >", () -> navigateTo(CARD_PEMESANAN));
        pHead.add(lblPesan, BorderLayout.WEST);
        pHead.add(lnkPesan, BorderLayout.EAST);

        panelPemesananMenunggu.setOpaque(false);
        panelPemesananMenunggu.setLayout(new BoxLayout(panelPemesananMenunggu, BoxLayout.Y_AXIS));
        panelPemesananMenunggu.setAlignmentX(LEFT_ALIGNMENT);

        JSeparator midSep = new JSeparator();
        midSep.setForeground(Theme.ROW_DIVIDER);
        midSep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        midSep.setAlignmentX(LEFT_ALIGNMENT);

        // Section 2: Keluhan Terbaru
        JPanel kHead = new JPanel(new BorderLayout());
        kHead.setOpaque(false);
        kHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        kHead.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblKel = new JLabel("Keluhan Terbaru");
        lblKel.setFont(Theme.FONT_SECTION_TITLE);
        lblKel.setForeground(Theme.TEXT_PRIMARY);
        JButton lnkKel = createTextLink("Semua >", () -> navigateTo(CARD_KELUHAN));
        kHead.add(lblKel, BorderLayout.WEST);
        kHead.add(lnkKel, BorderLayout.EAST);

        panelKeluhanTerbaru.setOpaque(false);
        panelKeluhanTerbaru.setLayout(new BoxLayout(panelKeluhanTerbaru, BoxLayout.Y_AXIS));
        panelKeluhanTerbaru.setAlignmentX(LEFT_ALIGNMENT);

        rightInner.add(pHead);
        rightInner.add(Box.createVerticalStrut(12));
        rightInner.add(panelPemesananMenunggu);
        rightInner.add(Box.createVerticalStrut(14));
        rightInner.add(midSep);
        rightInner.add(Box.createVerticalStrut(14));
        rightInner.add(kHead);
        rightInner.add(Box.createVerticalStrut(12));
        rightInner.add(panelKeluhanTerbaru);
        rightInner.add(Box.createVerticalGlue());

        JScrollPane spRight = new JScrollPane(rightInner);
        spRight.setBorder(null);
        spRight.setOpaque(false);
        spRight.getViewport().setOpaque(false);
        spRight.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        spRight.getVerticalScrollBar().setUnitIncrement(14);
        rightCard.add(spRight, BorderLayout.CENTER);

        bottomCols.add(rightCard, BorderLayout.EAST);

        body.add(bottomCols, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        updateFilterPillStyles();
        return panel;
    }

    private JButton createTextLink(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_SMALL_BOLD);
        b.setForeground(Theme.PRIMARY);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private void updateFilterPillStyles() {
        int all = kamarManager.getSemuaKamar().size();
        int tersedia = kamarManager.getByStatus(StatusKamar.TERSEDIA).size();
        int terisi = kamarManager.getByStatus(StatusKamar.TERISI).size();
        int dipesan = kamarManager.getByStatus(StatusKamar.DIPESAN).size();
        int perbaikan = kamarManager.getByStatus(StatusKamar.PERBAIKAN).size();

        for (Map.Entry<String, Theme.RoundedButton> entry : filterPills.entrySet()) {
            String key = entry.getKey();
            Theme.RoundedButton btn = entry.getValue();
            switch (key) {
                case "SEMUA" -> btn.setText("Semua (" + all + ")");
                case "TERSEDIA" -> btn.setText("Tersedia (" + tersedia + ")");
                case "TERISI" -> btn.setText("Terisi (" + terisi + ")");
                case "DIPESAN" -> btn.setText("Dipesan (" + dipesan + ")");
                case "PERBAIKAN" -> btn.setText("Perbaikan (" + perbaikan + ")");
            }
            boolean active = key.equals(filterStatusKamar);
            if (active) {
                btn.setColors(Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE, null);
            } else {
                btn.setColors(Theme.PILL_INACTIVE_BG, Theme.BORDER_COLOR, Theme.TEXT_PRIMARY, null);
            }
        }
    }

    private void navigateTo(String cardKey) {
        cardLayout.show(mainContent, cardKey);
        for (Map.Entry<String, NavItemButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardKey));
        }
        refreshAll();
    }

    public void refreshAll() {
        refreshProfileHeader();
        refreshKpisAndWidgets();
        updateFilterPillStyles();
        refreshDashboardKamarTable();
        if (manajemenKamarPanel != null) manajemenKamarPanel.refreshData();
        if (pemesananKontrakPanel != null) pemesananKontrakPanel.refreshData();
        if (tagihanPemilikPanel != null) tagihanPemilikPanel.refreshData();
        if (keluhanPemilikPanel != null) keluhanPemilikPanel.refreshData();
        if (laporanPemilikPanel != null) laporanPemilikPanel.refreshData();
        if (pengaturanAkunPanel != null) pengaturanAkunPanel.refreshData();
    }

    private void refreshProfileHeader() {
        lblNamaProfil.setText(pemilik.getNama());
        lblSubProfil.setText("Pemilik Utama");
    }

    private void refreshKpisAndWidgets() {
        // KPI 1: Total Pendapatan Bulan Ini (Teal Card)
        String periodeIni = YearMonth.now().toString();
        double pendapatanBulanIni = pembayaranManager.getTotalPendapatanPeriode(periodeIni);
        double pendapatanTotal = pembayaranManager.getTotalPendapatanPeriode("SEMUA");
        kpiPendapatan.update(
                Theme.formatRupiah(pendapatanBulanIni > 0 ? pendapatanBulanIni : pendapatanTotal),
                pendapatanBulanIni > 0
                        ? "↗ Total keseluruhan: " + Theme.formatRupiah(pendapatanTotal)
                        : "↗ Total pemasukan terkumpul (" + pembayaranManager.getRiwayat().size() + " lunas)"
        );

        // KPI 2: Tingkat Hunian
        int totalKamar = kamarManager.getSemuaKamar().size();
        int terisi = kamarManager.getByStatus(StatusKamar.TERISI).size();
        int tersedia = kamarManager.getKamarTersedia().size();
        double pct = totalKamar == 0 ? 0 : (terisi * 100.0 / totalKamar);
        kpiHunian.update(
                terisi + " / " + totalKamar + " Kamar",
                String.format("%.0f%% Terisi (%d Tersedia)", pct, tersedia),
                totalKamar + " unit terdaftar",
                "NEUTRAL"
        );

        // KPI 3: Tagihan Belum Lunas
        ArrayList<Tagihan> belumLunas = pembayaranManager.getTagihanBelumLunas();
        double totalTunggakan = 0;
        for (Tagihan t : belumLunas) totalTunggakan += t.getTotal();
        String badgeTagihan = belumLunas.isEmpty()
                ? "Semua Lunas"
                : "Jatuh Tempo " + Theme.formatTanggal(belumLunas.get(0).getJatuhTempo());
        kpiTagihan.update(
                belumLunas.size() + " Tagihan",
                Theme.formatRupiah(totalTunggakan),
                badgeTagihan,
                belumLunas.isEmpty() ? "LUNAS" : "JATUH TEMPO"
        );

        // KPI 4: Keluhan Pending + badge sidebar & bell presisi
        int pendingKeluhan = keluhanManager.getJumlahPending();
        int selesaiKeluhan = keluhanManager.getByStatus(StatusKeluhan.SELESAI).size();
        kpiKeluhan.update(
                pendingKeluhan + " Keluhan",
                pendingKeluhan + " Perlu Diproses • " + selesaiKeluhan + " Selesai",
                pendingKeluhan == 0 ? "Terkendali" : "Prioritas",
                pendingKeluhan == 0 ? "TERKENDALI" : "PRIORITAS"
        );
        badgeKeluhanSidebar.setText(String.valueOf(pendingKeluhan));
        badgeKeluhanSidebar.setVisible(pendingKeluhan > 0);
        if (topBar != null) {
            topBar.setBellCount(pendingKeluhan + pemesananManager.getPemesananMenunggu().size());
        }

        // Widget Pemesanan Menunggu
        panelPemesananMenunggu.removeAll();
        ArrayList<Pemesanan> menunggu = pemesananManager.getPemesananMenunggu();
        if (menunggu.isEmpty()) {
            JLabel empty = new JLabel("Tidak ada pemesanan menunggu konfirmasi.");
            empty.setFont(Theme.FONT_SMALL);
            empty.setForeground(Theme.TEXT_MUTED);
            panelPemesananMenunggu.add(empty);
        } else {
            int limit = Math.min(2, menunggu.size());
            for (int i = 0; i < limit; i++) {
                panelPemesananMenunggu.add(createPendingBookingItem(menunggu.get(i)));
                if (i < limit - 1) panelPemesananMenunggu.add(Box.createVerticalStrut(10));
            }
        }
        panelPemesananMenunggu.revalidate();
        panelPemesananMenunggu.repaint();

        // Widget Keluhan Terbaru
        panelKeluhanTerbaru.removeAll();
        ArrayList<Keluhan> semuaKel = keluhanManager.getSemuaKeluhan();
        if (semuaKel.isEmpty()) {
            JLabel empty = new JLabel("Belum ada laporan keluhan.");
            empty.setFont(Theme.FONT_SMALL);
            empty.setForeground(Theme.TEXT_MUTED);
            panelKeluhanTerbaru.add(empty);
        } else {
            int limit = Math.min(3, semuaKel.size());
            for (int i = 0; i < limit; i++) {
                panelKeluhanTerbaru.add(createKeluhanItem(semuaKel.get(i)));
                if (i < limit - 1) panelKeluhanTerbaru.add(Box.createVerticalStrut(10));
            }
        }
        panelKeluhanTerbaru.revalidate();
        panelKeluhanTerbaru.repaint();
    }

    private JPanel createPendingBookingItem(Pemesanan p) {
        Theme.RoundedPanel item = new Theme.RoundedPanel(12, Theme.SUBTLE_BG, Theme.ROW_DIVIDER);
        item.setLayout(new BorderLayout(6, 6));
        item.setBorder(new EmptyBorder(10, 12, 10, 12));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        item.setAlignmentX(LEFT_ALIGNMENT);

        JPanel topInfo = new JPanel();
        topInfo.setOpaque(false);
        topInfo.setLayout(new BoxLayout(topInfo, BoxLayout.Y_AXIS));
        JLabel l1 = new JLabel(p.getPenyewa() != null ? p.getPenyewa().getNama() : "-");
        l1.setFont(Theme.FONT_BODY_BOLD);
        l1.setForeground(Theme.TEXT_PRIMARY);
        JLabel l2 = new JLabel("Kamar " + p.getKamar().getNomorKamar() + " (" + p.getKamar().getTipe() + ", " + p.getDurasiBulan() + " Bln)");
        l2.setFont(Theme.FONT_TINY);
        l2.setForeground(Theme.TEXT_MUTED);
        topInfo.add(l1);
        topInfo.add(Box.createVerticalStrut(2));
        topInfo.add(l2);

        JPanel bottomRow = new JPanel(new BorderLayout(6, 0));
        bottomRow.setOpaque(false);

        JLabel lblHarga = new JLabel(Theme.formatRupiah(p.getKamar().hitungHargaBulanan()) + " / bln");
        lblHarga.setFont(Theme.FONT_SMALL_BOLD);
        lblHarga.setForeground(Theme.TEXT_PRIMARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);

        Theme.RoundedButton btnOk = Theme.createPrimaryButton("Konfirmasi");
        btnOk.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnOk.setMargin(new Insets(4, 8, 4, 8));
        btnOk.setRadius(8);
        btnOk.addActionListener(e -> {
            pemesananManager.konfirmasiPemesanan(p.getIdPemesanan());
            refreshAll();
        });

        Theme.RoundedButton btnNo = Theme.createSecondaryButton("Tolak");
        btnNo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnNo.setMargin(new Insets(4, 8, 4, 8));
        btnNo.setRadius(8);
        btnNo.addActionListener(e -> {
            String alasan = JOptionPane.showInputDialog(this, "Alasan penolakan:", "Tolak Pemesanan", JOptionPane.QUESTION_MESSAGE);
            if (alasan != null) {
                pemesananManager.tolakPemesanan(p.getIdPemesanan(), alasan);
                refreshAll();
            }
        });

        btns.add(btnOk);
        btns.add(btnNo);

        bottomRow.add(lblHarga, BorderLayout.WEST);
        bottomRow.add(btns, BorderLayout.EAST);

        item.add(topInfo, BorderLayout.NORTH);
        item.add(bottomRow, BorderLayout.SOUTH);
        return item;
    }

    private JPanel createKeluhanItem(Keluhan k) {
        Theme.RoundedPanel item = new Theme.RoundedPanel(12, Theme.SUBTLE_BG, Theme.ROW_DIVIDER);
        item.setLayout(new BorderLayout(8, 0));
        item.setBorder(new EmptyBorder(10, 12, 10, 12));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        item.setAlignmentX(LEFT_ALIGNMENT);

        String kamarLabel = "Umum";
        String tipeLabel = "";
        if (k.getPelapor() != null) {
            Kontrak ktr = pemesananManager.getKontrakAktifByPenyewa(k.getPelapor());
            if (ktr != null && ktr.getKamar() != null) {
                kamarLabel = "Kamar " + ktr.getKamar().getNomorKamar();
                tipeLabel = " - " + ktr.getKamar().getTipe();
            }
        }

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel l1 = new JLabel(kamarLabel);
        l1.setFont(Theme.FONT_SMALL_BOLD);
        l1.setForeground(Theme.TEXT_PRIMARY);
        JLabel l2 = new JLabel((k.getPelapor() != null ? k.getPelapor().getNama() : "-") + tipeLabel);
        l2.setFont(Theme.FONT_TINY);
        l2.setForeground(Theme.TEXT_MUTED);
        String desk = k.getDeskripsi().length() > 30 ? k.getDeskripsi().substring(0, 30) + "..." : k.getDeskripsi();
        JLabel l3 = new JLabel(desk);
        l3.setFont(Theme.FONT_TINY);
        l3.setForeground(Theme.TEXT_PRIMARY);
        left.add(l1);
        left.add(l2);
        left.add(Box.createVerticalStrut(2));
        left.add(l3);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        Theme.StatusBadge badge = new Theme.StatusBadge(k.getStatus().name());
        badge.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(badge);

        if (k.getStatus() != StatusKeluhan.SELESAI) {
            right.add(Box.createVerticalStrut(6));
            boolean isMenunggu = k.getStatus() == StatusKeluhan.MENUNGGU;
            Theme.RoundedButton btnQuick = Theme.createSecondaryButton(isMenunggu ? "Proses" : "Selesai");
            btnQuick.setFont(Theme.FONT_TINY_BOLD);
            btnQuick.setMargin(new Insets(3, 10, 3, 10));
            btnQuick.setRadius(8);
            btnQuick.setAlignmentX(Component.RIGHT_ALIGNMENT);
            btnQuick.addActionListener(e -> {
                StatusKeluhan next = isMenunggu ? StatusKeluhan.DIPROSES : StatusKeluhan.SELESAI;
                String msg = isMenunggu
                        ? "Keluhan sedang ditangani oleh teknisi kos."
                        : "Keluhan telah selesai ditangani.";
                keluhanManager.ubahStatus(k.getIdKeluhan(), next, msg);
                refreshAll();
            });
            right.add(btnQuick);
        }

        item.add(left, BorderLayout.CENTER);
        item.add(right, BorderLayout.EAST);
        return item;
    }

    private String cariNamaPenyewaKamar(Kamar kamar) {
        if (kamar == null) return "-";
        for (Kontrak ktr : pemesananManager.getKontrakAktif()) {
            if (ktr.getKamar() != null && ktr.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar())) {
                return ktr.getPenyewa() != null ? ktr.getPenyewa().getNama() : "-";
            }
        }
        for (Pemesanan p : pemesananManager.getPemesananMenunggu()) {
            if (p.getKamar() != null && p.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar())) {
                return p.getPenyewa() != null ? p.getPenyewa().getNama() : "-";
            }
        }
        return "-";
    }

    private Pemesanan cariPemesananMenungguUntukKamar(Kamar kamar) {
        if (kamar == null) return null;
        for (Pemesanan p : pemesananManager.getPemesananMenunggu()) {
            if (p.getKamar() != null && p.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar())) {
                return p;
            }
        }
        return null;
    }

    private void refreshDashboardKamarTable() {
        if (tblKamarDash.isEditing()) {
            tblKamarDash.getCellEditor().stopCellEditing();
        }
        displayedRooms.clear();
        modelKamarDash.setRowCount(0);

        String keyword = topBar == null ? "" : topBar.getSearchField().getText().trim().toLowerCase();
        for (Kamar k : kamarManager.getSemuaKamar()) {
            if (!"SEMUA".equals(filterStatusKamar) && !k.getStatus().name().equals(filterStatusKamar)) {
                continue;
            }
            String namaPenyewa = cariNamaPenyewaKamar(k);
            if (!keyword.isEmpty()
                    && !k.getNomorKamar().toLowerCase().contains(keyword)
                    && !k.getTipe().toLowerCase().contains(keyword)
                    && !namaPenyewa.toLowerCase().contains(keyword)) {
                continue;
            }
            displayedRooms.add(k);
            boolean hasPending = cariPemesananMenungguUntukKamar(k) != null;
            modelKamarDash.addRow(new Object[]{
                k.getNomorKamar(),
                "Kamar " + k.getTipe(),
                "Lt. " + k.getLantai(),
                Theme.formatRupiah(k.hitungHargaBulanan()),
                k.getStatus().name(),
                namaPenyewa,
                hasPending ? "KONFIRMASI_TOLAK" : "DETAIL"
            });
        }
        int n = displayedRooms.size();
        int total = kamarManager.getSemuaKamar().size();
        lblFooterKamar.setText(n == 0 ? "Tidak ada kamar ditemukan" : "Menampilkan 1-" + n + " dari " + total + " kamar");
    }

    private void bukaDetailKamar(Kamar k) {
        if (k == null) return;
        TambahEditKamarDialog dlg = new TambahEditKamarDialog((Frame) this, kamarManager, k);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshAll();
        }
    }

    private void prosesLogout() {
        int ok = JOptionPane.showConfirmDialog(this, "Keluar dari akun Pemilik?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            if (onLogout != null) onLogout.run();
        }
    }

    // ===== INLINE ACTION BUTTONS DI TABEL DAFTAR KAMAR (DETAIL / KONFIRMASI + TOLAK) =====
    private class RoomActionCellRenderer implements TableCellRenderer {
        private final JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 8));
        private final Theme.RoundedButton btnDetail = Theme.createSecondaryButton("Detail");
        private final Theme.RoundedButton btnKonf = Theme.createPrimaryButton("Konfirmasi");
        private final Theme.RoundedButton btnTolak = Theme.createSecondaryButton("Tolak");

        RoomActionCellRenderer() {
            wrap.setOpaque(true);
            for (Theme.RoundedButton b : new Theme.RoundedButton[]{btnDetail, btnKonf, btnTolak}) {
                b.setFont(new Font("Segoe UI", Font.BOLD, 10));
                b.setMargin(new Insets(4, 7, 4, 7));
                b.setRadius(7);
            }
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            wrap.removeAll();
            wrap.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            if ("KONFIRMASI_TOLAK".equals(value)) {
                wrap.add(btnKonf);
                wrap.add(btnTolak);
            } else {
                wrap.add(btnDetail);
            }
            return wrap;
        }
    }

    private class RoomActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 8));
        private final Theme.RoundedButton btnDetail = Theme.createSecondaryButton("Detail");
        private final Theme.RoundedButton btnKonf = Theme.createPrimaryButton("Konfirmasi");
        private final Theme.RoundedButton btnTolak = Theme.createSecondaryButton("Tolak");
        private int currentRow = -1;

        RoomActionCellEditor() {
            wrap.setOpaque(true);
            for (Theme.RoundedButton b : new Theme.RoundedButton[]{btnDetail, btnKonf, btnTolak}) {
                b.setFont(new Font("Segoe UI", Font.BOLD, 10));
                b.setMargin(new Insets(4, 7, 4, 7));
                b.setRadius(7);
            }
            btnDetail.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                if (r >= 0 && r < displayedRooms.size()) {
                    bukaDetailKamar(displayedRooms.get(r));
                }
            });
            btnKonf.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                if (r >= 0 && r < displayedRooms.size()) {
                    Pemesanan p = cariPemesananMenungguUntukKamar(displayedRooms.get(r));
                    if (p != null) {
                        pemesananManager.konfirmasiPemesanan(p.getIdPemesanan());
                        refreshAll();
                    }
                }
            });
            btnTolak.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                if (r >= 0 && r < displayedRooms.size()) {
                    Pemesanan p = cariPemesananMenungguUntukKamar(displayedRooms.get(r));
                    if (p != null) {
                        String alasan = JOptionPane.showInputDialog(DashboardPemilikFrame.this,
                                "Alasan penolakan:", "Tolak Pemesanan", JOptionPane.QUESTION_MESSAGE);
                        if (alasan != null) {
                            pemesananManager.tolakPemesanan(p.getIdPemesanan(), alasan);
                            refreshAll();
                        }
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.currentRow = row;
            wrap.removeAll();
            wrap.setBackground(table.getSelectionBackground());
            if ("KONFIRMASI_TOLAK".equals(value)) {
                wrap.add(btnKonf);
                wrap.add(btnTolak);
            } else {
                wrap.add(btnDetail);
            }
            return wrap;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    // ===== SIDEBAR NAV ITEM SOFT-TEAL AKTIF =====
    private static class NavItemButton extends JButton {
        private boolean active = false;
        private final boolean dangerHover;
        private final String iconType;
        private final JLabel lblIcon;
        private final JLabel lblText;

        NavItemButton(String text, String iconType, JLabel badge, boolean dangerHover) {
            this.iconType = iconType;
            this.dangerHover = dangerHover;
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(10, 12, 10, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            lblIcon = new JLabel(Theme.createNavIcon(iconType, Theme.TEXT_MUTED));
            lblText = new JLabel(text);
            lblText.setFont(Theme.FONT_BODY);
            lblText.setForeground(Theme.TEXT_MUTED);

            add(lblIcon, BorderLayout.WEST);
            add(lblText, BorderLayout.CENTER);
            if (badge != null) {
                add(badge, BorderLayout.EAST);
            }
        }

        void setActive(boolean active) {
            this.active = active;
            Color fg = active ? Theme.NAV_ACTIVE_FG : Theme.TEXT_MUTED;
            lblText.setFont(active ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
            lblText.setForeground(fg);
            lblIcon.setIcon(Theme.createNavIcon(iconType, fg));
            repaint();
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            boolean hover = getModel().isRollover();
            if (active || hover) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = active ? Theme.NAV_ACTIVE_BG : (dangerHover ? Theme.RED_BG : Theme.SUBTLE_BG);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            if (!active) {
                Color fg = (hover && dangerHover) ? Theme.RED_FG : (hover ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
                lblText.setForeground(fg);
                lblIcon.setIcon(Theme.createNavIcon(iconType, fg));
            }
            super.paintComponent(g);
        }
    }
}
