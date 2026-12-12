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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.text.*;
import org.apache.commons.codec.digest.DigestUtils;

public class Manager extends User {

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

    private MainFrame mainFrame;

    public Manager(String userID) {
        super(userID);
    }

    private JPanel pagePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(BG_PAGE);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        return p;
    }

    private JPanel card() {
        return card(new BorderLayout());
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
        t.getTableHeader().setReorderingAllowed(false);

        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_BOLD);
        h.setBackground(new Color(248, 250, 252));
        h.setForeground(TEXT_MAIN);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        h.setPreferredSize(new Dimension(0, 36));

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

    public JPanel createManagerPanel(MainFrame mainFrame) {
        JTextField usernameInput = new JTextField(15);
        JPasswordField passwordInput = new JPasswordField(15);
        JTextField emailInput = new JTextField(15);
        JTextField roleInput = new JTextField("Manager", 15);
        JTextField phoneInput = new JTextField(15);
        JTextField createdByInput = new JTextField(this.userName, 15);
        JComboBox<Status> statusBox = new JComboBox<>(Status.values());

        roleInput.setEditable(false);
        createdByInput.setEditable(false);
        styleField(usernameInput);
        styleField(passwordInput);
        styleField(emailInput);
        styleField(roleInput);
        styleField(phoneInput);
        styleField(createdByInput);
        styleCombo(statusBox);
        
        usernameInput.setText("");
        passwordInput.setText("");
        emailInput.setText("");
        phoneInput.setText("");

        blockWhitespace(usernameInput);
        blockWhitespace(passwordInput);
        blockWhitespace(emailInput);
        blockWhitespace(phoneInput);

        JCheckBox showPassword = new JCheckBox("Show password");
        styleCheck(showPassword);
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                passwordInput.setEchoChar((char) 0);
            } else {
                passwordInput.setEchoChar('•');
            }
        });

        JPanel form = buildForm(new JComponent[][]{
            {formLabel("Username"), usernameInput},
            {formLabel("Password"), passwordInput},
            {null, showPassword},
            {formLabel("Email"), emailInput},
            {formLabel("Role"), roleInput},
            {formLabel("Phone No"), phoneInput},
            {formLabel("Modified By"), createdByInput},
            {formLabel("Status"), statusBox}
        });

        JButton submitBtn = primaryBtn("Create");
        JButton backBtn = ghostBtn("Back");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(submitBtn);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader("Create Manager", "Add a new manager account"), BorderLayout.NORTH);
        cardBox.add(form, BorderLayout.CENTER);

        JPanel page = pagePanel();
        page.add(cardBox, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        submitBtn.addActionListener(e -> handleSubmit(
                mainFrame, null, usernameInput, passwordInput,
                emailInput, roleInput, phoneInput, statusBox));
        backBtn.addActionListener(e -> mainFrame.showPanel("ViewManager"));
        return page;
    }

    public JPanel editManagerPanel(MainFrame mainFrame, String uid) {
        JTextField uidInput = new JTextField(15);
        JTextField usernameInput = new JTextField(15);
        JPasswordField passwordInput = new JPasswordField(15);
        JTextField emailInput = new JTextField(15);
        JTextField roleInput = new JTextField("Manager", 15);
        JTextField phoneInput = new JTextField(15);
        JTextField createdByInput = new JTextField(this.userName, 15);
        JComboBox<Status> statusBox = new JComboBox<>(Status.values());
        JButton changePassBtn = ghostBtn("Change Password");
        changePassBtn.addActionListener(e -> resetPasswordFrame(uid));

        uidInput.setEditable(false);
        roleInput.setEditable(false);
        createdByInput.setEditable(false);
        passwordInput.setEditable(false);

        styleField(uidInput);
        styleField(usernameInput);
        styleField(passwordInput);
        styleField(emailInput);
        styleField(roleInput);
        styleField(phoneInput);
        styleField(createdByInput);
        styleCombo(statusBox);

        String details = loadEditUser(uid);
        String parts[] = details.split("\\|");

        uidInput.setText(parts[0]);
        usernameInput.setText(parts[1]);
        passwordInput.setText("*******");
        emailInput.setText(parts[2]);
        roleInput.setText(parts[5]);
        phoneInput.setText(parts[4]);
        createdByInput.setText(parts[6]);
        statusBox.setSelectedItem(Status.fromString(parts[7]));

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);
        passRow.add(passwordInput, BorderLayout.CENTER);
        passRow.add(changePassBtn, BorderLayout.EAST);

        JPanel form = buildForm(new JComponent[][]{
            {formLabel("User ID"), uidInput},
            {formLabel("Username"), usernameInput},
            {formLabel("Password"), passRow},
            {formLabel("Email"), emailInput},
            {formLabel("Role"), roleInput},
            {formLabel("Phone No"), phoneInput},
            {formLabel("Modified By"), createdByInput},
            {formLabel("Status"), statusBox}
        });

        JButton submitBtn = primaryBtn("Save Changes");
        JButton backBtn = ghostBtn("Back");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(submitBtn);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader("Edit Manager", "Update manager details"), BorderLayout.NORTH);
        cardBox.add(form, BorderLayout.CENTER);

        JPanel page = pagePanel();
        page.add(cardBox, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        submitBtn.addActionListener(e -> handleSubmit(
                mainFrame, uidInput, usernameInput, passwordInput,
                emailInput, roleInput, phoneInput, statusBox));
        backBtn.addActionListener(e -> mainFrame.showPanel("ViewManager"));
        return page;
    }

    private String loadEditUser(String uid) {
        Path path = Path.of("data/users.txt");
        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 1 && parts[0].equals(uid)) {
                    String createdByName = new User(parts[6]).getUserName();
                    parts[6] = createdByName;
                    return String.join("|", parts);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Could not load: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private void handleSubmit(MainFrame mainFrame,
            JTextField uidInput,
            JTextField usernameInput,
            JPasswordField passwordInput,
            JTextField emailInput,
            JTextField roleInput,
            JTextField phoneInput,
            JComboBox<Status> statusInput) {
        String uid = (uidInput == null || uidInput.getText().trim().isEmpty())
                ? null : uidInput.getText().trim();
        String username = usernameInput.getText().trim();
        String password = new String(passwordInput.getPassword());
        String email = emailInput.getText().trim();
        String phoneNo = phoneInput.getText().trim();
        String role = roleInput.getText().trim();
        String createdBy = this.userID;
        Status sel = (Status) statusInput.getSelectedItem();
        boolean status = sel != null && sel.getValue();

        if (username.isEmpty()) {
            warn(mainFrame, "Username is required.", usernameInput);
            return;
        }

        if (uid == null) {
            try {
                List<String> lines = Files.readAllLines(Path.of("data/users.txt"));
                for (String line : lines) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 8) {
                        continue;
                    }
                    if (parts[1].equalsIgnoreCase(username)) {
                        warn(mainFrame,
                                "Username '" + username + "' already exists!!",
                                usernameInput);
                        return;
                    }
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Read Failed: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        String passwordRegex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$";
        if (!password.matches(passwordRegex) && uid == null) {
            warn(mainFrame,
                    "Password must be at least 8 characters and contain\n"
                    + "an uppercase letter, a lowercase letter, and a digit.",
                    passwordInput);
            return;
        }

        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            warn(mainFrame, "Email must look like name@domain.com.", emailInput);
            return;
        }

        try {
            List<String> lines = Files.readAllLines(Path.of("data/users.txt"));
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 8) {
                    continue;
                }
                if (uid != null && parts[0].equalsIgnoreCase(uid)) {
                    continue;
                }
                if (parts[2].equalsIgnoreCase(email)) {
                    warn(mainFrame,
                            "Email '" + email + "' already exists!!",
                            emailInput);
                    return;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Read Failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!phoneNo.matches("\\d{9}")) {
            warn(mainFrame, "Phone number must be exactly 9 digits.", phoneInput);
            return;
        }

        try {
            if (uid != null && !uid.isEmpty()) {
                try {
                    List<String> lines = Files.readAllLines(Path.of("data/users.txt"));
                    for (String line : lines) {
                        if (line.isBlank()) {
                            continue;
                        }
                        String[] parts = line.split("\\|", -1);
                        if (parts[0].equalsIgnoreCase(uid)) {
                            User editUser = new User(uid);
                            editUser.editInFile(username, email, phoneNo, createdBy, status);
                            JOptionPane.showMessageDialog(mainFrame,
                                    role + " updated: " + username,
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            break;
                        }
                    }
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Save failed: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                User newUser = new User(username, email, password, phoneNo, role, createdBy, status);
                newUser.storeInFile(role);
                JOptionPane.showMessageDialog(mainFrame,
                        role + " created: " + username,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }

            if (role.equals("Manager")) {
                mainFrame.refresh("ViewManager", () -> loadManagerPanel(mainFrame));
            } else if (role.equals("Admin")) {
                mainFrame.refresh("ViewAdmin", () -> loadAdminPanel(mainFrame));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Could not save: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void warn(MainFrame mainFrame, String message, JTextField focusField) {
        JOptionPane.showMessageDialog(mainFrame, message,
                "Validation Error", JOptionPane.WARNING_MESSAGE);
        focusField.requestFocus();
    }

    public JPanel loadManagerPanel(MainFrame mainFrame) {
        String[] columns = {"ID", "Name", "Email", "Phone No.", "Modified By", "Status"};
        Object[][] data = loadUser("Manager");
        JTable table = new JTable(data, columns) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    boolean active = "Active".equals(
                            getModel().getValueAt(convertRowIndexToModel(row), 5));
                    c.setBackground(active ? SOFT_GREEN : SOFT_RED);
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };
        styleTable(table);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int viewRow = table.rowAtPoint(e.getPoint());
                    if (viewRow < 0) {
                        return;
                    }
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    String uid = (String) table.getModel().getValueAt(modelRow, 0);
                    mainFrame.refresh("EditManagerPanel", () -> editManagerPanel(mainFrame, uid));
                    mainFrame.showEditManagerPanel(uid);
                }
            }
        });

        // ---- Filter controls ----
        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] fields = {"All", "ID", "Name", "Email", "Phone No.", "Modified By"};
        JComboBox<String> columnBox = new JComboBox<>(fields);
        styleCombo(columnBox);
        String[] statusFields = {"All", "Active", "Deactivated"};
        JComboBox<String> statusBox = new JComboBox<>(statusFields);
        styleCombo(statusBox);
        statusBox.setSelectedIndex(1);

        Runnable applyFilter = () -> {
            String search = searchField.getText().trim();
            int colIndex = columnBox.getSelectedIndex() - 1;
            int statusIdx = statusBox.getSelectedIndex();
            java.util.List<RowFilter<TableModel, Integer>> filters = new java.util.ArrayList<>();
            if (!search.isEmpty()) {
                String pat = "(?i)" + java.util.regex.Pattern.quote(search);
                if (colIndex < 0) {
                    filters.add(RowFilter.regexFilter(pat, 0, 1, 2, 3, 4));
                } else {
                    filters.add(RowFilter.regexFilter(pat, colIndex));
                }
            }
            if (statusIdx > 0) {
                String wanted = (statusIdx == 1) ? "Active" : "Deactivated";
                filters.add(RowFilter.regexFilter("^" + wanted + "$", 5));
            }
            sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        };
        statusBox.addActionListener(e -> applyFilter.run());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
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

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
            columnBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(1);
            searchField.requestFocus();
        });

        // ---- First row: filters ----
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Status"));
        filters.add(statusBox);
        filters.add(formLabel("Filter by"));
        filters.add(columnBox);
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(clearBtn);

        // ---- Second row: actions ----
        JButton addBtn = primaryBtn("+ Add Manager");
        addBtn.addActionListener(e -> mainFrame.showPanel("CreateManager"));
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e
                -> mainFrame.refresh("ViewManager", () -> loadManagerPanel(mainFrame)));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Manager"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);
        actions.add(addBtn);

        // ---- Stack filters over actions ----
        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.setOpaque(false);
        controls.add(filters, BorderLayout.NORTH);
        controls.add(actions, BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Managers", "View and manage manager accounts"), BorderLayout.NORTH);
        topBar.add(controls, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();
        return page;
    }

    private Object[][] loadUser(String role) {
        List<Object[]> rows = new ArrayList<>();
        Path file = Path.of("data/users.txt");
        StringTokenizer st = new StringTokenizer(role, ",");
        List<String> roles = new ArrayList<>();
        while (st.hasMoreTokens()) {
            roles.add(st.nextToken());
        }

        if (!Files.exists(file)) {
            return new Object[0][0];
        }
        try {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length < 8) {
                    continue;
                }
                if (!roles.contains(p[5])) {
                    continue;
                }

                String createdByName = new User(p[6]).getUserName();
                if (roles.size() > 1) {
                    rows.add(new Object[]{
                        p[0], p[1], p[2], p[4], createdByName, p[5],
                        p[7].equals("true") ? "Active" : "Deactivated"
                    });
                } else {
                    rows.add(new Object[]{
                        p[0], p[1], p[2], p[4], createdByName,
                        p[7].equals("true") ? "Active" : "Deactivated"
                    });
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return rows.toArray(new Object[0][]);
    }

    public JPanel createAdminPanel(MainFrame mainFrame) {
        JTextField usernameInput = new JTextField(15);
        JPasswordField passwordInput = new JPasswordField(15);
        JTextField emailInput = new JTextField(15);
        JTextField roleInput = new JTextField("Admin", 15);
        JTextField phoneInput = new JTextField(15);
        JTextField createdByInput = new JTextField(this.userName, 15);
        JComboBox<Status> statusBox = new JComboBox<>(Status.values());
        roleInput.setEditable(false);
        createdByInput.setEditable(false);

        styleField(usernameInput);
        styleField(passwordInput);
        styleField(emailInput);
        styleField(roleInput);
        styleField(phoneInput);
        styleField(createdByInput);
        styleCombo(statusBox);
        
        usernameInput.setText("");
        passwordInput.setText("");
        emailInput.setText("");
        phoneInput.setText("");

        blockWhitespace(usernameInput);
        blockWhitespace(passwordInput);
        blockWhitespace(emailInput);
        blockWhitespace(phoneInput);

        JCheckBox showPassword = new JCheckBox("Show password");
        styleCheck(showPassword);
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                passwordInput.setEchoChar((char) 0);
            } else {
                passwordInput.setEchoChar('•');
            }
        });

        JPanel form = buildForm(new JComponent[][]{
            {formLabel("Username"), usernameInput},
            {formLabel("Password"), passwordInput},
            {null, showPassword},
            {formLabel("Email"), emailInput},
            {formLabel("Role"), roleInput},
            {formLabel("Phone No"), phoneInput},
            {formLabel("Modified By"), createdByInput},
            {formLabel("Status"), statusBox}
        });

        JButton submitBtn = primaryBtn("Create");
        JButton backBtn = ghostBtn("Back");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(submitBtn);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader("Create Administrator", "Add a new administrator account"), BorderLayout.NORTH);
        cardBox.add(form, BorderLayout.CENTER);

        JPanel page = pagePanel();
        page.add(cardBox, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        submitBtn.addActionListener(e -> handleSubmit(
                mainFrame, null, usernameInput, passwordInput,
                emailInput, roleInput, phoneInput, statusBox));
        backBtn.addActionListener(e -> mainFrame.showPanel("ViewAdmin"));
        return page;
    }

    public JPanel editAdminPanel(MainFrame mainFrame, String uid) {
        JTextField uidInput = new JTextField(15);
        JTextField usernameInput = new JTextField(15);
        JPasswordField passwordInput = new JPasswordField(15);
        JTextField emailInput = new JTextField(15);
        JTextField roleInput = new JTextField("Admin", 15);
        JTextField phoneInput = new JTextField(15);
        JTextField createdByInput = new JTextField(this.userName, 15);
        JComboBox<Status> statusBox = new JComboBox<>(Status.values());
        JButton changePassBtn = ghostBtn("Change Password");
        changePassBtn.addActionListener(e -> resetPasswordFrame(uid));

        uidInput.setEditable(false);
        roleInput.setEditable(false);
        createdByInput.setEditable(false);
        passwordInput.setEditable(false);

        styleField(uidInput);
        styleField(usernameInput);
        styleField(passwordInput);
        styleField(emailInput);
        styleField(roleInput);
        styleField(phoneInput);
        styleField(createdByInput);
        styleCombo(statusBox);

        String details = loadEditUser(uid);
        String parts[] = details.split("\\|");

        uidInput.setText(parts[0]);
        usernameInput.setText(parts[1]);
        passwordInput.setText("*******");
        emailInput.setText(parts[2]);
        roleInput.setText(parts[5]);
        phoneInput.setText(parts[4]);
        createdByInput.setText(parts[6]);
        statusBox.setSelectedItem(Status.fromString(parts[7]));

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);
        passRow.add(passwordInput, BorderLayout.CENTER);
        passRow.add(changePassBtn, BorderLayout.EAST);

        JPanel form = buildForm(new JComponent[][]{
            {formLabel("User ID"), uidInput},
            {formLabel("Username"), usernameInput},
            {formLabel("Password"), passRow},
            {formLabel("Email"), emailInput},
            {formLabel("Role"), roleInput},
            {formLabel("Phone No"), phoneInput},
            {formLabel("Modified By"), createdByInput},
            {formLabel("Status"), statusBox}
        });

        JButton submitBtn = primaryBtn("Save Changes");
        JButton backBtn = ghostBtn("Back");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(submitBtn);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader("Edit Administrator", "Update administrator details"), BorderLayout.NORTH);
        cardBox.add(form, BorderLayout.CENTER);

        JPanel page = pagePanel();
        page.add(cardBox, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        submitBtn.addActionListener(e -> handleSubmit(
                mainFrame, uidInput, usernameInput, passwordInput,
                emailInput, roleInput, phoneInput, statusBox));
        backBtn.addActionListener(e -> mainFrame.showPanel("ViewAdmin"));
        return page;
    }

    public JPanel loadAdminPanel(MainFrame mainFrame) {
        String[] columns = {"ID", "Name", "Email", "Phone No.", "Modified By", "Status"};
        Object[][] data = loadUser("Admin");
        JTable table = new JTable(data, columns) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    boolean active = "Active".equals(
                            getModel().getValueAt(convertRowIndexToModel(row), 5));
                    c.setBackground(active ? SOFT_GREEN : SOFT_RED);
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };
        styleTable(table);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int viewRow = table.rowAtPoint(e.getPoint());
                    if (viewRow < 0) {
                        return;
                    }
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    String uid = (String) table.getModel().getValueAt(modelRow, 0);
                    mainFrame.refresh("EditAdminPanel", () -> editAdminPanel(mainFrame, uid));
                    mainFrame.showEditAdminPanel(uid);
                }
            }
        });

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] fields = {"All", "ID", "Name", "Email", "Phone No.", "Modified By"};
        JComboBox<String> columnBox = new JComboBox<>(fields);
        styleCombo(columnBox);
        String[] statusFields = {"All", "Active", "Deactivated"};
        JComboBox<String> statusBox = new JComboBox<>(statusFields);
        styleCombo(statusBox);
        statusBox.setSelectedIndex(1);

        Runnable applyFilter = () -> {
            String search = searchField.getText().trim();
            int colIndex = columnBox.getSelectedIndex() - 1;
            int statusIdx = statusBox.getSelectedIndex();
            java.util.List<RowFilter<TableModel, Integer>> filters = new java.util.ArrayList<>();
            if (!search.isEmpty()) {
                String pat = "(?i)" + java.util.regex.Pattern.quote(search);
                if (colIndex < 0) {
                    filters.add(RowFilter.regexFilter(pat, 0, 1, 2, 3, 4));
                } else {
                    filters.add(RowFilter.regexFilter(pat, colIndex));
                }
            }
            if (statusIdx > 0) {
                String wanted = (statusIdx == 1) ? "Active" : "Deactivated";
                filters.add(RowFilter.regexFilter("^" + wanted + "$", 5));
            }
            sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        };
        statusBox.addActionListener(e -> applyFilter.run());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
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

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
            columnBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(1);
            searchField.requestFocus();
        });
        JButton addBtn = primaryBtn("+ Add Admin");
        addBtn.addActionListener(e
                -> mainFrame.refresh("CreateAdmin",
                        () -> createAdminPanel(mainFrame)));
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e
                -> mainFrame.refresh("ViewAdmin", () -> loadAdminPanel(mainFrame)));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Manager"));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Status"));
        filters.add(statusBox);
        filters.add(formLabel("Filter by"));
        filters.add(columnBox);
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);
        actions.add(addBtn);

        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.setOpaque(false);
        controls.add(filters, BorderLayout.NORTH);
        controls.add(actions, BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Administrators", "View and manage administrator accounts"), BorderLayout.NORTH);
        topBar.add(controls, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();
        return page;
    }

    public JPanel loadStaffPanel(MainFrame mainFrame) {
        String[] columns = {"ID", "Name", "Email", "Phone No.", "Modified By", "Role", "Status"};
        Object[][] data = loadUser("Instructor,Attendance Officer,Facility Officer");
        JTable table = new JTable(data, columns) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    boolean active = "Active".equals(
                            getModel().getValueAt(convertRowIndexToModel(row), 6));
                    c.setBackground(active ? SOFT_GREEN : SOFT_RED);
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };
        styleTable(table);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] fields = {"All", "ID", "Name", "Email", "Phone No.", "Modified By"};
        JComboBox<String> columnBox = new JComboBox<>(fields);
        styleCombo(columnBox);
        String[] statusFields = {"All", "Active", "Deactivated"};
        JComboBox<String> statusBox = new JComboBox<>(statusFields);
        styleCombo(statusBox);
        String[] roleFields = {"All", "Instructor", "Attendance Officer", "Facility Officer"};
        JComboBox<String> roleBox = new JComboBox<>(roleFields);
        styleCombo(roleBox);
        statusBox.setSelectedIndex(1);

        Runnable applyFilter = () -> {
            String search = searchField.getText().trim();
            int colIndex = columnBox.getSelectedIndex() - 1;
            int statusIdx = statusBox.getSelectedIndex();
            int roleIdx = roleBox.getSelectedIndex();
            java.util.List<RowFilter<TableModel, Integer>> filters = new java.util.ArrayList<>();
            if (!search.isEmpty()) {
                String pat = "(?i)" + java.util.regex.Pattern.quote(search);
                if (colIndex < 0) {
                    filters.add(RowFilter.regexFilter(pat, 0, 1, 2, 3, 4));
                } else {
                    filters.add(RowFilter.regexFilter(pat, colIndex));
                }
            }
            if (roleIdx > 0) {
                String wanted = (String) roleBox.getSelectedItem();
                filters.add(RowFilter.regexFilter("^" + wanted + "$", 5));
            }
            if (statusIdx > 0) {
                String wanted = (statusIdx == 1) ? "Active" : "Deactivated";
                filters.add(RowFilter.regexFilter("^" + wanted + "$", 6));
            }
            sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        };
        statusBox.addActionListener(e -> applyFilter.run());
        roleBox.addActionListener(e -> applyFilter.run());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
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

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
            columnBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(1);
            roleBox.setSelectedIndex(0);
            searchField.requestFocus();
        });
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e
                -> mainFrame.refresh("ViewStaff", () -> loadStaffPanel(mainFrame)));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Manager"));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Status"));
        filters.add(statusBox);
        filters.add(formLabel("Role"));
        filters.add(roleBox);
        filters.add(formLabel("Filter by"));
        filters.add(columnBox);
        filters.add(searchField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(searchBtn);
        actions.add(clearBtn);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.setOpaque(false);
        controls.add(filters, BorderLayout.NORTH);
        controls.add(actions, BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Staff", "View and manage instructors and officers"), BorderLayout.NORTH);
        topBar.add(controls, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();
        return page;
    }

    public JPanel loadInstructorPanel(MainFrame mainFrame) {
        String[] columns = {"ID", "Instructor", "Average Rate", "Total Classes"};
        Object[][] data = loadInstructor();
        JTable table = new JTable(data, columns) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    Object rateValue = getModel().getValueAt(convertRowIndexToModel(row), 2);
                    double rate = 0.0;
                    try {
                        rate = Double.parseDouble(rateValue.toString().trim());
                    } catch (NumberFormatException | NullPointerException ex) {
                        rate = 0.0;
                    }
                    c.setBackground(rate < 2.0 ? SOFT_RED : SOFT_GREEN);
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };
        styleTable(table);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int viewRow = table.rowAtPoint(e.getPoint());
                    if (viewRow < 0) {
                        return;
                    }
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    String instructorUID = (String) table.getModel().getValueAt(modelRow, 0);
                    mainFrame.showInstructorDetailPanel(instructorUID);
                }
            }
        });

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] fields = {"All", "ID", "Name"};
        JComboBox<String> columnBox = new JComboBox<>(fields);
        styleCombo(columnBox);

        Runnable applyFilter = () -> {
            String search = searchField.getText().trim();
            int colIndex = columnBox.getSelectedIndex() - 1;
            java.util.List<RowFilter<TableModel, Integer>> filters = new java.util.ArrayList<>();
            if (!search.isEmpty()) {
                String pat = "(?i)" + java.util.regex.Pattern.quote(search);
                if (colIndex < 0) {
                    filters.add(RowFilter.regexFilter(pat, 0, 1, 2));
                } else {
                    filters.add(RowFilter.regexFilter(pat, colIndex));
                }
            }
            sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        };
        searchField.getDocument().addDocumentListener(new DocumentListener() {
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

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
            columnBox.setSelectedIndex(0);
            searchField.requestFocus();
        });
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e
                -> mainFrame.refresh("ViewInstructor", () -> loadInstructorPanel(mainFrame)));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Manager"));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Filter by"));
        filters.add(columnBox);
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.setOpaque(false);
        controls.add(filters, BorderLayout.NORTH);
        controls.add(actions, BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Instructors", "Average rate & total classes per instructor"), BorderLayout.NORTH);
        topBar.add(controls, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();
        return page;
    }

    private Object[][] loadInstructor() {
        List<Object[]> rows = new ArrayList<>();
        Path usersFile = Path.of("data/users.txt");
        Path ratingsFile = Path.of("data/ratings.txt");
        Path classesFile = Path.of("data/schedules.txt");

        Map<String, String> instructors = new LinkedHashMap<>();
        if (Files.exists(usersFile)) {
            try {
                for (String line : Files.readAllLines(usersFile)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] p = line.split("\\|", -1);
                    if (p.length < 8) {
                        continue;
                    }
                    if (!"Instructor".equals(p[5].trim())) {
                        continue;
                    }
                    instructors.put(p[0].trim(), p[1].trim());
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Error reading users: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        Map<String, double[]> ratingSum = new HashMap<>();
        if (Files.exists(ratingsFile)) {
            try {
                for (String line : Files.readAllLines(ratingsFile)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] p = line.split("\\|", -1);
                    if (p.length < 5) {
                        continue;
                    }
                    String instructorUID = p[3].trim();
                    if (!instructors.containsKey(instructorUID)) {
                        continue;
                    }
                    try {
                        double rating = Double.parseDouble(p[4].trim());
                        double[] acc = ratingSum.computeIfAbsent(instructorUID, k -> new double[2]);
                        acc[0] += rating;
                        acc[1] += 1;
                    } catch (NumberFormatException ignored) {
                    }
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Error reading ratings: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        Map<String, Integer> classCount = new HashMap<>();
        LocalDate today = LocalDate.now();
        if (Files.exists(classesFile)) {
            try {
                for (String line : Files.readAllLines(classesFile)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] p = line.split("\\|", -1);
                    if (p.length < 10) {
                        continue;
                    }
                    String status = p[6].trim();
                    String dateStr = p[3].trim();
                    String instructorUID = p[9].trim();
                    if (!"Available".equalsIgnoreCase(status)) {
                        continue;
                    }
                    if (!instructors.containsKey(instructorUID)) {
                        continue;
                    }
                    try {
                        LocalDate classDate = LocalDate.parse(dateStr);
                        if (!classDate.isAfter(today)) {
                            classCount.merge(instructorUID, 1, Integer::sum);
                        }
                    } catch (DateTimeParseException ignored) {
                    }
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Error reading classes: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        for (Map.Entry<String, String> e : instructors.entrySet()) {
            String uid = e.getKey();
            String name = e.getValue();
            double[] acc = ratingSum.get(uid);
            double avg = (acc != null && acc[1] > 0) ? acc[0] / acc[1] : 0.0;
            int totalClasses = classCount.getOrDefault(uid, 0);
            rows.add(new Object[]{uid, name, String.format("%.1f", avg), totalClasses});
        }
        return rows.toArray(new Object[0][]);
    }

    private String getInstructorName(String uid) {
        Path usersFile = Path.of("data/users.txt");
        if (!Files.exists(usersFile)) {
            return uid;
        }
        try {
            for (String line : Files.readAllLines(usersFile)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length >= 2 && p[0].trim().equals(uid)) {
                    return p[1].trim();
                }
            }
        } catch (IOException ignored) {
        }
        return uid;
    }

    public JPanel instructorDetailPanel(MainFrame mainFrame, String instructorUID) {
        String instructorName = getInstructorName(instructorUID);

        Map<String, String> userNames = new HashMap<>();
        Path usersFile = Path.of("data/users.txt");
        if (Files.exists(usersFile)) {
            try {
                for (String line : Files.readAllLines(usersFile)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] u = line.split("\\|", -1);
                    if (u.length < 2) {
                        continue;
                    }
                    userNames.put(u[0].trim(), u[1].trim());
                }
            } catch (IOException ignored) {
            }
        }

        Map<String, String> classToName = new HashMap<>();
        Map<String, LocalDate> classToDate = new HashMap<>();
        Path schedules = Path.of("data/schedules.txt");
        if (Files.exists(schedules)) {
            try {
                for (String line : Files.readAllLines(schedules)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] sp = line.split("\\|", -1);
                    if (sp.length < 10) {
                        continue;
                    }
                    String classID = normalizeClassID(sp[0].trim());
                    classToName.put(classID, sp[1].trim());
                    try {
                        classToDate.put(classID, LocalDate.parse(sp[3].trim()));
                    } catch (DateTimeParseException ignored) {
                    }
                }
            } catch (IOException ignored) {
            }
        }

        Map<String, String> bookingToClass = new HashMap<>();
        Path bookingsFile = Path.of("data/bookings.txt");
        if (Files.exists(bookingsFile)) {
            try {
                for (String line : Files.readAllLines(bookingsFile)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] b = line.split("\\|", -1);
                    if (b.length < 3) {
                        continue;
                    }
                    bookingToClass.put(b[0].trim(), b[2].trim());
                }
            } catch (IOException ignored) {
            }
        }

        List<Object[]> rawRows = new ArrayList<>();
        Path ratingsFile = Path.of("data/ratings.txt");
        if (Files.exists(ratingsFile)) {
            try {
                List<String> lines = Files.readAllLines(ratingsFile);
                for (int i = lines.size() - 1; i >= 0; i--) {
                    String line = lines.get(i);
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] p = line.split("\\|", -1);
                    if (p.length < 6) {
                        continue;
                    }
                    if (!p[3].trim().equals(instructorUID)) {
                        continue;
                    }

                    String studentUID = p[1].trim();
                    String studentName = userNames.getOrDefault(studentUID, studentUID);
                    String bookingID = p[2].trim();
                    int rating = 0;
                    try {
                        rating = Integer.parseInt(p[4].trim());
                    } catch (NumberFormatException ignored) {
                    }
                    String comment = p[5].trim();

                    String classID = bookingToClass.get(bookingID);
                    String normalizedClassID = classID == null ? null : normalizeClassID(classID);
                    String className = normalizedClassID == null
                            ? (classID == null ? bookingID : classID)
                            : classToName.getOrDefault(normalizedClassID,
                                    classID == null ? bookingID : classID);
                    LocalDate date = normalizedClassID == null
                            ? null : classToDate.get(normalizedClassID);
                    String dateStr = date != null ? date.toString() : "";

                    rawRows.add(new Object[]{
                        studentName, className, date, dateStr, rating, comment
                    });
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Error reading ratings: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        int totalCount = rawRows.size();

        String[] columns = {"Student", "Class", "Date", "Rating", "Comments"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                return col == 3 ? Integer.class : String.class;
            }

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                int modelRow = convertRowIndexToModel(row);
                int rating = (Integer) getModel().getValueAt(modelRow, 3);
                if (!isRowSelected(row)) {
                    c.setBackground(rating <= 2 ? SOFT_RED : new Color(241, 245, 249));
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };

        styleTable(table);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (v != null) {
                    setText(v + " / 5");
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(400);
        sorter.setSortKeys(java.util.List.of(new RowSorter.SortKey(2, SortOrder.DESCENDING)));
        sorter.sort();

        JLabel summary = subtitleLabel("");
        JLabel titleLbl = titleLabel("Ratings & Comments — " + instructorName);

        String[] months = {
            "All", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };
        JComboBox<String> monthBox = new JComboBox<>(months);
        styleCombo(monthBox);
        monthBox.setSelectedIndex(0);

        Set<Integer> yearSet = new TreeSet<>(Comparator.reverseOrder());
        yearSet.add(LocalDate.now().getYear());
        for (Object[] r : rawRows) {
            LocalDate d = (LocalDate) r[2];
            if (d != null) {
                yearSet.add(d.getYear());
            }
        }
        List<String> yearList = new ArrayList<>();
        yearList.add("All");
        for (int y : yearSet) {
            yearList.add(String.valueOf(y));
        }
        JComboBox<String> yearBox = new JComboBox<>(yearList.toArray(new String[0]));
        styleCombo(yearBox);
        yearBox.setSelectedIndex(0);

        JCheckBox cb1 = new JCheckBox("1");
        JCheckBox cb2 = new JCheckBox("2");
        JCheckBox cb3 = new JCheckBox("3");
        JCheckBox cb4 = new JCheckBox("4");
        JCheckBox cb5 = new JCheckBox("5");
        JCheckBox[] ratingCbs = {cb1, cb2, cb3, cb4, cb5};
        for (JCheckBox cb : ratingCbs) {
            styleCheck(cb);
        }

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setOpaque(false);
        filterBar.add(formLabel("Month"));
        filterBar.add(monthBox);
        filterBar.add(formLabel("Year"));
        filterBar.add(yearBox);
        filterBar.add(formLabel("Rating"));
        for (JCheckBox cb : ratingCbs) {
            filterBar.add(cb);
        }

        JButton resetBtn = ghostBtn("Reset Filters");
        filterBar.add(resetBtn);

        Runnable applyFilter = () -> {
            model.setRowCount(0);
            boolean allMonths = monthBox.getSelectedIndex() == 0;
            boolean allYears = yearBox.getSelectedIndex() == 0;
            int month = allMonths ? -1 : monthBox.getSelectedIndex();
            int year = allYears ? -1 : Integer.parseInt((String) yearBox.getSelectedItem());

            Set<Integer> allowedRatings = new HashSet<>();
            for (int i = 0; i < ratingCbs.length; i++) {
                if (ratingCbs[i].isSelected()) {
                    allowedRatings.add(i + 1);
                }
            }
            boolean allRatings = allowedRatings.isEmpty();

            double sum = 0;
            int count = 0;
            int undated = 0;

            for (Object[] r : rawRows) {
                String studentName = (String) r[0];
                String className = (String) r[1];
                LocalDate date = (LocalDate) r[2];
                String dateStr = (String) r[3];
                int rating = (Integer) r[4];
                String comment = (String) r[5];

                if (!allMonths || !allYears) {
                    if (date == null) {
                        undated++;
                    } else {
                        if (!allMonths && date.getMonthValue() != month) {
                            continue;
                        }
                        if (!allYears && date.getYear() != year) {
                            continue;
                        }
                    }
                }
                if (!allRatings && !allowedRatings.contains(rating)) {
                    continue;
                }

                model.addRow(new Object[]{studentName, className, dateStr, rating, comment});
                sum += rating;
                count++;
            }
            sorter.sort();

            double avg = count > 0 ? sum / count : 0.0;
            String note = undated > 0 ? String.format("  •  %d without date info", undated) : "";
            summary.setText(String.format(
                    "Average Rating: %.1f / 5   (%d rating%s shown of %d)%s",
                    avg, count, count == 1 ? "" : "s", totalCount, note));
        };

        boolean[] suppress = {false};
        Runnable filterIfNotSuppressed = () -> {
            if (!suppress[0]) {
                applyFilter.run();
            }
        };
        monthBox.addActionListener(e -> filterIfNotSuppressed.run());
        yearBox.addActionListener(e -> filterIfNotSuppressed.run());
        for (JCheckBox cb : ratingCbs) {
            cb.addActionListener(e -> filterIfNotSuppressed.run());
        }
        resetBtn.addActionListener(e -> {
            suppress[0] = true;
            monthBox.setSelectedIndex(0);
            yearBox.setSelectedIndex(0);
            for (JCheckBox cb : ratingCbs) {
                cb.setSelected(false);
            }
            suppress[0] = false;
            applyFilter.run();
        });

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(titleLbl);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(summary);

        JPanel headerCard = card(new BorderLayout(0, 12));
        headerCard.add(titleBlock, BorderLayout.NORTH);
        headerCard.add(filterBar, BorderLayout.SOUTH);

        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e
                -> mainFrame.refresh("InstructorDetail",
                        () -> instructorDetailPanel(mainFrame, instructorUID)));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("ViewInstructor"));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(backBtn);
        bottom.add(refreshBtn);

        JPanel page = pagePanel();
        page.add(headerCard, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        applyFilter.run();
        return page;
    }

    private JDialog resetPasswordFrame(String uid) {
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
        step1Card.add(formLabel("Enter your manager account password:"), g);

        JPasswordField currentPass = new JPasswordField(20);
        styleField(currentPass);
        blockWhitespace(currentPass);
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
        blockWhitespace(newPass);
        g2.gridy = 2;
        step2Card.add(newPass, g2);

        g2.gridy = 3;
        step2Card.add(formLabel("Confirm new password:"), g2);
        JPasswordField confirmPass = new JPasswordField(20);
        styleField(confirmPass);
        blockWhitespace(confirmPass);
        g2.gridy = 4;
        step2Card.add(confirmPass, g2);

        JCheckBox showPassword = new JCheckBox("Show password");
        styleCheck(showPassword);
        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : '•';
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
            String stored = this.userPassword;
            if (stored == null) {
                JOptionPane.showMessageDialog(frame,
                        "Incorrect password. Try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!stored.equals(DigestUtils.md5Hex(entered))) {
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
            String passwordRegex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$";
            if (!np.matches(passwordRegex)) {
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
                boolean ok = updatePasswordInFile(uid, DigestUtils.md5Hex(np));
                if (ok) {
                    JOptionPane.showMessageDialog(frame,
                            "Password updated successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    frame.dispose();
                } else {
                    JOptionPane.showMessageDialog(frame,
                            "Could not find your account in users.txt.",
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

    public static void blockWhitespace(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null) {
                    text = text.replaceAll("\\s+", "");
                }
                super.insertString(fb, offset, text, attrs);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null) {
                    text = text.replaceAll("\\s+", "");
                }
                super.replace(fb, offset, length, text, attrs);
            }
        });
    }

    private boolean updatePasswordInFile(String uid, String newPassword) throws IOException {
        Path source = Path.of("data/users.txt");
        Path temp = Path.of("data/users.txt.tmp");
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

    public JPanel revenueDashboardPanel(MainFrame mainFrame) {
        JPanel panel = pagePanel();
        
        JPanel header = sectionHeader(
            "Revenue Dashboard",
            "Total revenue and top instructor");

        JLabel revenueValue = new JLabel("RM 0.00");
        JLabel topInstructorValue = new JLabel("—");

        JPanel summaryRow = new JPanel(new GridLayout(1, 2, 16, 0));
        summaryRow.setOpaque(false);
        summaryRow.add(makeSummaryBox("Total Revenue", revenueValue, PRIMARY));
        summaryRow.add(makeSummaryBox("Top 1 Instructor", topInstructorValue, SUCCESS));

        String[] months = {
            "All",
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };
        JComboBox<String> monthBox = new JComboBox<>(months);
        styleCombo(monthBox);
        monthBox.setSelectedIndex(LocalDate.now().getMonthValue());

        int currentYear = LocalDate.now().getYear();
        String[] years = new String[7];
        years[0] = "All";
        for (int i = 1; i < years.length; i++) {
            years[i] = String.valueOf(currentYear - (i - 1));
        }
        JComboBox<String> yearBox = new JComboBox<>(years);
        styleCombo(yearBox);
        yearBox.setSelectedIndex(1);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterRow.setOpaque(false);
        filterRow.add(formLabel("Month"));
        filterRow.add(monthBox);
        filterRow.add(formLabel("Year"));
        filterRow.add(yearBox);

        JPanel summaryBlock = new JPanel(new BorderLayout(0, 12));
        summaryBlock.setOpaque(false);
        summaryBlock.add(summaryRow, BorderLayout.NORTH);
        summaryBlock.add(filterRow, BorderLayout.SOUTH);

        JPanel topBlock = new JPanel(new BorderLayout(0, 16));
        topBlock.setOpaque(false);
        topBlock.add(header, BorderLayout.NORTH);
        topBlock.add(summaryBlock, BorderLayout.SOUTH);

        panel.add(topBlock, BorderLayout.NORTH);

        BarChartPanel chart = new BarChartPanel();
        JScrollPane chartScroll = scroll(chart);
        chartScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        Runnable reload = () -> {
            boolean allMonths = monthBox.getSelectedIndex() == 0;
            boolean allYears = yearBox.getSelectedIndex() == 0;
            int month = allMonths ? -1 : monthBox.getSelectedIndex();
            int year = allYears ? -1 : Integer.parseInt((String) yearBox.getSelectedItem());

            Map<String, String> classToInstructor = new HashMap<>();
            Map<String, LocalDate> classToDate = new HashMap<>();
            Map<String, Double> classToFee = new HashMap<>();

            Path schedules = Path.of("data/schedules.txt");
            if (Files.exists(schedules)) {
                try {
                    for (String line : Files.readAllLines(schedules)) {
                        if (line.isBlank()) {
                            continue;
                        }
                        String[] sp = line.split("\\|", -1);
                        if (sp.length < 10) {
                            continue;
                        }
                        String classID = sp[0].trim();
                        String classDateStr = sp[3].trim();
                        String status = sp[6].trim();
                        String feeStr = sp[8].trim();
                        String instructorUID = sp[9].trim();
                        if ("Cancelled".equalsIgnoreCase(status)) {
                            continue;
                        }
                        LocalDate classDate;
                        try {
                            classDate = LocalDate.parse(classDateStr);
                        } catch (DateTimeParseException ex) {
                            continue;
                        }
                        double fee;
                        try {
                            fee = Double.parseDouble(feeStr);
                        } catch (NumberFormatException ex) {
                            continue;
                        }
                        if (fee <= 0) {
                            continue;
                        }
                        String key = normalizeClassID(classID);
                        classToInstructor.put(key, instructorUID);
                        classToDate.put(key, classDate);
                        classToFee.put(key, fee);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Error reading schedules: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

            double totalRevenue = 0.0;
            Map<String, Double> revenueByInstructor = new HashMap<>();

            Path bookingsFile = Path.of("data/bookings.txt");
            if (Files.exists(bookingsFile)) {
                try {
                    for (String line : Files.readAllLines(bookingsFile)) {
                        if (line.isBlank()) {
                            continue;
                        }
                        String[] b = line.split("\\|", -1);
                        if (b.length < 4) {
                            continue;
                        }
                        String classID = normalizeClassID(b[2].trim());
                        String status = b[3].trim();
                        if (!"Booked".equalsIgnoreCase(status)) {
                            continue;
                        }
                        String instructorUID = classToInstructor.get(classID);
                        LocalDate classDate = classToDate.get(classID);
                        Double fee = classToFee.get(classID);
                        if (instructorUID == null || classDate == null || fee == null) {
                            continue;
                        }
                        if (!allMonths && classDate.getMonthValue() != month) {
                            continue;
                        }
                        if (!allYears && classDate.getYear() != year) {
                            continue;
                        }
                        totalRevenue += fee;
                        revenueByInstructor.merge(instructorUID, fee, Double::sum);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Error reading bookings: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

            revenueValue.setText(String.format("RM %.2f", totalRevenue));

            List<Map.Entry<String, Double>> sorted = new ArrayList<>(revenueByInstructor.entrySet());
            sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

            if (sorted.isEmpty()) {
                topInstructorValue.setText("—");
            } else {
                Map.Entry<String, Double> top = sorted.get(0);
                topInstructorValue.setText(String.format("%s (RM %.2f)",
                        getInstructorName(top.getKey()), top.getValue()));
            }

            List<String> names = new ArrayList<>();
            List<Double> values = new ArrayList<>();
            for (Map.Entry<String, Double> e : sorted) {
                names.add(getInstructorName(e.getKey()));
                values.add(e.getValue());
            }
            chart.setData(names, values);

            int desiredHeight = chart.computePreferredHeight();
            chart.setPreferredSize(new Dimension(
                    chartScroll.getViewport().getWidth() > 0
                    ? chartScroll.getViewport().getWidth() : 600,
                    desiredHeight));
            chart.revalidate();
            chart.repaint();
        };

        monthBox.addActionListener(e -> reload.run());
        yearBox.addActionListener(e -> reload.run());

        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Manager"));
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e -> reload.run());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(backBtn);
        bottom.add(refreshBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(chartScroll, BorderLayout.CENTER);

        panel.add(topBlock, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        reload.run();
        return panel;
    }

    private String normalizeClassID(String id) {
        if (id == null) {
            return null;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("[A-Za-z]*(\\d+)").matcher(id.trim());
        if (!m.find()) {
            return id.trim().toUpperCase();
        }
        return "C" + Integer.parseInt(m.group(1));
    }

    private String extractClassID(String description) {
        if (description == null) {
            return null;
        }
        int open = description.indexOf('(');
        int close = description.indexOf(')', open + 1);
        if (open < 0 || close < 0) {
            return null;
        }
        return description.substring(open + 1, close).trim();
    }

    private double parseAmount(String raw) {
        if (raw == null) {
            return 0.0;
        }
        String s = raw.trim().replace("RM", "").replace("rm", "").replace(",", "").trim();
        if (s.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private JPanel makeSummaryBox(String boxTitle, JLabel valueLabel, Color accent) {
        JPanel box = card(new BorderLayout(5, 5));

        JLabel titleLabel = formLabel(boxTitle);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accent);

        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(4, 0));

        box.add(bar, BorderLayout.WEST);
        box.add(titleLabel, BorderLayout.NORTH);
        box.add(valueLabel, BorderLayout.CENTER);
        return box;
    }

    private static class BarChartPanel extends JPanel {

        private static final int ROW_HEIGHT = 40;
        private static final int PADDING_TOP = 36;
        private static final int PADDING_BOTTOM = 20;
        private static final int RANK_COL_WIDTH = 30;
        private static final int NAME_COL_WIDTH = 140;
        private static final int VALUE_COL_WIDTH = 90;

        private List<String> names = new ArrayList<>();
        private List<Double> values = new ArrayList<>();

        public BarChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(0, PADDING_TOP + PADDING_BOTTOM + ROW_HEIGHT));
        }

        public void setData(List<String> names, List<Double> values) {
            this.names = names;
            this.values = values;
            repaint();
        }

        public int computePreferredHeight() {
            int rows = Math.max(values.size(), 1);
            return PADDING_TOP + PADDING_BOTTOM + rows * ROW_HEIGHT;
        }

        private Color rankColor(int rank) {
            switch (rank) {
                case 1:
                    return new Color(0xFF, 0xD7, 0x00);
                case 2:
                    return new Color(0xC0, 0xC0, 0xC0);
                case 3:
                    return new Color(0xCD, 0x7F, 0x32);
                default:
                    return new Color(0xB0, 0xB0, 0xB0);
            }
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int rankX = 15;
            int nameX = rankX + RANK_COL_WIDTH + 10;
            int chartX = nameX + NAME_COL_WIDTH;
            int chartW = w - chartX - VALUE_COL_WIDTH;

            g.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g.setColor(new Color(100, 116, 139));

            FontMetrics hfm = g.getFontMetrics();
            String h1 = "No";
            int h1W = hfm.stringWidth(h1);
            int rankColCenter = rankX + RANK_COL_WIDTH / 2;
            g.drawString(h1, rankColCenter - h1W / 2, 20);
            g.drawString("Instructor", nameX, 20);
            String h3 = "Revenue";
            int h3W = hfm.stringWidth(h3);
            g.drawString(h3, w - 15 - h3W, 20);

            g.setColor(new Color(226, 232, 240));
            g.drawLine(15, 28, w - 15, 28);

            if (names.isEmpty() || values.isEmpty()) {
                g.setColor(new Color(148, 163, 184));
                g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g.drawString("No revenue data for the selected period.",
                        chartX, PADDING_TOP + 20);
                g.dispose();
                return;
            }

            double max = 0;
            for (double v : values) {
                if (v > max) {
                    max = v;
                }
            }
            if (max <= 0) {
                max = 1;
            }

            int barH = ROW_HEIGHT - 12;
            int badgeSize = 22;

            for (int i = 0; i < values.size(); i++) {
                int rowTop = PADDING_TOP + i * ROW_HEIGHT;
                int rowCenterY = rowTop + ROW_HEIGHT / 2;
                int rank = i + 1;

                int badgeX = rankX;
                int badgeY = rowCenterY - badgeSize / 2;
                g.setColor(rankColor(rank));
                g.fillOval(badgeX, badgeY, badgeSize, badgeSize);

                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics bfm = g.getFontMetrics();
                String rankText = String.valueOf(rank);
                int rankTextW = bfm.stringWidth(rankText);
                int rankTextH = bfm.getAscent();
                g.drawString(rankText,
                        badgeX + (badgeSize - rankTextW) / 2,
                        badgeY + (badgeSize + rankTextH) / 2 - 2);

                g.setColor(new Color(30, 41, 59));
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                FontMetrics fm = g.getFontMetrics();
                int nameBaseline = rowCenterY + fm.getAscent() / 2 - 2;
                g.drawString(names.get(i), nameX, nameBaseline);

                int barTop = rowCenterY - barH / 2;
                int barW = (int) Math.round((values.get(i) / max) * chartW);
                if (barW < 2) {
                    barW = 2;
                }
                g.setColor(new Color(37, 99, 235));
                g.fillRoundRect(chartX, barTop, barW, barH, 6, 6);

                g.setColor(new Color(30, 41, 59));
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String val = String.format("RM %.2f", values.get(i));
                g.drawString(val, chartX + barW + 8, nameBaseline);
            }
            g.dispose();
        }
    }
}
