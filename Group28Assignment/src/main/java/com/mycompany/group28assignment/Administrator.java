package com.mycompany.group28assignment;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import org.apache.commons.codec.digest.DigestUtils;

public class Administrator extends User {

    // ===================== MODERN UI CONSTANTS (same as Manager) =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Color SOFT_RED = new Color(254, 226, 226);
    private static final Color SOFT_GREEN = new Color(220, 252, 231);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    private static final String USER_FILE = "data/users.txt";
    private static final String PAYMENT_FILE = "data/datapayment.txt";
    private static final String SCHEDULE_FILE = "data/schedules.txt";
    private static final String PASSWORD_REGEX
            = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$";

    private static final String[] STAFF_ROLES = {
        "Instructor", "Attendance Officer", "Facility Officer"
    };

    private static final String[] STUDENT_ROLES = {"Student"};

    public Administrator(String userID) {
        super(userID);
    }

    // ===================== UI HELPERS =====================
    private JPanel pagePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(BG_PAGE);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        return p;
    }

    private JPanel card(LayoutManager lm) {
        JPanel c = new JPanel(lm);
        c.setBackground(CARD_BG);
        c.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 12, 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        return c;
    }

    private JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT_MAIN);
        return l;
    }

    private JLabel subtitleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(FONT_BODY);
        f.setForeground(TEXT_MAIN);
        f.setBackground(new Color(248, 250, 252));
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    private JButton primaryBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(PRIMARY);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return b;
    }

    private JButton successBtn(String text) {
        JButton b = primaryBtn(text);
        b.setBackground(SUCCESS);
        return b;
    }

    private JButton dangerBtn(String text) {
        JButton b = primaryBtn(text);
        b.setBackground(DANGER);
        return b;
    }

    private JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setForeground(TEXT_MAIN);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
    }

    private void styleCombo(JComboBox<?> c) {
        c.setFont(FONT_BODY);
        c.setBackground(Color.WHITE);
        c.setForeground(TEXT_MAIN);
    }

    private void styleCheck(JCheckBox c) {
        c.setFont(FONT_BODY);
        c.setBackground(Color.WHITE);
        c.setOpaque(true);
    }

    private void styleTable(JTable t) {
        t.setFont(FONT_BODY);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(SOFT_BLUE);
        t.setSelectionForeground(TEXT_MAIN);
        t.setGridColor(BORDER_CLR);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_BOLD);
        h.setBackground(new Color(248, 250, 252));
        h.setForeground(TEXT_MAIN);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        h.setPreferredSize(new Dimension(0, 36));
        h.setReorderingAllowed(false);

        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return c;
            }
        };
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Integer.class, r);
    }

    private JScrollPane scroll(JComponent view) {
        JScrollPane s = new JScrollPane(view);
        s.setBorder(new RoundedBorder(BORDER_CLR, 10, 1));
        s.getViewport().setBackground(Color.WHITE);
        s.getVerticalScrollBar().setUnitIncrement(16);
        s.setBackground(Color.WHITE);
        return s;
    }

    private JPanel sectionHeader(String headerTitle, String headerSubtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = titleLabel(headerTitle);
        JLabel s = subtitleLabel(headerSubtitle);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    private JPanel buildForm(JComponent[][] rows) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int r = 0; r < rows.length; r++) {
            g.gridy = r;
            g.gridx = 0;
            g.weightx = 0;
            if (rows[r][0] != null) {
                form.add(rows[r][0], g);
            }
            g.gridx = 1;
            g.weightx = 1;
            if (rows[r][1] != null) {
                form.add(rows[r][1], g);
            }
        }
        return form;
    }

    // ===================== ROUNDED BORDER =====================
    private static class RoundedBorder extends AbstractBorder {

        private final Color color;
        private final int radius;
        private final int thickness;

        RoundedBorder(Color c, int r, int t) {
            color = c;
            radius = r;
            thickness = t;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(thickness, thickness, thickness, thickness);
            return i;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2,
                    w - thickness, h - thickness, radius, radius);
            g2.dispose();
        }
    }

    // DASHBOARD 

    public JPanel createDashboard(MainFrame frame) {

        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(new Color(245, 247, 250));
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // ---- Header ----
        JLabel title = new JLabel("Administrator Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Welcome, " + userName);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        // ---- Card Grid ----
        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setOpaque(false);

        JButton staffBtn = new JButton("Manage Staff");
        JButton studentBtn = new JButton("Manage Students");
        JButton paymentBtn = new JButton("Payment History");

        staffBtn.addActionListener(e ->
                frame.showPanel("AdminStaff"));

        studentBtn.addActionListener(e ->
                frame.showPanel("AdminStudents"));

        paymentBtn.addActionListener(e ->
                frame.showPanel("AdminPayments"));

        styleCardButton(staffBtn);
        styleCardButton(studentBtn);
        styleCardButton(paymentBtn);

        grid.add(staffBtn);
        grid.add(studentBtn);
        grid.add(paymentBtn);

        // ---- Logout ----
        JButton logout = new JButton("Logout");
        styleLogoutButton(logout);

        logout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to log out?",
                    "Log Out",
                    JOptionPane.YES_NO_OPTION
            ) == JOptionPane.YES_OPTION) {

                frame.dispose();
                SwingUtilities.invokeLater(Group28Assignment::login);
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(logout);

        outer.add(header, BorderLayout.NORTH);
        outer.add(grid, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        return outer;
    }

    private void styleCardButton(JButton btn) {

        btn.setLayout(new BorderLayout());
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(30, 41, 59));
        btn.setFocusPainted(false);

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));

        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // Centered text only
        JLabel label = new JLabel(btn.getText(), SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(30, 41, 59));

        btn.removeAll();
        btn.add(label, BorderLayout.CENTER);

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(248, 250, 252));
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(37, 99, 235), 1, true),
                        BorderFactory.createEmptyBorder(30, 20, 30, 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(226, 232, 240), 1, true),
                        BorderFactory.createEmptyBorder(30, 20, 30, 20)
                ));
            }
        });
    }

    private void styleLogoutButton(JButton btn) {
        btn.setBackground(new Color(220, 53, 69));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        btn.setOpaque(true);
    }

    // ===================== STAFF / STUDENT PAGES =====================
    public JPanel createStaffPanel(MainFrame frame) {
        return accountListPanel(
                frame, "Manage Staff", STAFF_ROLES, "AdminStaff");
    }

    public JPanel createStudentPanel(MainFrame frame) {
        return accountListPanel(
                frame, "Manage Students", STUDENT_ROLES, "AdminStudents");
    }

    // ===================== ACCOUNT LIST =====================
    private JPanel accountListPanel(
            MainFrame frame,
            String title,
            String[] roles,
            String cardName) {

        final boolean isStaff = roles.length > 1;
        final String noun = isStaff ? "staff" : "student";

        String[] columns = {
            "ID", "Name", "Email", "Phone No.",
            "Modified By", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(
                loadAccounts(roles), columns) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model) {

            @Override
            public Component prepareRenderer(
                    TableCellRenderer renderer, int row, int column) {

                Component c = super.prepareRenderer(
                        renderer, row, column);

                if (!isRowSelected(row)) {

                    boolean active = "Active".equals(
                            getModel().getValueAt(
                                    convertRowIndexToModel(row), 5));

                    c.setBackground(active ? SOFT_GREEN : SOFT_RED);
                    c.setForeground(TEXT_MAIN);
                }

                return c;
            }
        };

        styleTable(table);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<TableModel> sorter
                = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e)) {

                    int viewRow = table.rowAtPoint(e.getPoint());

                    if (viewRow < 0) {
                        return;
                    }

                    int modelRow = table.convertRowIndexToModel(viewRow);

                    String uid = model.getValueAt(modelRow, 0).toString();

                    frame.refresh("AdminEdit",
                            () -> editAccountPanel(
                                    frame, uid, roles, cardName));
                }
            }
        });

        // ---- Search and filter ----
        JTextField searchField = new JTextField(22);
        styleField(searchField);

        String[] fields = {
            "All", "ID", "Name", "Email",
            "Phone No.", "Modified By"
        };

        JComboBox<String> columnBox = new JComboBox<>(fields);
        styleCombo(columnBox);

        String[] statusFields = {"All", "Active", "Deactivated"};

        JComboBox<String> statusBox = new JComboBox<>(statusFields);
        styleCombo(statusBox);
        statusBox.setSelectedIndex(1);

        Runnable applyFilter = () -> {

            String search = searchField.getText().trim();

            int colIndex = columnBox.getSelectedIndex() - 1;
            int statusIndex = statusBox.getSelectedIndex();

            List<RowFilter<TableModel, Integer>> filters
                    = new ArrayList<>();

            if (!search.isEmpty()) {

                String pattern = "(?i)"
                        + java.util.regex.Pattern.quote(search);

                if (colIndex < 0) {
                    filters.add(RowFilter.regexFilter(
                            pattern, 0, 1, 2, 3, 4));
                } else {
                    filters.add(RowFilter.regexFilter(
                            pattern, colIndex));
                }
            }

            if (statusIndex > 0) {

                String wanted = statusIndex == 1
                        ? "Active" : "Deactivated";

                filters.add(RowFilter.regexFilter(
                        "^" + wanted + "$", 5));
            }

            sorter.setRowFilter(filters.isEmpty()
                    ? null : RowFilter.andFilter(filters));
        };

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                applyFilter.run();
            }

            public void removeUpdate(DocumentEvent e) {
                applyFilter.run();
            }

            public void changedUpdate(DocumentEvent e) {
                applyFilter.run();
            }
        });

        columnBox.addActionListener(e -> applyFilter.run());
        statusBox.addActionListener(e -> applyFilter.run());

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());

        JButton resetBtn = ghostBtn("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            columnBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(1);
            sorter.setRowFilter(null);
            applyFilter.run();
            searchField.requestFocus();
        });

        JButton addBtn = primaryBtn("+ Add " + (isStaff ? "Staff" : "Student"));
        addBtn.addActionListener(e
                -> frame.refresh("AdminCreate",
                        () -> createAccountPanel(frame, roles, cardName)));

        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e
                -> frame.refresh(cardName,
                        () -> accountListPanel(
                                frame, title, roles, cardName)));

        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> frame.showPanel("AdminHome"));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        filterBar.add(formLabel("Status"));
        filterBar.add(statusBox);
        filterBar.add(formLabel("Filter by"));
        filterBar.add(columnBox);
        filterBar.add(searchField);
        filterBar.add(searchBtn);
        filterBar.add(resetBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);
        actions.add(addBtn);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader(title,
                "View and manage " + noun
                + " accounts (double-click a row to edit)"),
                BorderLayout.NORTH);

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filterBar, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);
        topBar.add(bar, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();

        return page;
    }

    // ===================== LOAD ACCOUNTS =====================
    private Object[][] loadAccounts(String[] roles) {

        List<Object[]> rows = new ArrayList<>();

        try {

            Map<String, String> names = userNames();

            for (String line : readLines(USER_FILE)) {

                if (line.isBlank()) {
                    continue;
                }

                String[] a = line.split("\\|", -1);

                if (a.length < 8) {
                    continue;
                }

                if (!Arrays.asList(roles).contains(a[5])) {
                    continue;
                }

                rows.add(new Object[]{
                    a[0],
                    a[1],
                    a[2],
                    a[4],
                    names.getOrDefault(a[6], "-"),
                    "true".equalsIgnoreCase(a[7].trim())
                    ? "Active" : "Deactivated"
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    null, "Error: " + ex.getMessage());
        }

        return rows.toArray(new Object[0][]);
    }

    // ===================== CREATE ACCOUNT =====================
    private JPanel createAccountPanel(
            MainFrame frame, String[] roles, String backCard) {

        final boolean isStaff = roles.length > 1;

        JTextField username = new JTextField(15);
        JPasswordField password = new JPasswordField(15);
        JTextField email = new JTextField(15);
        JTextField phone = new JTextField(15);
        JTextField modifiedBy = new JTextField(userName, 15);

        // Staff: administrator can pick any staff role. Student: fixed.
        JComboBox<String> roleBox = new JComboBox<>(roles);
        roleBox.setEnabled(isStaff);

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Active", "Deactivated"});

        modifiedBy.setEditable(false);

        styleField(username);
        styleField(password);
        styleField(email);
        styleField(phone);
        styleField(modifiedBy);
        styleCombo(roleBox);
        styleCombo(status);

        JCheckBox showPassword = new JCheckBox("Show password");
        styleCheck(showPassword);
        showPassword.addActionListener(e
                -> password.setEchoChar(
                        showPassword.isSelected() ? (char) 0 : '•'));

        JPanel form = buildForm(new JComponent[][]{
            {formLabel("Username"), username},
            {formLabel("Password"), password},
            {null, showPassword},
            {formLabel("Email"), email},
            {formLabel("Role"), roleBox},
            {formLabel("Phone No"), phone},
            {formLabel("Modified By"), modifiedBy},
            {formLabel("Status"), status}
        });

        JButton createBtn = primaryBtn("Create");
        JButton backBtn = ghostBtn("Back");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(createBtn);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader(
                isStaff ? "Create Staff Account" : "Create Student Account",
                "Add a new " + (isStaff ? "staff" : "student") + " account"),
                BorderLayout.NORTH);
        cardBox.add(formScroll(form), BorderLayout.CENTER);

        JPanel page = pagePanel();
        page.add(cardBox, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        createBtn.addActionListener(e -> {

            String u = clean(username.getText());
            String p = new String(password.getPassword());
            String em = clean(email.getText());
            String ph = clean(phone.getText());

            if (!validAccount(page, u, em, ph)) {
                return;
            }

            if (p.isEmpty()) {
                error(page, "Password is required.");
                return;
            }

            if (!validPassword(page, p)) {
                return;
            }

            try {

                List<String> lines = readLines(USER_FILE);

                if (duplicate(lines, u, em, null)) {
                    error(page, "Username or email already exists.");
                    return;
                }

                String id = nextUserId(lines);
                String chosenRole = (String) roleBox.getSelectedItem();

                lines.add(String.join("|",
                        id,
                        u,
                        em,
                        DigestUtils.md5Hex(p),
                        ph,
                        chosenRole,
                        userID,
                        "Active".equals(status.getSelectedItem())
                        ? "true" : "false"
                ));

                writeLines(USER_FILE, lines);

                success(page, "Account created successfully.");

                frame.refresh(backCard,
                        () -> accountListPanel(
                                frame,
                                backCard.equals("AdminStaff")
                                ? "Manage Staff" : "Manage Students",
                                roles,
                                backCard));

            } catch (Exception ex) {
                error(page, ex.getMessage());
            }
        });

        backBtn.addActionListener(e -> frame.showPanel(backCard));

        return page;
    }

    // ===================== EDIT ACCOUNT =====================
    private JPanel editAccountPanel(
            MainFrame frame,
            String uid,
            String[] roles,
            String backCard) {

        String details = findUser(uid);

        if (details == null) {
            JOptionPane.showMessageDialog(
                    frame, "Account not found.");
            frame.showPanel(backCard);
            return new JPanel();
        }

        String[] parts = details.split("\\|", -1);
        final boolean isStaff = roles.length > 1;

        JTextField uidInput = new JTextField(parts[0], 15);
        JTextField username = new JTextField(parts[1], 15);
        JPasswordField password = new JPasswordField("*******", 15);
        JTextField email = new JTextField(parts[2], 15);
        JTextField role = new JTextField(parts[5], 15);
        JTextField phone = new JTextField(parts[4], 15);
        JTextField modifiedBy = new JTextField(userName, 15);

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Active", "Deactivated"});

        status.setSelectedItem(
                "true".equalsIgnoreCase(parts[7].trim())
                ? "Active" : "Deactivated");

        uidInput.setEditable(false);
        role.setEditable(false);
        modifiedBy.setEditable(false);
        password.setEditable(false);

        styleField(uidInput);
        styleField(username);
        styleField(password);
        styleField(email);
        styleField(role);
        styleField(phone);
        styleField(modifiedBy);
        styleCombo(status);

        JButton changePassBtn = ghostBtn("Change Password");
        changePassBtn.addActionListener(e -> resetPasswordDialog(frame, uid));

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);
        passRow.add(password, BorderLayout.CENTER);
        passRow.add(changePassBtn, BorderLayout.EAST);

        JPanel form = buildForm(new JComponent[][]{
            {formLabel("User ID"), uidInput},
            {formLabel("Username"), username},
            {formLabel("Password"), passRow},
            {formLabel("Email"), email},
            {formLabel("Role"), role},
            {formLabel("Phone No"), phone},
            {formLabel("Modified By"), modifiedBy},
            {formLabel("Status"), status}
        });

        JButton editBtn = primaryBtn("Save Changes");
        JButton backBtn = ghostBtn("Back");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(editBtn);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader(
                isStaff ? "Edit Staff Account" : "Edit Student Account",
                "Update account details"),
                BorderLayout.NORTH);
        cardBox.add(formScroll(form), BorderLayout.CENTER);

        JPanel page = pagePanel();
        page.add(cardBox, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        editBtn.addActionListener(e -> {

            String u = clean(username.getText());
            String em = clean(email.getText());
            String ph = clean(phone.getText());


            if (!validAccount(page, u, em, ph)) {
                return;
            }

            try {

                List<String> lines = readLines(USER_FILE);

                if (duplicate(lines, u, em, uid)) {
                    error(page, "Username or email already exists.");
                    return;
                }

                boolean updated = false;

                for (int i = 0; i < lines.size(); i++) {

                    String[] a = lines.get(i).split("\\|", -1);

                    if (a.length >= 8
                            && a[0].equals(uid)
                            && Arrays.asList(roles).contains(a[5])) {

                        a[1] = u;
                        a[2] = em;
                        a[4] = ph;
                        a[6] = userID;

                        a[7] = "Active".equals(status.getSelectedItem())
                                ? "true" : "false";

                        lines.set(i, String.join("|", a));

                        updated = true;
                        break;
                    }
                }

                if (!updated) {
                    error(page, "Account could not be updated.");
                    return;
                }

                writeLines(USER_FILE, lines);

                success(page, "Account updated successfully.");

                frame.refresh(backCard,
                        () -> accountListPanel(
                                frame,
                                backCard.equals("AdminStaff")
                                ? "Manage Staff" : "Manage Students",
                                roles,
                                backCard));

            } catch (Exception ex) {
                error(page, ex.getMessage());
            }
        });

        backBtn.addActionListener(e -> frame.showPanel(backCard));

        return page;
    }

    // ===================== RESET PASSWORD DIALOG (same as Manager) =====================
    private JDialog resetPasswordDialog(MainFrame mainFrame, String targetUid) {
        JDialog frame = new JDialog(mainFrame, "Reset Password",
                Dialog.ModalityType.APPLICATION_MODAL);
        frame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        frame.setSize(420, 340);
        frame.setLocationRelativeTo(mainFrame);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        CardLayout cards = new CardLayout();
        JPanel container = new JPanel(cards);
        container.setOpaque(false);

        JPanel step1Card = card(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;

        JLabel step1Title = titleLabel("Verify Password");
        step1Title.setFont(FONT_BOLD.deriveFont(16f));
        step1Card.add(step1Title, g);

        g.gridy = 1;
        step1Card.add(formLabel("Enter your administrator account password:"), g);

        JPasswordField currentPass = new JPasswordField(20);
        styleField(currentPass);
        g.gridy = 2;
        step1Card.add(currentPass, g);

        JButton verifyBtn = primaryBtn("Verify");
        JButton cancelBtn1 = ghostBtn("Cancel");
        JPanel step1Buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        step1Buttons.setOpaque(false);
        step1Buttons.add(cancelBtn1);
        step1Buttons.add(verifyBtn);
        g.gridy = 3;
        step1Card.add(step1Buttons, g);

        JPanel step2Card = card(new GridBagLayout());
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(6, 6, 6, 6);
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.gridx = 0;
        g2.gridy = 0;
        g2.gridwidth = 2;

        JLabel step2Title = titleLabel("New Password");
        step2Title.setFont(FONT_BOLD.deriveFont(16f));
        step2Card.add(step2Title, g2);

        g2.gridy = 1;
        step2Card.add(formLabel("New password:"), g2);
        JPasswordField newPass = new JPasswordField(20);
        styleField(newPass);
        g2.gridy = 2;
        step2Card.add(newPass, g2);

        g2.gridy = 3;
        step2Card.add(formLabel("Confirm new password:"), g2);
        JPasswordField confirmPass = new JPasswordField(20);
        styleField(confirmPass);
        g2.gridy = 4;
        step2Card.add(confirmPass, g2);

        JCheckBox showPassword = new JCheckBox("Show password");
        styleCheck(showPassword);
        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : '\u2022';
            newPass.setEchoChar(echo);
            confirmPass.setEchoChar(echo);
        });
        g2.gridy = 5;
        step2Card.add(showPassword, g2);

        JButton saveBtn = primaryBtn("Save");
        JButton cancelBtn2 = ghostBtn("Cancel");
        JPanel step2Buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        step2Buttons.setOpaque(false);
        step2Buttons.add(cancelBtn2);
        step2Buttons.add(saveBtn);
        g2.gridy = 6;
        step2Card.add(step2Buttons, g2);

        verifyBtn.addActionListener(e -> {
            String entered = new String(currentPass.getPassword());
            if (entered.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Password should not be blank!",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                currentPass.requestFocus();
                return;
            }
            if (!passwordMatches(entered)) {
                JOptionPane.showMessageDialog(frame,
                        "Incorrect password. Try again.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                currentPass.setText("");
                currentPass.requestFocus();
                return;
            }
            cards.show(container, "STEP2");
            newPass.requestFocus();
        });

        saveBtn.addActionListener(e -> {
            String np = new String(newPass.getPassword());
            String cp = new String(confirmPass.getPassword());
            if (!np.matches(PASSWORD_REGEX)) {
                JOptionPane.showMessageDialog(frame,
                        "New password must be at least 8 characters and contain\n"
                        + "an uppercase letter, a lowercase letter, and a digit.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                newPass.requestFocus();
                return;
            }
            if (!np.equals(cp)) {
                JOptionPane.showMessageDialog(frame,
                        "Passwords do not match.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                confirmPass.setText("");
                confirmPass.requestFocus();
                return;
            }
            try {
                boolean ok = updatePasswordInFile(targetUid, DigestUtils.md5Hex(np));
                if (ok) {
                    JOptionPane.showMessageDialog(frame,
                            "Password updated successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    frame.dispose();
                } else {
                    JOptionPane.showMessageDialog(frame,
                            "Could not find the account in users.txt.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Failed to save password: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn1.addActionListener(e -> frame.dispose());
        cancelBtn2.addActionListener(e -> frame.dispose());

        container.add(step1Card, "STEP1");
        container.add(step2Card, "STEP2");
        cards.show(container, "STEP1");

        content.add(container, BorderLayout.CENTER);
        frame.setContentPane(content);
        frame.setVisible(true);
        return frame;
    }

    /** Checks the entered password against the logged-in administrator's
     *  record read directly from users.txt (not a cached field). */
    private boolean passwordMatches(String entered) {

        String stored = null;

        try {
            for (String line : readLines(USER_FILE)) {

                String[] a = line.split("\\|", -1);

                if (a.length >= 8 && a[0].trim().equals(userID.trim())) {
                    stored = a[3].trim();
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        if (stored == null || stored.isEmpty()) {
            stored = userPassword == null ? null : userPassword.trim();
        }

        if (stored == null) {
            return false;
        }

        return stored.equalsIgnoreCase(DigestUtils.md5Hex(entered));
    }

    private boolean updatePasswordInFile(String uid, String newPassword) throws IOException {
        Path source = Path.of(USER_FILE);
        Path temp = Path.of(USER_FILE + ".tmp");
        List<String> lines = Files.readAllLines(source);
        boolean found = false;
        try (BufferedWriter w = Files.newBufferedWriter(temp,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length >= 8 && p[0].trim().equals(uid)) {
                    p[3] = newPassword;
                    w.write(String.join("|", p));
                    found = true;
                } else {
                    w.write(line);
                }
                w.newLine();
            }
        }
        if (found) {
            Files.move(temp, source, StandardCopyOption.REPLACE_EXISTING);
        } else {
            Files.deleteIfExists(temp);
        }
        return found;
    }

    private JScrollPane formScroll(JPanel form) {
        JScrollPane s = new JScrollPane(form);
        s.setBorder(null);
        s.getViewport().setBackground(CARD_BG);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    // ===================== PAYMENT HISTORY =====================
    public JPanel createPaymentPanel(MainFrame frame) {

        String[] columns = {
            "Transaction ID", "User ID", "Name",
            "Date / Time", "Amount", "Description"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Full-row transaction colours (green = top up, red = payment)
        JTable table = new JTable(model) {

            @Override
            public Component prepareRenderer(
                    TableCellRenderer renderer, int row, int column) {

                Component c = super.prepareRenderer(renderer, row, column);

                if (!isRowSelected(row)) {
                    int modelRow = convertRowIndexToModel(row);
                    Object amountValue = getModel().getValueAt(modelRow, 4);

                    String amount = amountValue == null
                            ? "" : amountValue.toString().trim();

                    c.setBackground(amount.startsWith("+")
                            ? SOFT_GREEN : SOFT_RED);
                    c.setForeground(TEXT_MAIN);
                }

                return c;
            }
        };

        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(200);

        // ---- Filters ----
        JTextField search = new JTextField(20);
        styleField(search);

        JComboBox<String> type = new JComboBox<>(
                new String[]{"All", "Top Up", "Payment"});
        styleCombo(type);

        JButton find = primaryBtn("Search");
        JButton reset = ghostBtn("Reset");
        JButton back = ghostBtn("← Back");

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        filterBar.add(formLabel("Type"));
        filterBar.add(type);
        filterBar.add(formLabel("Search"));
        filterBar.add(search);
        filterBar.add(find);
        filterBar.add(reset);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(back);

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filterBar, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(sectionHeader("Payment History",
                "View and search all transaction records"),
                BorderLayout.NORTH);
        top.add(bar, BorderLayout.SOUTH);

        // ---- Summary ----
        JLabel summary = new JLabel(" ");
        summary.setFont(FONT_BOLD);
        summary.setForeground(TEXT_MAIN);

        JLabel readOnly = new JLabel("(Read Only)");
        readOnly.setFont(FONT_LABEL);
        readOnly.setForeground(TEXT_MUTED);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(summary);
        bottom.add(readOnly);

        back.addActionListener(e -> frame.showPanel("AdminHome"));

        JPanel page = pagePanel();

        // ---- Load and filter payment records ----
        Runnable refresh = () -> {

            model.setRowCount(0);

            double topUp = 0;
            double paid = 0;

            String q = search.getText().trim().toLowerCase();

            try {

                Map<String, String> names = userNames();
                Map<String, String> classNames = classNames();

                for (String line : readLines(PAYMENT_FILE)) {

                    if (line.isBlank()) {
                        continue;
                    }

                    String[] a = line.split("\\s*\\|\\s*", -1);

                    if (a.length < 5) {
                        continue;
                    }

                    String amount = a[3].trim();
                    boolean isTopUp = amount.startsWith("+");

                    String kind = isTopUp ? "Top Up" : "Payment";

                    String[] row = {
                        a[0].trim(),
                        a[1].trim(),
                        names.getOrDefault(a[1].trim(), "-"),
                        a[2].trim(),
                        amount,
                        describePayment(a[4].trim(), classNames)
                    };

                    boolean matchesText = q.isEmpty()
                            || String.join(" ", row)
                                    .toLowerCase().contains(q);

                    boolean matchesType
                            = "All".equals(type.getSelectedItem())
                            || kind.equals(type.getSelectedItem());

                    if (!(matchesText && matchesType)) {
                        continue;
                    }

                    model.addRow(row);

                    double value = parseAmount(amount);

                    if (isTopUp) {
                        topUp += value;
                    } else {
                        paid += value;
                    }
                }

            } catch (Exception ex) {
                error(page, ex.getMessage());
            }

            summary.setText(String.format(
                    Locale.US,
                    "Records: %d   |   Top-ups: RM%.2f   |   Payments: RM%.2f",
                    model.getRowCount(), topUp, paid));

            table.repaint();
        };

        find.addActionListener(e -> refresh.run());
        search.addActionListener(e -> refresh.run());
        type.addActionListener(e -> refresh.run());

        reset.addActionListener(e -> {
            search.setText("");
            type.setSelectedIndex(0);
            refresh.run();
        });

        page.add(top, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        refresh.run();

        return page;
    }

    // ===================== HELPERS =====================
    private String findUser(String uid) {

        try {

            for (String line : readLines(USER_FILE)) {

                String[] a = line.split("\\|", -1);

                if (a.length >= 8 && a[0].equals(uid)) {
                    return line;
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }

        return null;
    }

    /** Reads users.txt once and returns userID -> username. */
    private Map<String, String> userNames() {

        Map<String, String> map = new HashMap<>();

        try {

            for (String line : readLines(USER_FILE)) {

                String[] a = line.split("\\|", -1);

                if (a.length >= 2) {
                    map.put(a[0], a[1]);
                }
            }

        } catch (Exception ignored) {
        }

        return map;
    }

    /** Reads schedules.txt once and returns normalized classID -> class name. */
    private Map<String, String> classNames() {

        Map<String, String> map = new HashMap<>();

        try {

            for (String line : readLines(SCHEDULE_FILE)) {

                if (line.isBlank()) {
                    continue;
                }

                String[] a = line.split("\\|", -1);

                if (a.length < 10) {
                    continue;
                }

                map.put(normalizeClassID(a[0].trim()), a[1].trim());
            }

        } catch (Exception ignored) {
        }

        return map;
    }

    /** Replaces a class ID inside brackets, e.g. "(C000004)", with the class name. */
    private String describePayment(String description, Map<String, String> classNames) {

        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\\(([^)]*)\\)").matcher(description);

        StringBuffer out = new StringBuffer();

        while (m.find()) {

            String inner = m.group(1).trim();
            String name = inner.matches("[A-Za-z]*\\d+")
                    ? classNames.get(normalizeClassID(inner)) : null;

            m.appendReplacement(out, java.util.regex.Matcher.quoteReplacement(
                    name == null ? m.group() : "(" + name + ")"));
        }

        m.appendTail(out);

        return out.toString();
    }

    private static String normalizeClassID(String id) {

        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("[A-Za-z]*(\\d+)").matcher(id.trim());

        if (!m.find()) {
            return id.trim().toUpperCase();
        }

        return "C" + Integer.parseInt(m.group(1));
    }

    private static double parseAmount(String s) {
        try {
            return Math.abs(Double.parseDouble(
                    s.replaceAll("[^0-9.]", "")));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static List<String> readLines(String file)
            throws Exception {

        Path path = Path.of(file);

        if (!Files.exists(path)) {
            return new ArrayList<>();
        }

        return new ArrayList<>(Files.readAllLines(path));
    }

    private static void writeLines(
            String file, List<String> lines) throws Exception {

        Files.write(Path.of(file), lines);
    }

    private static String clean(String value) {
        return value == null ? ""
                : value.replace("|", " ")
                .replace("\n", " ")
                .replace("\r", " ").trim();
    }

    private static boolean validEmail(String email) {
        return email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /** Validates username, email and phone (password is validated separately). */
    private boolean validAccount(
            Component parent,
            String username,
            String email,
            String phone) {

        if (username.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            error(parent, "Username, email and phone are required.");
            return false;
        }

        if (!validEmail(email)) {
            error(parent, "Enter a valid email address.");
            return false;
        }

        if (!phone.matches("[0-9+ -]{8,15}")) {
            error(parent, "Enter a valid phone number.");
            return false;
        }

        return true;
    }

    private boolean validPassword(Component parent, String password) {

        if (!password.matches(PASSWORD_REGEX)) {
            error(parent,
                    "Password must be at least 8 characters and contain\n"
                    + "an uppercase letter, a lowercase letter and a digit.");
            return false;
        }

        return true;
    }

    private static boolean duplicate(
            List<String> lines,
            String username,
            String email,
            String ignoreId) {

        for (String line : lines) {

            String[] a = line.split("\\|", -1);

            if (a.length < 8 || a[0].equals(ignoreId)) {
                continue;
            }

            if (a[1].equalsIgnoreCase(username)
                    || a[2].equalsIgnoreCase(email)) {
                return true;
            }
        }

        return false;
    }

    private static String nextUserId(List<String> lines) {

        int max = 0;

        for (String line : lines) {

            String[] a = line.split("\\|", -1);

            try {
                max = Math.max(max,
                        Integer.parseInt(
                                a[0].replaceAll("\\D", "")));
            } catch (NumberFormatException ignored) {
            }
        }

        return String.format("UID%06d", max + 1);
    }

    private static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent, message, "Validation Error",
                JOptionPane.WARNING_MESSAGE);
    }

    private static void success(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent, message, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }
}