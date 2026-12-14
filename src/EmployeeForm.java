import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Shared employee masterfile screen with an injected ID generator. */
public abstract class EmployeeForm extends JFrame {

    private final IdGenerator idGenerator;

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final String ALL_DEPARTMENTS = "All departments";

    /** Your name tag in the header. Change this text to anything you like. */
    private static final String CREDIT = "Employee records";

    private final EmployeeSQL dao = new EmployeeSQL();
    private final String variation;

    // ---- form inputs (placeholder text is what you see while a box is empty) ----
    private final Controls.TextField txtId = new Controls.TextField("");
    private final Controls.TextField txtLast = new Controls.TextField("e.g. Santos");
    private final Controls.TextField txtFirst = new Controls.TextField("e.g. Mara");
    private final Controls.TextField txtMI = new Controls.TextField("e.g. A");
    private final Controls.Combo cboGender = new Controls.Combo("Female", "Male");
    private final Controls.TextField txtBirth = new Controls.TextField("yyyy-mm-dd");
    private final Controls.TextField txtContact = new Controls.TextField("09XX XXX XXXX");
    private final Controls.TextField txtEmail = new Controls.TextField("name@company.ph");
    private final Controls.TextField txtAddress = new Controls.TextField("City, Province");
    private final Controls.TextField txtDept = new Controls.TextField("e.g. Technology");
    private final Controls.TextField txtPosition = new Controls.TextField("e.g. Product Manager");
    private final Controls.TextField txtHired = new Controls.TextField("yyyy-mm-dd");
    private final Controls.TextField txtSalary = new Controls.TextField("0.00");
    private final Controls.Combo cboStatus = new Controls.Combo("Active", "On leave", "Inactive");

    private final Controls.TextField txtCivilStatus = new Controls.TextField("");
    private final Controls.TextField txtEmergencyContactName = new Controls.TextField("");
    private final Controls.TextField txtEmergencyContactRelationship = new Controls.TextField("");
    private final Controls.TextField txtEmergencyContactNo = new Controls.TextField("");
    private final Controls.TextField txtEmploymentType = new Controls.TextField("");
    private final Controls.TextField txtSssNo = new Controls.TextField("");
    private final Controls.TextField txtTinNo = new Controls.TextField("");
    private final Controls.TextField txtPhilhealthNo = new Controls.TextField("");
    private final Controls.TextField txtPagibigNo = new Controls.TextField("");

    // ---- directory tools ----
    private final Controls.TextField txtSearch = new Controls.TextField("Search employees...").asSearch();
    private final Controls.Combo cboDeptFilter = new Controls.Combo(true, ALL_DEPARTMENTS);
    private final EmployeeTable table = new EmployeeTable();
    private JScrollPane tableScroll;
    private final JPanel workspace = new JPanel(new CardLayout());
    private JTabbedPane editorTabs;

    // ---- buttons ----
    private final Controls.Button btnHeaderNew = new Controls.Button("New employee", Controls.Button.Kind.PRIMARY, Icons.PLUS);
    private final Controls.Button btnBack = new Controls.Button("Back to directory", Controls.Button.Kind.OUTLINE, null);
    private final Controls.Button btnCounter = new Controls.Button("Counter tester", Controls.Button.Kind.OUTLINE, null);
    private final ThemeToggle btnTheme = new ThemeToggle();
    private final Controls.Button btnDelete = new Controls.Button("Deactivate record", Controls.Button.Kind.DANGER_GHOST, Icons.TRASH);
    private final Controls.Button btnNew = new Controls.Button("New", Controls.Button.Kind.OUTLINE, Icons.PLUS);
    private final Controls.Button btnSave = new Controls.Button("Add employee", Controls.Button.Kind.PRIMARY, Icons.PLUS);

