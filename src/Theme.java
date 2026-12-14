import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * THE DESIGN FILE.
 * Every color and font of the app lives here, so this is the place to make the
 * design yours: change a hex value and the whole app follows.
 * Two palettes are included: light (the default) and dark.
 */
public final class Theme {
    private Theme() {}

    // ------------------------------------------------------------------
    //  Palette (the values are assigned in apply() below)
    // ------------------------------------------------------------------
    public static Color PAGE, HEADER_A, HEADER_B, HEADER_TEXT, HEADER_MUTED, HEADER_LINE;
    public static Color CARD, CARD_LINE, INPUT_BG, WELL, INPUT_BORDER;
    public static Color TEXT, TEXT_MUTED, TEXT_SUBTLE, LABEL, PLACEHOLDER;
    public static Color TEAL, TEAL_HOVER, TEAL_TEXT, TEAL_MINT, EYEBROW;
    public static Color LINE_START, LINE_END;
    public static Color SELECT_ROW, HOVER_ROW, TABLE_FOOT;
    public static Color DANGER, OK, WARN;
    public static Color ACTIVE_BG, ACTIVE_FG, LEAVE_BG, LEAVE_FG, OFF_BG, OFF_FG;
    public static Color AVATAR_BG, AVATAR_FG;
    public static Color THUMB, THUMB_HOVER;
    public static Color OUTLINE_BORDER, TOGGLE_BG, TOGGLE_BORDER, TOGGLE_ICON_BG;

    private static boolean dark = false;
    static { apply(false); }

    public static boolean isDark() { return dark; }
    public static void setDark(boolean d) { apply(d); }

    private static Color c(int rgb) { return new Color(rgb); }

    private static void apply(boolean d) {
        dark = d;
        if (d) {
            // The same restrained enterprise palette in a low-glare dark mode.
            PAGE = c(0x141A23);
            HEADER_A = c(0x1C2430); HEADER_B = c(0x1C2430);
            HEADER_TEXT = c(0xF2F5FA); HEADER_MUTED = c(0x9CAABC); HEADER_LINE = c(0x344050);
            CARD = c(0x1C2430); CARD_LINE = c(0x354151);
            INPUT_BG = c(0x202B38); WELL = c(0x17202B); INPUT_BORDER = c(0x455468);
            TEXT = c(0xF2F5FA); TEXT_MUTED = c(0xB2C0D0); TEXT_SUBTLE = c(0x93A4B8);
            LABEL = c(0xC0CAD7); PLACEHOLDER = c(0x8293A7);
            TEAL = c(0x426EA6); TEAL_HOVER = c(0x5481BD); TEAL_TEXT = c(0xA9C7F5);
            TEAL_MINT = c(0xB8D3FF); EYEBROW = c(0xA5BADD);
            LINE_START = c(0x426EA6); LINE_END = c(0x426EA6);
            SELECT_ROW = c(0x263D55); HOVER_ROW = c(0x263242); TABLE_FOOT = c(0x1A2330);
            DANGER = c(0xF19AA1); OK = c(0x7BD4AE); WARN = c(0xE6C47D);
            ACTIVE_BG = c(0x254638); ACTIVE_FG = c(0x9BE8BE);
            LEAVE_BG = c(0x524526); LEAVE_FG = c(0xF5D58A);
            OFF_BG = c(0x354253); OFF_FG = c(0xCFD8E5);
            AVATAR_BG = c(0x35465B); AVATAR_FG = c(0xD9E6F5);
            THUMB = c(0x4C5A6E); THUMB_HOVER = c(0x6C809B);
            OUTLINE_BORDER = c(0x5B6F88);
            TOGGLE_BG = c(0x263242); TOGGLE_BORDER = c(0x455468); TOGGLE_ICON_BG = c(0x344357);
        } else {
            // Calibrated corporate palette: navy typography, cool neutrals, restrained blue.
            PAGE = c(0xF4F6FA);
            HEADER_A = c(0xFFFFFF); HEADER_B = c(0xFFFFFF);
            HEADER_TEXT = c(0x17243A); HEADER_MUTED = c(0x64748B); HEADER_LINE = c(0xE4E9F0);
            CARD = c(0xFFFFFF); CARD_LINE = c(0xE3E9F0);
            INPUT_BG = c(0xFFFFFF); WELL = c(0xF6F8FB); INPUT_BORDER = c(0xC9D3E0);
            TEXT = c(0x18263C); TEXT_MUTED = c(0x526279); TEXT_SUBTLE = c(0x607087);
            LABEL = c(0x55657B); PLACEHOLDER = c(0x66768A);
            TEAL = c(0x254D85); TEAL_HOVER = c(0x193F73); TEAL_TEXT = c(0x254D85);
            TEAL_MINT = c(0x254D85); EYEBROW = c(0x4B6486);
            LINE_START = c(0x254D85); LINE_END = c(0x254D85);
            SELECT_ROW = c(0xEAF1FC); HOVER_ROW = c(0xF6F9FD); TABLE_FOOT = c(0xFAFBFD);
            DANGER = c(0xB5434F); OK = c(0x247451); WARN = c(0x966818);
            ACTIVE_BG = c(0xE4F5EC); ACTIVE_FG = c(0x23714E);
            LEAVE_BG = c(0xFFF3D8); LEAVE_FG = c(0x8B6013);
            OFF_BG = c(0xEDF0F5); OFF_FG = c(0x526176);
            AVATAR_BG = c(0xE7EDF5); AVATAR_FG = c(0x435873);
            THUMB = c(0xC7D1DD); THUMB_HOVER = c(0x97A8BC);
            OUTLINE_BORDER = c(0xC6D1DF);
            TOGGLE_BG = c(0xF5F7FB); TOGGLE_BORDER = c(0xD3DBE6); TOGGLE_ICON_BG = c(0xE9EFF7);
        }
    }

