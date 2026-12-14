import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** The "Employee records" table: avatar + name, contact lines and status pills. */
public class EmployeeTable extends JTable {

    private static final String[] HEADERS = {"EMPLOYEE", "DEPARTMENT", "POSITION", "CONTACT", "DATE HIRED", "STATUS", ""};
    private static final int[] WIDTHS = {300, 150, 190, 270, 130, 130, 56};

    private final Model model = new Model();
    private final TableRowSorter<Model> sorter = new TableRowSorter<>(model);
    private int hoverRow = -1;

    public EmployeeTable() {
        super();
        setModel(model);
        setRowSorter(sorter);
        setOpaque(false);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setRowHeight(70);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        setDefaultRenderer(Object.class, new Cells());
        setFocusable(true);
        for (int i = 0; i < WIDTHS.length; i++) getColumnModel().getColumn(i).setPreferredWidth(WIDTHS[i]);
        getColumnModel().getColumn(WIDTHS.length - 1).setMaxWidth(56);

        JTableHeader header = getTableHeader();
        header.setOpaque(false);
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setDefaultRenderer(new HeaderCell());
        header.setPreferredSize(new Dimension(10, 48));

        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                if (r != hoverRow) { hoverRow = r; repaint(); }
                setCursor(Cursor.getPredefinedCursor(r >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
            @Override public void mouseExited(MouseEvent e) { hoverRow = -1; repaint(); }
        };
        addMouseMotionListener(hover);
        addMouseListener(hover);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setFont(Theme.sans(Font.PLAIN, 14));
            FontMetrics fm = g2.getFontMetrics();
            String msg = "No employees to show";
            g2.setColor(Theme.TEXT_SUBTLE);
            g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
            g2.dispose();
        }
    }

    // ---------------- data ----------------
    public void setEmployees(List<Employee> list) { model.setData(list); }
    public List<Employee> getEmployees() { return model.data; }
    public int totalCount() { return model.data.size(); }

    public Employee getSelectedEmployee() {
        int r = getSelectedRow();
        return r == -1 ? null : model.data.get(convertRowIndexToModel(r));
    }

    /** Shows only rows that match the search text and the department. */
    public void setFilter(String query, String department) {
        final String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        final String dept = department == null ? "" : department;
        sorter.setRowFilter(new RowFilter<Model, Integer>() {
            @Override public boolean include(Entry<? extends Model, ? extends Integer> entry) {
                Employee e = model.data.get(entry.getIdentifier());
                if (!dept.isEmpty() && !dept.equalsIgnoreCase(nz(e.getDepartment()))) return false;
                if (q.isEmpty()) return true;
                String hay = (e.getEmpId() + " " + fullName(e) + " " + nz(e.getEmail()) + " " + nz(e.getDepartment())
                        + " " + nz(e.getPosition()) + " " + nz(e.getContactNo()) + " " + nz(e.getEmploymentType())).toLowerCase(java.util.Locale.ROOT);
                return hay.contains(q);
            }
        });
    }

    // ---------------- helpers shared with the form ----------------
    public static String nz(String s) { return s == null ? "" : s; }

    public static String fullName(Employee e) {
        return (nz(e.getFirstName()) + " " + nz(e.getLastName())).trim();
    }

    static String initials(Employee e) {
        String f = nz(e.getFirstName()).trim(), l = nz(e.getLastName()).trim();
        String a = f.isEmpty() ? "" : f.substring(0, 1);
        String b = l.isEmpty() ? "" : l.substring(0, 1);
        return (a + b).toUpperCase();
    }

    static String prettyPhone(String raw) {
        String d = nz(raw).replaceAll("\\D", "");
        if (d.length() == 11) return d.substring(0, 4) + " " + d.substring(4, 7) + " " + d.substring(7);
        return nz(raw);
    }

    static String statusLabel(String s) {
        String t = nz(s).trim();
        return t.equalsIgnoreCase("on leave") ? "On leave" : t;
    }

