import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.TreeSet;

/** Shared employee masterfile screen with an injected ID generator. */
public abstract class EmployeeForm extends JFrame {

    private final IdGenerator idGenerator;

    private static final String ALL_DEPARTMENTS = "All departments";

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
    private final JPanel editorSections = new JPanel(new CardLayout());
    private final java.util.List<JComponent> sectionPages = new ArrayList<>();
    private final java.util.List<NavigationButton> sectionButtons = new ArrayList<>();
    private final NavigationButton navEmployees = new NavigationButton("Employees", Icons.USERS);
    private final NavigationButton navNew = new NavigationButton("New employee", Icons.PLUS);
    private final NavigationButton navCounter = new NavigationButton("Counter tester", (g, x, y, size, color) -> {
        g.setColor(color);
        g.setStroke(new BasicStroke(1.5f));
        int cx = Math.round(x), cy = Math.round(y);
        g.drawLine(cx-6, cy-3, cx+6, cy-3);
        g.drawLine(cx-6, cy+3, cx+6, cy+3);
        g.drawLine(cx-2, cy-7, cx-4, cy+7);
        g.drawLine(cx+4, cy-7, cx+2, cy+7);
    });
    private boolean editorOpen;

    // ---- buttons ----
    private final Controls.Button btnHeaderNew = new Controls.Button("New employee", Controls.Button.Kind.PRIMARY, Icons.PLUS);
    private final Controls.Button btnBack = new Controls.Button("Cancel", Controls.Button.Kind.OUTLINE, null);
    private final Controls.Button btnEdit = new Controls.Button("Edit selected", Controls.Button.Kind.OUTLINE, null);
    private final ThemeToggle btnTheme = new ThemeToggle();
    private final Controls.Button btnDelete = new Controls.Button("Deactivate record", Controls.Button.Kind.DANGER_GHOST, Icons.TRASH);
    private final Controls.Button btnSave = new Controls.Button("Add employee", Controls.Button.Kind.PRIMARY, Icons.PLUS);

    // ---- live texts ----
    private final Theme.Label lblRecordCode = new Theme.Label("", Theme.mono(Font.PLAIN, 12), () -> Theme.TEXT_MUTED);
    private final Theme.Label lblFormTitle = new Theme.Label("Create a new employee", Theme.sans(Font.BOLD, 24), () -> Theme.TEXT);
    private final Theme.Label lblSubtitle = new Theme.Label("", Theme.sans(Font.PLAIN, 14), () -> Theme.LABEL);
    private final Theme.Label lblShowing = new Theme.Label("", Theme.sans(Font.PLAIN, 13), () -> Theme.TEXT_SUBTLE);
    private final Theme.Label lblMessage = new Theme.Label("Ready", Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED);

