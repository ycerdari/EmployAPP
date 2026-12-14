import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/** Themed text field, dropdown, button and scrollbar. */
public final class Controls {
    private Controls() {}

    // ==================================================================
    //  Text field (rounded, with placeholder text)
    // ==================================================================
    public static class TextField extends JTextField {
        private final String placeholder;
        private boolean searchIcon = false;
        private boolean well = false;

        public TextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(Theme.sans(Font.PLAIN, 13));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        /** Search style: darker fill and a magnifier icon on the left. */
        public TextField asSearch() {
            searchIcon = true;
            well = true;
            setBorder(new EmptyBorder(0, 44, 0, 14));
            return this;
        }

        @Override public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, 38);
        }
        @Override public Color getForeground() { return Theme.TEXT; }
        @Override public Color getCaretColor() { return Theme.TEAL_TEXT; }
        @Override public Color getSelectionColor() { return Theme.TEAL; }
        @Override public Color getSelectedTextColor() { return Color.WHITE; }
        @Override public Color getDisabledTextColor() { return Theme.TEXT_SUBTLE; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(well || !isEditable() ? Theme.WELL : Theme.INPUT_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 8, 8));
            g2.dispose();

            super.paintComponent(g);

            Graphics2D g3 = Theme.smooth(g);
            if (getText().isEmpty() && placeholder != null) {
                g3.setFont(getFont());
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.setColor(Theme.PLACEHOLDER);
                g3.drawString(placeholder, getInsets().left, y);
            }
            if (searchIcon) {
                Icons.SEARCH.paint(g3, 24, getHeight() / 2f, 18, Theme.TEXT_SUBTLE);
            }
            g3.dispose();
        }

        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            boolean focus = hasFocus();
            g2.setStroke(new BasicStroke(focus ? 1.6f : 1f));
            g2.setColor(focus ? Theme.TEAL_TEXT : Theme.INPUT_BORDER);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 8, 8));
            g2.dispose();
        }
    }

    // ==================================================================
    //  Dropdown
    // ==================================================================
    public static class Combo extends JComboBox<String> {
        private final boolean well;

        public Combo(boolean well, String... items) {
            super(items);
            this.well = well;
            setUI(new ComboUI());
            setOpaque(false);
            setFont(Theme.sans(Font.PLAIN, 13));
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setRenderer(new ItemRenderer());
            setMaximumRowCount(8);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        public Combo(String... items) { this(false, items); }

        @Override public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, 38);
        }
        @Override public Color getForeground() { return Theme.TEXT; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(well ? Theme.WELL : Theme.INPUT_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 8, 8));
            g2.dispose();
            super.paintComponent(g);
        }
        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            boolean active = hasFocus() || isPopupVisible();
            g2.setStroke(new BasicStroke(active ? 1.6f : 1f));
            g2.setColor(active ? Theme.TEAL_TEXT : Theme.INPUT_BORDER);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 8, 8));
            g2.dispose();
        }
    }

    private static class ItemRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, selected, false);
            setFont(Theme.sans(Font.PLAIN, 13));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            if (index == -1) {            // the closed box
                setOpaque(false);
                setForeground(Theme.TEXT);
            } else {                      // the open list
                setOpaque(true);
                setBackground(selected ? Theme.SELECT_ROW : Theme.CARD);
                setForeground(selected ? Theme.TEAL_TEXT : Theme.TEXT);
            }
            return this;
        }
    }

    private static class ComboUI extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.smooth(g);
                    Icons.CHEVRON_DOWN.paint(g2, getWidth() / 2f, getHeight() / 2f, 18, Theme.TEXT_SUBTLE);
                    g2.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setOpaque(false);
            b.setFocusable(false);
            return b;
        }
        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
        @Override protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override protected JScrollPane createScroller() {
                    JScrollPane sp = super.createScroller();
                    styleScroll(sp);
                    sp.setBorder(null);
                    return sp;
                }
            };
            popup.setBorder(new Border() {
                @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                    g.setColor(Theme.INPUT_BORDER);
                    g.drawRect(x, y, w - 1, h - 1);
                }
                @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
                @Override public boolean isBorderOpaque() { return true; }
            });
            return popup;
        }
    }

    // ==================================================================
    //  Button (primary / outline / danger / toggle)
    // ==================================================================
    public static class Button extends JButton {
        public enum Kind { PRIMARY, OUTLINE, DANGER, DANGER_GHOST, TOGGLE }

        private final Kind kind;
        private Icons.Painter icon;
        private boolean hover, pressed;

        public Button(String text, Kind kind, Icons.Painter icon) {
            super(text);
            this.kind = kind;
            this.icon = icon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(Theme.sans(Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        public void setIconPainter(Icons.Painter p) { icon = p; repaint(); }

        @Override public void setEnabled(boolean b) {
            super.setEnabled(b);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override public Dimension getMinimumSize() { return getPreferredSize(); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            int textW = fm.stringWidth(getText());
            if (kind == Kind.TOGGLE) return new Dimension(7 + 32 + 10 + textW + 20, 42);
            return new Dimension(28 + textW + (icon != null ? 24 : 0), 38);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            int w = getWidth(), h = getHeight();
            if (!isEnabled()) g2.setComposite(AlphaComposite.SrcOver.derive(0.45f));

            Color fill = null, border = null, text = Theme.TEXT, iconColor;
            switch (kind) {
                case PRIMARY:
                    fill = pressed ? Theme.TEAL : hover ? Theme.TEAL_HOVER : Theme.TEAL;
                    text = Color.WHITE;
                    break;
                case DANGER:
                    fill = pressed ? Theme.DANGER.darker().darker() : hover ? Theme.DANGER.darker() : Theme.DANGER;
                    text = Color.WHITE;
                    break;
                case OUTLINE:
                    fill = hover ? Theme.alpha(Theme.TEXT, 0.06f) : null;
                    border = Theme.OUTLINE_BORDER;
                    text = Theme.TEXT;
                    break;
                case DANGER_GHOST:
                    fill = hover ? Theme.alpha(Theme.DANGER, 0.14f) : null;
                    text = Theme.DANGER;
                    break;
                case TOGGLE:
                    fill = hover ? Theme.TOGGLE_BG.brighter() : Theme.TOGGLE_BG;
                    border = Theme.TOGGLE_BORDER;
                    text = Theme.HEADER_TEXT;
                    break;
            }
            iconColor = text;

            if (fill != null) {
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 8, 8));
            }
            if (border != null) {
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(border);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2, h - 2, 8, 8));
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(getText());
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

            if (kind == Kind.TOGGLE) {
                int tile = 32;
                g2.setColor(Theme.TOGGLE_ICON_BG);
                g2.fill(new RoundRectangle2D.Float(7, (h - tile) / 2f, tile, tile, 16, 16));
                if (icon != null) icon.paint(g2, 7 + tile / 2f, h / 2f, 18, Theme.TEAL_TEXT);
                g2.setColor(text);
                g2.drawString(getText(), 7 + tile + 10, ty);
            } else {
                int iconBox = icon != null ? 26 : 0;
                int startX = (w - (iconBox + textW)) / 2;
                if (icon != null) icon.paint(g2, startX + 9, h / 2f, 18, iconColor);
                g2.setColor(text);
                g2.drawString(getText(), startX + iconBox, ty);
            }
            if (hasFocus() && isEnabled()) {
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(kind == Kind.PRIMARY ? Color.WHITE : Theme.TEAL_TEXT);
                g2.drawRoundRect(3, 3, w-7, h-7, 6, 6);
            }
            g2.dispose();
        }
    }

    // ==================================================================
    //  Slim rounded scrollbars
    // ==================================================================
    public static void styleScroll(JScrollPane sp) {
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        for (JScrollBar bar : new JScrollBar[]{sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
            if (bar == null) continue;      // some scroll panes (like a dropdown's list) have no horizontal bar
            bar.setUI(new ScrollBarUI());
            bar.setOpaque(false);
        }
    }

    private static class ScrollBarUI extends BasicScrollBarUI {
        private JButton none() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        @Override protected JButton createDecreaseButton(int o) { return none(); }
        @Override protected JButton createIncreaseButton(int o) { return none(); }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(isThumbRollover() || isDragging ? Theme.THUMB_HOVER : Theme.THUMB);
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 10, 10));
            g2.dispose();
        }
        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(12, 12); }
    }
}