    // ---- live texts ----
    private final Theme.Label lblTotal = new Theme.Label("0 employees", Theme.sans(Font.BOLD, 13), () -> Theme.TEXT_MUTED);
    private final Theme.Label lblNext = new Theme.Label("", Theme.mono(Font.BOLD, 18), () -> Theme.TEAL_MINT);
    private final Theme.Label lblFormTitle = new Theme.Label("Create a new employee", Theme.sans(Font.BOLD, 24), () -> Theme.TEXT);
    private final Theme.Label lblSubtitle = new Theme.Label("", Theme.sans(Font.PLAIN, 14), () -> Theme.LABEL);
    private final Theme.Label lblShowing = new Theme.Label("", Theme.sans(Font.PLAIN, 13), () -> Theme.TEXT_SUBTLE);
    private final StatusPill pill = new StatusPill();

    private boolean adjusting = false;
    /** The employee being edited, or null when the form is in "create" mode. */
    private Employee editing = null;
    private java.util.List<String> baseline = java.util.Collections.emptyList();
    private boolean restoringSelection;

    protected EmployeeForm(String variation, IdGenerator idGenerator) {
        this.idGenerator = java.util.Objects.requireNonNull(idGenerator);
        this.variation = variation;
        setTitle("Employee Masterfile (201) - " + variation);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if (confirmDiscard()) dispose();
            }
        });
        Theme.setDark(false);
        setSize(1380, 840);
        setMinimumSize(new Dimension(1050, 690));
        setLocationRelativeTo(null);
        setContentPane(new Theme.Surface(new BorderLayout(), () -> Theme.PAGE));

        txtId.setEditable(false);

        Page page = new Page();
        page.add(buildHeader(), BorderLayout.NORTH);
        page.add(buildBody(), BorderLayout.CENTER);
        page.add(buildFooter(), BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        Controls.styleScroll(scroll);
        add(scroll, BorderLayout.CENTER);

        wireEvents();
        loadTable();
        clearForm();
    }

    // =====================================================================
    //  1. BUILDING THE SCREEN
    // =====================================================================

    private JComponent buildHeader() {
        // Native desktop command bar. No hero banner, gradient, dashboard or decorative stats.
        JPanel header = new Theme.Surface(new BorderLayout(16, 0), () -> Theme.CARD);
        header.setBorder(new EmptyBorder(12, 28, 12, 28));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("E");
        mark.setFont(Theme.sans(Font.BOLD, 18));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setForeground(Color.WHITE);
        mark.setOpaque(true);
        mark.setBackground(new Color(0x254D85));
        mark.setPreferredSize(new Dimension(40, 40));
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel product = new Theme.Label("EmployAPP", Theme.sans(Font.BOLD, 18), () -> Theme.TEXT);
        JLabel context = new Theme.Label("Employee masterfile  /  " + variation,
                Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED);
        product.setAlignmentX(Component.LEFT_ALIGNMENT);
        context.setAlignmentX(Component.LEFT_ALIGNMENT);
        names.add(product);
        names.add(Box.createVerticalStrut(3));
        names.add(context);
        brand.add(mark, BorderLayout.WEST);
        brand.add(names, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        actions.setOpaque(false);
        btnTheme.setToolTipText("Switch to dark mode");
        actions.add(btnCounter);
        actions.add(btnTheme);
        actions.add(btnHeaderNew);
        header.add(brand, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        header.setPreferredSize(new Dimension(900, 70));
        return header;
    }

    private JComponent statBlock(String caption, JLabel value) {
        Theme.Tracked cap = new Theme.Tracked(caption, Theme.sans(Font.BOLD, 11), () -> Theme.HEADER_MUTED, 1.8f)
                .align(SwingConstants.RIGHT);
        cap.setAlignmentX(Component.RIGHT_ALIGNMENT);
        value.setAlignmentX(Component.RIGHT_ALIGNMENT);
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(cap);
        p.add(Box.createVerticalStrut(7));
        p.add(value);
        return p;
    }

    private JComponent buildBody() {
        workspace.setOpaque(false);
        workspace.add(paddedView(buildDirectoryCard()), "directory");
        JScrollPane editorScroll = new JScrollPane(paddedView(buildFormCard()));
        editorScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        editorScroll.getVerticalScrollBar().setUnitIncrement(20);
        Controls.styleScroll(editorScroll);
        workspace.add(editorScroll, "editor");
        return workspace;
    }

    private JComponent paddedView(JComponent content) {
        JPanel p = new Theme.Surface(new BorderLayout(), () -> Theme.PAGE);
        p.setBorder(new EmptyBorder(24, 30, 22, 30));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private void showDirectory() {
        ((CardLayout) workspace.getLayout()).show(workspace, "directory");
        txtSearch.requestFocusInWindow();
    }

    private void showEditorKeepingTab() {
        ((CardLayout) workspace.getLayout()).show(workspace, "editor");
    }

    private void showEditor() {
        showEditorKeepingTab();
        if (editorTabs != null) editorTabs.setSelectedIndex(0);
        txtLast.requestFocusInWindow();
    }

    private JComponent buildFormCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(), null);

        // top strip: eyebrow + title on the left, status pill on the right
        Theme.Tracked eyebrow = new Theme.Tracked("EMPLOYEE DETAILS", Theme.sans(Font.BOLD, 11), () -> Theme.EYEBROW, 0.5f);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(eyebrow);
        titles.add(Box.createVerticalStrut(6));
        titles.add(lblFormTitle);

        JPanel pillWrap = new JPanel(new GridBagLayout());
        pillWrap.setOpaque(false);
        pillWrap.add(pill);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(26, 32, 22, 32));
        top.add(titles, BorderLayout.WEST);
        top.add(pillWrap, BorderLayout.EAST);

        // A real desktop editor groups related fields; the directory remains separate.
        editorTabs = new JTabbedPane(JTabbedPane.TOP);
        editorTabs.setFont(Theme.sans(Font.BOLD, 13));
        editorTabs.setBackground(Theme.CARD);
        editorTabs.setForeground(Theme.TEXT);
        editorTabs.setBorder(new EmptyBorder(8, 16, 16, 16));

        editorTabs.addTab("Personal information", fields(
                cell("Employee code", false, txtId),
                cell("Last name", true, txtLast),
                cell("First name", true, txtFirst),
                cell("Middle initial", false, txtMI),
                cell("Gender", false, cboGender),
                cell("Birth date  (YYYY-MM-DD)", false, txtBirth),
                cell("Civil status", false, txtCivilStatus),
                cell("Email address", true, txtEmail),
                cell("Mobile number", false, txtContact),
                cell("Home address", false, txtAddress)));

        editorTabs.addTab("Employment details", fields(
                cell("Department", false, txtDept),
                cell("Job title", false, txtPosition),
                cell("Employment type", false, txtEmploymentType),
                cell("Employment status", false, cboStatus),
                cell("Date hired  (YYYY-MM-DD)", false, txtHired),
                cell("Monthly salary (PHP)", false, txtSalary)));

        editorTabs.addTab("Emergency contact", fields(
                cell("Contact name", false, txtEmergencyContactName),
                cell("Relationship", false, txtEmergencyContactRelationship),
                cell("Mobile number", false, txtEmergencyContactNo)));

        editorTabs.addTab("Government identifiers", fields(
                cell("SSS number", false, txtSssNo),
                cell("TIN", false, txtTinNo),
                cell("PhilHealth number", false, txtPhilhealthNo),
                cell("Pag-IBIG number", false, txtPagibigNo)));

        // bottom strip: delete on the left, New + Save on the right
        JPanel rightButtons = new JPanel();
        rightButtons.setOpaque(false);
        rightButtons.setLayout(new BoxLayout(rightButtons, BoxLayout.X_AXIS));
        rightButtons.add(btnBack);
        rightButtons.add(Box.createHorizontalStrut(10));
        rightButtons.add(btnSave);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(20, 24, 22, 32));
        actions.add(btnDelete, BorderLayout.WEST);
        actions.add(rightButtons, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(editorTabs, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel fields(JComponent... components) {
        JPanel grid = new JPanel(new GridLayout(0, 2, 20, 22));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(26, 20, 28, 20));
        for (JComponent component : components) grid.add(component);
        if (components.length % 2 != 0) {
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            grid.add(filler);
        }
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.add(grid, BorderLayout.NORTH);
        return container;
    }

    private JPanel cell(String label, boolean required, JComponent field) {
        Theme.Tracked l = new Theme.Tracked(label, Theme.sans(Font.BOLD, 11), () -> Theme.LABEL, 1.2f);
        if (required) l.required();
        JPanel p = new JPanel(new BorderLayout(0, 9));
        p.setOpaque(false);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildDirectoryCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(), null);

        // header: eyebrow, title, subtitle | search + department filter
        // FlowLayout keeps the icon at its real size and centers it next to the text
        JPanel eyebrowRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        eyebrowRow.setOpaque(false);
        Icons.Glyph usersIcon = new Icons.Glyph(Icons.USERS, 22, () -> Theme.EYEBROW);
        Theme.Tracked dirLabel = new Theme.Tracked("EMPLOYEE RECORDS", Theme.sans(Font.BOLD, 11), () -> Theme.EYEBROW, 0.5f);
        eyebrowRow.add(usersIcon);
        eyebrowRow.add(Box.createHorizontalStrut(8));
        eyebrowRow.add(dirLabel);
        eyebrowRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        Theme.Label title = new Theme.Label("Employee directory", Theme.sans(Font.BOLD, 23), () -> Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(eyebrowRow);
        titles.add(Box.createVerticalStrut(6));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(lblSubtitle);

        txtSearch.setPreferredSize(new Dimension(320, 42));
        cboDeptFilter.setPreferredSize(new Dimension(190, 42));
        JPanel tools = new JPanel();
        tools.setOpaque(false);
        tools.setLayout(new BoxLayout(tools, BoxLayout.X_AXIS));
        tools.add(txtSearch);
        tools.add(Box.createHorizontalStrut(14));
        tools.add(cboDeptFilter);
        JPanel toolsWrap = new JPanel(new GridBagLayout());
        toolsWrap.setOpaque(false);
        toolsWrap.add(tools);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(24, 26, 22, 26));
        head.add(titles, BorderLayout.WEST);
        head.add(toolsWrap, BorderLayout.EAST);

        // table
        tableScroll = new JScrollPane(table);
        // an empty border (not null): JTable puts its own grey border back when it is null
        tableScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        Controls.styleScroll(tableScroll);

        // footer strip
        Theme.Label hint = new Theme.Label("Double-click not required: select a row to edit",
                Theme.sans(Font.PLAIN, 13), () -> Theme.TEXT_SUBTLE);
        JPanel foot = new Theme.Surface(new BorderLayout(), () -> Theme.TABLE_FOOT);
        foot.setBorder(new EmptyBorder(16, 32, 16, 32));
        foot.add(lblShowing, BorderLayout.WEST);
        foot.add(hint, BorderLayout.EAST);

        card.add(Theme.stack(head, new Theme.Divider()), BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildFooter() {
        Theme.Label left = new Theme.Label("People Operations System    |    " + variation,
                Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_SUBTLE);
        Theme.Label ready = new Theme.Label("Records ready", Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_SUBTLE);
        Dot dot = new Dot();

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(ready);
        right.add(Box.createHorizontalStrut(8));
        right.add(dot);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 40, 28, 40));
        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    // =====================================================================
    //  2. EVENTS
    // =====================================================================

    private void wireEvents() {
        btnNew.addActionListener(e -> { if (confirmDiscard()) { clearForm(); showEditor(); } });
        btnHeaderNew.addActionListener(e -> { if (confirmDiscard()) { clearForm(); showEditor(); } });
        btnBack.addActionListener(e -> { if (confirmDiscard()) showDirectory(); });
        btnCounter.addActionListener(e -> CounterTesterPanel.open(this));
        btnSave.addActionListener(e -> onSave());
        btnDelete.addActionListener(e -> onDelete());
        btnTheme.addActionListener(e -> {
            Theme.setDark(!Theme.isDark());
            btnTheme.updateDescription();
            if (editorTabs != null) {
                editorTabs.setBackground(Theme.CARD);
                editorTabs.setForeground(Theme.TEXT);
            }
            SwingUtilities.updateComponentTreeUI(this);
            getContentPane().revalidate();
            getContentPane().repaint();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || restoringSelection) return;
            Employee sel = table.getSelectedEmployee();
            if (sel != null && sel != editing) {
                if (!confirmDiscard()) {
                    restoringSelection = true;
                    try {
                        table.clearSelection();
                        if (editing != null) {
                            for (int i = 0; i < table.getRowCount(); i++) {
                                int modelRow = table.convertRowIndexToModel(i);
                                if (table.getEmployees().get(modelRow).getEmpId().equals(editing.getEmpId())) {
                                    table.setRowSelectionInterval(i, i);
                                    break;
                                }
                            }
                        }
                    } finally { restoringSelection = false; }
                    return;
                }
                editing = sel;
                fillForm(sel);
                baseline = snapshot();
                showEditor();
            }
            refreshMode();
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        cboDeptFilter.addActionListener(e -> applyFilters());
    }

    // =====================================================================
    //  3. DATA AND BEHAVIOR
    // =====================================================================

    private void loadTable() {
        try {
            table.setEmployees(dao.getAll());
        } catch (SQLException ex) {
            table.setEmployees(new ArrayList<>());
            showError(ex);
        }
        refillDepartments();
        applyFilters();
        updateStats();
    }

    private void refillDepartments() {
        adjusting = true;
        Object keep = cboDeptFilter.getSelectedItem();
        cboDeptFilter.removeAllItems();
        cboDeptFilter.addItem(ALL_DEPARTMENTS);
        TreeSet<String> depts = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Employee e : table.getEmployees()) {
            if (!EmployeeTable.nz(e.getDepartment()).trim().isEmpty()) depts.add(e.getDepartment().trim());
        }
        for (String d : depts) cboDeptFilter.addItem(d);
        cboDeptFilter.setSelectedIndex(0);
        if (keep != null) {
            for (int i = 0; i < cboDeptFilter.getItemCount(); i++) {
                if (cboDeptFilter.getItemAt(i).equalsIgnoreCase(keep.toString())) {
                    cboDeptFilter.setSelectedIndex(i);
                    break;
                }
            }
        }
        adjusting = false;
    }

    private void applyFilters() {
        if (adjusting) return;
        String dept = (String) cboDeptFilter.getSelectedItem();
        table.setFilter(txtSearch.getText(), ALL_DEPARTMENTS.equals(dept) ? "" : dept);
        lblShowing.setText("Showing " + table.getRowCount() + " of " + table.totalCount() + " records");
        tableScroll.revalidate();
    }

    private void updateStats() {
        int total = table.totalCount(), active = 0;
        for (Employee e : table.getEmployees()) {
            if ("active".equalsIgnoreCase(EmployeeTable.nz(e.getStatus()).trim())) active++;
        }
        lblTotal.setText(total + (total == 1 ? " employee" : " employees"));
        lblSubtitle.setText(active + " active of " + total + " total " + (total == 1 ? "employee" : "employees"));
    }

    private void clearForm() { clearForm(true); }

    private void clearForm(boolean resetPill) {
        editing = null;
        table.clearSelection();
        String next = "";
        try {
            next = idGenerator.nextId(dao.getLastId());
        } catch (SQLException ex) {
            showError(ex);
        }
        txtId.setText(next);
        lblNext.setText(next);
        for (Controls.TextField f : new Controls.TextField[]{txtLast, txtFirst, txtMI, txtBirth, txtContact,
                txtEmail, txtAddress, txtDept, txtPosition, txtHired, txtSalary, txtCivilStatus, txtEmergencyContactName, txtEmergencyContactRelationship, txtEmergencyContactNo, txtEmploymentType, txtSssNo, txtTinNo, txtPhilhealthNo, txtPagibigNo}) f.setText("");
        cboGender.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);
        refreshMode();
        if (resetPill) pill.set("Ready to add a new employee", () -> Theme.OK);
        baseline = snapshot();
        txtLast.requestFocusInWindow();
    }

    /** Switches the screen between "create" and "edit" wording. */
    private void refreshMode() {
        boolean isEditing = editing != null;
        lblFormTitle.setText(isEditing ? "Edit employee" : "Create a new employee");
        btnSave.setText(isEditing ? "Save changes" : "Add employee");
        btnSave.setIconPainter(isEditing ? Icons.CHECK : Icons.PLUS);
        btnDelete.setEnabled(isEditing && !"Inactive".equalsIgnoreCase(editing.getStatus()));
        if (isEditing) pill.set("Editing " + editing.getEmpId(), () -> Theme.WARN);
    }

    private void fillForm(Employee e) {
        txtId.setText(e.getEmpId());
        txtLast.setText(EmployeeTable.nz(e.getLastName()));
        txtFirst.setText(EmployeeTable.nz(e.getFirstName()));
        txtMI.setText(EmployeeTable.nz(e.getMiddleInitial()));
        cboGender.setSelectedItem(e.getGender());
        txtBirth.setText(EmployeeTable.nz(e.getBirthDate()));
        txtContact.setText(EmployeeTable.nz(e.getContactNo()));
        txtEmail.setText(EmployeeTable.nz(e.getEmail()));
        txtAddress.setText(EmployeeTable.nz(e.getAddress()));
        txtDept.setText(EmployeeTable.nz(e.getDepartment()));
        txtPosition.setText(EmployeeTable.nz(e.getPosition()));
        txtHired.setText(EmployeeTable.nz(e.getDateHired()));
        txtSalary.setText(BigDecimal.valueOf(e.getSalary()).stripTrailingZeros().toPlainString());
        cboStatus.setSelectedItem(EmployeeTable.statusLabel(e.getStatus()));
        txtCivilStatus.setText(EmployeeTable.nz(e.getCivilStatus()));
        txtEmergencyContactName.setText(EmployeeTable.nz(e.getEmergencyContactName()));
        txtEmergencyContactRelationship.setText(EmployeeTable.nz(e.getEmergencyContactRelationship()));
        txtEmergencyContactNo.setText(EmployeeTable.nz(e.getEmergencyContactNo()));
        txtEmploymentType.setText(EmployeeTable.nz(e.getEmploymentType()));
        txtSssNo.setText(EmployeeTable.nz(e.getSssNo()));
        txtTinNo.setText(EmployeeTable.nz(e.getTinNo()));
        txtPhilhealthNo.setText(EmployeeTable.nz(e.getPhilhealthNo()));
        txtPagibigNo.setText(EmployeeTable.nz(e.getPagibigNo()));
    }

    private java.util.List<String> snapshot() {
        java.util.List<String> values = new ArrayList<>();
        for (Controls.TextField field : new Controls.TextField[]{txtLast, txtFirst, txtMI, txtBirth,
                txtContact, txtEmail, txtAddress, txtDept, txtPosition, txtHired, txtSalary,
                txtCivilStatus, txtEmergencyContactName, txtEmergencyContactRelationship,
                txtEmergencyContactNo, txtEmploymentType, txtSssNo, txtTinNo, txtPhilhealthNo, txtPagibigNo})
            values.add(field.getText());
        values.add(String.valueOf(cboGender.getSelectedItem()));
        values.add(String.valueOf(cboStatus.getSelectedItem()));
        return values;
    }

    private boolean confirmDiscard() {
        return baseline.isEmpty() || baseline.equals(snapshot()) ||
                Dialogs.confirm(this, "Unsaved changes", "Discard your unsaved changes?", "Discard", true);
    }

    private void onSave() {
        Employee emp = readForm();
        if (emp == null) return;
        boolean wasEditing = editing != null;
        try {
            String savedId = emp.getEmpId();
            if (wasEditing) dao.update(emp); else savedId = dao.insertNext(emp, idGenerator);
            baseline = snapshot();
            loadTable();
            clearForm(false);   // generates the NEXT smart code
            showDirectory();
            pill.set((wasEditing ? "Saved changes to " : "Added ") + savedId, () -> Theme.OK);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onDelete() {
        Employee sel = editing;
        if (sel == null || !confirmDiscard()) return;
        boolean yes = Dialogs.confirm(this, "Deactivate this employee?",
                "This marks " + EmployeeTable.fullName(sel) + " (" + sel.getEmpId()
                        + ") as Inactive while preserving the record.", "Deactivate", true);
        if (!yes) return;
        try {
            dao.deactivate(sel.getEmpId());
            loadTable();
            clearForm(false);
            showDirectory();
            pill.set("Deactivated " + sel.getEmpId(), () -> Theme.DANGER);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    /** Reads and checks the form. Returns null (after telling the user) if something is wrong. */
    private Employee readForm() {
        if (txtId.getText().trim().isEmpty()) return problem("Employee code is unavailable.", txtId);
        if (txtLast.getText().trim().isEmpty()) return problem("Last name is required.", txtLast);
        if (txtFirst.getText().trim().isEmpty()) return problem("First name is required.", txtFirst);
        String email = txtEmail.getText().trim();
        if (!EmployeeValidator.email(email)) return problem("Enter a valid email address.", txtEmail);
        if (!txtMI.getText().trim().matches("\\p{L}?")) return problem("Middle initial must be a single letter.", txtMI);
        if (!EmployeeValidator.mobile(txtContact.getText().trim())) return problem("Enter a valid Philippine mobile number.", txtContact);
        if (!EmployeeValidator.mobile(txtEmergencyContactNo.getText().trim())) return problem("Enter a valid emergency mobile number.", txtEmergencyContactNo);
        boolean emergency = !EmployeeValidator.blank(txtEmergencyContactName.getText()) ||
                !EmployeeValidator.blank(txtEmergencyContactRelationship.getText()) ||
                !EmployeeValidator.blank(txtEmergencyContactNo.getText());
        if (emergency && (EmployeeValidator.blank(txtEmergencyContactName.getText()) ||
                EmployeeValidator.blank(txtEmergencyContactRelationship.getText()) ||
                EmployeeValidator.blank(txtEmergencyContactNo.getText())))
            return problem("Complete all three emergency contact fields.", txtEmergencyContactName);
        if (!EmployeeValidator.governmentId(txtSssNo.getText().trim(), 10)) return problem("SSS must contain 10 digits.", txtSssNo);
        if (!EmployeeValidator.governmentId(txtTinNo.getText().trim(), 9, 12, 14)) return problem("TIN must contain 9 digits, optionally with a 3- or 5-digit branch code.", txtTinNo);
        if (!EmployeeValidator.governmentId(txtPhilhealthNo.getText().trim(), 12)) return problem("PhilHealth must contain 12 digits.", txtPhilhealthNo);
        if (!EmployeeValidator.governmentId(txtPagibigNo.getText().trim(), 12)) return problem("Pag-IBIG must contain 12 digits.", txtPagibigNo);
        Controls.TextField[] limited = {txtLast, txtFirst, txtAddress, txtDept, txtPosition, txtCivilStatus,
                txtEmergencyContactName, txtEmergencyContactRelationship, txtEmploymentType, txtContact,
                txtEmergencyContactNo, txtSssNo, txtTinNo, txtPhilhealthNo, txtPagibigNo};
        int[] limits = {50,50,150,50,50,20,100,50,30,20,20,20,20,20,20};
        for (int i = 0; i < limited.length; i++)
            if (limited[i].getText().trim().length() > limits[i])
                return problem("Field exceeds " + limits[i] + " characters.", limited[i]);
        double salary;
        try { salary = EmployeeValidator.salary(txtSalary.getText().trim()).doubleValue(); }
        catch (IllegalArgumentException ex) { return problem(ex.getMessage(), txtSalary); }
        LocalDate birth, hired;
        try { birth = EmployeeValidator.date(txtBirth.getText().trim()); }
        catch (RuntimeException ex) { return problem("Enter a valid birth date (yyyy-mm-dd), not in the future.", txtBirth); }
        try { hired = EmployeeValidator.date(txtHired.getText().trim()); }
        catch (RuntimeException ex) { return problem("Enter a valid hire date (yyyy-mm-dd), not in the future.", txtHired); }
        if (birth != null && hired != null && !hired.isAfter(birth))
            return problem("Hire date must be after birth date.", txtHired);

        return new Employee(txtId.getText(), txtLast.getText().trim(), txtFirst.getText().trim(),
                blankToNull(txtMI.getText()), (String) cboGender.getSelectedItem(),
                blankToNull(txtBirth.getText()), blankToNull(txtAddress.getText()),
                blankToNull(txtContact.getText()), email,
                blankToNull(txtDept.getText()), blankToNull(txtPosition.getText()),
                blankToNull(txtHired.getText()), salary, (String) cboStatus.getSelectedItem(),
                blankToNull(txtCivilStatus.getText()), blankToNull(txtEmergencyContactName.getText()), blankToNull(txtEmergencyContactRelationship.getText()), blankToNull(txtEmergencyContactNo.getText()), blankToNull(txtEmploymentType.getText()), blankToNull(txtSssNo.getText()), blankToNull(txtTinNo.getText()), blankToNull(txtPhilhealthNo.getText()), blankToNull(txtPagibigNo.getText()));
    }

    private Employee problem(String message, JComponent focus) {
        Dialogs.notice(this, "Please check the form", message);
        if (editorTabs != null) {
            for (int i = 0; i < editorTabs.getTabCount(); i++) {
                if (SwingUtilities.isDescendingFrom(focus, editorTabs.getComponentAt(i))) {
                    editorTabs.setSelectedIndex(i);
                    break;
                }
            }
        }
        showEditorKeepingTab();
        focus.requestFocusInWindow();
        return null;
    }

    private String blankToNull(String s) {
        s = s.trim();
        return s.isEmpty() ? null : s;
    }

    private void showError(Exception ex) {
        Dialogs.notice(this, "Database error", String.valueOf(ex.getMessage()));
    }

    // =====================================================================
    //  4. SMALL CUSTOM PIECES (only used on this screen)
    // =====================================================================

    /** The page itself: fills the window, and scrolls only when the window is too small. */
    private static class Page extends Theme.Surface implements Scrollable {
        Page() { super(new BorderLayout(), () -> Theme.PAGE); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return o == SwingConstants.VERTICAL ? r.height - 40 : r.width - 40;
        }
        @Override public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport && getParent().getWidth() >= 1100;
        }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() >= getPreferredSize().height;
        }
    }

    /** "Employee" in bold + "Masterfile" in a lighter weight. */
    private static class Title extends JComponent {
        private final Font bold = Theme.sans(Font.BOLD, 32);
        private final Font light = Theme.sans(Font.PLAIN, 32);
        @Override public Dimension getPreferredSize() {
            FontMetrics b = getFontMetrics(bold), l = getFontMetrics(light);
            return new Dimension(b.stringWidth("Employee ") + l.stringWidth("Masterfile") + 2, b.getHeight());
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setFont(bold);
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(Theme.HEADER_TEXT);
            g2.drawString("Employee ", 0, y);
            g2.setFont(light);
            g2.setColor(Theme.alpha(Theme.HEADER_TEXT, 0.78f));
            g2.drawString("Masterfile", fm.stringWidth("Employee "), y);
            g2.dispose();
        }
    }

    /** The rounded teal square with the logo icon. */
    private static class LogoTile extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(60, 60); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x72D6C0), getWidth(), getHeight(), new Color(0x4BAE9A)));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 32, 32));
            Icons.LOGO.paint(g2, getWidth() / 2f, getHeight() / 2f, 32, Color.WHITE);
            g2.dispose();
        }
    }

    private static class VLine extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(1, 46); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(Theme.HEADER_LINE);
            g.fillRect(0, 0, 1, getHeight());
        }
    }

    private static class Dot extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(9, 9); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.OK);
            g2.fillOval(0, 0, 8, 8);
            g2.dispose();
        }
    }

    /** The rounded status message ("Ready to add a new employee"). */
    private static class StatusPill extends JComponent {
        private String text = "";
        private Supplier<Color> dot = () -> Theme.OK;
        private final Font font = Theme.sans(Font.PLAIN, 13);

        void set(String text, Supplier<Color> dot) {
            this.text = text;
            this.dot = dot;
            revalidate();
            repaint();
        }
        @Override public Dimension getPreferredSize() {
            return new Dimension(22 + 9 + 10 + getFontMetrics(font).stringWidth(text) + 24, 40);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.WELL);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(dot.get());
            g2.fillOval(22, (getHeight() - 9) / 2, 9, 9);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(text, 22 + 9 + 10, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
