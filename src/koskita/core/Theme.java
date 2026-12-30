package koskita.core;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Design system dan helper styling Swing terpusat untuk aplikasi KosKita.
 * Menggunakan palet cerah & elegan Ocean Teal (#256D78) dengan sidebar aktif
 * soft-teal (#E6F2F4), kartu putih bersih, dan status pill semantik.
 *
 * @author Kelompok 7 - PBO 2026 (Integrasi Bersama)
 */
public final class Theme {

    // ===== PALET WARNA UTAMA (OCEAN TEAL CLEAN LIGHT) =====
    public static final Color PRIMARY = new Color(0x25, 0x6D, 0x78);          // #256D78 Ocean Teal
    public static final Color PRIMARY_DARK = new Color(0x1C, 0x55, 0x5E);     // #1C555E Teal Gradient End
    public static final Color PRIMARY_HOVER = new Color(0x1D, 0x58, 0x61);    // #1D5861
    public static final Color ACCENT_BTN = PRIMARY;                           // #256D78 Tombol utama
    public static final Color ACCENT_BTN_HOVER = PRIMARY_HOVER;               // #1D5861
    public static final Color NAV_ACTIVE_BG = new Color(0xE6, 0xF2, 0xF4);    // #E6F2F4 Soft Teal Sidebar Active
    public static final Color NAV_ACTIVE_FG = new Color(0x1D, 0x5E, 0x68);    // #1D5E68 Deep Teal Text
    public static final Color DARK_PILL_BG = new Color(0x2E, 0x7B, 0x87);     // #2E7B87 Pill pada panel Login
    public static final Color DARK_PILL_BORDER = new Color(0x41, 0x8E, 0x9A); // #418E9A

    public static final Color CANVAS_BG = new Color(0xF4, 0xF7, 0xF9);        // #F4F7F9
    public static final Color CARD_BG = Color.WHITE;                          // #FFFFFF
    public static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);     // #E2E8F0
    public static final Color ROW_DIVIDER = new Color(0xEE, 0xF2, 0xF6);      // #EEF2F6
    public static final Color TEXT_PRIMARY = new Color(0x1E, 0x29, 0x3B);     // #1E293B
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);       // #64748B
    public static final Color SUBTLE_BG = new Color(0xF6, 0xF8, 0xFA);        // #F6F8FA
    public static final Color PILL_INACTIVE_BG = new Color(0xF1, 0xF5, 0xF9); // #F1F5F9

    // ===== WARNA KHUSUS BOOKING & AKSI =====
    public static final Color BOOKING_GREEN = new Color(0x15, 0x61, 0x42);       // #156142
    public static final Color BOOKING_GREEN_HOVER = new Color(0x10, 0x4D, 0x34); // #104D34
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_HOVER = new Color(0xB9, 0x1C, 0x1C);
    public static final Color INFO_BG = new Color(0xFE, 0xFC, 0xE8);
    public static final Color INFO_BORDER = new Color(0xFE, 0xF0, 0x8A);
    public static final Color INFO_TEXT = new Color(0x85, 0x4D, 0x0E);

    // ===== SEMANTIC STATUS COLORS =====
    public static final Color GREEN_BG = new Color(0xDC, 0xFC, 0xE7);  // #DCFCE7
    public static final Color GREEN_FG = new Color(0x16, 0x65, 0x34);  // #166534
    public static final Color BLUE_BG = new Color(0xDB, 0xEA, 0xFE);   // #DBEAFE
    public static final Color BLUE_FG = new Color(0x1E, 0x40, 0xAF);   // #1E40AF
    public static final Color AMBER_BG = new Color(0xFE, 0xF3, 0xC7);  // #FEF3C7
    public static final Color AMBER_FG = new Color(0x92, 0x40, 0x0E);  // #92400E
    public static final Color RED_BG = new Color(0xFE, 0xE2, 0xE2);    // #FEE2E2
    public static final Color RED_FG = new Color(0x99, 0x1B, 0x1B);    // #991B1B
    public static final Color NEUTRAL_PILL_BG = new Color(0xEC, 0xF2, 0xF6);
    public static final Color NEUTRAL_PILL_FG = new Color(0x33, 0x41, 0x55);

    // ===== TIPOGRAFI =====
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_CARD_TITLE = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_TINY = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_TINY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 11);
    public static final Font FONT_KPI_VALUE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private static final Locale ID_LOCALE = Locale.of("id", "ID");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter FULL_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ID_LOCALE);
    private static final Map<String, BufferedImage> IMAGE_CACHE = new ConcurrentHashMap<>();

    private Theme() {
    }

    // ===== FORMATTER =====
    public static String formatRupiah(double nominal) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(Math.round(nominal));
    }

    public static String formatTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(DATE_FMT);
    }

    public static String formatTanggalLengkap(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(FULL_DATE_FMT);
    }

    public static String formatPeriode(String periode) {
        if (periode == null || periode.isBlank()) {
            return "-";
        }
        try {
            YearMonth ym = YearMonth.parse(periode.trim());
            String formatted = ym.format(MONTH_FMT);
            return Character.toUpperCase(formatted.charAt(0)) + formatted.substring(1);
        } catch (Exception e) {
            return periode;
        }
    }

    public static String formatWaktu(LocalDateTime waktu) {
        if (waktu == null) {
            return "-";
        }
        return waktu.format(DATETIME_FMT);
    }

    // ===== SEMANTIC STATUS HELPER =====
    public static Color getStatusBg(String status) {
        if (status == null) {
            return NEUTRAL_PILL_BG;
        }
        String s = status.trim().toUpperCase();
        if (s.equals("TERISI") || s.equals("LUNAS") || s.equals("SELESAI")
                || s.equals("AKTIF") || s.equals("KONTRAK AKTIF") || s.equals("DIKONFIRMASI")
                || s.equals("AMAN") || s.equals("TERKENDALI")) {
            return GREEN_BG;
        }
        if (s.equals("BISA DIPERPANJANG")) {
            return NAV_ACTIVE_BG;
        }
        if (s.equals("TERSEDIA") || s.equals("DIPROSES") || s.equals("STANDAR") || s.equals("EKSKLUSIF")
                || s.equals("BULAN BERJALAN")) {
            return BLUE_BG;
        }
        if (s.equals("DIPESAN") || s.equals("MENUNGGU") || s.equals("BELUM LUNAS")
                || s.equals("HAMPIR HABIS") || s.equals("PERLU DITAGIH") || s.equals("JATUH TEMPO")) {
            return AMBER_BG;
        }
        if (s.equals("PERBAIKAN") || s.equals("TERLAMBAT") || s.equals("DITOLAK")
                || s.equals("DIBATALKAN") || s.equals("BERAKHIR") || s.equals("NONAKTIF")) {
            return RED_BG;
        }
        if (s.equals("NEUTRAL") || s.equals("PRIORITAS") || s.equals("INFO")) {
            return NEUTRAL_PILL_BG;
        }
        return NEUTRAL_PILL_BG;
    }

    public static Color getStatusFg(String status) {
        if (status == null) {
            return NEUTRAL_PILL_FG;
        }
        String s = status.trim().toUpperCase();
        if (s.equals("TERISI") || s.equals("LUNAS") || s.equals("SELESAI")
                || s.equals("AKTIF") || s.equals("KONTRAK AKTIF") || s.equals("DIKONFIRMASI")
                || s.equals("AMAN") || s.equals("TERKENDALI")) {
            return GREEN_FG;
        }
        if (s.equals("BISA DIPERPANJANG")) {
            return PRIMARY;
        }
        if (s.equals("TERSEDIA") || s.equals("DIPROSES") || s.equals("STANDAR") || s.equals("EKSKLUSIF")
                || s.equals("BULAN BERJALAN")) {
            return BLUE_FG;
        }
        if (s.equals("DIPESAN") || s.equals("MENUNGGU") || s.equals("BELUM LUNAS")
                || s.equals("HAMPIR HABIS") || s.equals("PERLU DITAGIH") || s.equals("JATUH TEMPO")) {
            return AMBER_FG;
        }
        if (s.equals("PERBAIKAN") || s.equals("TERLAMBAT") || s.equals("DITOLAK")
                || s.equals("DIBATALKAN") || s.equals("BERAKHIR") || s.equals("NONAKTIF")) {
            return RED_FG;
        }
        return NEUTRAL_PILL_FG;
    }

    // ===== KOMPONEN ROUNDED PANEL =====
    public static class RoundedPanel extends JPanel {
        private int radius;
        private Color borderColor;
        private Color fillColor;
        private Color gradientEnd;

        public RoundedPanel() {
            this(14, CARD_BG, BORDER_COLOR);
        }

        public RoundedPanel(LayoutManager layout) {
            this(14, CARD_BG, BORDER_COLOR);
            setLayout(layout);
        }

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        public void setGradientEnd(Color gradientEnd) {
            this.gradientEnd = gradientEnd;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (fillColor != null) {
                if (gradientEnd != null) {
                    g2.setPaint(new GradientPaint(0, 0, fillColor, w, h, gradientEnd));
                } else {
                    g2.setColor(fillColor);
                }
                g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius));
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ===== KOMPONEN BUTTON =====
    public static class RoundedButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color borderCol;
        private int radius = 10;
        private boolean hovered = false;

        public RoundedButton(String text, Color normalBg, Color hoverBg, Color fg, Color borderCol) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.borderCol = borderCol;
            setForeground(fg);
            setFont(FONT_BODY_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 8, 16));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setColors(Color normalBg, Color hoverBg, Color fg, Color borderCol) {
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.borderCol = borderCol;
            setForeground(fg);
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = !isEnabled() ? new Color(0xCB, 0xD5, 0xE1) : (hovered ? hoverBg : normalBg);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            if (borderCol != null) {
                g2.setColor(borderCol);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol aksi utama menggunakan Ocean Teal (#256D78) yang cerah, profesional, dan adem di mata.
     */
    public static RoundedButton createPrimaryButton(String text) {
        return new RoundedButton(text, ACCENT_BTN, ACCENT_BTN_HOVER, Color.WHITE, null);
    }

    public static RoundedButton createBookingButton(String text) {
        return new RoundedButton(text, BOOKING_GREEN, BOOKING_GREEN_HOVER, Color.WHITE, null);
    }

    public static RoundedButton createSecondaryButton(String text) {
        return new RoundedButton(text, Color.WHITE, SUBTLE_BG, TEXT_PRIMARY, BORDER_COLOR);
    }

    public static RoundedButton createDangerButton(String text) {
        return new RoundedButton(text, DANGER, DANGER_HOVER, Color.WHITE, null);
    }

    public static RoundedButton createSoftDangerButton(String text) {
        return new RoundedButton(text, RED_BG, new Color(0xFE, 0xCA, 0xCA), RED_FG, null);
    }

    public static RoundedButton createSoftSuccessButton(String text) {
        return new RoundedButton(text, GREEN_BG, new Color(0xBB, 0xF7, 0xD0), GREEN_FG, null);
    }

    // ===== PANEL SCROLLABLE ANTI-TERTIMPA SCROLLBAR =====
    /**
     * JPanel yang mengikuti lebar viewport JScrollPane agar konten di sisi kanan
     * (tombol, link, badge status) tidak pernah tertimpa scrollbar vertikal.
     */
    public static class ScrollablePanel extends JPanel implements Scrollable {
        public ScrollablePanel() {
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // ===== STATUS BADGE LABEL =====
    public static class StatusBadge extends JLabel {
        private Color pillBg;

        public StatusBadge(String text) {
            super(text, SwingConstants.CENTER);
            setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            setOpaque(false);
            setBorder(new EmptyBorder(3, 8, 3, 8));
            setStatus(text);
        }

        public void setStatus(String status) {
            setText(status == null ? "-" : status);
            this.pillBg = getStatusBg(status);
            setForeground(getStatusFg(status));
            repaint();
        }

        public void setStatusWithLabel(String displayLabel, String colorKey) {
            setText(displayLabel == null ? "-" : displayLabel);
            this.pillBg = getStatusBg(colorKey);
            setForeground(getStatusFg(colorKey));
            repaint();
        }

        public void setCustomColors(Color bg, Color fg) {
            this.pillBg = bg;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ===== TABLE CELL RENDERER UNTUK STATUS PILL =====
    public static class StatusPillRenderer extends DefaultTableCellRenderer {
        private final StatusBadge badge = new StatusBadge("");
        private final JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 11));

        public StatusPillRenderer() {
            wrapper.setOpaque(true);
            wrapper.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value == null ? "-" : value.toString();
            badge.setStatus(text);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return wrapper;
        }
    }

    // ===== KPI CARD OCEAN TEAL / WHITE DENGAN STATUS PILL =====
    public static class KpiCard extends RoundedPanel {
        private final JLabel lblTitle;
        private final JLabel lblValue;
        private final JLabel lblSubtitle;
        private final StatusBadge badge;
        private final JPanel badgeWrap;

        public KpiCard(String title, String value, String subtitle, boolean highlightTeal) {
            super(14, highlightTeal ? PRIMARY : CARD_BG, highlightTeal ? PRIMARY_DARK : BORDER_COLOR);
            if (highlightTeal) {
                setGradientEnd(PRIMARY_DARK);
            }
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(15, 18, 15, 18));

            lblTitle = new JLabel(title);
            lblTitle.setFont(FONT_SMALL);
            lblTitle.setForeground(highlightTeal ? new Color(0xCC, 0xE7, 0xEB) : TEXT_MUTED);
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblValue = new JLabel(value);
            lblValue.setFont(FONT_KPI_VALUE);
            lblValue.setForeground(highlightTeal ? Color.WHITE : TEXT_PRIMARY);
            lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblSubtitle = new JLabel(subtitle);
            lblSubtitle.setFont(FONT_SMALL);
            lblSubtitle.setForeground(highlightTeal ? new Color(0xB8, 0xDF, 0xE5) : TEXT_MUTED);
            lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            badge = new StatusBadge("");
            badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            badgeWrap.setOpaque(false);
            badgeWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
            badgeWrap.add(badge);
            badgeWrap.setVisible(false);

            add(lblTitle);
            add(Box.createVerticalStrut(8));
            add(lblValue);
            add(Box.createVerticalStrut(4));
            add(lblSubtitle);
            add(Box.createVerticalStrut(12));
            add(badgeWrap);
        }

        public void update(String value, String subtitle) {
            lblValue.setText(value);
            lblSubtitle.setText(subtitle);
            badgeWrap.setVisible(false);
        }

        public void update(String value, String subtitle, String badgeText, String badgeColorKey) {
            lblValue.setText(value);
            lblSubtitle.setText(subtitle);
            if (badgeText != null && !badgeText.isBlank()) {
                badge.setStatusWithLabel(badgeText, badgeColorKey);
                badgeWrap.setVisible(true);
            } else {
                badgeWrap.setVisible(false);
            }
        }
    }

    // ===== AVATAR BULAT INISIAL =====
    public static class AvatarCircle extends JComponent {
        private final String initials;
        private final int size;

        public AvatarCircle(String fullName, int size) {
            this.initials = extractInitials(fullName);
            this.size = size;
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setOpaque(false);
        }

        private static String extractInitials(String name) {
            if (name == null || name.isBlank()) return "KK";
            String[] parts = name.trim().split("\\s+");
            if (parts.length == 1) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
            }
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(NAV_ACTIVE_BG);
            g2.fill(new Ellipse2D.Float(0, 0, size, size));
            g2.setColor(BORDER_COLOR);
            g2.draw(new Ellipse2D.Float(0.5f, 0.5f, size - 1f, size - 1f));
            g2.setColor(NAV_ACTIVE_FG);
            g2.setFont(new Font(FONT_FAMILY, Font.BOLD, Math.max(11, size / 3 + 1)));
            FontMetrics fm = g2.getFontMetrics();
            int x = (size - fm.stringWidth(initials)) / 2;
            int y = (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, x, y);
            g2.dispose();
        }
    }

    // ===== PEMUAT GAMBAR & IMAGE PANEL =====
    public static BufferedImage loadImage(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        if (IMAGE_CACHE.containsKey(imagePath)) {
            return IMAGE_CACHE.get(imagePath);
        }
        BufferedImage img = null;
        String normalized = imagePath.replace("\\", "/");
        String resourcePath = normalized.startsWith("/") ? normalized : "/" + normalized;

        try (InputStream is = Theme.class.getResourceAsStream(resourcePath)) {
            if (is != null) {
                img = ImageIO.read(is);
            }
        } catch (IOException ignored) {
        }

        if (img == null) {
            File[] candidates = new File[]{
                new File(imagePath),
                new File("src", normalized),
                new File(".", normalized)
            };
            for (File f : candidates) {
                if (f.exists() && f.isFile()) {
                    try {
                        img = ImageIO.read(f);
                        if (img != null) {
                            break;
                        }
                    } catch (IOException ignored) {
                    }
                }
            }
        }

        if (img != null) {
            IMAGE_CACHE.put(imagePath, img);
        }
        return img;
    }

    /**
     * Panel penampil foto dengan rasio center-crop proporsional (tidak gepeng),
     * sudut membulat (default 12px), dan fallback elegan jika gambar tidak ditemukan.
     */
    public static class ImagePanel extends JPanel {
        private String imagePath;
        private int radius;
        private String fallbackText;
        private Color fallbackBg;

        public ImagePanel(String imagePath, int radius, String fallbackText, Color fallbackBg) {
            this.imagePath = imagePath;
            this.radius = radius;
            this.fallbackText = fallbackText;
            this.fallbackBg = fallbackBg;
            setOpaque(false);
        }

        public void setImagePath(String imagePath) {
            this.imagePath = imagePath;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, w, h, radius, radius);
            g2.setClip(clip);

            BufferedImage img = loadImage(imagePath);
            if (img != null && w > 0 && h > 0) {
                double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
                int drawW = (int) Math.round(img.getWidth() * scale);
                int drawH = (int) Math.round(img.getHeight() * scale);
                int drawX = (w - drawW) / 2;
                int drawY = (h - drawH) / 2;
                g2.drawImage(img, drawX, drawY, drawW, drawH, null);
            } else {
                Color c1 = fallbackBg != null ? fallbackBg : PRIMARY;
                Color c2 = c1.brighter();
                g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(255, 255, 255, 190));
                g2.setFont(FONT_SMALL_BOLD);
                String text = fallbackText != null ? fallbackText : "KosKita";
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(text)) / 2;
                int ty = (h + fm.getAscent()) / 2 - 2;
                g2.drawString(text, tx, ty);
            }

            g2.setClip(null);
            g2.setColor(new Color(0, 0, 0, 20));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius));
            g2.dispose();
        }
    }

    // ===== KOMPONEN LOGO ARSITEKTUR VECTOR KOSKITA =====
    /**
     * Komponen vektor kustom berbasis Graphics2D yang menggambar ikon arsitektur
     * gedung minimalis warna putih di dalam kotak rounded Ocean Teal (#256D78).
     */
    public static class KosKitaLogo extends JComponent {
        private final int size;
        private final boolean showBorder;

        public KosKitaLogo(int size) {
            this(size, false);
        }

        public KosKitaLogo(int size, boolean showBorder) {
            this.size = size;
            this.showBorder = showBorder;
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
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            float arc = size * 0.28f;
            g2.setColor(new Color(0x1D, 0x24, 0x30));
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, size - 1f, size - 1f, arc, arc));

            if (showBorder) {
                g2.setColor(DARK_PILL_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, size - 1.2f, size - 1.2f, arc, arc));
            }

            g2.setColor(Color.WHITE);
            float stroke = Math.max(1.7f, size * 0.055f);
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float leftX = size * 0.22f;
            float midX = size * 0.56f;
            float rightX = size * 0.78f;
            float topMain = size * 0.24f;
            float topMainSlant = size * 0.34f;
            float topSide = size * 0.44f;
            float baseY = size * 0.78f;

            GeneralPath mainTower = new GeneralPath();
            mainTower.moveTo(leftX, baseY);
            mainTower.lineTo(leftX, topMainSlant);
            mainTower.lineTo(midX, topMain);
            mainTower.lineTo(midX, baseY);
            g2.draw(mainTower);

            GeneralPath sideWing = new GeneralPath();
            sideWing.moveTo(midX, topSide);
            sideWing.lineTo(rightX, topSide);
            sideWing.lineTo(rightX, baseY);
            g2.draw(sideWing);

            g2.draw(new Line2D.Float(size * 0.16f, baseY, size * 0.84f, baseY));

            float winW = size * 0.08f;
            float winH = size * 0.08f;
            g2.fill(new RoundRectangle2D.Float(size * 0.32f, size * 0.41f, winW, winH, 2, 2));
            g2.fill(new RoundRectangle2D.Float(size * 0.44f, size * 0.41f, winW, winH, 2, 2));
            g2.fill(new RoundRectangle2D.Float(size * 0.32f, size * 0.55f, winW, winH, 2, 2));
            g2.fill(new RoundRectangle2D.Float(size * 0.44f, size * 0.55f, winW, winH, 2, 2));
            g2.fill(new RoundRectangle2D.Float(size * 0.63f, size * 0.55f, winW, winH, 2, 2));

            g2.dispose();
        }
    }

    // ===== IKON VEKTOR NAVIGASI SIDEBAR & HEADER =====
    public static Icon createNavIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (type) {
                    case "home" -> {
                        GeneralPath roof = new GeneralPath();
                        roof.moveTo(2, 8);
                        roof.lineTo(8, 2.5f);
                        roof.lineTo(14, 8);
                        g2.draw(roof);
                        g2.draw(new RoundRectangle2D.Float(3.5f, 7.5f, 9, 6.5f, 2, 2));
                        g2.draw(new Line2D.Float(7, 14, 7, 10.5f));
                        g2.draw(new Line2D.Float(9, 14, 9, 10.5f));
                    }
                    case "search" -> {
                        g2.draw(new Ellipse2D.Float(2.5f, 2.5f, 8.5f, 8.5f));
                        g2.draw(new Line2D.Float(10, 10, 14, 14));
                    }
                    case "rooms" -> {
                        g2.draw(new RoundRectangle2D.Float(2.5f, 2.5f, 11, 11.5f, 2, 2));
                        g2.draw(new Line2D.Float(2.5f, 8, 13.5f, 8));
                        g2.draw(new Line2D.Float(8, 2.5f, 8, 14));
                    }
                    case "doc" -> {
                        g2.draw(new RoundRectangle2D.Float(3, 2, 10, 12, 2, 2));
                        g2.draw(new Line2D.Float(5.5f, 5.5f, 10.5f, 5.5f));
                        g2.draw(new Line2D.Float(5.5f, 8.2f, 10.5f, 8.2f));
                        g2.draw(new Line2D.Float(5.5f, 10.9f, 8.5f, 10.9f));
                    }
                    case "card" -> {
                        g2.draw(new RoundRectangle2D.Float(2, 3.5f, 12, 9, 2, 2));
                        g2.draw(new Line2D.Float(2, 6.8f, 14, 6.8f));
                        g2.draw(new Line2D.Float(4.5f, 10, 7.5f, 10));
                    }
                    case "bell" -> {
                        GeneralPath bell = new GeneralPath();
                        bell.moveTo(4, 11);
                        bell.lineTo(4, 7);
                        bell.curveTo(4, 3.5f, 12, 3.5f, 12, 7);
                        bell.lineTo(12, 11);
                        bell.lineTo(13.5f, 12);
                        bell.lineTo(2.5f, 12);
                        bell.closePath();
                        g2.draw(bell);
                        g2.draw(new Line2D.Float(6.8f, 14, 9.2f, 14));
                    }
                    case "chart" -> {
                        g2.draw(new Line2D.Float(2.5f, 13.5f, 13.5f, 13.5f));
                        g2.draw(new Line2D.Float(4.5f, 13.5f, 4.5f, 9));
                        g2.draw(new Line2D.Float(8, 13.5f, 8, 5));
                        g2.draw(new Line2D.Float(11.5f, 13.5f, 11.5f, 7));
                    }
                    case "settings" -> {
                        g2.draw(new Ellipse2D.Float(5.5f, 5.5f, 5, 5));
                        g2.draw(new Ellipse2D.Float(2.5f, 2.5f, 11, 11));
                    }
                    case "logout" -> {
                        g2.draw(new Line2D.Float(3, 3, 8, 3));
                        g2.draw(new Line2D.Float(3, 3, 3, 13));
                        g2.draw(new Line2D.Float(3, 13, 8, 13));
                        g2.draw(new Line2D.Float(7, 8, 13.5f, 8));
                        g2.draw(new Line2D.Float(11, 5.5f, 13.5f, 8));
                        g2.draw(new Line2D.Float(11, 10.5f, 13.5f, 8));
                    }
                    case "calendar" -> {
                        g2.draw(new RoundRectangle2D.Float(2, 3.5f, 12, 10.5f, 2, 2));
                        g2.draw(new Line2D.Float(2, 7, 14, 7));
                        g2.draw(new Line2D.Float(5.5f, 2, 5.5f, 4.5f));
                        g2.draw(new Line2D.Float(10.5f, 2, 10.5f, 4.5f));
                    }
                    default -> g2.draw(new Ellipse2D.Float(4, 4, 8, 8));
                }
                g2.dispose();
            }

            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    // ===== TOMBOL LONCENG NOTIFIKASI PRESISI (ANTI-GESER) =====
    /**
     * Komponen tombol lonceng dengan badge angka melayang di pojok kanan atas
     * yang digambar langsung via Graphics2D agar posisi ikon tidak pernah bergeser.
     */
    public static class BellNotificationButton extends JComponent {
        private int count = 0;
        private boolean hovered = false;

        public BellNotificationButton(Runnable onClick) {
            Dimension d = new Dimension(42, 38);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Lihat Notifikasi & Keluhan");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (onClick != null) onClick.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setCount(int count) {
            this.count = Math.max(0, count);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Kotak rounded putih
            g2.setColor(hovered ? SUBTLE_BG : Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 10, 10));
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 10, 10));

            // Ikon lonceng tepat di tengah (stabil, tidak pernah bergeser)
            Icon bell = createNavIcon("bell", TEXT_PRIMARY);
            int bx = (w - bell.getIconWidth()) / 2 - 1;
            int by = (h - bell.getIconHeight()) / 2 + 1;
            bell.paintIcon(this, g2, bx, by);

            // Badge melayang di sudut kanan atas lonceng
            if (count > 0) {
                String txt = count > 9 ? "9+" : String.valueOf(count);
                int badgeSize = 16;
                int cx = w - badgeSize - 4;
                int cy = 4;

                // Halo putih tipis agar badge tajam di atas garis lonceng
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Float(cx - 1.5f, cy - 1.5f, badgeSize + 3f, badgeSize + 3f));

                g2.setColor(PRIMARY);
                g2.fill(new Ellipse2D.Float(cx, cy, badgeSize, badgeSize));

                g2.setColor(Color.WHITE);
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                int tx = cx + (badgeSize - fm.stringWidth(txt)) / 2;
                int ty = cy + (badgeSize - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, tx, ty);
            }

            g2.dispose();
        }
    }

    // ===== TOP HEADER BAR (SEARCH + LONCENG PRESISI + TANGGAL) =====
    public static class DashboardTopBar extends JPanel {
        private final JTextField txtSearch;
        private final BellNotificationButton bellButton;

        public DashboardTopBar(String title, String subtitle, String searchPlaceholder,
                               Runnable onSearchSubmit, Runnable onBellClick) {
            setLayout(new BorderLayout(16, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(0, 0, 18, 0));

            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(FONT_PAGE_TITLE);
            lblTitle.setForeground(TEXT_PRIMARY);

            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(FONT_BODY);
            lblSub.setForeground(TEXT_MUTED);

            left.add(lblTitle);
            left.add(Box.createVerticalStrut(3));
            left.add(lblSub);
            add(left, BorderLayout.WEST);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
            right.setOpaque(false);

            // Search Pill
            RoundedPanel searchPill = new RoundedPanel(10, Color.WHITE, BORDER_COLOR);
            searchPill.setLayout(new BorderLayout(8, 0));
            searchPill.setBorder(new EmptyBorder(4, 10, 4, 6));
            searchPill.setPreferredSize(new Dimension(235, 38));

            JLabel icoSearch = new JLabel(createNavIcon("search", TEXT_MUTED));
            txtSearch = new JTextField();
            txtSearch.setFont(FONT_SMALL);
            txtSearch.setBorder(null);
            txtSearch.setOpaque(false);
            txtSearch.putClientProperty("JTextField.placeholderText", searchPlaceholder);
            if (onSearchSubmit != null) {
                txtSearch.addActionListener(e -> onSearchSubmit.run());
            }

            RoundedPanel kbdChip = new RoundedPanel(6, SUBTLE_BG, BORDER_COLOR);
            kbdChip.setLayout(new BorderLayout());
            kbdChip.setBorder(new EmptyBorder(2, 6, 2, 6));
            JLabel lblKbd = new JLabel("Ctrl+F");
            lblKbd.setFont(FONT_TINY);
            lblKbd.setForeground(TEXT_MUTED);
            kbdChip.add(lblKbd, BorderLayout.CENTER);

            searchPill.add(icoSearch, BorderLayout.WEST);
            searchPill.add(txtSearch, BorderLayout.CENTER);
            searchPill.add(kbdChip, BorderLayout.EAST);

            // Bell button anti-geser
            bellButton = new BellNotificationButton(onBellClick);

            // Date Pill (BorderLayout + single JLabel ber-ikon agar tanggal tidak pernah wrap)
            RoundedPanel datePill = new RoundedPanel(10, Color.WHITE, BORDER_COLOR);
            datePill.setLayout(new BorderLayout());
            datePill.setBorder(new EmptyBorder(0, 12, 0, 14));
            JLabel lblDate = new JLabel(formatTanggalLengkap(LocalDate.now()),
                    createNavIcon("calendar", TEXT_MUTED), SwingConstants.CENTER);
            lblDate.setIconTextGap(8);
            lblDate.setFont(FONT_SMALL_BOLD);
            lblDate.setForeground(TEXT_PRIMARY);
            datePill.add(lblDate, BorderLayout.CENTER);
            int dateW = Math.max(215, lblDate.getPreferredSize().width + 30);
            datePill.setPreferredSize(new Dimension(dateW, 38));

            right.add(searchPill);
            right.add(bellButton);
            right.add(datePill);
            add(right, BorderLayout.EAST);
        }

        public JTextField getSearchField() {
            return txtSearch;
        }

        public void setBellCount(int count) {
            bellButton.setCount(count);
        }
    }

    // ===== STYLING HELPERS =====
    public static void styleTable(JTable table) {
        table.setFont(FONT_SMALL);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(44);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(ROW_DIVIDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xF0, 0xF7, 0xF8));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer paddedCell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSel, boolean hasFocus, int r, int c) {
                super.getTableCellRendererComponent(tbl, val, isSel, false, r, c);
                setBorder(new EmptyBorder(0, 6, 0, 6));
                setForeground(TEXT_PRIMARY);
                setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
                setToolTipText(val == null ? null : val.toString());
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, paddedCell);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setForeground(TEXT_MUTED);
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSel, boolean hasFocus, int r, int c) {
                super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                        new EmptyBorder(0, 6, 0, 6)
                ));
                setBackground(Color.WHITE);
                setForeground(TEXT_MUTED);
                setFont(FONT_SMALL_BOLD);
                return this;
            }
        };
        header.setDefaultRenderer(headerRenderer);
    }

    /**
     * Mengatur lebar kolom tabel secara konsisten agar badge status, nominal,
     * tanggal, dan keterangan tidak pernah terpotong.
     */
    public static void setColumnWidths(JTable table, boolean horizontalScroll, int... widths) {
        table.setAutoResizeMode(horizontalScroll ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            javax.swing.table.TableColumn col = table.getColumnModel().getColumn(i);
            col.setPreferredWidth(widths[i]);
            col.setMinWidth(horizontalScroll ? widths[i] : Math.max(46, widths[i] - 8));
        }
    }

    public static JScrollPane createCleanScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static JScrollPane createBorderlessScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static void styleInput(JComponent field) {
        field.setFont(FONT_BODY);
        if (field instanceof JTextField || field instanceof JPasswordField) {
            field.setPreferredSize(new Dimension(field.getPreferredSize().width, 38));
        } else if (field instanceof JComboBox<?>) {
            field.setPreferredSize(new Dimension(field.getPreferredSize().width, 38));
        }
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(8, 10, 8, 10));
    }

    public static JPanel createPageHeader(String title, String subtitle, JComponent rightComponent) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_PAGE_TITLE);
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_BODY);
        lblSub.setForeground(TEXT_MUTED);

        left.add(lblTitle);
        left.add(Box.createVerticalStrut(3));
        left.add(lblSub);
        header.add(left, BorderLayout.WEST);

        if (rightComponent != null) {
            JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
            rightWrap.setOpaque(false);
            rightWrap.add(rightComponent);
            header.add(rightWrap, BorderLayout.EAST);
        }
        return header;
    }
}
