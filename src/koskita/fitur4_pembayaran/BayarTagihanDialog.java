package koskita.fitur4_pembayaran;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import koskita.core.Theme;

/**
 * Dialog pembayaran tagihan dengan pilihan 3 metode polimorfik:
 * Tunai, Transfer Bank, dan E-Wallet.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class BayarTagihanDialog extends JDialog {

    private final PembayaranManager pembayaranManager;
    private final Tagihan tagihan;

    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer Bank", "E-Wallet"});
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel methodCardPanel = new JPanel(cardLayout);

    // Tunai
    private final JTextField txtUangDiterima = new JTextField();
    private final JLabel lblKembalian = new JLabel("Rp0");

    // Transfer Bank
    private final JComboBox<String> cmbBank = new JComboBox<>(new String[]{"BCA", "BNI", "BRI", "Mandiri", "BSI"});
    private final JTextField txtNoRek = new JTextField();
    private final JTextField txtBukti = new JTextField();

    // E-Wallet
    private final JComboBox<String> cmbProvider = new JComboBox<>(new String[]{"GoPay", "OVO", "DANA", "ShopeePay"});
    private final JTextField txtNoHp = new JTextField();

    private boolean paid = false;

    public BayarTagihanDialog(Frame owner, PembayaranManager pembayaranManager, Tagihan tagihan) {
        super(owner, "Bayar Tagihan — " + tagihan.getIdTagihan(), true);
        this.pembayaranManager = pembayaranManager;
        this.tagihan = tagihan;
        initUI();
    }

    private void initUI() {
        setSize(490, 500);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Summary box
        Theme.RoundedPanel summary = new Theme.RoundedPanel(12, Theme.PRIMARY, Theme.PRIMARY);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblInfo = new JLabel("Tagihan " + tagihan.getIdTagihan() + " • Periode " + tagihan.getPeriode()
                + " • Kamar " + tagihan.getKontrak().getKamar().getNomorKamar());
        lblInfo.setFont(Theme.FONT_SMALL);
        lblInfo.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));

        JLabel lblTotal = new JLabel(Theme.formatRupiah(tagihan.getTotal()));
        lblTotal.setFont(Theme.FONT_KPI_VALUE);
        lblTotal.setForeground(java.awt.Color.WHITE);

        JLabel lblRincian = new JLabel("Sewa Pokok: " + Theme.formatRupiah(tagihan.getJumlah())
                + "   |   Denda: " + Theme.formatRupiah(tagihan.hitungDenda()));
        lblRincian.setFont(Theme.FONT_SMALL);
        lblRincian.setForeground(new java.awt.Color(0xCB, 0xD5, 0xE1));

        summary.add(lblInfo);
        summary.add(Box.createVerticalStrut(6));
        summary.add(lblTotal);
        summary.add(Box.createVerticalStrut(4));
        summary.add(lblRincian);
        root.add(summary, BorderLayout.NORTH);

        // Method selector + dynamic form
        Theme.RoundedPanel formCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        JLabel lblPilih = new JLabel("Metode Pembayaran");
        lblPilih.setFont(Theme.FONT_SMALL_BOLD);
        Theme.styleInput(cmbMetode);
        topRow.add(lblPilih, BorderLayout.NORTH);
        topRow.add(cmbMetode, BorderLayout.CENTER);
        formCard.add(topRow, BorderLayout.NORTH);

        methodCardPanel.setOpaque(false);
        methodCardPanel.add(buildTunaiPanel(), "Tunai");
        methodCardPanel.add(buildTransferPanel(), "Transfer Bank");
        methodCardPanel.add(buildEWalletPanel(), "E-Wallet");
        formCard.add(methodCardPanel, BorderLayout.CENTER);

        cmbMetode.addActionListener(e -> cardLayout.show(methodCardPanel, (String) cmbMetode.getSelectedItem()));
        root.add(formCard, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        Theme.RoundedButton btnBatal = Theme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dispose());

        Theme.RoundedButton btnBayar = Theme.createBookingButton("Proses Pembayaran");
        btnBayar.addActionListener(e -> prosesBayar());

        footer.add(btnBatal);
        footer.add(btnBayar);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildTunaiPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 2, 6, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        txtUangDiterima.setText(String.valueOf(Math.round(tagihan.getTotal())));
        Theme.styleInput(txtUangDiterima);

        gbc.gridy = 0;
        JLabel l1 = new JLabel("Uang Diterima (Rp)");
        l1.setFont(Theme.FONT_SMALL_BOLD);
        p.add(l1, gbc);

        gbc.gridy = 1;
        p.add(txtUangDiterima, gbc);

        gbc.gridy = 2;
        JLabel l2 = new JLabel("Kembalian");
        l2.setFont(Theme.FONT_SMALL_BOLD);
        l2.setForeground(Theme.TEXT_MUTED);
        p.add(l2, gbc);

        gbc.gridy = 3;
        lblKembalian.setFont(Theme.FONT_SECTION_TITLE);
        lblKembalian.setForeground(Theme.BOOKING_GREEN);
        p.add(lblKembalian, gbc);

        txtUangDiterima.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitungKembalian(); }
            @Override public void removeUpdate(DocumentEvent e) { hitungKembalian(); }
            @Override public void changedUpdate(DocumentEvent e) { hitungKembalian(); }
        });
        hitungKembalian();
        return p;
    }

    private void hitungKembalian() {
        try {
            double uang = Double.parseDouble(txtUangDiterima.getText().trim().replace(".", "").replace(",", ""));
            double selisih = uang - tagihan.getTotal();
            if (selisih < 0) {
                lblKembalian.setText("Kurang " + Theme.formatRupiah(Math.abs(selisih)));
                lblKembalian.setForeground(Theme.DANGER);
            } else {
                lblKembalian.setText(Theme.formatRupiah(selisih));
                lblKembalian.setForeground(Theme.BOOKING_GREEN);
            }
        } catch (NumberFormatException ex) {
            lblKembalian.setText("-");
        }
    }

    private JPanel buildTransferPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 2, 5, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        Theme.styleInput(cmbBank);
        Theme.styleInput(txtNoRek);
        Theme.styleInput(txtBukti);
        txtNoRek.putClientProperty("JTextField.placeholderText", "Contoh: 1234567890");
        txtBukti.putClientProperty("JTextField.placeholderText", "Contoh: TRF-20261213-01");

        gbc.gridy = 0; p.add(boldLabel("Nama Bank"), gbc);
        gbc.gridy = 1; p.add(cmbBank, gbc);
        gbc.gridy = 2; p.add(boldLabel("Nomor Rekening Pengirim"), gbc);
        gbc.gridy = 3; p.add(txtNoRek, gbc);
        gbc.gridy = 4; p.add(boldLabel("Nomor Referensi / Bukti Transfer"), gbc);
        gbc.gridy = 5; p.add(txtBukti, gbc);
        return p;
    }

    private JPanel buildEWalletPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 2, 6, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        Theme.styleInput(cmbProvider);
        Theme.styleInput(txtNoHp);
        txtNoHp.putClientProperty("JTextField.placeholderText", "Contoh: 081234567890");
        if (tagihan.getKontrak() != null && tagihan.getKontrak().getPenyewa() != null) {
            txtNoHp.setText(tagihan.getKontrak().getPenyewa().getNoHp());
        }

        gbc.gridy = 0; p.add(boldLabel("Provider E-Wallet"), gbc);
        gbc.gridy = 1; p.add(cmbProvider, gbc);
        gbc.gridy = 2; p.add(boldLabel("Nomor HP Terdaftar"), gbc);
        gbc.gridy = 3; p.add(txtNoHp, gbc);
        return p;
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_PRIMARY);
        return l;
    }

    private void prosesBayar() {
        String idTrx = pembayaranManager.buatIdTransaksiBaru();
        String pilihan = (String) cmbMetode.getSelectedItem();
        MetodePembayaran metode;

        if ("Tunai".equals(pilihan)) {
            double uang;
            try {
                uang = Double.parseDouble(txtUangDiterima.getText().trim().replace(".", "").replace(",", ""));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nominal uang diterima tidak valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (uang < tagihan.getTotal()) {
                JOptionPane.showMessageDialog(this, "Uang diterima kurang dari total tagihan.", "Nominal Kurang", JOptionPane.WARNING_MESSAGE);
                return;
            }
            metode = new Tunai(idTrx, uang);
        } else if ("Transfer Bank".equals(pilihan)) {
            String bank = (String) cmbBank.getSelectedItem();
            String rek = txtNoRek.getText().trim();
            String bukti = txtBukti.getText().trim();
            if (rek.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor rekening wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (bukti.isEmpty()) {
                bukti = "REF-" + idTrx;
            }
            metode = new TransferBank(idTrx, bank, rek, bukti);
        } else {
            String prov = (String) cmbProvider.getSelectedItem();
            String hp = txtNoHp.getText().trim();
            if (hp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor HP E-Wallet wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            metode = new EWallet(idTrx, prov, hp);
        }

        if (pembayaranManager.bayar(tagihan.getIdTagihan(), metode)) {
            paid = true;
            JOptionPane.showMessageDialog(this,
                    "Pembayaran berhasil dicatat dengan metode " + metode.getNamaMetode() + "!",
                    "Pembayaran Lunas", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            Frame owner = (Frame) getOwner();
            new StrukDialog(owner, tagihan).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memproses pembayaran.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isPaid() {
        return paid;
    }
}
