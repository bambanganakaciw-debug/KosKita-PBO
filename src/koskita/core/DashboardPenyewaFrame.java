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
import koskita.fitur1_akun.PengaturanAkunPanel;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur2_kamar.KamarManager;
import koskita.fitur3_pemesanan.CariPesanKamarPanel;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur3_pemesanan.KontrakSayaPanel;
import koskita.fitur3_pemesanan.PemesananManager;
import koskita.fitur4_pembayaran.BayarTagihanDialog;
import koskita.fitur4_pembayaran.PembayaranManager;
import koskita.fitur4_pembayaran.StrukDialog;
import koskita.fitur4_pembayaran.Tagihan;
import koskita.fitur4_pembayaran.TagihanPenyewaPanel;
import koskita.fitur5_keluhan.Keluhan;
import koskita.fitur5_keluhan.KeluhanManager;
import koskita.fitur5_keluhan.KeluhanNotifikasiPenyewaPanel;
import koskita.fitur5_keluhan.Notifikasi;
import koskita.fitur5_keluhan.StatusKeluhan;

/**
 * Frame utama Dashboard Penyewa Kos dengan palet cerah Ocean Teal (#256D78),
 * sidebar aktif soft-teal (#E6F2F4), top bar pencarian + lonceng presisi + tanggal,
 * 4 KPI card ber-pill status, tabel tagihan ber-aksi langsung (Bayar/Struk),
 * serta panel kanan terpadu untuk Notifikasi & Keluhan Saya.
 *
 * @author Kelompok 7 - PBO 2026 (Integrasi Bersama)
 */
