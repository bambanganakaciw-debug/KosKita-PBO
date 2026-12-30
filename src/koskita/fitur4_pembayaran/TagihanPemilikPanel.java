package koskita.fitur4_pembayaran;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur3_pemesanan.PemesananManager;
import koskita.fitur5_keluhan.NotifikasiService;

/**
 * Panel manajemen tagihan & pembayaran bagi Pemilik Kos.
 * Mendukung pembuatan tagihan bulanan (satuan & massal), pencatatan pembayaran,
 * cetak struk, serta pengiriman pengingat jatuh tempo H-3.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class TagihanPemilikPanel extends JPanel {

    private final PemesananManager pemesananManager;
    private final PembayaranManager pembayaranManager;
    private final NotifikasiService notifikasiService;
    private final Runnable onDataChanged;

    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Semua Status", "BELUM LUNAS", "TERLAMBAT", "LUNAS"});
    private final DefaultTableModel model;
    private final JTable table;

    private final Theme.KpiCard kpiPemasukan = new Theme.KpiCard("Total Pemasukan", "Rp0", "Dari seluruh tagihan lunas", true);
    private final Theme.KpiCard kpiBelumLunas = new Theme.KpiCard("Belum Lunas", "0 Tagihan", "Total tunggakan: Rp0", false);
    private final Theme.KpiCard kpiTerlambat = new Theme.KpiCard("Terlambat", "0 Tagihan", "Denda Rp5.000/hari berjalan", false);

    public TagihanPemilikPanel(PemesananManager pemesananManager, PembayaranManager pembayaranManager,
                               NotifikasiService notifikasiService, Runnable onDataChanged) {
        this.pemesananManager = pemesananManager;
        this.pembayaranManager = pembayaranManager;
        this.notifikasiService = notifikasiService;
        this.onDataChanged = onDataChanged;

        model = new DefaultTableModel(
                new String[]{"ID Tagihan", "Penyewa", "Kamar", "Periode", "Pokok", "Denda", "Total", "Jatuh Tempo", "Metode", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topActions.setOpaque(false);
        Theme.RoundedButton btnIngatkan = Theme.createSecondaryButton("Kirim Pengingat H-3");
        btnIngatkan.addActionListener(e -> kirimPengingat());
        Theme.RoundedButton btnBuat = Theme.createPrimaryButton("+ Buat Tagihan");
        btnBuat.addActionListener(e -> buatTagihanDialog());
        topActions.add(btnIngatkan);
        topActions.add(btnBuat);

        add(Theme.createPageHeader(
                "Tagihan & Pembayaran",
                "Kelola penagihan sewa bulanan, denda keterlambatan, dan bukti pembayaran penyewa.",
                topActions
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(kpiPemasukan);
        kpiRow.add(kpiBelumLunas);
        kpiRow.add(kpiTerlambat);
        center.add(kpiRow, BorderLayout.NORTH);

        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        Theme.styleInput(cmbFilter);
        cmbFilter.setPreferredSize(new java.awt.Dimension(150, 36));
        cmbFilter.addActionListener(e -> refreshData());
        left.add(cmbFilter);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        Theme.RoundedButton btnMassal = Theme.createSecondaryButton("Generate Bulan Ini");
        btnMassal.addActionListener(e -> generateBulanIni());
        Theme.RoundedButton btnCatatBayar = Theme.createBookingButton("Catat Pembayaran");
        btnCatatBayar.addActionListener(e -> catatPembayaran());
        Theme.RoundedButton btnStruk = Theme.createSecondaryButton("Lihat Struk");
        btnStruk.addActionListener(e -> lihatStruk());

        right.add(btnMassal);
        right.add(btnCatatBayar);
        right.add(btnStruk);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        tableCard.add(bar, BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(9).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(table, true, 95, 165, 95, 95, 115, 98, 118, 115, 165, 125);
        tableCard.add(Theme.createCleanScrollPane(table), BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    public void refreshData() {
        model.setRowCount(0);
        String filter = (String) cmbFilter.getSelectedItem();

        double totalMasuk = 0;
        double totalTunggakan = 0;
        int countBelum = 0;
        int countTerlambat = 0;

        for (Tagihan t : pembayaranManager.getSemuaTagihan()) {
            if (t.isLunas()) {
                totalMasuk += t.getTotal();
            } else {
                countBelum++;
                totalTunggakan += t.getTotal();
                if (t.isTerlambat()) countTerlambat++;
            }

            String st = t.getStatusText();
            if (filter != null && !"Semua Status".equals(filter) && !st.equalsIgnoreCase(filter)) {
                continue;
            }
            model.addRow(new Object[]{
                t.getIdTagihan(),
                t.getKontrak() != null && t.getKontrak().getPenyewa() != null ? t.getKontrak().getPenyewa().getNama() : "-",
                t.getKontrak() != null && t.getKontrak().getKamar() != null ? "Kamar " + t.getKontrak().getKamar().getNomorKamar() : "-",
                t.getPeriode(),
                Theme.formatRupiah(t.getJumlah()),
                Theme.formatRupiah(t.hitungDenda()),
                Theme.formatRupiah(t.getTotal()),
                Theme.formatTanggal(t.getJatuhTempo()),
                t.getMetodeBayar() != null ? t.getMetodeBayar().getNamaMetode() : "-",
                st
            });
        }

        kpiPemasukan.update(Theme.formatRupiah(totalMasuk), pembayaranManager.getRiwayat().size() + " tagihan lunas");
        kpiBelumLunas.update(countBelum + " Tagihan", "Tunggakan: " + Theme.formatRupiah(totalTunggakan));
        kpiTerlambat.update(countTerlambat + " Tagihan", "Denda keterlambatan Rp5.000/hari");
    }

    private void buatTagihanDialog() {
        ArrayList<Kontrak> aktif = pemesananManager.getKontrakAktif();
        if (aktif.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada kontrak aktif untuk dibuatkan tagihan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<Kontrak> cmbKontrak = new JComboBox<>(aktif.toArray(new Kontrak[0]));
        JTextField txtPeriode = new JTextField(YearMonth.now().toString());
        JTextField txtJatuhTempo = new JTextField(LocalDate.now().plusDays(10).toString());

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Kontrak Aktif:"));
        form.add(cmbKontrak);
        form.add(new JLabel("Periode (YYYY-MM):"));
        form.add(txtPeriode);
        form.add(new JLabel("Jatuh Tempo (YYYY-MM-DD):"));
        form.add(txtJatuhTempo);

        int res = JOptionPane.showConfirmDialog(this, form, "Buat Tagihan Bulanan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Kontrak k = (Kontrak) cmbKontrak.getSelectedItem();
                String periode = txtPeriode.getText().trim();
                LocalDate jt = LocalDate.parse(txtJatuhTempo.getText().trim());
                Tagihan baru = pembayaranManager.buatTagihanBulanan(k, periode, jt);
                if (baru == null) {
                    JOptionPane.showMessageDialog(this,
                            "Tagihan untuk kontrak ini pada periode " + periode + " sudah ada (duplikat ditolak).",
                            "Periode Duplikat", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Tagihan " + baru.getIdTagihan() + " berhasil diterbitkan.",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                    refreshData();
                    if (onDataChanged != null) onDataChanged.run();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal tidak valid (gunakan YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generateBulanIni() {
        String periode = YearMonth.now().toString();
        LocalDate jt = LocalDate.now().withDayOfMonth(Math.min(10, LocalDate.now().lengthOfMonth()));
        if (jt.isBefore(LocalDate.now())) {
            jt = LocalDate.now().plusDays(7);
        }
        int jumlah = pembayaranManager.generateTagihanMassal(periode, jt);
        JOptionPane.showMessageDialog(this,
                jumlah > 0
                        ? jumlah + " tagihan baru untuk periode " + periode + " berhasil dibuat."
                        : "Semua kontrak aktif sudah memiliki tagihan untuk periode " + periode + ".",
                "Generate Tagihan", JOptionPane.INFORMATION_MESSAGE);
        refreshData();
        if (onDataChanged != null) onDataChanged.run();
    }

    private void catatPembayaran() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan yang ingin dicatat pembayarannya.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        Tagihan t = pembayaranManager.cariTagihan(id);
        if (t == null || t.isLunas()) {
            JOptionPane.showMessageDialog(this, "Tagihan ini sudah berstatus LUNAS.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        BayarTagihanDialog dlg = new BayarTagihanDialog(owner, pembayaranManager, t);
        dlg.setVisible(true);
        if (dlg.isPaid()) {
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void lihatStruk() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan untuk melihat struk.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        Tagihan t = pembayaranManager.cariTagihan(id);
        if (t != null) {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            new StrukDialog(owner, t).setVisible(true);
        }
    }

    private void kirimPengingat() {
        int jml = notifikasiService.ingatkanJatuhTempo(pembayaranManager.getSemuaTagihan());
        JOptionPane.showMessageDialog(this,
                jml > 0
                        ? jml + " notifikasi pengingat jatuh tempo berhasil dikirim ke penyewa."
                        : "Tidak ada tagihan H-3 baru yang perlu diingatkan saat ini.",
                "Pengingat Jatuh Tempo", JOptionPane.INFORMATION_MESSAGE);
        if (onDataChanged != null) onDataChanged.run();
    }
}
