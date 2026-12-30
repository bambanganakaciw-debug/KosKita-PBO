package koskita.fitur2_kamar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import koskita.core.Theme;

/**
 * Dialog untuk menambah kamar baru atau mengubah data kamar eksisting.
 * Menghitung harga bulanan otomatis secara real-time berdasarkan tipe dan fasilitas.
 *
 * @author Muhammad Atha Aryasuta Hans (103032400141)
 */
public class TambahEditKamarDialog extends JDialog {

    private static final String[] PRESET_IMAGES = {
        "assets/kamar_standar_1.jpg",
        "assets/kamar_standar_2.jpg",
        "assets/kamar_eksklusif_1.jpg",
        "assets/kamar_eksklusif_2.jpg",
        "assets/kamar_eksklusif_3.jpg"
    };

    private final KamarManager kamarManager;
    private final Kamar existingKamar;

    private final JTextField txtNomor = new JTextField();
    private final JSpinner spnLantai = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"Standar", "Eksklusif"});
    private final JTextField txtHargaDasar = new JTextField("850000");
    private final JComboBox<StatusKamar> cmbStatus = new JComboBox<>(StatusKamar.values());
    private final JComboBox<String> cmbFoto = new JComboBox<>(PRESET_IMAGES);
    private final JTextField txtDeskripsi = new JTextField();

    private final JCheckBox chkKmDalam = new JCheckBox("Kamar Mandi Dalam (+Rp100.000)");
    private final JCheckBox chkAC = new JCheckBox("AC (+Rp250.000)");
    private final JCheckBox chkWaterHeater = new JCheckBox("Water Heater (+Rp100.000)");

    private final JCheckBox chkWifi = new JCheckBox("WiFi Kecepatan Tinggi (Gratis)", true);
    private final JCheckBox chkLemari = new JCheckBox("Lemari & Meja Belajar (Gratis)", true);
    private final JCheckBox chkParkir = new JCheckBox("Parkir Motor (+Rp50.000)");
    private final JCheckBox chkKulkas = new JCheckBox("Kulkas Mini (+Rp75.000)");

    private final JLabel lblHargaBulanan = new JLabel("Rp0 / bulan");
    private final Theme.ImagePanel imgPreview = new Theme.ImagePanel(PRESET_IMAGES[0], 12, "Preview Foto", Theme.PRIMARY);

    private boolean saved = false;

    public TambahEditKamarDialog(Frame owner, KamarManager kamarManager, Kamar existingKamar) {
        super(owner, existingKamar == null ? "Tambah Kamar Baru" : "Edit Kamar " + existingKamar.getNomorKamar(), true);
        this.kamarManager = kamarManager;
        this.existingKamar = existingKamar;
        initUI();
        if (existingKamar != null) {
            isiDataEksisting();
        } else {
            updateTipeVisibility();
        }
        updatePreviewHarga();
    }

    private void initUI() {
        setSize(680, 620);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel(existingKamar == null ? "Tambah Kamar Baru" : "Ubah Data Kamar " + existingKamar.getNomorKamar());
        title.setFont(Theme.FONT_PAGE_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(18, 0));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Left form
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbFoto.setEditable(true);
        addFormRow(form, gbc, 0, "Nomor Kamar *", txtNomor);
        addFormRow(form, gbc, 1, "Lantai", spnLantai);
        addFormRow(form, gbc, 2, "Tipe Kamar", cmbTipe);
        addFormRow(form, gbc, 3, "Harga Dasar (Rp) *", txtHargaDasar);
        addFormRow(form, gbc, 4, "Status Kamar", cmbStatus);
        addFormRow(form, gbc, 5, "Deskripsi Singkat", txtDeskripsi);

        // Foto picker row
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.35;
        JLabel lblFoto = new JLabel("Foto Kamar");
        lblFoto.setFont(Theme.FONT_SMALL_BOLD);
        form.add(lblFoto, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        JPanel fotoRow = new JPanel(new BorderLayout(6, 0));
        fotoRow.setOpaque(false);
        Theme.styleInput(cmbFoto);
        Theme.RoundedButton btnBrowse = Theme.createSecondaryButton("Pilih...");
        btnBrowse.setMargin(new Insets(4, 10, 4, 10));
        btnBrowse.addActionListener(e -> pilihFotoLokal());
        fotoRow.add(cmbFoto, BorderLayout.CENTER);
        fotoRow.add(btnBrowse, BorderLayout.EAST);
        form.add(fotoRow, gbc);

        // Fasilitas tipe & tambahan
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        JPanel fasBox = new JPanel();
        fasBox.setOpaque(false);
        fasBox.setLayout(new BoxLayout(fasBox, BoxLayout.Y_AXIS));
        fasBox.setBorder(BorderFactory.createTitledBorder("Fasilitas Kamar"));

        JPanel tipePanel = new JPanel(new GridLayout(0, 1, 2, 2));
        tipePanel.setOpaque(false);
        for (JCheckBox cb : new JCheckBox[]{chkKmDalam, chkAC, chkWaterHeater, chkWifi, chkLemari, chkParkir, chkKulkas}) {
            cb.setOpaque(false);
            cb.setFont(Theme.FONT_SMALL);
            cb.addActionListener(e -> updatePreviewHarga());
            tipePanel.add(cb);
        }
        fasBox.add(tipePanel);
        form.add(fasBox, gbc);

        card.add(form, BorderLayout.CENTER);

        // Right preview panel
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(210, 400));
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel lblPrev = new JLabel("Preview Foto Kamar");
        lblPrev.setFont(Theme.FONT_SMALL_BOLD);
        lblPrev.setForeground(Theme.TEXT_MUTED);
        lblPrev.setAlignmentX(LEFT_ALIGNMENT);

        imgPreview.setPreferredSize(new Dimension(205, 145));
        imgPreview.setMaximumSize(new Dimension(205, 145));
        imgPreview.setAlignmentX(LEFT_ALIGNMENT);

        Theme.RoundedPanel totalCard = new Theme.RoundedPanel(10, Theme.PRIMARY, Theme.PRIMARY);
        totalCard.setLayout(new BoxLayout(totalCard, BoxLayout.Y_AXIS));
        totalCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        totalCard.setMaximumSize(new Dimension(205, 92));
        totalCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblEst = new JLabel("Harga Bulanan Final");
        lblEst.setFont(Theme.FONT_TINY);
        lblEst.setForeground(new java.awt.Color(0x94, 0xA3, 0xB8));
        lblHargaBulanan.setFont(Theme.FONT_SECTION_TITLE);
        lblHargaBulanan.setForeground(java.awt.Color.WHITE);

        totalCard.add(lblEst);
        totalCard.add(Box.createVerticalStrut(6));
        totalCard.add(lblHargaBulanan);

        right.add(lblPrev);
        right.add(Box.createVerticalStrut(8));
        right.add(imgPreview);
        right.add(Box.createVerticalStrut(16));
        right.add(totalCard);
        right.add(Box.createVerticalGlue());

        card.add(right, BorderLayout.EAST);
        root.add(card, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        Theme.RoundedButton btnBatal = Theme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dispose());

        Theme.RoundedButton btnSimpan = Theme.createPrimaryButton("Simpan Kamar");
        btnSimpan.addActionListener(e -> prosesSimpan());

        footer.add(btnBatal);
        footer.add(btnSimpan);
        root.add(footer, BorderLayout.SOUTH);

        // Listeners
        cmbTipe.addActionListener(e -> {
            updateTipeVisibility();
            updatePreviewHarga();
        });
        cmbFoto.addActionListener(e -> {
            Object sel = cmbFoto.getSelectedItem();
            if (sel != null) {
                imgPreview.setImagePath(sel.toString());
            }
        });
        txtHargaDasar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updatePreviewHarga(); }
            @Override public void removeUpdate(DocumentEvent e) { updatePreviewHarga(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePreviewHarga(); }
        });

        setContentPane(root);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, javax.swing.JComponent comp) {
        Theme.styleInput(comp);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        form.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        form.add(comp, gbc);
    }

    private void isiDataEksisting() {
        txtNomor.setText(existingKamar.getNomorKamar());
        txtNomor.setEnabled(false);
        spnLantai.setValue(existingKamar.getLantai());
        txtHargaDasar.setText(String.valueOf(Math.round(existingKamar.getHargaDasar())));
        cmbStatus.setSelectedItem(existingKamar.getStatus());
        txtDeskripsi.setText(existingKamar.getDeskripsi() == null ? "" : existingKamar.getDeskripsi());
        cmbFoto.setSelectedItem(existingKamar.getImagePath());
        imgPreview.setImagePath(existingKamar.getImagePath());

        if (existingKamar instanceof KamarStandar ks) {
            cmbTipe.setSelectedItem("Standar");
            chkKmDalam.setSelected(ks.isKamarMandiDalam());
        } else if (existingKamar instanceof KamarEksklusif ke) {
            cmbTipe.setSelectedItem("Eksklusif");
            chkAC.setSelected(ke.isAdaAC());
            chkWaterHeater.setSelected(ke.isAdaWaterHeater());
        }
        cmbTipe.setEnabled(false);

        chkWifi.setSelected(false);
        chkLemari.setSelected(false);
        chkParkir.setSelected(false);
        chkKulkas.setSelected(false);
        for (Fasilitas f : existingKamar.getFasilitas()) {
            String n = f.getNama().toLowerCase();
            if (n.contains("wifi")) chkWifi.setSelected(true);
            else if (n.contains("lemari")) chkLemari.setSelected(true);
            else if (n.contains("parkir")) chkParkir.setSelected(true);
            else if (n.contains("kulkas")) chkKulkas.setSelected(true);
        }
        updateTipeVisibility();
    }

    private void updateTipeVisibility() {
        boolean standar = "Standar".equals(cmbTipe.getSelectedItem());
        chkKmDalam.setVisible(standar);
        chkAC.setVisible(!standar);
        chkWaterHeater.setVisible(!standar);
        if (existingKamar == null) {
            if (standar && cmbFoto.getSelectedIndex() >= 2) {
                cmbFoto.setSelectedIndex(0);
            } else if (!standar && cmbFoto.getSelectedIndex() < 2) {
                cmbFoto.setSelectedIndex(2);
            }
        }
    }

    private void updatePreviewHarga() {
        double dasar = parseHargaDasar();
        double total = dasar;
        if ("Standar".equals(cmbTipe.getSelectedItem())) {
            if (chkKmDalam.isSelected()) total += KamarStandar.BIAYA_KM_DALAM;
        } else {
            if (chkAC.isSelected()) total += KamarEksklusif.BIAYA_AC;
            if (chkWaterHeater.isSelected()) total += KamarEksklusif.BIAYA_WATER_HEATER;
        }
        if (chkParkir.isSelected()) total += 50_000;
        if (chkKulkas.isSelected()) total += 75_000;
        lblHargaBulanan.setText(Theme.formatRupiah(total) + " / bln");
    }

    private double parseHargaDasar() {
        try {
            String clean = txtHargaDasar.getText().trim().replace(".", "").replace(",", "");
            return clean.isEmpty() ? 0 : Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void pilihFotoLokal() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            cmbFoto.setSelectedItem(file.getAbsolutePath());
            imgPreview.setImagePath(file.getAbsolutePath());
        }
    }

    private void prosesSimpan() {
        String nomor = txtNomor.getText().trim();
        double hargaDasar = parseHargaDasar();
        int lantai = (Integer) spnLantai.getValue();
        StatusKamar status = (StatusKamar) cmbStatus.getSelectedItem();
        String foto = cmbFoto.getSelectedItem() == null ? PRESET_IMAGES[0] : cmbFoto.getSelectedItem().toString().trim();
        String deskripsi = txtDeskripsi.getText().trim();

        if (nomor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor kamar wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (hargaDasar <= 0) {
            JOptionPane.showMessageDialog(this, "Harga dasar harus berupa angka lebih dari 0.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Fasilitas> fasList = new ArrayList<>();
        if (chkWifi.isSelected()) fasList.add(new Fasilitas("WiFi", 0));
        if (chkLemari.isSelected()) fasList.add(new Fasilitas("Lemari & Meja", 0));
        if (chkParkir.isSelected()) fasList.add(new Fasilitas("Parkir Motor", 50_000));
        if (chkKulkas.isSelected()) fasList.add(new Fasilitas("Kulkas Mini", 75_000));

        if (existingKamar == null) {
            if (kamarManager.cariKamar(nomor) != null) {
                JOptionPane.showMessageDialog(this, "Nomor kamar " + nomor + " sudah terdaftar.", "Duplikat", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Kamar baru;
            if ("Standar".equals(cmbTipe.getSelectedItem())) {
                baru = new KamarStandar(nomor, lantai, hargaDasar, status, chkKmDalam.isSelected(), foto);
            } else {
                baru = new KamarEksklusif(nomor, lantai, hargaDasar, status, chkAC.isSelected(), chkWaterHeater.isSelected(), foto);
            }
            baru.setFasilitas(fasList);
            baru.setDeskripsi(deskripsi.isEmpty() ? "Kamar " + baru.getTipe() + " nyaman di lantai " + lantai : deskripsi);
            kamarManager.tambahKamar(baru);
        } else {
            existingKamar.setLantai(lantai);
            existingKamar.setHargaDasar(hargaDasar);
            existingKamar.setStatus(status);
            existingKamar.setImagePath(foto);
            existingKamar.setDeskripsi(deskripsi);
            existingKamar.setFasilitas(fasList);
            if (existingKamar instanceof KamarStandar ks) {
                ks.setKamarMandiDalam(chkKmDalam.isSelected());
            } else if (existingKamar instanceof KamarEksklusif ke) {
                ke.setAdaAC(chkAC.isSelected());
                ke.setAdaWaterHeater(chkWaterHeater.isSelected());
            }
            kamarManager.simpanData();
        }

        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }
}