public class DashboardPenyewaFrame extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_CARI_KAMAR = "CARI_KAMAR";
    private static final String CARD_KONTRAK = "KONTRAK";
    private static final String CARD_TAGIHAN = "TAGIHAN";
    private static final String CARD_KELUHAN = "KELUHAN";
    private static final String CARD_PENGATURAN = "PENGATURAN";

    private final Penyewa penyewa;
    private final AuthService authService;
    private final KamarManager kamarManager;
    private final PemesananManager pemesananManager;
    private final PembayaranManager pembayaranManager;
    private final KeluhanManager keluhanManager;
    private final Runnable onLogout;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContent = new JPanel(cardLayout);
    private final Map<String, NavItemButton> navButtons = new LinkedHashMap<>();

    private JLabel lblNamaProfil;
    private JLabel lblSubProfil;
    private JLabel badgeNotifSidebar;
    private Theme.DashboardTopBar topBar;

    // Dashboard KPI cards
    private final Theme.KpiCard kpiTagihan = new Theme.KpiCard("Tagihan Bulan Ini", "Rp 0", "-", true);
    private final Theme.KpiCard kpiKamar = new Theme.KpiCard("Kamar Saya", "-", "-", false);
    private final Theme.KpiCard kpiSisaSewa = new Theme.KpiCard("Sisa Masa Sewa", "-", "-", false);
    private final Theme.KpiCard kpiKeluhan = new Theme.KpiCard("Keluhan Aktif", "0 Keluhan", "-", false);

    // Dashboard tables & lists
    private final ArrayList<Tagihan> displayedTagihan = new ArrayList<>();
    private final DefaultTableModel modelTagihanDash;
    private final JTable tblTagihanDash;
    private final JLabel lblFooterTabel = new JLabel("Menampilkan 0 tagihan");
    private final JPanel panelNotifDash = new JPanel();
    private final JPanel panelKeluhanDash = new JPanel();

    // Child feature panels
    private CariPesanKamarPanel cariPesanKamarPanel;
    private KontrakSayaPanel kontrakSayaPanel;
    private TagihanPenyewaPanel tagihanPenyewaPanel;
    private KeluhanNotifikasiPenyewaPanel keluhanNotifPanel;
    private PengaturanAkunPanel pengaturanAkunPanel;

    public DashboardPenyewaFrame(Penyewa penyewa, AuthService authService, KamarManager kamarManager,
                                 PemesananManager pemesananManager, PembayaranManager pembayaranManager,
                                 KeluhanManager keluhanManager, Runnable onLogout) {
        this.penyewa = penyewa;
        this.authService = authService;
        this.kamarManager = kamarManager;
        this.pemesananManager = pemesananManager;
        this.pembayaranManager = pembayaranManager;
        this.keluhanManager = keluhanManager;
        this.onLogout = onLogout;

        modelTagihanDash = new DefaultTableModel(
                new String[]{"Periode", "Jatuh Tempo", "Total", "Metode", "Status", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 5;
            }
        };
        tblTagihanDash = new JTable(modelTagihanDash);

        initUI();
        refreshAll();
        navigateTo(CARD_DASHBOARD);
    }

    private void initUI() {
        setTitle("KosKita - Aplikasi Manajemen Kos (Dashboard Penyewa) | Kelompok 7 - Telkom University");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 820);
        setMinimumSize(new Dimension(1180, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS_BG);

        root.add(buildSidebar(), BorderLayout.WEST);

        cariPesanKamarPanel = new CariPesanKamarPanel(penyewa, kamarManager, pemesananManager, this::refreshAll);
        kontrakSayaPanel = new KontrakSayaPanel(penyewa, pemesananManager, this::refreshAll);
        tagihanPenyewaPanel = new TagihanPenyewaPanel(penyewa, pembayaranManager, this::refreshAll);
        keluhanNotifPanel = new KeluhanNotifikasiPenyewaPanel(authService, penyewa, keluhanManager, this::refreshAll);
        pengaturanAkunPanel = new PengaturanAkunPanel(authService, penyewa, this::refreshProfileHeader);

        mainContent.setBackground(Theme.CANVAS_BG);
        mainContent.add(buildDashboardHome(), CARD_DASHBOARD);
        mainContent.add(cariPesanKamarPanel, CARD_CARI_KAMAR);
        mainContent.add(kontrakSayaPanel, CARD_KONTRAK);
        mainContent.add(tagihanPenyewaPanel, CARD_TAGIHAN);
        mainContent.add(keluhanNotifPanel, CARD_KELUHAN);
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

        // Profil penyewa bersih (BorderLayout agar tidak pernah wrap)
        JPanel profRow = new JPanel(new BorderLayout(10, 0));
        profRow.setOpaque(false);
        profRow.setBorder(new EmptyBorder(4, 0, 4, 0));
        profRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        profRow.setAlignmentX(LEFT_ALIGNMENT);
        Theme.AvatarCircle avatar = new Theme.AvatarCircle(penyewa.getNama(), 38);
        JPanel profText = new JPanel();
        profText.setOpaque(false);
        profText.setLayout(new BoxLayout(profText, BoxLayout.Y_AXIS));
        lblNamaProfil = new JLabel(penyewa.getNama());
        lblNamaProfil.setFont(Theme.FONT_SMALL_BOLD);
        lblNamaProfil.setForeground(Theme.TEXT_PRIMARY);
        lblSubProfil = new JLabel("Penyewa");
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
        addNavItem(top, CARD_CARI_KAMAR, "Cari & Pesan Kamar", "search", null);
        addNavItem(top, CARD_KONTRAK, "Kontrak Saya", "doc", null);
        addNavItem(top, CARD_TAGIHAN, "Tagihan & Pembayaran", "card", null);

        badgeNotifSidebar = createBadgeLabel("0");
        addNavItem(top, CARD_KELUHAN, "Keluhan & Notifikasi", "bell", badgeNotifSidebar);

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
                "Dashboard Penyewa",
                "Pantau info kamar, tagihan bulanan, keluhan, dan notifikasi Anda",
                "Cari kamar kosong, tagihan...",
                () -> {
                    String q = topBar.getSearchField().getText().trim();
                    if (!q.isEmpty() && displayedTagihan.isEmpty()) {
                        navigateTo(CARD_CARI_KAMAR);
                    }
                },
                () -> navigateTo(CARD_KELUHAN)
        );
        topBar.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTagihanTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTagihanTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTagihanTable(); }
        });
        panel.add(topBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        // 4 KPI Cards (Card 1 Teal + Cards 2-4 Putih)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiTagihan);
        kpiGrid.add(kpiKamar);
        kpiGrid.add(kpiSisaSewa);
        kpiGrid.add(kpiKeluhan);
        body.add(kpiGrid, BorderLayout.NORTH);

        // Main 2 Columns
        JPanel bottomCols = new JPanel(new BorderLayout(16, 0));
        bottomCols.setOpaque(false);

        // Left Card: Tagihan & Riwayat Pembayaran
        Theme.RoundedPanel tagihanCard = new Theme.RoundedPanel(new BorderLayout(0, 10));
        tagihanCard.setBorder(new EmptyBorder(16, 16, 12, 16));

        JPanel tHead = new JPanel(new BorderLayout());
        tHead.setOpaque(false);
        JLabel lblT = new JLabel("Tagihan & Riwayat Pembayaran");
        lblT.setFont(Theme.FONT_SECTION_TITLE);
        lblT.setForeground(Theme.TEXT_PRIMARY);

        Theme.RoundedButton btnBayarHeader = Theme.createPrimaryButton("+ Bayar Tagihan");
        btnBayarHeader.setMargin(new Insets(7, 14, 7, 14));
        btnBayarHeader.addActionListener(e -> bayarTagihanPertamaBelumLunas());

        tHead.add(lblT, BorderLayout.WEST);
        tHead.add(btnBayarHeader, BorderLayout.EAST);
        tagihanCard.add(tHead, BorderLayout.NORTH);

        Theme.styleTable(tblTagihanDash);
        tblTagihanDash.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTagihanDash.getColumnModel().getColumn(4).setCellRenderer(new Theme.StatusPillRenderer());
        tblTagihanDash.getColumnModel().getColumn(5).setCellRenderer(new ActionCellRenderer());
        tblTagihanDash.getColumnModel().getColumn(5).setCellEditor(new ActionCellEditor());
        Theme.setColumnWidths(tblTagihanDash, true, 128, 110, 115, 160, 120, 92);

        tagihanCard.add(Theme.createBorderlessScrollPane(tblTagihanDash), BorderLayout.CENTER);

        JPanel tFooter = new JPanel(new BorderLayout());
        tFooter.setOpaque(false);
        tFooter.setBorder(new EmptyBorder(8, 6, 0, 6));
        lblFooterTabel.setFont(Theme.FONT_SMALL);
        lblFooterTabel.setForeground(Theme.TEXT_MUTED);
        tFooter.add(lblFooterTabel, BorderLayout.WEST);
        tagihanCard.add(tFooter, BorderLayout.SOUTH);

        bottomCols.add(tagihanCard, BorderLayout.CENTER);

        // Right Unified White Card: Notifikasi & Pengumuman + Keluhan Saya
        Theme.RoundedPanel rightCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        rightCard.setPreferredSize(new Dimension(345, 440));
        rightCard.setBorder(new EmptyBorder(16, 16, 16, 10));

        Theme.ScrollablePanel rightInner = new Theme.ScrollablePanel();
        rightInner.setLayout(new BoxLayout(rightInner, BoxLayout.Y_AXIS));
        rightInner.setBorder(new EmptyBorder(0, 0, 0, 8));

        // Section 1: Notifikasi & Pengumuman
        JPanel nHead = new JPanel(new BorderLayout());
        nHead.setOpaque(false);
        nHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        nHead.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblNotif = new JLabel("Notifikasi & Pengumuman");
        lblNotif.setFont(Theme.FONT_SECTION_TITLE);
        lblNotif.setForeground(Theme.TEXT_PRIMARY);
        JButton lnkNotif = createTextLink("Semua >", () -> navigateTo(CARD_KELUHAN));
        nHead.add(lblNotif, BorderLayout.WEST);
        nHead.add(lnkNotif, BorderLayout.EAST);

        panelNotifDash.setOpaque(false);
        panelNotifDash.setLayout(new BoxLayout(panelNotifDash, BoxLayout.Y_AXIS));
        panelNotifDash.setAlignmentX(LEFT_ALIGNMENT);

        JSeparator midSep = new JSeparator();
        midSep.setForeground(Theme.ROW_DIVIDER);
        midSep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        midSep.setAlignmentX(LEFT_ALIGNMENT);

        // Section 2: Keluhan Saya
        JPanel kHead = new JPanel(new BorderLayout());
        kHead.setOpaque(false);
        kHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        kHead.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblKel = new JLabel("Keluhan Saya");
        lblKel.setFont(Theme.FONT_SECTION_TITLE);
        lblKel.setForeground(Theme.TEXT_PRIMARY);
        Theme.RoundedButton btnAjukan = Theme.createPrimaryButton("+ Ajukan Keluhan");
        btnAjukan.setFont(Theme.FONT_TINY_BOLD);
        btnAjukan.setMargin(new Insets(6, 12, 6, 12));
        btnAjukan.addActionListener(e -> navigateTo(CARD_KELUHAN));
        kHead.add(lblKel, BorderLayout.WEST);
        kHead.add(btnAjukan, BorderLayout.EAST);

        panelKeluhanDash.setOpaque(false);
        panelKeluhanDash.setLayout(new BoxLayout(panelKeluhanDash, BoxLayout.Y_AXIS));
        panelKeluhanDash.setAlignmentX(LEFT_ALIGNMENT);

        rightInner.add(nHead);
        rightInner.add(Box.createVerticalStrut(12));
        rightInner.add(panelNotifDash);
        rightInner.add(Box.createVerticalStrut(14));
        rightInner.add(midSep);
        rightInner.add(Box.createVerticalStrut(14));
        rightInner.add(kHead);
        rightInner.add(Box.createVerticalStrut(12));
        rightInner.add(panelKeluhanDash);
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

    private void navigateTo(String cardKey) {
        cardLayout.show(mainContent, cardKey);
        for (Map.Entry<String, NavItemButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardKey));
        }
        refreshAll();
    }

    public void refreshAll() {
        refreshProfileHeader();
        refreshDashboardWidgets();
        refreshTagihanTable();
        if (cariPesanKamarPanel != null) cariPesanKamarPanel.refreshData();
        if (kontrakSayaPanel != null) kontrakSayaPanel.refreshData();
        if (tagihanPenyewaPanel != null) tagihanPenyewaPanel.refreshData();
        if (keluhanNotifPanel != null) keluhanNotifPanel.refreshData();
        if (pengaturanAkunPanel != null) pengaturanAkunPanel.refreshData();
    }

    private void refreshProfileHeader() {
        lblNamaProfil.setText(penyewa.getNama());
        Kontrak aktif = pemesananManager.getKontrakAktifByPenyewa(penyewa);
        if (aktif != null && aktif.getKamar() != null) {
            lblSubProfil.setText("Penyewa • Kamar " + aktif.getKamar().getNomorKamar());
        } else {
            lblSubProfil.setText("Penyewa • Belum Ada Kamar");
        }
    }

    private void refreshDashboardWidgets() {
        // KPI 1: Tagihan Bulan Ini (Ocean Teal)
        ArrayList<Tagihan> belum = pembayaranManager.getTagihanBelumLunasByPenyewa(penyewa);
        if (!belum.isEmpty()) {
            Tagihan utama = belum.get(0);
            double totalBelum = 0;
            for (Tagihan t : belum) totalBelum += t.getTotal();
            kpiTagihan.update(
                    Theme.formatRupiah(totalBelum),
                    "Jatuh tempo " + Theme.formatTanggal(utama.getJatuhTempo()),
                    utama.isTerlambat() ? "Terlambat" : "Belum Lunas",
                    utama.isTerlambat() ? "TERLAMBAT" : "BELUM LUNAS"
            );
        } else {
            kpiTagihan.update("Rp 0", "Tidak ada tagihan tertunda", "Lunas", "LUNAS");
        }

        // KPI 2 & 3: Kamar Saya & Sisa Masa Sewa
        Kontrak aktif = pemesananManager.getKontrakAktifByPenyewa(penyewa);
        if (aktif != null && aktif.getKamar() != null) {
            kpiKamar.update(
                    "Kamar " + aktif.getKamar().getNomorKamar(),
                    "Kamar " + aktif.getKamar().getTipe() + " • Lt. " + aktif.getKamar().getLantai(),
                    "Kontrak Aktif", "KONTRAK AKTIF"
            );
            long sisa = Math.max(0, aktif.getSisaHari());
            kpiSisaSewa.update(
                    sisa + " Hari",
                    "Berakhir " + Theme.formatTanggal(aktif.getTanggalSelesai()),
                    sisa <= 30 ? "Hampir Habis" : "Bisa Diperpanjang",
                    sisa <= 30 ? "HAMPIR HABIS" : "BISA DIPERPANJANG"
            );
        } else {
            kpiKamar.update("Belum Ada", "Silakan cari & pesan kamar", "Nonaktif", "NONAKTIF");
            kpiSisaSewa.update("-", "Belum ada kontrak aktif", "Menunggu", "MENUNGGU");
        }

        // KPI 4: Keluhan Aktif
        ArrayList<Keluhan> kelSaya = keluhanManager.getByPenyewa(penyewa);
        Keluhan aktifPertama = null;
        int kelAktif = 0;
        for (Keluhan k : kelSaya) {
            if (k.getStatus() != StatusKeluhan.SELESAI) {
                kelAktif++;
                if (aktifPertama == null) aktifPertama = k;
            }
        }
        if (aktifPertama != null) {
            String ringkas = aktifPertama.getDeskripsi().length() > 26
                    ? aktifPertama.getDeskripsi().substring(0, 26) + "..."
                    : aktifPertama.getDeskripsi();
            String labelStatus = aktifPertama.getStatus() == StatusKeluhan.DIPROSES ? "Diproses" : "Menunggu";
            kpiKeluhan.update(kelAktif + " Keluhan", ringkas, labelStatus, aktifPertama.getStatus().name());
        } else {
            kpiKeluhan.update("0 Keluhan", "Semua fasilitas berjalan baik", "Aman", "AMAN");
        }

        // Badge notifikasi sidebar & lonceng anti-geser
        int unread = penyewa.getNotifBelumDibaca();
        badgeNotifSidebar.setText(String.valueOf(unread));
        badgeNotifSidebar.setVisible(unread > 0);
        if (topBar != null) {
            topBar.setBellCount(unread);
        }

        // Notifikasi terbaru
        panelNotifDash.removeAll();
        ArrayList<Notifikasi> notifs = penyewa.getDaftarNotifikasi();
        if (notifs.isEmpty()) {
            JLabel empty = new JLabel("Belum ada notifikasi baru.");
            empty.setFont(Theme.FONT_SMALL);
            empty.setForeground(Theme.TEXT_MUTED);
            panelNotifDash.add(empty);
        } else {
            int limit = Math.min(3, notifs.size());
            for (int i = 0; i < limit; i++) {
                Notifikasi n = notifs.get(i);
                Theme.RoundedPanel item = new Theme.RoundedPanel(12, Theme.SUBTLE_BG, Theme.ROW_DIVIDER);
                item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
                item.setBorder(new EmptyBorder(10, 12, 10, 12));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
                item.setAlignmentX(LEFT_ALIGNMENT);

                JLabel l1 = new JLabel(n.getJudul());
                l1.setFont(Theme.FONT_SMALL_BOLD);
                l1.setForeground(Theme.TEXT_PRIMARY);
                l1.setAlignmentX(LEFT_ALIGNMENT);

                String pesan = n.getPesan().length() > 48 ? n.getPesan().substring(0, 48) + "..." : n.getPesan();
                JLabel l2 = new JLabel(pesan);
                l2.setFont(Theme.FONT_TINY);
                l2.setForeground(Theme.TEXT_MUTED);
                l2.setAlignmentX(LEFT_ALIGNMENT);

                item.add(l1);
                item.add(Box.createVerticalStrut(3));
                item.add(l2);
                panelNotifDash.add(item);
                if (i < limit - 1) panelNotifDash.add(Box.createVerticalStrut(8));
            }
        }
        panelNotifDash.revalidate();
        panelNotifDash.repaint();

        // Keluhan Saya terbaru
        panelKeluhanDash.removeAll();
        if (kelSaya.isEmpty()) {
            JLabel empty = new JLabel("Belum ada keluhan yang diajukan.");
            empty.setFont(Theme.FONT_SMALL);
            empty.setForeground(Theme.TEXT_MUTED);
            panelKeluhanDash.add(empty);
        } else {
            String nomorKamar = (aktif != null && aktif.getKamar() != null)
                    ? "Kamar " + aktif.getKamar().getNomorKamar() + " - " : "";
            int limit = Math.min(3, kelSaya.size());
            for (int i = 0; i < limit; i++) {
                Keluhan k = kelSaya.get(i);
                Theme.RoundedPanel item = new Theme.RoundedPanel(12, Theme.SUBTLE_BG, Theme.ROW_DIVIDER);
                item.setLayout(new BorderLayout(8, 0));
                item.setBorder(new EmptyBorder(10, 12, 10, 12));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
                item.setAlignmentX(LEFT_ALIGNMENT);

                String ringkas = k.getDeskripsi().length() > 20
                        ? k.getDeskripsi().substring(0, 20) + "..." : k.getDeskripsi();
                JLabel lbl = new JLabel(nomorKamar + ringkas);
                lbl.setFont(Theme.FONT_SMALL_BOLD);
                lbl.setForeground(Theme.TEXT_PRIMARY);

                item.add(lbl, BorderLayout.CENTER);
                item.add(new Theme.StatusBadge(k.getStatus().name()), BorderLayout.EAST);
                panelKeluhanDash.add(item);
                if (i < limit - 1) panelKeluhanDash.add(Box.createVerticalStrut(8));
            }
        }
        panelKeluhanDash.revalidate();
        panelKeluhanDash.repaint();
    }

    private void refreshTagihanTable() {
        if (tblTagihanDash.isEditing()) {
            tblTagihanDash.getCellEditor().stopCellEditing();
        }
        displayedTagihan.clear();
        modelTagihanDash.setRowCount(0);

        String keyword = topBar == null ? "" : topBar.getSearchField().getText().trim().toLowerCase();
        ArrayList<Tagihan> semua = pembayaranManager.getTagihanByPenyewa(penyewa);
        for (Tagihan t : semua) {
            String periodeLabel = Theme.formatPeriode(t.getPeriode());
            String metode = t.getMetodeBayar() != null ? t.getMetodeBayar().getNamaMetode() : "-";
            if (!keyword.isEmpty()
                    && !periodeLabel.toLowerCase().contains(keyword)
                    && !t.getPeriode().toLowerCase().contains(keyword)
                    && !metode.toLowerCase().contains(keyword)
                    && !t.getStatusText().toLowerCase().contains(keyword)) {
                continue;
            }
            displayedTagihan.add(t);
            modelTagihanDash.addRow(new Object[]{
                periodeLabel,
                Theme.formatTanggal(t.getJatuhTempo()),
                Theme.formatRupiah(t.getTotal()),
                metode,
                t.getStatusText(),
                t.isLunas() ? "Struk" : "Bayar"
            });
        }

        int n = displayedTagihan.size();
        lblFooterTabel.setText(n == 0 ? "Belum ada data tagihan" : "Menampilkan 1-" + n + " dari " + n + " tagihan");
    }

    private void bayarTagihanPertamaBelumLunas() {
        ArrayList<Tagihan> belum = pembayaranManager.getTagihanBelumLunasByPenyewa(penyewa);
        if (belum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua tagihan Anda sudah LUNAS!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        bukaAksiTagihan(belum.get(0));
    }

    private void bukaAksiTagihan(Tagihan t) {
        if (t == null) return;
        if (t.isLunas()) {
            new StrukDialog((Frame) this, t).setVisible(true);
        } else {
            BayarTagihanDialog dlg = new BayarTagihanDialog((Frame) this, pembayaranManager, t);
            dlg.setVisible(true);
            if (dlg.isPaid()) {
                refreshAll();
            }
        }
    }

    private void prosesLogout() {
        int ok = JOptionPane.showConfirmDialog(this, "Keluar dari akun Penyewa?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            if (onLogout != null) onLogout.run();
        }
    }

    // ===== INLINE ACTION BUTTON (BAYAR / STRUK) DI TABEL =====
    private class ActionCellRenderer implements TableCellRenderer {
        private final JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        private final Theme.RoundedButton btnBayar = Theme.createPrimaryButton("Bayar");
        private final Theme.RoundedButton btnStruk = Theme.createSecondaryButton("Struk");

        ActionCellRenderer() {
            wrap.setOpaque(true);
            btnBayar.setFont(Theme.FONT_TINY_BOLD);
            btnBayar.setMargin(new Insets(5, 14, 5, 14));
            btnBayar.setRadius(8);
            btnStruk.setFont(Theme.FONT_TINY_BOLD);
            btnStruk.setMargin(new Insets(5, 14, 5, 14));
            btnStruk.setRadius(8);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            wrap.removeAll();
            wrap.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            wrap.add("Bayar".equals(value) ? btnBayar : btnStruk);
            return wrap;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        private final Theme.RoundedButton btn = Theme.createPrimaryButton("Bayar");
        private int currentRow = -1;

        ActionCellEditor() {
            wrap.setOpaque(true);
            btn.setFont(Theme.FONT_TINY_BOLD);
            btn.setMargin(new Insets(5, 14, 5, 14));
            btn.setRadius(8);
            btn.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                if (r >= 0 && r < displayedTagihan.size()) {
                    bukaAksiTagihan(displayedTagihan.get(r));
                }
            });
            wrap.add(btn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.currentRow = row;
            boolean isBayar = "Bayar".equals(value);
            btn.setText(isBayar ? "Bayar" : "Struk");
            if (isBayar) {
                btn.setColors(Theme.ACCENT_BTN, Theme.ACCENT_BTN_HOVER, Color.WHITE, null);
            } else {
                btn.setColors(Color.WHITE, Theme.SUBTLE_BG, Theme.TEXT_PRIMARY, Theme.BORDER_COLOR);
            }
            wrap.setBackground(table.getSelectionBackground());
            return wrap;
        }

        @Override
        public Object getCellEditorValue() {
            return btn.getText();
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
