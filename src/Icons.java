import javax.swing.JComponent;
import java.awt.*;
import java.awt.geom.*;
import java.util.function.Supplier;

/** Tiny vector icons, drawn with code so no image files are needed. */
public final class Icons {
    private Icons() {}

    public interface Painter {
        void paint(Graphics2D g, float cx, float cy, float s, Color c);
    }

    private static void pen(Graphics2D g, float s, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(Math.max(1.5f, s * 0.095f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    public static final Painter PLUS = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        float r = s * 0.32f;
        g.draw(new Line2D.Float(cx - r, cy, cx + r, cy));
        g.draw(new Line2D.Float(cx, cy - r, cx, cy + r));
    };

    public static final Painter CHECK = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        Path2D p = new Path2D.Float();
        p.moveTo(cx - 0.30f * s, cy + 0.02f * s);
        p.lineTo(cx - 0.08f * s, cy + 0.24f * s);
        p.lineTo(cx + 0.32f * s, cy - 0.22f * s);
        g.draw(p);
    };

    public static final Painter TRASH = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        g.draw(new Line2D.Float(cx - 0.36f * s, cy - 0.24f * s, cx + 0.36f * s, cy - 0.24f * s));
        Path2D lid = new Path2D.Float();
        lid.moveTo(cx - 0.12f * s, cy - 0.24f * s);
        lid.lineTo(cx - 0.12f * s, cy - 0.38f * s);
        lid.lineTo(cx + 0.12f * s, cy - 0.38f * s);
        lid.lineTo(cx + 0.12f * s, cy - 0.24f * s);
        g.draw(lid);
        Path2D body = new Path2D.Float();
        body.moveTo(cx - 0.28f * s, cy - 0.14f * s);
        body.lineTo(cx - 0.23f * s, cy + 0.38f * s);
        body.lineTo(cx + 0.23f * s, cy + 0.38f * s);
        body.lineTo(cx + 0.28f * s, cy - 0.14f * s);
        g.draw(body);
    };

    public static final Painter SEARCH = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        float r = s * 0.28f;
        g.draw(new Ellipse2D.Float(cx - 0.10f * s - r, cy - 0.10f * s - r, 2 * r, 2 * r));
        g.draw(new Line2D.Float(cx + 0.12f * s, cy + 0.12f * s, cx + 0.40f * s, cy + 0.40f * s));
    };

    public static final Painter SUN = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        float r = s * 0.17f;
        g.draw(new Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            float x1 = cx + (float) Math.cos(a) * s * 0.30f, y1 = cy + (float) Math.sin(a) * s * 0.30f;
            float x2 = cx + (float) Math.cos(a) * s * 0.43f, y2 = cy + (float) Math.sin(a) * s * 0.43f;
            g.draw(new Line2D.Float(x1, y1, x2, y2));
        }
    };

    public static final Painter MOON = (g, cx, cy, s, c) -> {
        g.setColor(c);
        Area moon = new Area(new Ellipse2D.Float(cx - 0.34f * s, cy - 0.34f * s, 0.68f * s, 0.68f * s));
        moon.subtract(new Area(new Ellipse2D.Float(cx - 0.12f * s, cy - 0.46f * s, 0.62f * s, 0.62f * s)));
        g.fill(moon);
    };

    public static final Painter CHEVRON_RIGHT = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        Path2D p = new Path2D.Float();
        p.moveTo(cx - 0.12f * s, cy - 0.26f * s);
        p.lineTo(cx + 0.14f * s, cy);
        p.lineTo(cx - 0.12f * s, cy + 0.26f * s);
        g.draw(p);
    };

    public static final Painter CHEVRON_DOWN = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        Path2D p = new Path2D.Float();
        p.moveTo(cx - 0.26f * s, cy - 0.10f * s);
        p.lineTo(cx, cy + 0.16f * s);
        p.lineTo(cx + 0.26f * s, cy - 0.10f * s);
        g.draw(p);
    };

    /** The app logo: list lines with a small plus. */
    public static final Painter LOGO = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        g.draw(new Line2D.Float(cx - 0.40f * s, cy - 0.28f * s, cx - 0.06f * s, cy - 0.28f * s));
        g.draw(new Line2D.Float(cx - 0.40f * s, cy + 0.02f * s, cx + 0.40f * s, cy + 0.02f * s));
        g.draw(new Line2D.Float(cx - 0.40f * s, cy + 0.32f * s, cx + 0.40f * s, cy + 0.32f * s));
        g.draw(new Line2D.Float(cx + 0.18f * s, cy - 0.28f * s, cx + 0.42f * s, cy - 0.28f * s));
        g.draw(new Line2D.Float(cx + 0.30f * s, cy - 0.40f * s, cx + 0.30f * s, cy - 0.16f * s));
    };

    public static final Painter USERS = (g, cx, cy, s, c) -> {
        pen(g, s, c);
        // front person
        g.draw(new Ellipse2D.Float(cx - 0.30f * s, cy - 0.40f * s, 0.34f * s, 0.34f * s));
        Path2D body = new Path2D.Float();
        body.moveTo(cx - 0.42f * s, cy + 0.38f * s);
        body.curveTo(cx - 0.42f * s, cy + 0.04f * s, cx + 0.16f * s, cy + 0.04f * s, cx + 0.16f * s, cy + 0.38f * s);
        g.draw(body);
        // person behind
        g.draw(new Arc2D.Float(cx + 0.06f * s, cy - 0.36f * s, 0.28f * s, 0.28f * s, 70, 220, Arc2D.OPEN));
        Path2D back = new Path2D.Float();
        back.moveTo(cx + 0.26f * s, cy + 0.06f * s);
        back.curveTo(cx + 0.44f * s, cy + 0.10f * s, cx + 0.46f * s, cy + 0.26f * s, cx + 0.46f * s, cy + 0.38f * s);
        g.draw(back);
    };

    /** A component that just shows one icon. */
    public static class Glyph extends JComponent {
        private final Painter painter;
        private final int size;
        private final Supplier<Color> color;
        public Glyph(Painter painter, int size, Supplier<Color> color) {
            this.painter = painter;
            this.size = size;
            this.color = color;
            setOpaque(false);
        }
        @Override public Dimension getPreferredSize() { return new Dimension(size, size); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            painter.paint(g2, getWidth() / 2f, getHeight() / 2f, size, color.get());
            g2.dispose();
        }
    }
}
