import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public final class UITheme {
    private UITheme() {}

    // ---------- palette ----------
    public static final Color MAROON      = new Color(0x7B1E2B);
    public static final Color MAROON_DARK = new Color(0x5A1420);
    public static final Color GOLD        = new Color(0xD9A441);
    public static final Color GOLD_TINT   = new Color(0xFBF3E0);
    public static final Color PAGE        = new Color(0xF3F2F0);
    public static final Color INK         = new Color(0x1F2430);
    public static final Color SLATE       = new Color(0x5B6475);
    public static final Color SLATE_DARK  = new Color(0x3D4656);
    public static final Color BORDER      = new Color(0xD8D6D2);
    public static final Color STRIPE      = new Color(0xF8F7F5);
    public static final Color SELECT      = new Color(0xF6E7C1);
    public static final Color ROSE_TEXT   = new Color(0xE9C9CE);
    public static final Color GREEN       = new Color(0x2E7D4F);
    public static final Color RED         = new Color(0xB3261E);
    public static final Color AMBER       = new Color(0xB7791F);

    // ---------- fonts ----------
    public static Font body(int style, int size)  { return new Font("Segoe UI", style, size); }
    public static Font serif(int style, int size) { return new Font("Georgia", style, size); }
    public static Font mono(int style, int size)  { return new Font("Consolas", style, size); }

    /** Call once, before creating any window. */
    public static void install() {
        UIManager.put("OptionPane.messageFont", body(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", body(Font.PLAIN, 13));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", INK);
    }

    // ---------- small helpers ----------
    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(body(Font.BOLD, 12));
        l.setForeground(SLATE);
        return l;
    }

    private static Border fieldBorder(boolean focused) {
        int w = focused ? 2 : 1;
        int padV = focused ? 6 : 7;
        int padH = focused ? 9 : 10;
        return new CompoundBorder(
                new LineBorder(focused ? MAROON : BORDER, w, true),
                new EmptyBorder(padV, padH, padV, padH));
    }

    public static void styleField(JTextField f) {
        f.setFont(body(Font.PLAIN, 14));
        f.setForeground(INK);
        f.setBackground(Color.WHITE);
        f.setCaretColor(MAROON);
        f.setBorder(fieldBorder(false));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(true)); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(fieldBorder(false)); }
        });
    }

    /** The auto-generated code box: read-only, tinted, monospaced. */
    public static void styleCodeField(JTextField f) {
        styleField(f);
        f.setEditable(false);
        f.setBackground(GOLD_TINT);
        f.setForeground(MAROON);
        f.setFont(mono(Font.BOLD, 15));
    }

    public static void styleCombo(JComboBox<String> c) {
        c.setFont(body(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        c.setForeground(INK);
        c.setBorder(new LineBorder(BORDER, 1, true));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------- components ----------

    /** Maroon banner with a gold rule along the bottom edge. */
    public static class HeaderPanel extends JPanel {
        public HeaderPanel(LayoutManager lm) {
            super(lm);
            setBackground(MAROON);
            setBorder(new EmptyBorder(18, 30, 22, 30));
        }
        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            g.setColor(GOLD);
            g.fillRect(0, getHeight() - 4, getWidth(), 4);
        }
    }

    /** White rounded card with a thin border and a soft drop shadow. */
    public static class Card extends JPanel {
        public Card(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(new EmptyBorder(18, 22, 22, 22));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(0, 0, 0, 16));
            g2.fillRoundRect(2, 3, w - 5, h - 4, 18, 18);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w - 3, h - 4, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, w - 4, h - 5, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Flat rounded button that darkens on hover and press. */
    public static class RoundButton extends JButton {
        private final Color base;
        private boolean hover, pressed;

        public RoundButton(String text, Color base, Color textColor) {
            super(text);
            this.base = base;
            setForeground(textColor);
            setFont(body(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(116, 40));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e)  { hover = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)   { hover = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e)  { pressed = true;  repaint(); }
                @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = pressed ? base.darker().darker() : hover ? base.darker() : base;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- table styling ----------

    public static void styleTable(JTable t, int salaryCol, int statusCol) {
        t.setFont(body(Font.PLAIN, 13));
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(SELECT);
        t.setSelectionForeground(INK);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 40));
        h.setDefaultRenderer(new HeaderRenderer());

        t.setDefaultRenderer(Object.class, new RowRenderer(salaryCol, statusCol));
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, false, false, row, col);
            setBackground(MAROON_DARK);
            setForeground(Color.WHITE);
            setFont(body(Font.BOLD, 13));
            setHorizontalAlignment(LEFT);
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 3, 0, GOLD),
                    new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    private static class RowRenderer extends DefaultTableCellRenderer {
        private final int salaryCol, statusCol;
        private final DecimalFormat money = new DecimalFormat("#,##0.00");

        RowRenderer(int salaryCol, int statusCol) {
            this.salaryCol = salaryCol;
            this.statusCol = statusCol;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, false, row, col);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setBackground(sel ? SELECT : (row % 2 == 0 ? Color.WHITE : STRIPE));
            setForeground(INK);
            setFont(body(Font.PLAIN, 13));
            setHorizontalAlignment(LEFT);

            if (col == salaryCol && value instanceof Number) {
                setText("\u20B1" + money.format(((Number) value).doubleValue()));
                setHorizontalAlignment(RIGHT);
            } else if (col == statusCol && value != null) {
                String s = value.toString();
                setText("\u25CF " + s);
                setFont(body(Font.BOLD, 13));
                setForeground(statusColor(s));
            } else if (col == 0) {
                setFont(mono(Font.BOLD, 13));
                setForeground(MAROON);
            }
            return this;
        }

        private Color statusColor(String s) {
            switch (s) {
                case "Active":   return GREEN;
                case "On Leave": return AMBER;
                case "Resigned": return RED;
                default:         return SLATE;
            }
        }
    }
}
