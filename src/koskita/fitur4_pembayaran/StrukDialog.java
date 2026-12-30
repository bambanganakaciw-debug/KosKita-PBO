package koskita.fitur4_pembayaran;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import koskita.core.Theme;

/**
 * Dialog penampil struk pembayaran (hasil Exportable.exportTeks()) beserta
 * tombol untuk menyimpan struk ke file .txt melalui JFileChooser.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class StrukDialog extends JDialog {

    private final Tagihan tagihan;
    private final String isiStruk;

    public StrukDialog(Frame owner, Tagihan tagihan) {
        super(owner, "Struk Pembayaran — " + tagihan.getIdTagihan(), true);
        this.tagihan = tagihan;
        this.isiStruk = tagihan.exportTeks();
        initUI();
    }

    private void initUI() {
        setSize(520, 480);
        setLocationRelativeTo(getOwner());

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Bukti / Struk Tagihan " + tagihan.getIdTagihan());
        title.setFont(Theme.FONT_SECTION_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(12, 12, 12, 12));

        JTextArea area = new JTextArea(isiStruk);
        area.setFont(Theme.FONT_MONO);
        area.setEditable(false);
        area.setBackground(Theme.SUBTLE_BG);
        area.setForeground(Theme.TEXT_PRIMARY);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.add(Theme.createCleanScrollPane(area), BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        Theme.RoundedButton btnSimpan = Theme.createPrimaryButton("Simpan Struk (.txt)");
        btnSimpan.addActionListener(e -> simpanKeTxt());

        Theme.RoundedButton btnTutup = Theme.createSecondaryButton("Tutup");
        btnTutup.addActionListener(e -> dispose());

        footer.add(btnSimpan);
        footer.add(btnTutup);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void simpanKeTxt() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Struk_" + tagihan.getIdTagihan() + "_" + tagihan.getPeriode() + ".txt"));
        fc.setFileFilter(new FileNameExtensionFilter("Text File (*.txt)", "txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(isiStruk);
                JOptionPane.showMessageDialog(this,
                        "Struk berhasil disimpan ke:\n" + file.getAbsolutePath(),
                        "Simpan Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
