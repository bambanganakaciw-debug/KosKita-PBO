package koskita.fitur1_akun;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import koskita.core.Theme;

/**
 * Panel pengaturan akun untuk memperbarui profil dasar dan mengganti password
 * bagi Pemilik maupun Penyewa.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public class PengaturanAkunPanel extends JPanel {

    private final AuthService authService;
    private final User user;
    private final Runnable onProfileUpdated;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtPassLama = new JPasswordField();
    private final JPasswordField txtPassBaru = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();

    public PengaturanAkunPanel(AuthService authService, User user, Runnable onProfileUpdated) {
        this.authService = authService;
        this.user = user;
        this.onProfileUpdated = onProfileUpdated;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(Theme.createPageHeader(
                "Pengaturan Akun",
                "Kelola informasi profil dan keamanan kata sandi akun Anda.",
                null
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 20, 0));
        content.setOpaque(false);

        content.add(buildProfilCard());
        content.add(buildPasswordCard());

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(content, BorderLayout.NORTH);
        add(topWrap, BorderLayout.CENTER);
    }

    private JPanel buildProfilCard() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Informasi Profil");
        lblTitle.setFont(Theme.FONT_SECTION_TITLE);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);
        JLabel lblSub = new JLabel("Username: @" + user.getUsername() + "  •  Role: " + user.getRole());
        lblSub.setFont(Theme.FONT_SMALL);
        lblSub.setForeground(Theme.TEXT_MUTED);
        header.add(lblTitle);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        addField(form, gbc, 0, "Nama Lengkap", txtNama);
        addField(form, gbc, 2, "Nomor HP / WhatsApp", txtNoHp);
        addField(form, gbc, 4, "Email", txtEmail);

        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        Theme.RoundedButton btnSimpan = Theme.createPrimaryButton("Simpan Profil");
        btnSimpan.addActionListener(e -> simpanProfil());
        actions.add(btnSimpan);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildPasswordCard() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Ganti Password");
        lblTitle.setFont(Theme.FONT_SECTION_TITLE);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);
        JLabel lblSub = new JLabel("Gunakan kata sandi yang kuat untuk menjaga keamanan akun.");
        lblSub.setFont(Theme.FONT_SMALL);
        lblSub.setForeground(Theme.TEXT_MUTED);
        header.add(lblTitle);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        addField(form, gbc, 0, "Password Saat Ini", txtPassLama);
        addField(form, gbc, 2, "Password Baru", txtPassBaru);
        addField(form, gbc, 4, "Konfirmasi Password Baru", txtKonfirmasi);

        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        Theme.RoundedButton btnGanti = Theme.createPrimaryButton("Perbarui Password");
        btnGanti.addActionListener(e -> prosesGantiPassword());
        actions.add(btnGanti);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void addField(JPanel form, GridBagConstraints gbc, int startRow, String labelText, javax.swing.JComponent comp) {
        Theme.styleInput(comp);
        comp.setPreferredSize(new Dimension(280, 36));

        gbc.gridy = startRow;
        gbc.insets = new Insets(6, 0, 2, 0);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        form.add(lbl, gbc);

        gbc.gridy = startRow + 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(comp, gbc);
    }

    public void refreshData() {
        txtNama.setText(user.getNama());
        txtNoHp.setText(user.getNoHp());
        txtEmail.setText(user.getEmail());
    }

    private void simpanProfil() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String email = txtEmail.getText().trim();
        if (nama.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan No. HP tidak boleh kosong.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        user.setNama(nama);
        user.setNoHp(noHp);
        user.setEmail(email);
        authService.simpanData();
        if (onProfileUpdated != null) {
            onProfileUpdated.run();
        }
        JOptionPane.showMessageDialog(this, "Profil akun berhasil diperbarui.",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void prosesGantiPassword() {
        String lama = new String(txtPassLama.getPassword());
        String baru = new String(txtPassBaru.getPassword());
        String konf = new String(txtKonfirmasi.getPassword());

        if (lama.isEmpty() || baru.isEmpty() || konf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom password harus diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (baru.length() < 3) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 3 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!baru.equals(konf)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password baru tidak sesuai.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!user.gantiPassword(lama, baru)) {
            JOptionPane.showMessageDialog(this, "Password saat ini salah.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        authService.simpanData();
        txtPassLama.setText("");
        txtPassBaru.setText("");
        txtKonfirmasi.setText("");
        JOptionPane.showMessageDialog(this, "Password berhasil diperbarui dan tersimpan.",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
}