    private boolean adjusting = false;
    /** The employee being edited, or null when the form is in "create" mode. */
    private Employee editing = null;
    private java.util.List<String> baseline = java.util.Collections.emptyList();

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
        txtId.setFont(Theme.mono(Font.PLAIN, 13));
        txtId.setToolTipText("Generated automatically when the record is saved");

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        wireEvents();
        loadTable();
        clearForm();
        showDirectory();
    }

    // =====================================================================
    //  1. BUILDING THE SCREEN
    // =====================================================================

    private JComponent buildHeader() {
        JPanel bar = new Theme.Surface(new BorderLayout(16, 0), () -> Theme.CARD);
        bar.setBorder(new EmptyBorder(12, 22, 12, 22));
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel name = new Theme.Label("EmployAPP", Theme.sans(Font.BOLD, 21), () -> Theme.TEXT);
        JLabel subtitle = new Theme.Label("Employee Masterfile (201)", Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(name);
        brand.add(Box.createVerticalStrut(2));
        brand.add(subtitle);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        tools.setOpaque(false);
        tools.add(new Theme.Label(variation, Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED));
        tools.add(btnTheme);
        bar.add(brand, BorderLayout.WEST);
        bar.add(tools, BorderLayout.EAST);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(bar, BorderLayout.CENTER);
        header.add(new Theme.Divider(), BorderLayout.SOUTH);
        return header;
    }

    private JComponent buildBody() {
        workspace.setOpaque(false);
        workspace.add(paddedView(buildDirectoryCard()), "directory");
        workspace.add(paddedView(buildFormCard()), "editor");
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(workspace, BorderLayout.CENTER);
        return root;
    }

    private JComponent buildSidebar() {
        JPanel rail = new Theme.Surface(new BorderLayout(), () -> Theme.CARD);
        rail.setPreferredSize(new Dimension(188, 0));
        JPanel links = new JPanel();
        links.setOpaque(false);
        links.setBorder(new EmptyBorder(24, 10, 12, 10));
        links.setLayout(new BoxLayout(links, BoxLayout.Y_AXIS));
        JLabel heading = new Theme.Label("WORKSPACE", Theme.sans(Font.BOLD, 10), () -> Theme.TEXT_MUTED);
        heading.setBorder(new EmptyBorder(0, 12, 10, 0));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        links.add(heading);
        for (NavigationButton b : new NavigationButton[]{navEmployees, navNew, navCounter}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            links.add(b);
            links.add(Box.createVerticalStrut(4));
        }
        JLabel caption = new Theme.Label("Employee administration", Theme.sans(Font.PLAIN, 11), () -> Theme.TEXT_MUTED);
        caption.setBorder(new EmptyBorder(10, 15, 18, 6));
        rail.add(links, BorderLayout.NORTH);
        rail.add(caption, BorderLayout.SOUTH);
        JPanel frame = new JPanel(new BorderLayout());
        frame.setOpaque(false);
        frame.add(rail, BorderLayout.CENTER);
        frame.add(new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(1, 0); }
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.CARD_LINE);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }, BorderLayout.EAST);
        return frame;
    }

    private JComponent paddedView(JComponent content) {
        JPanel p = new Theme.Surface(new BorderLayout(), () -> Theme.PAGE);
        p.setBorder(new EmptyBorder(22, 24, 22, 24));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private void showDirectory() {
        editorOpen = false;
        ((CardLayout) workspace.getLayout()).show(workspace, "directory");
        navEmployees.setCurrent(true);
        navNew.setCurrent(false);
        btnEdit.setEnabled(table.getSelectedEmployee() != null);
    }

    private void showEditorKeepingTab() {
        editorOpen = true;
        ((CardLayout) workspace.getLayout()).show(workspace, "editor");
        navEmployees.setCurrent(editing != null);
        navNew.setCurrent(editing == null);
    }

    private void showEditor() {
        showEditorKeepingTab();
        selectSection(0);
        txtLast.requestFocusInWindow();
    }

    private void beginNew() {
        if (editorOpen && !confirmDiscard()) return;
        clearForm();
        showEditor();
    }

    private void leaveEditor() {
        if (!editorOpen) return;
        if (!confirmDiscard()) return;
        clearForm();
        showDirectory();
    }

    private void editSelected() {
        Employee selected = table.getSelectedEmployee();
        if (selected == null || editorOpen) return;
        editing = selected;
        fillForm(selected);
        baseline = snapshot();
        refreshMode();
        showEditor();
    }

    private JComponent buildFormCard() {
        Theme.Card panel = new Theme.Card(new BorderLayout(), null);
        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        heading.setBorder(new EmptyBorder(20, 24, 18, 24));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblRecordCode.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(lblFormTitle);
        titles.add(Box.createVerticalStrut(5));
        titles.add(lblRecordCode);
        heading.add(titles, BorderLayout.WEST);
        heading.add(new Theme.Label("Required fields are marked *", Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED), BorderLayout.EAST);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        tabs.setOpaque(false);
        tabs.setBorder(new EmptyBorder(0, 18, 8, 18));
        editorSections.setOpaque(false);
        addSection(tabs, "Personal", fields("Personal information", "Identity and contact details.",
                cell("Employee code", false, txtId),
                cell("Last name", true, txtLast),
                cell("First name", true, txtFirst),
                cell("Middle initial", false, txtMI),
                cell("Gender", false, cboGender),
                cell("Birth date (YYYY-MM-DD)", false, txtBirth),
                cell("Civil status", false, txtCivilStatus),
                cell("Email address", true, txtEmail),
                cell("Mobile number", false, txtContact),
                cell("Home address", false, txtAddress)));
        addSection(tabs, "Employment", fields("Employment details", "Department, role, compensation and employment status.",
                cell("Department", false, txtDept),
                cell("Job title", false, txtPosition),
                cell("Employment type", false, txtEmploymentType),
                cell("Employment status", false, cboStatus),
                cell("Date hired (YYYY-MM-DD)", false, txtHired),
                cell("Monthly salary (PHP)", false, txtSalary)));
        addSection(tabs, "Emergency contact", fields("Emergency contact", "Provide all three details when adding an emergency contact.",
                cell("Contact name", false, txtEmergencyContactName),
                cell("Relationship", false, txtEmergencyContactRelationship),
                cell("Mobile number", false, txtEmergencyContactNo)));
        addSection(tabs, "Government IDs", fields("Government identifiers", "Optional identification numbers for the employee record.",
                cell("SSS number", false, txtSssNo),
                cell("TIN", false, txtTinNo),
                cell("PhilHealth number", false, txtPhilhealthNo),
                cell("Pag-IBIG number", false, txtPagibigNo)));

        JPanel actionBar = new Theme.Surface(new BorderLayout(12, 0), () -> Theme.CARD);
        actionBar.setBorder(new EmptyBorder(12, 24, 12, 24));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(btnBack);
        right.add(btnSave);
        actionBar.add(btnDelete, BorderLayout.WEST);
        actionBar.add(right, BorderLayout.EAST);
        panel.add(Theme.stack(heading, tabs, new Theme.Divider()), BorderLayout.NORTH);
        panel.add(editorSections, BorderLayout.CENTER);
        panel.add(Theme.stack(new Theme.Divider(), actionBar), BorderLayout.SOUTH);
        selectSection(0);
        return panel;
    }

    private void addSection(JPanel tabs, String title, JComponent page) {
        final int index = sectionPages.size();
        sectionPages.add(page);
        NavigationButton button = new NavigationButton(title, null);
        button.setCompact(true);
        button.addActionListener(e -> selectSection(index));
        sectionButtons.add(button);
        tabs.add(button);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        Controls.styleScroll(scroll);
        editorSections.add(scroll, Integer.toString(index));
    }

    private void selectSection(int index) {
        if (index < 0 || index >= sectionPages.size()) return;
        ((CardLayout) editorSections.getLayout()).show(editorSections, Integer.toString(index));
        for (int i = 0; i < sectionButtons.size(); i++) sectionButtons.get(i).setCurrent(i == index);
    }

    private JPanel fields(String title, String detail, JComponent... components) {
        // Restrict reading width and keep shorter sections naturally sized.
        JPanel grid = new JPanel(new GridLayout(0, 2, 20, 14));
        grid.setOpaque(false);
        for (JComponent c : components) grid.add(c);
        if (components.length % 2 != 0) {
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            grid.add(filler);
        }

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JLabel sectionTitle = new Theme.Label(title, Theme.sans(Font.BOLD, 17), () -> Theme.TEXT);
        JLabel description = new Theme.Label(detail, Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED);
        for (JComponent c : new JComponent[]{sectionTitle, description, grid}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(880, grid.getPreferredSize().height));
        content.add(sectionTitle);
        content.add(Box.createVerticalStrut(5));
        content.add(description);
        content.add(Box.createVerticalStrut(22));
        content.add(grid);

        JPanel page = new Theme.Surface(new BorderLayout(), () -> Theme.CARD);
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        page.add(content, BorderLayout.NORTH);
        return page;
    }

    private JPanel cell(String label, boolean required, JComponent field) {
        JLabel l = new Theme.Label(label + (required ? " *" : ""), Theme.sans(Font.PLAIN, 13), () -> Theme.LABEL);
        l.setLabelFor(field);
        field.getAccessibleContext().setAccessibleName(label);
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildDirectoryCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(), null);
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(20, 22, 16, 22));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new Theme.Label("Employees", Theme.sans(Font.BOLD, 24), () -> Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(lblSubtitle);
        JPanel commands = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        commands.setOpaque(false);
        btnEdit.setEnabled(false);
        commands.add(btnEdit);
        commands.add(btnHeaderNew);
        head.add(titles, BorderLayout.WEST);
        head.add(commands, BorderLayout.EAST);

        txtSearch.setPreferredSize(new Dimension(240, 40));
        cboDeptFilter.setPreferredSize(new Dimension(170, 40));
        JPanel filters = new JPanel(new BorderLayout(12, 0));
        filters.setOpaque(false);
        filters.setBorder(new EmptyBorder(0, 22, 16, 22));
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        search.setOpaque(false);
        search.add(txtSearch);
        search.add(cboDeptFilter);
        filters.add(search, BorderLayout.WEST);

        tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        Controls.styleScroll(tableScroll);
        JPanel foot = new Theme.Surface(new BorderLayout(), () -> Theme.TABLE_FOOT);
        foot.setBorder(new EmptyBorder(12, 22, 12, 22));
        foot.add(lblShowing, BorderLayout.WEST);
        foot.add(new Theme.Label("Double-click a row to edit", Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED), BorderLayout.EAST);
        card.add(Theme.stack(head, filters, new Theme.Divider()), BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        card.add(Theme.stack(new Theme.Divider(), foot), BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildFooter() {
        JPanel bar = new Theme.Surface(new BorderLayout(12, 0), () -> Theme.CARD);
        bar.setBorder(new EmptyBorder(7, 22, 7, 22));
        bar.add(new Theme.Label("Employee masterfile", Theme.sans(Font.PLAIN, 11), () -> Theme.TEXT_MUTED), BorderLayout.WEST);
        bar.add(lblMessage, BorderLayout.EAST);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(new Theme.Divider(), BorderLayout.NORTH);
        footer.add(bar, BorderLayout.CENTER);
        return footer;
    }

    private void wireEvents() {
        navEmployees.addActionListener(e -> leaveEditor());
        navNew.addActionListener(e -> beginNew());
        navCounter.addActionListener(e -> CounterTesterPanel.open(this));
        btnHeaderNew.addActionListener(e -> beginNew());
        btnBack.addActionListener(e -> leaveEditor());
        btnEdit.addActionListener(e -> editSelected());
        btnSave.addActionListener(e -> onSave());
        btnDelete.addActionListener(e -> onDelete());
        btnTheme.addActionListener(e -> {
            Theme.setDark(!Theme.isDark());
            btnTheme.updateDescription();
            // Do not reinstall Swing delegates: it would replace the custom combo and scroll UIs.
            getContentPane().repaint();
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) btnEdit.setEnabled(table.getSelectedEmployee() != null);
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && table.rowAtPoint(e.getPoint()) >= 0) editSelected();
            }
        });
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ENTER"), "editRecord");
        table.getActionMap().put("editRecord", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { editSelected(); }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "cancelEditor");
        getRootPane().getActionMap().put("cancelEditor", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { leaveEditor(); }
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
        for (Controls.TextField f : new Controls.TextField[]{txtLast, txtFirst, txtMI, txtBirth, txtContact,
                txtEmail, txtAddress, txtDept, txtPosition, txtHired, txtSalary, txtCivilStatus, txtEmergencyContactName, txtEmergencyContactRelationship, txtEmergencyContactNo, txtEmploymentType, txtSssNo, txtTinNo, txtPhilhealthNo, txtPagibigNo}) f.setText("");
        cboGender.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);
        refreshMode();
        if (resetPill) lblMessage.setText("Ready");
        baseline = snapshot();
        txtLast.requestFocusInWindow();
    }

    /** Switches the screen between "create" and "edit" wording. */
    private void refreshMode() {
        boolean isEditing = editing != null;
        lblFormTitle.setText(isEditing ? "Edit employee" : "New employee");
        lblRecordCode.setText("Employee code: " + txtId.getText());
        btnSave.setText(isEditing ? "Save changes" : "Save employee");
        btnSave.setIconPainter(isEditing ? Icons.CHECK : Icons.PLUS);
        btnDelete.setVisible(isEditing);
        btnDelete.setEnabled(isEditing && !"Inactive".equalsIgnoreCase(editing.getStatus()));
        if (isEditing) lblMessage.setText("Editing " + editing.getEmpId());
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
            lblMessage.setText((wasEditing ? "Updated " : "Added ") + savedId);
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
            lblMessage.setText("Deactivated " + sel.getEmpId());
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
        for (int i = 0; i < sectionPages.size(); i++) {
            if (SwingUtilities.isDescendingFrom(focus, sectionPages.get(i))) {
                selectSection(i);
                break;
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

    /** Flat section and workspace navigation; colors are resolved at paint time. */
    private static final class NavigationButton extends JButton {
        private final Icons.Painter icon;
        private boolean current, compact;

        NavigationButton(String text, Icons.Painter icon) {
            super(text);
            this.icon = icon;
            setFont(Theme.sans(Font.PLAIN, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setCompact(boolean compact) { this.compact = compact; revalidate(); }
        void setCurrent(boolean value) { current = value; repaint(); }

        @Override public Dimension getPreferredSize() {
            int w = getFontMetrics(getFont()).stringWidth(getText()) + (icon == null ? 28 : 52);
            return new Dimension(compact ? w : Math.max(164, w), compact ? 36 : 40);
        }
        @Override public Dimension getMaximumSize() {
            return new Dimension(compact ? getPreferredSize().width : Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = Theme.smooth(g);
            try {
                int w = getWidth(), h = getHeight();
                if (current || getModel().isRollover()) {
                    p.setColor(current ? Theme.SELECT_ROW : Theme.HOVER_ROW);
                    p.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                }
                if (current) {
                    p.setColor(Theme.TEAL_TEXT);
                    if (compact) p.fillRect(8, h - 2, w - 16, 2);
                    else p.fillRoundRect(1, 8, 3, h - 16, 3, 3);
                }
                Color color = current ? Theme.TEAL_TEXT : Theme.TEXT_MUTED;
                int x = 13;
                if (icon != null) {
                    icon.paint(p, 22, h / 2f, 17, color);
                    x = 40;
                }
                p.setFont(Theme.sans(current ? Font.BOLD : Font.PLAIN, 13));
                p.setColor(color);
                FontMetrics fm = p.getFontMetrics();
                p.drawString(Theme.fit(fm, getText(), Math.max(0,w-x-8)), x, (h - fm.getHeight())/2 + fm.getAscent());
                if (hasFocus()) {
                    p.setColor(Theme.TEAL_TEXT);
                    p.drawRoundRect(1, 1, w - 3, h - 3, 8, 8);
                }
            } finally { p.dispose(); }
        }
    }
}