    // ---------------- model ----------------
    private static class Model extends AbstractTableModel {
        private List<Employee> data = new ArrayList<>();
        void setData(List<Employee> list) {
            data = new ArrayList<>(list);
            fireTableChanged(new TableModelEvent(this));
        }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return HEADERS.length; }
        @Override public String getColumnName(int c) { return HEADERS[c]; }
        @Override public Object getValueAt(int r, int c) { return data.get(r); }
        @Override public boolean isCellEditable(int r, int c) { return false; }
    }

    // ---------------- header cell ----------------
    private static class HeaderCell extends JComponent implements TableCellRenderer {
        private String text = "";
        private int col;
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            text = v == null ? "" : v.toString();
            col = c;
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.CARD);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.CARD_LINE);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.setFont(Theme.sans(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(Theme.LABEL);
            Theme.drawTracked(g2, text, col == 0 ? 32 : 12, y, 1.3f);
            g2.dispose();
        }
    }

    // ---------------- body cells ----------------
    private class Cells extends JComponent implements TableCellRenderer {
        private Employee emp;
        private int col;
        private boolean selected, hovered;

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int c) {
            emp = (Employee) v;
            col = c;
            selected = sel;
            hovered = row == hoverRow;
            return this;
        }

        private int baseline(FontMetrics fm, int centerY) {
            return centerY - fm.getHeight() / 2 + fm.getAscent();
        }

        @Override protected void paintComponent(Graphics g) {
            if (emp == null) return;
            Graphics2D g2 = Theme.smooth(g);
            int w = getWidth(), h = getHeight();

            if (selected) { g2.setColor(Theme.SELECT_ROW); g2.fillRect(0, 0, w, h); }
            else if (hovered) { g2.setColor(Theme.HOVER_ROW); g2.fillRect(0, 0, w, h); }
            g2.setColor(Theme.CARD_LINE);
            g2.fillRect(0, h - 1, w, 1);

            int padL = col == 0 ? 32 : 12;
            int maxW = w - padL - 10;
            FontMetrics fm;

            switch (col) {
                case 0: {
                    int d = 42, ax = padL, ay = (h - d) / 2;
                    g2.setColor(Theme.AVATAR_BG);
                    g2.fillOval(ax, ay, d, d);
                    g2.setFont(Theme.sans(Font.BOLD, 13));
                    fm = g2.getFontMetrics();
                    String ini = initials(emp);
                    g2.setColor(Theme.AVATAR_FG);
                    g2.drawString(ini, ax + (d - fm.stringWidth(ini)) / 2, ay + (d - fm.getHeight()) / 2 + fm.getAscent());

                    int tx = ax + d + 14;
                    g2.setFont(Theme.sans(Font.BOLD, 14));
                    fm = g2.getFontMetrics();
                    g2.setColor(Theme.TEXT);
                    g2.drawString(Theme.fit(fm, fullName(emp), w - tx - 10), tx, baseline(fm, h / 2 - 9));
                    g2.setFont(Theme.mono(Font.PLAIN, 11));
                    fm = g2.getFontMetrics();
                    g2.setColor(Theme.TEXT_SUBTLE);
                    g2.drawString(emp.getEmpId(), tx, baseline(fm, h / 2 + 11));
                    break;
                }
                case 1:
                case 2:
                case 4: {
                    String t = col == 1 ? emp.getDepartment() : col == 2 ? emp.getPosition() : emp.getDateHired();
                    g2.setFont(Theme.sans(Font.PLAIN, 14));
                    fm = g2.getFontMetrics();
                    g2.setColor(Theme.TEXT_MUTED);
                    g2.drawString(Theme.fit(fm, nz(t), maxW), padL, baseline(fm, h / 2));
                    break;
                }
                case 3: {
                    g2.setFont(Theme.sans(Font.PLAIN, 13));
                    fm = g2.getFontMetrics();
                    g2.setColor(Theme.TEXT_MUTED);
                    g2.drawString(Theme.fit(fm, nz(emp.getEmail()), maxW), padL, baseline(fm, h / 2 - 9));
                    g2.setFont(Theme.sans(Font.PLAIN, 12));
                    fm = g2.getFontMetrics();
                    g2.setColor(Theme.TEXT_SUBTLE);
                    g2.drawString(prettyPhone(emp.getContactNo()), padL, baseline(fm, h / 2 + 11));
                    break;
                }
                case 5: {
                    String label = statusLabel(emp.getStatus());
                    String key = label.toLowerCase();
                    Color bg = Theme.OFF_BG, fg = Theme.OFF_FG;
                    if (key.equals("active")) { bg = Theme.ACTIVE_BG; fg = Theme.ACTIVE_FG; }
                    else if (key.startsWith("on")) { bg = Theme.LEAVE_BG; fg = Theme.LEAVE_FG; }
                    g2.setFont(Theme.sans(Font.BOLD, 12));
                    fm = g2.getFontMetrics();
                    int pw = fm.stringWidth(label) + 28, ph = 28;
                    g2.setColor(bg);
                    g2.fillRoundRect(padL, (h - ph) / 2, pw, ph, ph, ph);
                    g2.setColor(fg);
                    g2.drawString(label, padL + 14, baseline(fm, h / 2));
                    break;
                }
                default: {
                    Icons.CHEVRON_RIGHT.paint(g2, w / 2f, h / 2f, 20,
                            selected ? Theme.TEAL_TEXT : Theme.TEXT_SUBTLE);
                }
            }
            g2.dispose();
        }
    }
}