    // ------------------------------------------------------------------
    //  Fonts: Inter + JetBrains Mono if installed (that is what the Figma
    //  design uses), otherwise Segoe UI + Consolas, otherwise Java defaults.
    // ------------------------------------------------------------------
    private static final Set<String> FAMILIES = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));

    private static String pick(String... names) {
        for (String n : names) if (FAMILIES.contains(n)) return n;
        return names[names.length - 1];
    }

    public static final String SANS = pick("Segoe UI Variable Text", "Segoe UI", "Inter", "Aptos", "Dialog");
    public static final String MONO = pick("JetBrains Mono", "Consolas", "Monospaced");

    public static Font sans(int style, int size) { return new Font(SANS, style, size); }
    public static Font mono(int style, int size) { return new Font(MONO, style, size); }

    // ------------------------------------------------------------------
    //  Drawing helpers
    // ------------------------------------------------------------------
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static Color alpha(Color c, float a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.round(255 * a));
    }

    /** Cuts text with "..." so it fits in maxWidth pixels. */
    public static String fit(FontMetrics fm, String s, int maxWidth) {
        if (s == null) return "";
        if (fm.stringWidth(s) <= maxWidth) return s;
        String dots = "...";
        int end = s.length();
        while (end > 0 && fm.stringWidth(s.substring(0, end) + dots) > maxWidth) end--;
        return s.substring(0, end) + dots;
    }

    /** Width of text when every letter gets extra spacing ("letter-spacing"). */
    public static int trackedWidth(FontMetrics fm, String s, float tracking) {
        float w = 0;
        for (int i = 0; i < s.length(); i++) w += fm.charWidth(s.charAt(i)) + tracking;
        return Math.round(w - tracking);
    }

    /** Draws spaced-out letters, returns the x where the text ended. */
    public static int drawTracked(Graphics2D g, String s, int x, int y, float tracking) {
        FontMetrics fm = g.getFontMetrics();
        float cx = x;
        for (int i = 0; i < s.length(); i++) {
            g.drawString(String.valueOf(s.charAt(i)), cx, y);
            cx += fm.charWidth(s.charAt(i)) + tracking;
        }
        return Math.round(cx - tracking);
    }

    /** Stacks components in one column; each one stretches to full width. */
    public static JPanel stack(JComponent... rows) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTH;
        for (int i = 0; i < rows.length; i++) {
            gc.gridy = i;
            p.add(rows[i], gc);
        }
        return p;
    }

    // ------------------------------------------------------------------
    //  Small themed building blocks
    // ------------------------------------------------------------------

    /** A panel filled with one theme color (re-reads the color every paint). */
    public static class Surface extends JPanel {
        private final Supplier<Color> color;
        public Surface(LayoutManager lm, Supplier<Color> color) {
            super(lm);
            this.color = color;
            setOpaque(true);
        }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(color.get());
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    /** The rounded white/navy panels (form card, directory card). */
    public static class Card extends JPanel {
        private static final int RADIUS = 6;
        public Card(LayoutManager lm, Insets padding) {
            super(lm);
            setOpaque(false);
            if (padding != null) setBorder(new EmptyBorder(padding));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, RADIUS * 2, RADIUS * 2));
            g2.setColor(CARD_LINE);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, RADIUS * 2, RADIUS * 2));
            g2.dispose();
        }
        @Override protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), RADIUS * 2, RADIUS * 2));
            super.paintChildren(g2);
            g2.dispose();
        }
    }

    /** A thin horizontal line inside a card. */
    public static class Divider extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(1, 1); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 1); }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(CARD_LINE);
            g.fillRect(0, 0, getWidth(), 1);
        }
    }

    /** A JLabel whose color follows the theme. */
    public static class Label extends JLabel {
        private final Supplier<Color> color;
        public Label(String text, Font font, Supplier<Color> color) {
            super(text);
            this.color = color;
            setFont(font);
        }
        @Override public Color getForeground() {
            return color == null ? super.getForeground() : color.get();
        }
    }

    /** Small UPPERCASE text with spaced letters (eyebrows, field labels, headers). */
    public static class Tracked extends JComponent {
        private String text;
        private final Supplier<Color> color;
        private final float tracking;
        private boolean required;
        private int align = SwingConstants.LEFT;

        public Tracked(String text, Font font, Supplier<Color> color, float tracking) {
            this.text = text;
            this.color = color;
            this.tracking = tracking;
            setFont(font);
            setOpaque(false);
        }
        public Tracked required() { required = true; return this; }
        public Tracked align(int swingAlign) { align = swingAlign; return this; }
        public void setText(String t) { text = t; revalidate(); repaint(); }

        private String shown() { return required ? text + " *" : text; }

        @Override public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(trackedWidth(fm, shown(), tracking) + 2, fm.getHeight());
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            int total = trackedWidth(fm, shown(), tracking);
            int x = align == SwingConstants.RIGHT ? getWidth() - total - 1 : 0;
            g2.setColor(color.get());
            int end = drawTracked(g2, text, x, y, tracking);
            if (required) {
                g2.setColor(TEAL_TEXT);
                drawTracked(g2, " *", end + Math.round(tracking), y, tracking);
            }
            g2.dispose();
        }
    }
}
