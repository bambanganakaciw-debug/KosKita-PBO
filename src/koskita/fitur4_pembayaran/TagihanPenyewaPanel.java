package koskita.fitur4_pembayaran;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import koskita.core.Theme;
import koskita.fitur1_akun.Penyewa;

/**
 * Panel Tagihan & Riwayat Pembayaran bagi Penyewa Kos.
 * Menampilkan daftar tagihan, tombol bayar tagihan, serta tombol cetak/simpan struk.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class TagihanPenyewaPanel extends JPanel {

    private final Penyewa penyewa;
    private final PembayaranManager pembayaranManager;
    private final Runnable onDataChanged;

    private final DefaultTableModel model;
    private final JTable table;

    public TagihanPenyewaPanel(Penyewa penyewa, PembayaranManager pembayaranManager, Runnable onDataChanged) {
        this.penyewa = penyewa;
        this.pembayaranManager = pembayaranManager;
        this.onDataChanged = onDataChanged;

        model = new DefaultTableModel(
                new String[]{"ID Tagihan", "Kamar", "Periode", "Sewa Pokok", "Denda", "Total Bayar", "Jatuh Tempo", "Metode", "Status"}, 0) {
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

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        Theme.RoundedButton btnBayar = Theme.createBookingButton("Bayar Tagihan");
        btnBayar.addActionListener(e -> prosesBayarTerpilih());

        Theme.RoundedButton btnStruk = Theme.createSecondaryButton("Lihat / Simpan Struk");
        btnStruk.addActionListener(e -> lihatStrukTerpilih());

        actions.add(btnStruk);
        actions.add(btnBayar);

        add(Theme.createPageHeader(
                "Tagihan & Pembayaran",
                "Pantau tagihan sewa bulanan Anda, lakukan pembayaran, dan simpan struk bukti transaksi.",
                actions
        ), BorderLayout.NORTH);

        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(8).setCellRenderer(new Theme.StatusPillRenderer());
        Theme.setColumnWidths(table, true, 95, 98, 95, 115, 98, 118, 115, 165, 125);
        card.add(Theme.createCleanScrollPane(table), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        model.setRowCount(0);
        for (Tagihan t : pembayaranManager.getTagihanByPenyewa(penyewa)) {
            model.addRow(new Object[]{
                t.getIdTagihan(),
                t.getKontrak() != null && t.getKontrak().getKamar() != null ? "Kamar " + t.getKontrak().getKamar().getNomorKamar() : "-",
                t.getPeriode(),
                Theme.formatRupiah(t.getJumlah()),
                Theme.formatRupiah(t.hitungDenda()),
                Theme.formatRupiah(t.getTotal()),
                Theme.formatTanggal(t.getJatuhTempo()),
                t.getMetodeBayar() != null ? t.getMetodeBayar().getNamaMetode() : "-",
                t.getStatusText()
            });
        }
    }

    private void prosesBayarTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan yang ingin dibayar terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        Tagihan t = pembayaranManager.cariTagihan(id);
        if (t == null || t.isLunas()) {
            JOptionPane.showMessageDialog(this, "Tagihan ini sudah LUNAS.", "Info", JOptionPane.INFORMATION_MESSAGE);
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

    private void lihatStrukTerpilih() {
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
}
