import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/**
 * Compact, accessible icon-only appearance switch.
 * Moon in light mode means "Switch to dark"; sun in dark means "Switch to light".
 * Colors are read at paint time so it tracks the current Theme palette.
 */
public final class ThemeToggle extends JButton {
    public ThemeToggle() {
        setPreferredSize(new Dimension(40, 40));
        setMinimumSize(new Dimension(40, 40));
        setMaximumSize(new Dimension(40, 40));
        setFocusable(true);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        updateDescription();
    }

    public void updateDescription() {
        String action = Theme.isDark() ? "Switch to light mode" : "Switch to dark mode";
        setToolTipText(action);
        getAccessibleContext().setAccessibleName(action);
        getAccessibleContext().setAccessibleDescription("Toggle the application appearance");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? Theme.HOVER_ROW : Theme.CARD);
            g2.fillRoundRect(1, 1, getWidth()-2, getHeight()-2, 10, 10);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(hasFocus() ? Theme.TEAL : Theme.CARD_LINE);
            g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 10, 10);

            g2.setColor(Theme.TEXT);
            int x = getWidth()/2, y = getHeight()/2;
            if (Theme.isDark()) {
                // Sun: selecting this action switches to light appearance.
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Float(x-4.5f,y-4.5f,9,9));
                for (int i=0;i<8;i++) {
                    double a = i*Math.PI/4;
                    int x1 = x+(int)Math.round(Math.cos(a)*8);
                    int y1 = y+(int)Math.round(Math.sin(a)*8);
                    int x2 = x+(int)Math.round(Math.cos(a)*11);
                    int y2 = y+(int)Math.round(Math.sin(a)*11);
                    g2.drawLine(x1,y1,x2,y2);
                }
            } else {
                // Moon: selecting this action switches to dark appearance.
                java.awt.geom.Area moon = new java.awt.geom.Area(
                        new Ellipse2D.Float(x-9,y-9,18,18));
                moon.subtract(new java.awt.geom.Area(
                        new Ellipse2D.Float(x-3,y-12,17,17)));
                g2.fill(moon);
            }
        } finally {
            g2.dispose();
        }
    }
}
