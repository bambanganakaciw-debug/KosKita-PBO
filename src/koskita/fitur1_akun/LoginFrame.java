package koskita.fitur1_akun;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import koskita.core.Theme;

/**
 * Halaman Login Split-Screen (45% Kiri Dark Slate / 55% Kanan Terang) untuk
 * autentikasi Pemilik dan Penyewa KosKita dengan ikon mata menyatu di dalam
 * field password.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public class LoginFrame extends JFrame {

    // Palet khusus Login (terpisah dari tema Ocean Teal pada Dashboard)
    private static final Color LOGIN_DARK = new Color(0x1D, 0x24, 0x30);         // #1D2430
    private static final Color LOGIN_DARK_HOVER = new Color(0x2A, 0x34, 0x44);   // #2A3444
    private static final Color LOGIN_CARD_DARK = new Color(0x26, 0x2F, 0x3D);    // #262F3D
    private static final Color LOGIN_BORDER_DARK = new Color(0x34, 0x40, 0x52);  // #344052
    private static final Color LOGIN_CANVAS = new Color(0xF4, 0xF6, 0xF9);       // #F4F6F9
    private static final Color LOGIN_INPUT_BORDER = new Color(0xCB, 0xD5, 0xE1); // #CBD5E1
    private static final Color LOGIN_LINK_BLUE = new Color(0x25, 0x63, 0xEB);    // #2563EB
    private static final Color LOGIN_TEXT_LIGHT = new Color(0x94, 0xA3, 0xB8);   // #94A3B8

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private String selectedRole = "PEMILIK";
    private Theme.RoundedButton btnRolePemilik;
    private Theme.RoundedButton btnRolePenyewa;
    private JLabel lblRoleHint;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkIngatSaya;
    private JButton btnTogglePass;
    private boolean passwordVisible = false;
    private char defaultEchoChar;

    public LoginFrame(AuthService authService, Consumer<User> onLoginSuccess) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        initUI();
    }

    private void initUI() {
        setTitle("KosKita - Aplikasi Manajemen Kos (Login) | Kelompok 7 - Telkom University");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // 45% Panel Kiri Dark Slate (#1D2430)
        gbc.gridx = 0;
        gbc.weightx = 0.45;
        root.add(buildLeftPanel(), gbc);

        // 55% Panel Kanan (#F4F6F9)
        gbc.gridx = 1;
        gbc.weightx = 0.55;
        root.add(buildRightPanel(), gbc);

        setContentPane(root);
        updateRoleButtons();
    }

    private JPanel buildLeftPanel() {
        JPanel left = new JPanel(new BorderLayout(0, 16));
        left.setBackground(LOGIN_DARK);
        left.setBorder(new EmptyBorder(30, 32, 22, 32));
        left.setPreferredSize(new Dimension(520, 700));

        // Top: Logo arsitektur putih di kotak rounded gelap + teks KosKita
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setOpaque(false);

        JComponent logoBox = new LoginLogoBox(48);
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("KosKita");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("Manajemen Kos Berbasis Desktop");
        lblTag.setFont(Theme.FONT_SMALL);
        lblTag.setForeground(LOGIN_TEXT_LIGHT);

        brandText.add(lblBrand);
        brandText.add(lblTag);
        brandRow.add(logoBox);
        brandRow.add(brandText);
        left.add(brandRow, BorderLayout.NORTH);

        // Center: Foto gedung besar + judul + subjudul + 4 pill fitur ber-ikon
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        Theme.ImagePanel imgGedung = new Theme.ImagePanel(
                "assets/gedung_kos.jpg", 12, "KosKita Residence", LOGIN_CARD_DARK
        );
        imgGedung.setPreferredSize(new Dimension(450, 315));
        imgGedung.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        imgGedung.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHero = new JLabel("Kelola Kos Lebih Praktis & Teratur");
        lblHero.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHero.setForeground(Color.WHITE);
        lblHero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("Solusi manajemen kamar, tagihan, dan keluhan dalam satu aplikasi");
        lblDesc.setFont(Theme.FONT_SMALL);
        lblDesc.setForeground(LOGIN_TEXT_LIGHT);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pillGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        pillGrid.setOpaque(false);
        pillGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        pillGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        pillGrid.add(createFeaturePill("Manajemen Kamar", "bed"));
        pillGrid.add(createFeaturePill("Pemesanan & Kontrak", "calendar"));
        pillGrid.add(createFeaturePill("Tagihan & Pembayaran", "doc"));
        pillGrid.add(createFeaturePill("Keluhan & Notifikasi", "bell"));

        center.add(Box.createVerticalStrut(4));
        center.add(imgGedung);
        center.add(Box.createVerticalStrut(20));
        center.add(lblHero);
        center.add(Box.createVerticalStrut(6));
        center.add(lblDesc);
        center.add(Box.createVerticalStrut(16));
        center.add(pillGrid);
        center.add(Box.createVerticalGlue());

        left.add(center, BorderLayout.CENTER);

        // Footer
        JLabel lblFooter = new JLabel("Tugas Besar PBO 2026 • Kelompok 7 • Telkom University");
        lblFooter.setFont(Theme.FONT_TINY);
        lblFooter.setForeground(new Color(0x64, 0x74, 0x8B));
        left.add(lblFooter, BorderLayout.SOUTH);

        return left;
    }

    private JPanel createFeaturePill(String text, String iconType) {
        Theme.RoundedPanel pill = new Theme.RoundedPanel(20, LOGIN_CARD_DARK, LOGIN_BORDER_DARK);
        pill.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pill.setBorder(new EmptyBorder(0, 6, 0, 8));

        JLabel ico = new JLabel(createFeatureIcon(iconType, new Color(0xCB, 0xD5, 0xE1)));
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(new Color(0xE2, 0xE8, 0xF0));

        pill.add(ico);
        pill.add(lbl);
        return pill;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(LOGIN_CANVAS);

        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Color.WHITE, Theme.BORDER_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(42, 34, 34, 34));
        card.setPreferredSize(new Dimension(430, 520));

        // Centered Title & Subtitle
        JLabel lblTitle = new JLabel("Selamat Datang Kembali", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Theme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Silakan masuk untuk mengelola atau mengakses kos Anda", SwingConstants.CENTER);
        lblSub.setFont(Theme.FONT_SMALL);
        lblSub.setForeground(Theme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Role Toggle Pill (Pemilik / Penyewa) dengan ikon
        Theme.RoundedPanel roleWrap = new Theme.RoundedPanel(10, new Color(0xF1, 0xF5, 0xF9), Theme.BORDER_COLOR);
        roleWrap.setLayout(new GridLayout(1, 2, 4, 0));
        roleWrap.setBorder(new EmptyBorder(4, 4, 4, 4));
        roleWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        roleWrap.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnRolePemilik = new Theme.RoundedButton("Pemilik", LOGIN_DARK, LOGIN_DARK_HOVER, Color.WHITE, null);
        btnRolePemilik.setFont(Theme.FONT_SMALL_BOLD);
        btnRolePemilik.setRadius(8);
        btnRolePemilik.setIconTextGap(8);
        btnRolePemilik.addActionListener(e -> {
            selectedRole = "PEMILIK";
            updateRoleButtons();
        });

        btnRolePenyewa = new Theme.RoundedButton("Penyewa", new Color(0xF1, 0xF5, 0xF9), Theme.BORDER_COLOR, Theme.TEXT_MUTED, null);
        btnRolePenyewa.setFont(Theme.FONT_SMALL_BOLD);
        btnRolePenyewa.setRadius(8);
        btnRolePenyewa.setIconTextGap(8);
        btnRolePenyewa.addActionListener(e -> {
            selectedRole = "PENYEWA";
            updateRoleButtons();
        });

        roleWrap.add(btnRolePemilik);
        roleWrap.add(btnRolePenyewa);

        // Centered Dynamic Role Hint
        lblRoleHint = new JLabel("Masuk sebagai Pemilik Kos", SwingConstants.CENTER);
        lblRoleHint.setFont(Theme.FONT_SMALL);
        lblRoleHint.setForeground(Theme.TEXT_PRIMARY);
        lblRoleHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form Wrapper (left aligned inside centered card)
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        // Username field dengan ikon user DI DALAM kotak
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(Theme.FONT_SMALL_BOLD);
        lblUser.setForeground(Theme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        Theme.RoundedPanel userBox = createInputBox();
        JLabel icoUser = new JLabel(createInputIcon("user", LOGIN_TEXT_LIGHT));
        icoUser.setBorder(new EmptyBorder(0, 12, 0, 8));
        txtUsername = new JTextField();
        txtUsername.setFont(Theme.FONT_BODY);
        txtUsername.setBorder(new EmptyBorder(0, 0, 0, 10));
        txtUsername.setOpaque(false);
        txtUsername.putClientProperty("JTextField.placeholderText", "Masukkan username Anda");
        txtUsername.addActionListener(e -> prosesLogin());
        attachFocusHighlight(txtUsername, userBox);
        userBox.add(icoUser, BorderLayout.WEST);
        userBox.add(txtUsername, BorderLayout.CENTER);

        // Password field dengan ikon gembok di kiri + ikon mata MENYATU DI DALAM di kanan
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(Theme.FONT_SMALL_BOLD);
        lblPass.setForeground(Theme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        Theme.RoundedPanel passBox = createInputBox();
        JLabel icoLock = new JLabel(createInputIcon("lock", LOGIN_TEXT_LIGHT));
        icoLock.setBorder(new EmptyBorder(0, 12, 0, 8));

        txtPassword = new JPasswordField();
        txtPassword.setFont(Theme.FONT_BODY);
        txtPassword.setBorder(null);
        txtPassword.setOpaque(false);
        txtPassword.putClientProperty("JTextField.placeholderText", "Masukkan password Anda");
        defaultEchoChar = txtPassword.getEchoChar();
        txtPassword.addActionListener(e -> prosesLogin());
        attachFocusHighlight(txtPassword, passBox);

        btnTogglePass = new JButton(createEyeIcon(false));
        btnTogglePass.setToolTipText("Tampilkan password");
        btnTogglePass.setBorder(new EmptyBorder(0, 8, 0, 12));
        btnTogglePass.setBorderPainted(false);
        btnTogglePass.setContentAreaFilled(false);
        btnTogglePass.setFocusPainted(false);
        btnTogglePass.setOpaque(false);
        btnTogglePass.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTogglePass.addActionListener(e -> togglePassword());

        passBox.add(icoLock, BorderLayout.WEST);
        passBox.add(txtPassword, BorderLayout.CENTER);
        passBox.add(btnTogglePass, BorderLayout.EAST);

        // Baris Ingat Saya & Lupa Password?
        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        optionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        chkIngatSaya = new JCheckBox("Ingat Saya", true);
        chkIngatSaya.setOpaque(false);
        chkIngatSaya.setFont(Theme.FONT_SMALL);
        chkIngatSaya.setForeground(Theme.TEXT_PRIMARY);
        chkIngatSaya.setFocusPainted(false);

        JButton btnLupa = new JButton("Lupa Password?");
        btnLupa.setFont(Theme.FONT_SMALL_BOLD);
        btnLupa.setForeground(LOGIN_LINK_BLUE);
        btnLupa.setBorderPainted(false);
        btnLupa.setContentAreaFilled(false);
        btnLupa.setFocusPainted(false);
        btnLupa.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLupa.setMargin(new Insets(0, 0, 0, 0));
        btnLupa.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Akun demo bawaan:\n• Pemilik : pemilik / 123\n• Penyewa : rafif / 123\n\n"
                + "Untuk mengganti password, silakan login lalu buka menu Pengaturan.",
                "Bantuan Akun KosKita", JOptionPane.INFORMATION_MESSAGE));

        optionsRow.add(chkIngatSaya, BorderLayout.WEST);
        optionsRow.add(btnLupa, BorderLayout.EAST);

        // Tombol Masuk Dark Slate (#1D2430) sesuai mockup
        Theme.RoundedButton btnMasuk = new Theme.RoundedButton("Masuk", LOGIN_DARK, LOGIN_DARK_HOVER, Color.WHITE, null);
        btnMasuk.setRadius(10);
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnMasuk.setPreferredSize(new Dimension(360, 44));
        btnMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMasuk.addActionListener(e -> prosesLogin());

        formPanel.add(lblUser);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(userBox);
        formPanel.add(Box.createVerticalStrut(14));
        formPanel.add(lblPass);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(passBox);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(optionsRow);
        formPanel.add(Box.createVerticalStrut(18));
        formPanel.add(btnMasuk);

        // Link Daftar sebagai Penyewa
        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regRow.setOpaque(false);
        regRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        regRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblBelum = new JLabel("Belum punya akun?");
        lblBelum.setFont(Theme.FONT_SMALL);
        lblBelum.setForeground(Theme.TEXT_MUTED);

        JButton btnDaftar = new JButton("Daftar sebagai Penyewa");
        btnDaftar.setFont(Theme.FONT_SMALL_BOLD);
        btnDaftar.setForeground(LOGIN_LINK_BLUE);
        btnDaftar.setBorderPainted(false);
        btnDaftar.setContentAreaFilled(false);
        btnDaftar.setFocusPainted(false);
        btnDaftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDaftar.setMargin(new Insets(0, 2, 0, 2));
        btnDaftar.addActionListener(e -> bukaRegister());

        regRow.add(lblBelum);
        regRow.add(btnDaftar);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(22));
        card.add(roleWrap);
        card.add(Box.createVerticalStrut(14));
        card.add(lblRoleHint);
        card.add(Box.createVerticalStrut(18));
        card.add(formPanel);
        card.add(Box.createVerticalStrut(14));
        card.add(regRow);

        right.add(card);
        return right;
    }

    private Theme.RoundedPanel createInputBox() {
        Theme.RoundedPanel box = new Theme.RoundedPanel(10, Color.WHITE, LOGIN_INPUT_BORDER);
        box.setLayout(new BorderLayout());
        box.setPreferredSize(new Dimension(360, 42));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        return box;
    }

    private void attachFocusHighlight(JComponent field, Theme.RoundedPanel box) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                box.setBorderColor(LOGIN_DARK);
            }

            @Override
            public void focusLost(FocusEvent e) {
                box.setBorderColor(LOGIN_INPUT_BORDER);
            }
        });
    }

    private void updateRoleButtons() {
        Color inactiveBg = new Color(0xF1, 0xF5, 0xF9);
        if ("PEMILIK".equals(selectedRole)) {
            btnRolePemilik.setColors(LOGIN_DARK, LOGIN_DARK_HOVER, Color.WHITE, null);
            btnRolePemilik.setIcon(Theme.createNavIcon("home", Color.WHITE));
            btnRolePenyewa.setColors(inactiveBg, Theme.BORDER_COLOR, Theme.TEXT_MUTED, null);
            btnRolePenyewa.setIcon(createInputIcon("user", Theme.TEXT_MUTED));
            lblRoleHint.setText("Masuk sebagai Pemilik Kos");
        } else {
            btnRolePenyewa.setColors(LOGIN_DARK, LOGIN_DARK_HOVER, Color.WHITE, null);
            btnRolePenyewa.setIcon(createInputIcon("user", Color.WHITE));
            btnRolePemilik.setColors(inactiveBg, Theme.BORDER_COLOR, Theme.TEXT_MUTED, null);
            btnRolePemilik.setIcon(Theme.createNavIcon("home", Theme.TEXT_MUTED));
            lblRoleHint.setText("Masuk sebagai Penyewa Kos");
        }
    }

    private void togglePassword() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            txtPassword.setEchoChar((char) 0);
            btnTogglePass.setIcon(createEyeIcon(true));
            btnTogglePass.setToolTipText("Sembunyikan password");
        } else {
            txtPassword.setEchoChar(defaultEchoChar);
            btnTogglePass.setIcon(createEyeIcon(false));
            btnTogglePass.setToolTipText("Tampilkan password");
        }
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan password wajib diisi.",
                    "Login Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = authService.login(username, password, selectedRole);
        if (user == null) {
            User anyUser = authService.cariUser(username);
            if (anyUser != null && anyUser.cekPassword(password)) {
                JOptionPane.showMessageDialog(this,
                        "Akun \"" + username + "\" terdaftar sebagai " + anyUser.getRole()
                        + ".\nSilakan ubah pilihan peran di atas.",
                        "Peran Tidak Sesuai", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Username atau password salah. Silakan periksa kembali.",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        dispose();
        if (onLoginSuccess != null) {
            onLoginSuccess.accept(user);
        }
    }

    private void bukaRegister() {
        RegisterDialog dialog = new RegisterDialog(this, authService);
        dialog.setVisible(true);
        if (dialog.getRegisteredPenyewa() != null) {
            selectedRole = "PENYEWA";
            updateRoleButtons();
            txtUsername.setText(dialog.getRegisteredPenyewa().getUsername());
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }

    // ===== IKON VEKTOR KHUSUS LOGIN =====
    private static class LoginLogoBox extends JComponent {
        private final int size;

        LoginLogoBox(int size) {
            this.size = size;
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float arc = size * 0.25f;
            g2.setColor(LOGIN_CARD_DARK);
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, size - 1f, size - 1f, arc, arc));
            g2.setColor(LOGIN_BORDER_DARK);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, size - 1f, size - 1f, arc, arc));

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float baseY = size * 0.78f;
            GeneralPath p = new GeneralPath();
            p.moveTo(size * 0.24f, baseY);
            p.lineTo(size * 0.24f, size * 0.34f);
            p.lineTo(size * 0.54f, size * 0.24f);
            p.lineTo(size * 0.54f, baseY);
            g2.draw(p);
            GeneralPath p2 = new GeneralPath();
            p2.moveTo(size * 0.54f, size * 0.42f);
            p2.lineTo(size * 0.76f, size * 0.42f);
            p2.lineTo(size * 0.76f, baseY);
            g2.draw(p2);
            g2.draw(new Line2D.Float(size * 0.18f, baseY, size * 0.82f, baseY));
            g2.fill(new RoundRectangle2D.Float(size * 0.33f, size * 0.42f, 4, 4, 1, 1));
            g2.fill(new RoundRectangle2D.Float(size * 0.43f, size * 0.42f, 4, 4, 1, 1));
            g2.fill(new RoundRectangle2D.Float(size * 0.33f, size * 0.56f, 4, 4, 1, 1));
            g2.fill(new RoundRectangle2D.Float(size * 0.43f, size * 0.56f, 4, 4, 1, 1));
            g2.fill(new RoundRectangle2D.Float(size * 0.62f, size * 0.56f, 4, 4, 1, 1));
            g2.dispose();
        }
    }

    private Icon createInputIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if ("user".equals(type)) {
                    g2.draw(new Ellipse2D.Float(5, 2, 6, 6));
                    g2.draw(new QuadCurve2D.Float(2.5f, 14, 8, 9.5f, 13.5f, 14));
                } else {
                    g2.draw(new RoundRectangle2D.Float(3, 7, 10, 7, 2, 2));
                    g2.draw(new QuadCurve2D.Float(5, 7, 5, 2, 8, 2));
                    g2.draw(new QuadCurve2D.Float(8, 2, 11, 2, 11, 7));
                }
                g2.dispose();
            }

            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    private Icon createFeatureIcon(String type, Color color) {
        if (!"bed".equals(type)) {
            return Theme.createNavIcon(type, color);
        }
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Float(2, 5, 2, 13));
                g2.draw(new Line2D.Float(2, 10, 14, 10));
                g2.draw(new Line2D.Float(14, 7.5f, 14, 13));
                g2.draw(new RoundRectangle2D.Float(4, 6.5f, 3.5f, 2.5f, 1.5f, 1.5f));
                g2.draw(new RoundRectangle2D.Float(8.5f, 7f, 5.5f, 3f, 1.5f, 1.5f));
                g2.dispose();
            }

            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    private Icon createEyeIcon(boolean passwordShown) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(Theme.TEXT_MUTED);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.draw(new QuadCurve2D.Float(1.5f, 9f, 9f, 2f, 16.5f, 9f));
                g2.draw(new QuadCurve2D.Float(1.5f, 9f, 9f, 16f, 16.5f, 9f));
                g2.draw(new Ellipse2D.Float(6.5f, 6.5f, 5f, 5f));

                if (passwordShown) {
                    g2.draw(new Line2D.Float(3, 15, 15, 3));
                }
                g2.dispose();
            }

            @Override public int getIconWidth() { return 18; }
            @Override public int getIconHeight() { return 18; }
        };
    }
}
