package koskita.fitur1_akun;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import koskita.core.Theme;

/**
 * Dialog pendaftaran akun penyewa baru pada aplikasi KosKita.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public class RegisterDialog extends JDialog {

    private final AuthService authService;
    private final JTextField txtNama = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtNoKtp = new JTextField();
    private final JTextField txtPekerjaan = new JTextField();

    private Penyewa registeredPenyewa;

    public RegisterDialog(Frame owner, AuthService authService) {
        super(owner, "Daftar Akun Penyewa Baru", true);
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setSize(480, 560);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.CANVAS_BG);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Daftar sebagai Penyewa");
        title.setFont(Theme.FONT_PAGE_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Lengkapi data diri untuk mencari dan memesan kamar kos.");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        // Form card
        Theme.RoundedPanel card = new Theme.RoundedPanel(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(card, gbc, 0, "Nama Lengkap *", txtNama);
        addRow(card, gbc, 1, "Username *", txtUsername);
        addRow(card, gbc, 2, "Password *", txtPassword);
        addRow(card, gbc, 3, "Konfirmasi Password *", txtKonfirmasi);
        addRow(card, gbc, 4, "No. HP / WhatsApp *", txtNoHp);
        addRow(card, gbc, 5, "Email", txtEmail);
        addRow(card, gbc, 6, "No. KTP", txtNoKtp);
        addRow(card, gbc, 7, "Pekerjaan / Mahasiswa", txtPekerjaan);

        root.add(card, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        Theme.RoundedButton btnBatal = Theme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dispose());

        Theme.RoundedButton btnDaftar = Theme.createPrimaryButton("Daftar Sekarang");
        btnDaftar.addActionListener(e -> prosesDaftar());

        footer.add(btnBatal);
        footer.add(btnDaftar);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, javax.swing.JComponent field) {
        Theme.styleInput(field);
        field.setPreferredSize(new Dimension(240, 34));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.38;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        panel.add(field, gbc);
    }

    private void prosesDaftar() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());
        String noHp = txtNoHp.getText().trim();
        String email = txtEmail.getText().trim();
        String noKtp = txtNoKtp.getText().trim();
        String pekerjaan = txtPekerjaan.getText().trim();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama, Username, Password, dan No. HP wajib diisi.",
                    "Validasi Pendaftaran", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.contains(" ")) {
            JOptionPane.showMessageDialog(this,
                    "Username tidak boleh mengandung spasi.",
                    "Validasi Pendaftaran", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Password minimal terdiri dari 3 karakter.",
                    "Validasi Pendaftaran", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this,
                    "Konfirmasi password tidak cocok.",
                    "Validasi Pendaftaran", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (authService.cariUser(username) != null) {
            JOptionPane.showMessageDialog(this,
                    "Username \"" + username + "\" sudah digunakan. Pilih username lain.",
                    "Username Terdaftar", JOptionPane.ERROR_MESSAGE);
            return;
        }

        registeredPenyewa = authService.registerPenyewa(
                nama, username, password, noHp,
                email.isEmpty() ? username.toLowerCase() + "@koskita.id" : email,
                noKtp.isEmpty() ? "-" : noKtp,
                pekerjaan.isEmpty() ? "Mahasiswa" : pekerjaan
        );

        JOptionPane.showMessageDialog(this,
                "Pendaftaran berhasil! Silakan masuk menggunakan username \"" + registeredPenyewa.getUsername() + "\".",
                "Registrasi Sukses", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    public Penyewa getRegisteredPenyewa() {
        return registeredPenyewa;
    }
}
