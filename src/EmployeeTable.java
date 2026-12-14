import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Compact, sortable employee masterfile directory with a dedicated code column. */
public class EmployeeTable extends JTable {

    private static final String[] HEADERS = {"Code", "Employee", "Department", "Position", "Contact", "Date hired", "Status"};
    private static final int[] WIDTHS = {105, 180, 135, 155, 220, 105, 105};
    private static final int[] MIN_WIDTHS = {82, 120, 92, 110, 130, 88, 80};

    private final Model model = new Model();
    private final TableRowSorter<Model> sorter = new TableRowSorter<>(model);
    private int hoverRow = -1;

    public EmployeeTable() {
        super();
        setModel(model);
        setRowSorter(sorter);
        sorter.setSortsOnUpdates(true);
        setOpaque(false);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setRowHeight(48);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        setDefaultRenderer(String.class, new Cells());
        setFocusable(true);
        for (int i = 0; i < WIDTHS.length; i++) {
            TableColumn c = getColumnModel().getColumn(i);
            c.setPreferredWidth(WIDTHS[i]);
            c.setMinWidth(MIN_WIDTHS[i]);
        }

        JTableHeader header = getTableHeader();
        header.setOpaque(false);
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
        header.setDefaultRenderer(new HeaderCell());
        header.setPreferredSize(new Dimension(10, 38));
        sorter.addRowSorterListener(e -> header.repaint());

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
                if (!dept.isEmpty() && !dept.equalsIgnoreCase(nz(e.getDepartment()).trim())) return false;
                if (q.isEmpty()) return true;
                String hay = String.join(" ", nz(e.getEmpId()), fullName(e),
                        nz(e.getLastName()) + " " + nz(e.getFirstName()),
                        nz(e.getEmail()), nz(e.getDepartment()), nz(e.getPosition()),
                        nz(e.getContactNo()), prettyPhone(e.getContactNo()),
                        nz(e.getEmploymentType()), nz(e.getStatus()), nz(e.getDateHired()))
                        .toLowerCase(java.util.Locale.ROOT);
                for (String token : q.split("\\s+"))
                    if (!hay.contains(token)) return false;
                return true;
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
        @Override public Class<?> getColumnClass(int c) { return String.class; }
        @Override public Object getValueAt(int r, int c) {
            Employee e = data.get(r);
            switch (c) {
                case 0: return nz(e.getEmpId());
                case 1: return fullName(e);
                case 2: return nz(e.getDepartment());
                case 3: return nz(e.getPosition());
                case 4: return nz(e.getEmail()) + " " + nz(e.getContactNo());
                case 5: return nz(e.getDateHired());
                case 6: return statusLabel(e.getStatus());
                default: return "";
            }
        }
        @Override public boolean isCellEditable(int r, int c) { return false; }
    }

    // ---------------- table rendering ----------------
    private class HeaderCell extends JComponent implements TableCellRenderer {
        private String text = "";
        private int col;
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean selected, boolean focus, int r, int c) {
            text = v == null ? "" : v.toString();
            col = t.convertColumnIndexToModel(c);
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = Theme.smooth(g);
            try {
                p.setColor(Theme.WELL);
                p.fillRect(0, 0, getWidth(), getHeight());
                p.setColor(Theme.CARD_LINE);
                p.fillRect(0, getHeight()-1, getWidth(), 1);
                p.setFont(Theme.sans(Font.BOLD, 12));
                p.setColor(Theme.LABEL);
                FontMetrics fm = p.getFontMetrics();
                int y = (getHeight() - fm.getHeight())/2 + fm.getAscent();
                java.util.List<? extends RowSorter.SortKey> keys = sorter.getSortKeys();
                boolean sorted = !keys.isEmpty() && keys.get(0).getColumn() == col
                        && keys.get(0).getSortOrder() != SortOrder.UNSORTED;
                String title = Theme.fit(fm, text, Math.max(0,getWidth() - (sorted ? 34 : 20)));
                p.drawString(title, 10, y);
                if (sorted) {
                    p.setColor(Theme.TEAL_TEXT);
                    int x = getWidth() - 14, cy = getHeight()/2;
                    int direction = keys.get(0).getSortOrder() == SortOrder.ASCENDING ? -1 : 1;
                    p.drawLine(x-3,cy-direction*2,x,cy+direction*2);
                    p.drawLine(x,cy+direction*2,x+3,cy-direction*2);
                }
            } finally { p.dispose(); }
        }
    }

    private class Cells extends JComponent implements TableCellRenderer {
        private Employee employee;
        private int col;
        private boolean selected, hovered;
        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                 boolean focus, int row, int column) {
            employee = model.data.get(t.convertRowIndexToModel(row));
            this.selected = selected;
            hovered = row == hoverRow;
            col = t.convertColumnIndexToModel(column);
            return this;
        }
        private int baseline(FontMetrics fm, int center) {
            return center - fm.getHeight()/2 + fm.getAscent();
        }
        private void line(Graphics2D p, String text, int x, int center, int size, int style, Color color, boolean mono) {
            p.setFont(mono ? Theme.mono(style,size) : Theme.sans(style,size));
            p.setColor(color);
            FontMetrics fm = p.getFontMetrics();
            p.drawString(Theme.fit(fm,nz(text),Math.max(0,getWidth()-x-9)),x,baseline(fm,center));
        }
        @Override protected void paintComponent(Graphics g) {
            if (employee == null) return;
            Graphics2D p = Theme.smooth(g);
            try {
                int w = getWidth(), h = getHeight(), center = h/2;
                p.setColor(selected ? Theme.SELECT_ROW : hovered ? Theme.HOVER_ROW : Theme.CARD);
                p.fillRect(0,0,w,h);
                p.setColor(Theme.CARD_LINE);
                p.fillRect(0,h-1,w,1);
                if (col == 0 && selected) {
                    p.setColor(Theme.TEAL_TEXT);
                    p.fillRect(0,0,3,h);
                }
                switch (col) {
                    case 0:
                        line(p,employee.getEmpId(),10,center,12,Font.PLAIN,Theme.TEXT,true);
                        break;
                    case 1:
                        line(p,fullName(employee),10,center,13,Font.BOLD,Theme.TEXT,false);
                        break;
                    case 2:
                        line(p,employee.getDepartment(),10,center,13,Font.PLAIN,Theme.TEXT_MUTED,false);
                        break;
                    case 3:
                        line(p,employee.getPosition(),10,center,13,Font.PLAIN,Theme.TEXT_MUTED,false);
                        break;
                    case 4:
                        line(p,employee.getEmail(),10,center-8,12,Font.PLAIN,Theme.TEXT,false);
                        line(p,prettyPhone(employee.getContactNo()),10,center+9,11,Font.PLAIN,Theme.TEXT_MUTED,false);
                        break;
                    case 5:
                        line(p,employee.getDateHired(),10,center,12,Font.PLAIN,Theme.TEXT_MUTED,false);
                        break;
                    case 6:
                        String status = statusLabel(employee.getStatus());
                        Color color = "Active".equalsIgnoreCase(status) ? Theme.ACTIVE_FG
                                : "On leave".equalsIgnoreCase(status) ? Theme.LEAVE_FG : Theme.OFF_FG;
                        p.setColor(color);
                        p.fillOval(10,center-3,6,6);
                        line(p,status,23,center,12,Font.PLAIN,color,false);
                        break;
                    default: break;
                }
            } finally { p.dispose(); }
        }
    }
}
