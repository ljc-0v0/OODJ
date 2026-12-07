
package com.mycompany.group28assignment;

import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import org.apache.commons.codec.digest.DigestUtils;

public class Administrator extends User {

    private static final String USER_FILE = "data/users.txt";
    private static final String PAYMENT_FILE = "data/datapayment.txt";

    private static final String[] STAFF_ROLES = {
        "Instructor", "Attendance Officer", "Facility Officer"
    };

    private static final String[] STUDENT_ROLES = {"Student"};

    public Administrator(String userID) {
        super(userID);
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
    
        private void stylePaymentButton(
            JButton btn, Color background, Color foreground) {

        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(background);
        btn.setForeground(foreground);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Color borderColor = background.equals(Color.WHITE)
                ? new Color(203, 213, 225)
                : background;

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                BorderFactory.createEmptyBorder(9, 18, 9, 18)
        ));

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                if (background.equals(Color.WHITE)) {
                    btn.setBackground(new Color(239, 246, 255));
                } else {
                    btn.setBackground(background.darker());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(background);
            }
        });
    }

    // STAFF / STUDENT PAGES

    public JPanel createStaffPanel(MainFrame frame) {
        return accountListPanel(
                frame, "Manage Staff", STAFF_ROLES, "AdminStaff");
    }

    public JPanel createStudentPanel(MainFrame frame) {
        return accountListPanel(
                frame, "Manage Students", STUDENT_ROLES, "AdminStudents");
    }

    // ACCOUNT LIST 

    private JPanel accountListPanel(
            MainFrame frame,
            String title,
            String[] roles,
            String cardName) {

        JPanel panel = new JPanel(new BorderLayout());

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

                    c.setBackground(active
                            ? new Color(220, 255, 220)
                            : new Color(255, 225, 225));

                    c.setForeground(Color.BLACK);
                }

                return c;
            }
        };

        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);

        TableRowSorter<TableModel> sorter =
                new TableRowSorter<>(table.getModel());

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

                    int modelRow =
                            table.convertRowIndexToModel(viewRow);

                    String uid = model.getValueAt(
                            modelRow, 0).toString();

                    frame.refresh("AdminEdit",
                            () -> editAccountPanel(
                                    frame, uid, roles, cardName));

                }
            }
        });

        // Search and filter
        JTextField searchField = new JTextField(25);

        String[] fields = {
            "All", "ID", "Name", "Email",
            "Phone No.", "Modified By"
        };

        JComboBox<String> columnBox = new JComboBox<>(fields);

        String[] statusFields = {
            "All", "Active", "Deactivated"
        };

        JComboBox<String> statusBox =
                new JComboBox<>(statusFields);

        statusBox.setSelectedIndex(1);

        Runnable applyFilter = () -> {

            String search = searchField.getText().trim();

            int colIndex = columnBox.getSelectedIndex() - 1;
            int statusIndex = statusBox.getSelectedIndex();

            List<RowFilter<TableModel, Integer>> filters =
                    new ArrayList<>();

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

        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(new Color(160, 231, 255));
        searchBtn.addActionListener(e -> applyFilter.run());

        JButton resetBtn = new JButton("Reset");
        resetBtn.setBackground(new Color(248, 152, 152));

        resetBtn.addActionListener(e -> {
            searchField.setText("");
            columnBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(1);
            sorter.setRowFilter(null);
            searchField.requestFocus();
        });

        JButton addBtn = new JButton("Add");
        addBtn.setBackground(new Color(5, 144, 255));
        addBtn.setForeground(Color.WHITE);

        addBtn.addActionListener(e -> {
            frame.refresh("AdminCreate",
                    () -> createAccountPanel(
                            frame, roles, cardName));
        });

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(180, 240, 200));

        refreshBtn.addActionListener(e ->
                frame.refresh(cardName,
                        () -> accountListPanel(
                                frame, title, roles, cardName)));

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e ->
                frame.showPanel("AdminHome"));

        JPanel searchBar = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));

        searchBar.add(backBtn);
        searchBar.add(new JLabel("Status:"));
        searchBar.add(statusBox);
        searchBar.add(new JLabel("Filter By:"));
        searchBar.add(columnBox);
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        searchBar.add(addBtn);
        searchBar.add(refreshBtn);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        applyFilter.run();

        return panel;
    }

    // LOAD ACCOUNTS

    private Object[][] loadAccounts(String[] roles) {

        List<Object[]> rows = new ArrayList<>();

        try {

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
                    nameOf(a[6]),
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

    // CREATE ACCOUNT 

    private JPanel createAccountPanel(
            MainFrame frame, String[] roles, String backCard) {

        JTextField username = new JTextField(15);
        JPasswordField password = new JPasswordField(15);
        JTextField email = new JTextField(15);
        JTextField phone = new JTextField(15);

        JTextField role = new JTextField(15);
        JTextField modifiedBy = new JTextField(userName, 15);

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Active", "Deactivated"});

        role.setText(roles[0]);
        role.setEditable(false);
        modifiedBy.setEditable(false);

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(
                20, 40, 20, 40));

        addField(form, "Username:", username);
        addField(form, "Password:", password);

        form.add(new JLabel(""));
        JCheckBox showPassword = new JCheckBox("Show password");

        showPassword.addActionListener(e ->
                password.setEchoChar(
                        showPassword.isSelected()
                        ? (char) 0 : '•'));

        form.add(showPassword);

        addField(form, "Email:", email);
        addField(form, "Role:", role);
        addField(form, "Phone No:", phone);
        addField(form, "Modified By:", modifiedBy);
        addField(form, "Status:", status);

        JLabel heading = new JLabel(
                "Create Account", SwingConstants.CENTER);

        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton createBtn = new JButton("Create");
        JButton backBtn = new JButton("Back");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));

        buttons.add(createBtn);
        buttons.add(backBtn);

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        createBtn.addActionListener(e -> {

            String u = username.getText().trim();
            String p = new String(password.getPassword());
            String em = email.getText().trim();
            String ph = phone.getText().trim();

            if (!validAccount(panel, u, p, em, ph, true)) {
                return;
            }

            try {

                List<String> lines = readLines(USER_FILE);

                if (duplicate(lines, u, em, null)) {
                    error(panel,
                            "Username or email already exists.");
                    return;
                }

                String id = nextUserId(lines);

                lines.add(String.join("|",
                        id,
                        clean(u),
                        clean(em),
                        DigestUtils.md5Hex(p),
                        clean(ph),
                        roles[0],
                        userID,
                        "Active".equals(status.getSelectedItem())
                        ? "true" : "false"
                ));

                writeLines(USER_FILE, lines);

                success(panel, "Account created successfully.");

                frame.refresh(backCard,
                        () -> accountListPanel(
                                frame,
                                backCard.equals("AdminStaff")
                                ? "Manage Staff" : "Manage Students",
                                roles,
                                backCard));

            } catch (Exception ex) {
                error(panel, ex.getMessage());
            }
        });

        backBtn.addActionListener(e ->
                frame.showPanel(backCard));

        return panel;
    }

    // EDIT ACCOUNT 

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
                "true".equalsIgnoreCase(parts[7])
                ? "Active" : "Deactivated");

        uidInput.setEditable(false);
        role.setEditable(false);
        modifiedBy.setEditable(false);
        password.setEditable(false);

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(
                20, 40, 20, 40));

        addField(form, "User ID:", uidInput);
        addField(form, "Username:", username);
        addField(form, "Password:", password);
        addField(form, "Email:", email);
        addField(form, "Role:", role);
        addField(form, "Phone No:", phone);
        addField(form, "Modified By:", modifiedBy);
        addField(form, "Status:", status);

        JLabel heading = new JLabel(
                "Edit Account", SwingConstants.CENTER);

        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton editBtn = new JButton("Edit");
        JButton backBtn = new JButton("Back");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));

        buttons.add(editBtn);
        buttons.add(backBtn);

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        editBtn.addActionListener(e -> {

            String u = username.getText().trim();
            String em = email.getText().trim();
            String ph = phone.getText().trim();

            if (!validAccount(panel, u, "", em, ph, false)) {
                return;
            }

            try {

                List<String> lines = readLines(USER_FILE);

                if (duplicate(lines, u, em, uid)) {
                    error(panel,
                            "Username or email already exists.");
                    return;
                }

                boolean updated = false;

                for (int i = 0; i < lines.size(); i++) {

                    String[] a = lines.get(i).split("\\|", -1);

                    if (a.length >= 8
                            && a[0].equals(uid)
                            && Arrays.asList(roles).contains(a[5])) {

                        a[1] = clean(u);
                        a[2] = clean(em);
                        a[4] = clean(ph);
                        a[6] = userID;

                        a[7] = "Active".equals(
                                status.getSelectedItem())
                                ? "true" : "false";

                        lines.set(i, String.join("|", a));

                        updated = true;
                        break;
                    }
                }

                if (!updated) {
                    error(panel, "Account could not be updated.");
                    return;
                }

                writeLines(USER_FILE, lines);

                success(panel, "Account updated successfully.");

                frame.refresh(backCard,
                        () -> accountListPanel(
                                frame,
                                backCard.equals("AdminStaff")
                                ? "Manage Staff" : "Manage Students",
                                roles,
                                backCard));

            } catch (Exception ex) {
                error(panel, ex.getMessage());
            }
        });

        backBtn.addActionListener(e ->
                frame.showPanel(backCard));

        return panel;
    }

    // PAYMENT HISTORY
    
    public JPanel createPaymentPanel(MainFrame frame) {

        // Main page
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Table columns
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

        // Table with full-row transaction colours
        JTable table = new JTable(model) {

            @Override
            public Component prepareRenderer(
                    TableCellRenderer renderer, int row, int column) {

                Component c = super.prepareRenderer(renderer, row, column);

                if (isRowSelected(row)) {
                    c.setBackground(new Color(219, 234, 254));
                    c.setForeground(new Color(30, 41, 59));
                } else {
                    int modelRow = convertRowIndexToModel(row);
                    Object amountValue = getModel().getValueAt(modelRow, 4);

                    String amount = amountValue == null
                            ? "" : amountValue.toString().trim();

                    if (amount.startsWith("+")) {
                        // Top Up: entire row light green
                        c.setBackground(new Color(220, 255, 220));
                    } else {
                        // Payment: entire row light red
                        c.setBackground(new Color(255, 225, 225));
                    }

                    c.setForeground(new Color(30, 41, 59));
                }

                return c;
            }
        };

        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setForeground(new Color(30, 41, 59));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(new Color(30, 41, 59));
        table.setAutoCreateRowSorter(true);

        // Table header
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(new Color(30, 41, 59));
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(0, 38));
        tableHeader.setReorderingAllowed(false);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(200);

        // Search field
        JTextField search = new JTextField(18);
        search.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Transaction type filter
        JComboBox<String> type = new JComboBox<>(
                new String[]{"All", "Top Up", "Payment"});
        type.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Buttons
        JButton find = new JButton("Search");
        JButton reset = new JButton("Reset");
        JButton back = new JButton("Back");

        stylePaymentButton(find, new Color(37, 99, 235), Color.WHITE);
        stylePaymentButton(reset, new Color(220, 53, 69), Color.WHITE);
        stylePaymentButton(back, Color.WHITE, new Color(30, 41, 59));

        // Search bar
        JPanel north = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10));
        north.setBackground(new Color(245, 247, 250));

        north.add(new JLabel("Search:"));
        north.add(search);
        north.add(new JLabel("Type:"));
        north.add(type);
        north.add(find);
        north.add(reset);
        north.add(back);

        // Page heading
        JLabel heading = new JLabel("Payment History");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel(
                "View and search all transaction records");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(heading);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel top = new JPanel(new BorderLayout(0, 15));
        top.setOpaque(false);
        top.add(titleBlock, BorderLayout.NORTH);
        top.add(north, BorderLayout.SOUTH);

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Summary
        JLabel summary = new JLabel(" ");
        summary.setFont(new Font("Segoe UI", Font.BOLD, 13));
        summary.setForeground(new Color(30, 41, 59));

        JLabel readOnly = new JLabel("(Read Only)");
        readOnly.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        readOnly.setForeground(new Color(100, 116, 139));

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 8));
        bottom.setOpaque(false);
        bottom.add(summary);
        bottom.add(readOnly);

        // Back button action
        back.addActionListener(e ->
                frame.showPanel("AdminHome"));

        // Load and filter payment records
        Runnable refresh = () -> {

            model.setRowCount(0);

            double topUp = 0;
            double paid = 0;

            String q = search.getText().trim().toLowerCase();

            try {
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
                        nameOf(a[1].trim()),
                        a[2].trim(),
                        amount,
                        a[4].trim()
                    };

                    boolean matchesText = q.isEmpty()
                            || String.join(" ", row)
                                    .toLowerCase().contains(q);

                    boolean matchesType =
                            "All".equals(type.getSelectedItem())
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
                error(panel, ex.getMessage());
            }

            summary.setText(String.format(
                    Locale.US,
                    "Records: %d   |   Top-ups: RM%.2f   |   Payments: RM%.2f",
                    model.getRowCount(), topUp, paid));

            table.repaint();
        };

        // Button actions
        find.addActionListener(e -> refresh.run());
        search.addActionListener(e -> refresh.run());
        type.addActionListener(e -> refresh.run());

        reset.addActionListener(e -> {
            search.setText("");
            type.setSelectedIndex(0);
            refresh.run();
        });

        // Add components
        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        refresh.run();

        return panel;
    }


    // HELPERS

    private static void addField(
            JPanel panel, String label, JComponent field) {

        panel.add(new JLabel(label));
        panel.add(field);
    }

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

    private String nameOf(String uid) {

        try {

            for (String line : readLines(USER_FILE)) {

                String[] a = line.split("\\|", -1);

                if (a.length >= 2 && a[0].equals(uid)) {
                    return a[1];
                }
            }

        } catch (Exception ignored) {
        }

        return "-";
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

    private boolean validAccount(
            Component parent,
            String username,
            String password,
            String email,
            String phone,
            boolean requirePassword) {

        if (username.isEmpty() || email.isEmpty()
                || phone.isEmpty()
                || (requirePassword && password.isEmpty())) {

            error(parent,
                    "Username, email, phone and password are required.");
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

        if ((requirePassword || !password.isEmpty())
                && !password.matches(
                        "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$")) {

            error(parent,
                    "Password must be at least 8 characters and include uppercase, lowercase and a digit.");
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
                parent, message, "Notice",
                JOptionPane.WARNING_MESSAGE);
    }

    private static void success(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent, message, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
