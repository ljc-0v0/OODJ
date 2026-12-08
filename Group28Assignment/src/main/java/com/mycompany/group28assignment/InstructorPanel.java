package com.mycompany.group28assignment;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class InstructorPanel extends JPanel {

    private final Path dataDir = Paths.get("data");
    private final Path equipmentFile = dataDir.resolve("equipment.txt");
    private final Path schedules = dataDir.resolve("schedules.txt");
    private final Path problems = dataDir.resolve("facility_problems.txt");
    private final Path ratings = dataDir.resolve("ratings.txt");
    private final Path idCounters = dataDir.resolve("instructor_id_counters.properties");

    private static final String SCHEDULE_FILE = "data/schedules.txt";
    private static final String BOOKING_FILE = "data/bookings.txt";
    private static final String PAYMENT_FILE = "data/datapayment.txt";
    private static final String WALLET_FILE = "data/databalance.txt";

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color HOVER = new Color(29, 78, 216);
    private static final Color GREEN = new Color(220, 252, 231);
    private static final Color RED = new Color(254, 226, 226);

    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private final String[] scheduleColumns = {
        "Class ID", "Class Name", "Discipline",
        "Date", "Time", "Capacity", "Status",
        "Fee (RM)", "Duration (minute)", "Created By"
    };

    private final String[] problemColumns = {
        "Problem ID", "Equipment ID", "Equipment Name",
        "Location", "Description", "Date", "Status",
        "Created By"
    };

    private final String[] ratingColumns = {
        "Rating ID", "Student", "Class", "Rating", "Comment"
    };

    private final String creatorName;
    private final String creatorUID;
    private final MainFrame mainFrame;
    private final int section;

    private final JTextField searchField = new JTextField(18);
    private final JLabel countLabel = new JLabel("Showing: 0 / 0");
    private final JLabel sectionTitle = new JLabel();

    private final JButton addButton = new JButton();
    private final JButton editButton = new JButton("Update");
    private final JButton deleteButton = new JButton();
    private final JButton backButton = new JButton("Back");
    private final JButton refreshButton = new JButton("Refresh");

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

    private final List<String[]> records = new ArrayList<>();

    public static synchronized int cancelClassAndRefund(String classId) throws IOException {
        return cancelClassAndRefund(classId, null);
    }

    private static synchronized int cancelClassAndRefund(String classId, String[] edited) throws IOException {
        Path schedule = Paths.get(SCHEDULE_FILE);
        Path booking = Paths.get(BOOKING_FILE);
        Path payment = Paths.get(PAYMENT_FILE);
        Path wallet = Paths.get(WALLET_FILE);
        List<String> schedules = Files.readAllLines(schedule, StandardCharsets.UTF_8);
        java.math.BigDecimal fee = null;
        for (int i = 0; i < schedules.size(); i++) {
            String[] p = schedules.get(i).split("\\s*\\|\\s*", -1);
            if (!p[0].equalsIgnoreCase(classId)) continue;
            if (p.length < 8) throw new IOException("Invalid schedule record.");
            if ("Cancelled".equalsIgnoreCase(p[6])) return 0;
            fee = money(p[7]);
            if (edited != null) p = edited.clone();
            p[6] = "Cancelled";
            schedules.set(i, String.join(" | ", p));
            break;
        }
        if (fee == null) return -1;
        List<String> bookings = readOptional(booking);
        List<String> payments = readOptional(payment);
        List<String> balances = readOptional(wallet);
        int lastId = 0;
        for (String line : payments) {
            if (line.isBlank()) continue;
            String id = line.split("\\|", -1)[0].trim();
            if (!id.matches("T\\d+")) throw new IOException("Invalid payment ID: " + id);
            try { lastId = Math.max(lastId, Integer.parseInt(id.substring(1))); }
            catch (NumberFormatException ex) { throw new IOException("Invalid payment ID", ex); }
        }
        int count = 0;
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        for (int i = 0; i < bookings.size(); i++) {
            String[] p = bookings.get(i).split("\\s*\\|\\s*", -1);
            if (p.length < 4 || !classId.equalsIgnoreCase(p[2].trim())) continue;
            int statusIndex = p.length - 1;
            if (!"Booked".equalsIgnoreCase(p[statusIndex].trim())) continue;
            java.math.BigDecimal refund = fee;
            if (p.length == 9) refund = money(p[7]);
            else if (p.length != 4) throw new IOException("Booked record has no confirmed fee: " + p[0]);
            String uid = p[1].trim();
            if (uid.isEmpty()) throw new IOException("Booking has no student ID.");
            p[statusIndex] = "Cancelled";
            bookings.set(i, String.join(" | ", p));
            boolean found = false;
            for (int j = 0; j < balances.size(); j++) {
                String[] w = balances.get(j).split("\\|", -1);
                if (!uid.equalsIgnoreCase(w[0].trim())) continue;
                if (found || w.length < 2) throw new IOException("Invalid wallet for " + uid);
                balances.set(j, uid + "|" + money(w[1]).add(refund).toPlainString());
                found = true;
            }
            if (!found) balances.add(uid + "|" + refund.toPlainString());
            payments.add(String.format(Locale.US, "T%07d|%s|%s|+RM%s|Refund (%s)",
                    ++lastId, uid, now, refund.toPlainString(), classId));
            count++;
        }
        Map<Path, List<String>> changes = new LinkedHashMap<>();
        if (count > 0) {
            changes.put(wallet, balances);
            changes.put(payment, payments);
            changes.put(booking, bookings);
        }
        changes.put(schedule, schedules);
        // Prepare all data before writing; restore original bytes if a write fails.
        Map<Path, byte[]> backups = new LinkedHashMap<>();
        for (Path path : changes.keySet()) backups.put(path, Files.exists(path) ? Files.readAllBytes(path) : null);
        List<Path> attempted = new ArrayList<>();
        try {
            for (Map.Entry<Path, List<String>> entry : changes.entrySet()) {
                attempted.add(entry.getKey());
                Files.write(entry.getKey(), entry.getValue(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            for (Path path : attempted) {
                try {
                    byte[] original = backups.get(path);
                    if (original == null) Files.deleteIfExists(path); else Files.write(path, original);
                } catch (IOException rollback) { ex.addSuppressed(rollback); }
            }
            throw ex;
        }
        return count;
    }

    private static java.math.BigDecimal money(String value) throws IOException {
        try {
            java.math.BigDecimal amount = new java.math.BigDecimal(value.trim()).setScale(2, java.math.RoundingMode.UNNECESSARY);
            if (amount.signum() < 0) throw new NumberFormatException();
            return amount;
        } catch (RuntimeException ex) { throw new IOException("Invalid monetary amount: " + value, ex); }
    }

    private static List<String> readOptional(Path path) throws IOException {
        return Files.exists(path) ? Files.readAllLines(path, StandardCharsets.UTF_8) : new ArrayList<>();
    }

    private static boolean hasBookings(String classId) throws IOException {
        for (String line : readOptional(Paths.get(BOOKING_FILE))) {
            String[] p = line.split("\\s*\\|\\s*", -1);
            if (p.length >= 3 && classId.equalsIgnoreCase(p[2])) return true;
        }
        return false;
    }

    private static class Equipment {
        final String id;
        final String name;
        final String location;

        Equipment(String id, String name, String location) {
            this.id = id;
            this.name = name;
            this.location = location;
        }

        @Override
        public String toString() {
            return id + " - " + name + " (" + location + ")";
        }
    }

    public InstructorPanel(
            MainFrame mainFrame,
            int section,
            String creatorName) {

        this.mainFrame = mainFrame;
        this.section = section;
        this.creatorName = creatorName == null ? "" : creatorName.trim();
        this.creatorUID = resolveInstructorUID(this.creatorName);

        setLayout(new BorderLayout());
        setBackground(BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(createWorkspace(), BorderLayout.CENTER);

        loadRecords();
    }

    // Resolve the logged-in instructor's unique ID from the existing users file.
    // Instructor.java passes userName to this panel, so no MainFrame changes are needed.
    private String resolveInstructorUID(String name) {
        if (name.isBlank()) return "";
        for (Path file : new Path[]{Paths.get("users.txt"), dataDir.resolve("users.txt")}) {
            if (!Files.isRegularFile(file)) continue;
            try {
                String match = "";
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 6 && name.equalsIgnoreCase(parts[1].trim())
                            && "Instructor".equalsIgnoreCase(parts[5].trim())) {
                        if (!match.isEmpty() && !match.equals(parts[0].trim())) return "";
                        match = parts[0].trim();
                    }
                }
                if (!match.isEmpty()) return match;
            } catch (IOException ex) {
                showError("Cannot read instructor UID: " + ex.getMessage());
                return "";
            }
        }
        return "";
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 16));
        workspace.setOpaque(false);

        JPanel topPanel = new JPanel(new BorderLayout(12, 0));
        topPanel.setOpaque(false);

        backButton.setText("Back");

        backButton.addActionListener(e ->
                mainFrame.showPanel("Instructor")
        );

        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        sectionTitle.setForeground(TEXT);
        sectionTitle.setHorizontalAlignment(SwingConstants.LEFT);

        topPanel.add(backButton, BorderLayout.EAST);
        topPanel.add(sectionTitle, BorderLayout.CENTER);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 15, 5));

        workspace.add(topPanel, BorderLayout.NORTH);

        // Table settings.
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT);
        table.setFont(BODY);
        table.getTableHeader().setFont(
                BOLD);

        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(sorter);
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(
                Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected,
                    boolean focused, int row, int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                t, value, selected,
                                focused, row, column);

                if (!selected) {
                    component.setForeground(TEXT);
                    component.setBackground(Color.WHITE);

                    if (section == 0) {
                        int modelRow = t.convertRowIndexToModel(row);
                        String status = String.valueOf(
                                model.getValueAt(modelRow, 6));

                        if ("Available".equalsIgnoreCase(status)) {
                            component.setBackground(GREEN);
                        } else if ("Cancelled".equalsIgnoreCase(status)) {
                            component.setBackground(RED);
                        }
                    }
                }

                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return component;
            }
        });

        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER));
        tableScrollPane.getViewport().setBackground(Color.WHITE);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        buttonPanel.setOpaque(false);
        searchField.setColumns(20);
        styleForm(searchField);
        for (JButton b : new JButton[]{addButton, editButton, deleteButton, refreshButton, backButton}) {
            styleButton(b);
        }

        JLabel searchLabel = new JLabel("Search by ID or Name:");
        styleForm(searchLabel);
        buttonPanel.add(searchLabel);
        buttonPanel.add(searchField);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(buttonPanel, BorderLayout.NORTH);
        contentPanel.add(tableScrollPane, BorderLayout.CENTER);

        workspace.add(contentPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        countLabel.setFont(BODY);
        countLabel.setForeground(MUTED);
        countLabel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 10, 10));
        bottomPanel.add(countLabel, BorderLayout.EAST);

        workspace.add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addRecord());
        editButton.addActionListener(e -> editRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        refreshButton.addActionListener(e -> loadRecords());

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filter();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2
                        && table.getSelectedRow() >= 0) {
                    if (section == 2) {
                        viewRatingDetails();
                    } else {
                        editRecord();
                    }
                }
            }
        });

        return workspace;
    }

    private void styleButton(JButton button) {
        Color base = button == deleteButton ? new Color(220, 38, 38)
                : button == refreshButton ? new Color(22, 163, 74)
                : button == backButton ? Color.WHITE : BLUE;
        button.setFont(BOLD);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(base);
        button.setForeground(button == backButton ? TEXT : Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(button == backButton);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(button == backButton ? BORDER : base),
                BorderFactory.createEmptyBorder(9, 16, 9, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(button == backButton ? BG_PAGE : base.darker());
            }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(base); }
        });
    }

    private void styleForm(Component c) {
        c.setFont(BODY);
        c.setForeground(TEXT);
        if (c instanceof JTextField) {
            JTextField f = (JTextField) c;
            f.setBackground(new Color(248, 250, 252));
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        } else if (c instanceof JComboBox) {
            c.setBackground(Color.WHITE);
        } else if (c instanceof JLabel) {
            c.setForeground(MUTED);
        } else if (c instanceof JPanel) {
            c.setBackground(Color.WHITE);
        }
        if (c instanceof JPanel || c instanceof JSpinner || c instanceof JSpinner.DefaultEditor) {
            for (Component child : ((Container) c).getComponents()) styleForm(child);
        }
    }

    private int showStyledForm(JPanel form, String title, Object[] options) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), title,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(TEXT);
        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        content.add(card, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        int[] result = {-1};
        for (int i = options.length - 1; i >= 0; i--) {
            final int index = i;
            JButton button = new JButton(options[i].toString());
            styleButton(button);
            if ("Cancel".equals(options[i])) {
                button.setBackground(Color.WHITE);
                button.setForeground(TEXT);
                button.setBorderPainted(true);
                button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(9, 16, 9, 16)));
            } else if ("Delete".equals(options[i])) button.setBackground(new Color(220, 38, 38));
            button.addActionListener(e -> { result[0] = index; dialog.dispose(); });
            buttons.add(button);
        }
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return result[0];
    }

    private Path currentFile() {
        if (section == 0) {
            return schedules;
        }
        if (section == 1) {
            return problems;
        }
        return ratings;
    }

    private String[] columns() {
        if (section == 0) {
            return scheduleColumns;
        }
        if (section == 1) {
            return problemColumns;
        }
        return ratingColumns;
    }

    private void updateButtons() {
        if (section == 0) {
            sectionTitle.setText("Class Schedules");
            addButton.setText("Add Class");
            deleteButton.setText("Delete Class");
        } else if (section == 1) {
            sectionTitle.setText("Facility Problems");
            addButton.setText("Add Problem");
            deleteButton.setText("Delete Problem");
        } else {
            sectionTitle.setText("Instructor Ratings");
        }

        boolean editable = section != 2;
        addButton.setVisible(editable);
        editButton.setVisible(editable);
        deleteButton.setVisible(editable);
    }

    private List<Equipment> loadEquipment() throws IOException {
        if (!Files.isRegularFile(equipmentFile)) {
            throw new IOException(
                    "equipment.txt was not found in the data folder. "
                    + "Get the latest file from your teammate's GitHub repository.");
        }

        List<Equipment> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        for (String line : Files.readAllLines(
                equipmentFile, StandardCharsets.UTF_8)) {

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] p = line.split("\\|", -1);

            if (p.length < 7) {
                continue;
            }

            String id = p[0].trim();
            String name = p[1].trim();
            String location = p[6].trim();

            if (!id.isEmpty() && !name.isEmpty()
                    && ids.add(id)) {
                result.add(new Equipment(id, name, location));
            }
        }

        if (result.isEmpty()) {
            throw new IOException(
                    "No valid equipment records found in equipment.txt.");
        }

        return result;
    }

    private void loadRecords() {
        records.clear();
        model.setRowCount(0);
        model.setColumnIdentifiers(columns());
        updateButtons();

        try {
            Files.createDirectories(dataDir);

            if (Files.exists(currentFile())) {
                List<String> lines = Files.readAllLines(
                        currentFile(), StandardCharsets.UTF_8);

                int number = 1;

                for (String line : lines) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\s*\\|\\s*", -1);
                    String[] record = normalize(parts, number);

                    if (record != null) {
                        records.add(record);
                    }

                    number++;
                }
            }

            displayRecords();

        } catch (IOException ex) {
            showError("Cannot load records: " + ex.getMessage());
        }
    }

    private String[] normalize(String[] p, int number) {
        if (section == 0) {
            if (p.length >= 7) {
                String[] row = Arrays.copyOf(p, 10);
                if (row[7] == null || row[7].isBlank()) row[7] = "0";
                if (row[8] == null || row[8].isBlank()) row[8] = "60";
                if (row[9] == null) row[9] = "";
                return row;
            }

            if (p.length == 3) {
                return new String[]{
                    String.format("C%06d", number),
                    p[0], "General", p[1], p[2],
                    "20", "Available", "0", "60", ""
                };
            }
        }

        if (section == 1) {
            if (p.length >= 7) {
                String[] row = Arrays.copyOf(p, 8);
                if (row[7] == null) row[7] = "";
                return row;
            }

            if (p.length == 5) {
                return new String[]{
                    p[0], "", p[1], "",
                    p[2], p[3], p[4], ""
                };
            }

            if (p.length == 3) {
                return new String[]{
                    String.format("P%03d", number),
                    "", p[0], "", p[1], p[2], "In Progress", ""
                };
            }
        }

        if (section == 2 && p.length == 6 && !creatorUID.isBlank()
                && creatorUID.equals(p[3].trim())) {
            return Arrays.copyOf(p, 6);
        }

        return null;
    }

    private void displayRecords() {
        model.setRowCount(0);

        Map<String, String> names = new HashMap<>();
        try {
            for (String line : readOptional(dataDir.resolve("users.txt"))) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 2) names.put(p[0].trim(), p[1].trim());
            }
        } catch (IOException ex) { showError("Cannot load user names: " + ex.getMessage()); }
        Map<String, String> bookingClasses = new HashMap<>();
        Map<String, String> classNames = new HashMap<>();
        if (section == 2) {
            try {
                for (String line : readOptional(dataDir.resolve("bookings.txt"))) {
                    String[] p = line.split("\\|", -1);
                    if (p.length >= 3) bookingClasses.put(p[0].trim(), classKey(p[2]));
                }
                for (String line : readOptional(schedules)) {
                    String[] p = line.split("\\|", -1);
                    if (p.length >= 2) classNames.put(classKey(p[0]), p[1].trim());
                }
            } catch (IOException ex) { showError("Cannot load class names: " + ex.getMessage()); }
        }
        for (String[] record : records) {
            String[] display = record.clone();

            if (section == 0) {
                display[3] = formatDate(record[3]);
                display[9] = names.getOrDefault(record[9], record[9]);
            } else if (section == 1) {
                display[5] = formatDate(record[5]);
                display[7] = names.getOrDefault(record[7], record[7]);
            }

            if (section == 2) {
                display = new String[]{record[0], names.getOrDefault(record[1], "Unknown student"),
                    classNames.getOrDefault(bookingClasses.get(record[2]), "Unknown class"), record[4], record[5]};
            }
            model.addRow(display);
        }

        sorter.setSortKeys(Collections.singletonList(new RowSorter.SortKey(0, SortOrder.DESCENDING)));
        filter();
    }

    private String classKey(String id) {
        return id.trim().toUpperCase(Locale.ROOT).replaceFirst("^C0+(?=\\d)", "C");
    }

    private String formatDate(String value) {
        try {
            return LocalDate.parse(value).format(DISPLAY_DATE);
        } catch (Exception ex) {
            return value;
        }
    }

    private void filter() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(keyword)));
        }

        countLabel.setText(
                "Showing: " + table.getRowCount()
                + " / " + records.size());
    }

    private int highestExistingID(String prefix) {
        int max = 0;
        Path file = "C".equals(prefix) ? schedules : problems;
        try {
            if (Files.exists(file)) {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    String id = line.split("\\|", -1)[0].trim();
                    if (id.matches(prefix + "\\d+")) {
                        max = Math.max(max, Integer.parseInt(id.substring(1)));
                    }
                }
            }
        } catch (IOException ex) {
            showError("Cannot read existing IDs: " + ex.getMessage());
        }
        return max;
    }

    private int savedCounter(String prefix) throws IOException {
        Properties properties = new Properties();
        if (Files.exists(idCounters)) {
            try (java.io.InputStream in = Files.newInputStream(idCounters)) {
                properties.load(in);
            }
        }
        // Respect counters from earlier project versions as well.
        Path legacyCounters = Paths.get("id_counters.properties");
        if (Files.exists(legacyCounters)) {
            Properties legacy = new Properties();
            try (java.io.InputStream in = Files.newInputStream(legacyCounters)) {
                legacy.load(in);
            }
            String oldValue = legacy.getProperty(prefix);
            if (oldValue != null) {
                try {
                    int oldMax = Integer.parseInt(oldValue.trim());
                    int newMax = Integer.parseInt(properties.getProperty(prefix, "0"));
                    return Math.max(oldMax, newMax);
                } catch (NumberFormatException ex) {
                    throw new IOException("Invalid legacy ID counter", ex);
                }
            }
        }
        try {
            return Integer.parseInt(properties.getProperty(prefix, "0"));
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid saved ID counter for " + prefix, ex);
        }
    }

    private String nextID() {
        String prefix = section == 0 ? "C" : "P";
        try {
            int highest = Math.max(highestExistingID(prefix), savedCounter(prefix));
            return String.format("%s%0" + ("C".equals(prefix) ? 6 : 3) + "d", prefix, highest + 1);
        } catch (IOException ex) {
            showError("Cannot generate ID: " + ex.getMessage());
            return null;
        }
    }

    private void rememberID(String id) throws IOException {
        if (id == null || !id.matches("[CP]\\d+")) {
            throw new IOException("Invalid record ID");
        }
        Files.createDirectories(dataDir);
        Properties properties = new Properties();
        if (Files.exists(idCounters)) {
            try (java.io.InputStream in = Files.newInputStream(idCounters)) {
                properties.load(in);
            }
        }
        String prefix = id.substring(0, 1);
        int previous;
        try {
            previous = Integer.parseInt(properties.getProperty(prefix, "0"));
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid ID counter", ex);
        }
        int next = Integer.parseInt(id.substring(1));
        properties.setProperty(prefix, String.valueOf(Math.max(previous, next)));
        try (java.io.OutputStream out = Files.newOutputStream(idCounters)) {
            properties.store(out, "Highest allocated Instructor record IDs - do not reset");
        }
    }

    private JSpinner createDateSpinner(String value) {
        Date initialDate = new Date();

        if (value != null && !value.isBlank()) {
            try {
                LocalDate date = LocalDate.parse(value);
                initialDate = Date.from(
                        date.atStartOfDay(
                                ZoneId.systemDefault()).toInstant());
            } catch (Exception ignored) {
            }
        }

        SpinnerDateModel dateModel = new SpinnerDateModel(
                initialDate, null, null, Calendar.DAY_OF_MONTH);

        JSpinner spinner = new JSpinner(dateModel);
        spinner.setEditor(
                new JSpinner.DateEditor(spinner, "dd-MM-yyyy"));

        return spinner;
    }

    private JSpinner createTimeSpinner(String value) {
        Date initialDate = new Date();

        if (value != null && !value.isBlank()) {
            try {
                LocalTime time = LocalTime.parse(value);
                LocalDateTime dateTime = LocalDate.now().atTime(time);
                initialDate = Date.from(
                        dateTime.atZone(
                                ZoneId.systemDefault()).toInstant());
            } catch (Exception ignored) {
            }
        }

        SpinnerDateModel timeModel = new SpinnerDateModel(
                initialDate, null, null, Calendar.MINUTE);

        JSpinner spinner = new JSpinner(timeModel);
        spinner.setEditor(
                new JSpinner.DateEditor(spinner, "HH:mm"));

        return spinner;
    }

    private String[] showScheduleForm(String[] existing) {
        if (creatorUID.isBlank()) {
            showError("Instructor UID not found or username is not unique in users.txt.");
            return null;
        }
        String[] labels = scheduleColumns;
        if (existing == null && nextID() == null) return null;

        JPanel form = new JPanel(
                new GridLayout(labels.length, 2, 8, 8));

        JComponent[] inputs = new JComponent[labels.length];

        for (int i = 0; i < labels.length; i++) {
            String value = existing == null ? "" : existing[i];

            if (i == 0) {
                JTextField idField = new JTextField(
                        existing == null ? nextID() : value, 20);
                idField.setEditable(false);
                inputs[i] = idField;

            } else if (i == 3) {
                inputs[i] = createDateSpinner(value);

            } else if (i == 4) {
                inputs[i] = createTimeSpinner(value);

            } else if (i == 9) {
                JTextField creator = new JTextField(creatorName, 20);
                creator.setEditable(false);
                inputs[i] = creator;

            } else if (i == 6) {
                JComboBox<String> status = new JComboBox<>(
                        new String[]{"Available", "Cancelled"});
                status.setSelectedItem(
                        existing == null ? "Available" : value);
                inputs[i] = status;

            } else {
                if (existing == null && i == 5) {
                    value = "20";
                } else if (existing == null && i == 7) {
                    value = "0";
                } else if (existing == null && i == 8) {
                    value = "60";
                }
                inputs[i] = new JTextField(value, 20);
            }

            form.add(new JLabel(labels[i] + ":"));
            form.add(inputs[i]);
        }

        styleForm(form);
        Object[] options = existing == null
                ? new Object[]{"Save", "Cancel"}
                : new Object[]{"Save", "Delete", "Cancel"};

        while (true) {
            int answer = showStyledForm(form,
                    existing == null
                            ? "Add New Class" : "Update Class",
                    options);

            if (answer < 0 || answer == options.length - 1) {
                return null;
            }

            if (existing != null && answer == 1) {
                deleteExisting(existing);
                return null;
            }

            String[] values = new String[labels.length];

            try {
                for (int i = 0; i < labels.length; i++) {
                    if (inputs[i] instanceof JSpinner) {
                        JSpinner spinner = (JSpinner) inputs[i];
                        spinner.commitEdit();

                        Date date = (Date) spinner.getValue();

                        if (i == 3) {
                            values[i] = date.toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate().toString();
                        } else {
                            values[i] = date.toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalTime()
                                    .format(DateTimeFormatter
                                            .ofPattern("HH:mm"));
                        }

                    } else if (inputs[i] instanceof JComboBox) {
                        values[i] = String.valueOf(
                                ((JComboBox<?>) inputs[i])
                                        .getSelectedItem());
                    } else {
                        values[i] = ((JTextField) inputs[i])
                                .getText().trim();
                    }

                    if (i != 9) {
                        validateField(values[i]);
                    }
                }

                LocalDate classDate = LocalDate.parse(values[3]);
                LocalTime.parse(values[4]);
                if (classDate.isBefore(LocalDate.now())
                        && (existing == null || !values[3].equals(existing[3]))) {
                    throw new IllegalArgumentException(
                            "Class date cannot be before today.");
                }

                int capacity = Integer.parseInt(values[5]);

                if (capacity <= 0) {
                    throw new IllegalArgumentException(
                            "Capacity must be positive.");
                }

                double fee = Double.parseDouble(values[7]);
                int duration = Integer.parseInt(values[8]);
                if (fee < 0 || duration <= 0) {
                    throw new IllegalArgumentException("Fee must be non-negative and duration must be positive.");
                }
                // Always persist the logged-in instructor UID, including legacy edits.
                values[9] = creatorUID;
                return values;

            } catch (Exception ex) {
                showError(ex.getMessage() == null
                        ? "Please check the input values."
                        : ex.getMessage());
            }
        }
    }

    private String[] showProblemForm(String[] existing) {
        if (creatorUID.isBlank()) {
            showError("Instructor UID not found or username is not unique in users.txt.");
            return null;
        }
        List<Equipment> equipment;

        try {
            equipment = loadEquipment();
        } catch (IOException ex) {
            showError(ex.getMessage());
            return null;
        }

        if (existing == null && nextID() == null) return null;
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));

        JTextField idField = new JTextField(
                existing == null ? nextID() : existing[0]);
        idField.setEditable(false);

        JComboBox<Equipment> choose = new JComboBox<>(
                equipment.toArray(new Equipment[0]));

        JLabel nameLabel = new JLabel("-");
        JLabel locationLabel = new JLabel("-");

        JTextField descriptionField = new JTextField(
                existing == null ? "" : existing[4], 20);

        JSpinner dateSpinner = createDateSpinner(
                existing == null ? LocalDate.now().toString() : existing[5]);
        dateSpinner.setEnabled(false);

        JComboBox<String> statusBox = new JComboBox<>(
                new String[]{"In Progress", "Resolved"});

        if (existing != null) {
            statusBox.setSelectedItem(existing[6]);
        }

        choose.addActionListener(e -> {
            Equipment selected =
                    (Equipment) choose.getSelectedItem();

            nameLabel.setText(
                    selected == null ? "-" : selected.name);
            locationLabel.setText(
                    selected == null ? "-" : selected.location);
        });

        if (existing != null) {
            choose.setSelectedIndex(-1);

            for (Equipment item : equipment) {
                if (item.id.equals(existing[1])) {
                    choose.setSelectedItem(item);
                    break;
                }
            }
        } else {
            choose.setSelectedIndex(-1);
        }

        form.add(new JLabel("Problem ID:"));
        form.add(idField);

        form.add(new JLabel("Select Equipment ID:"));
        form.add(choose);

        form.add(new JLabel("Equipment Name:"));
        form.add(nameLabel);

        form.add(new JLabel("Location:"));
        form.add(locationLabel);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Date:"));
        form.add(dateSpinner);

        JPanel completeForm = new JPanel(new BorderLayout(8, 8));
        completeForm.add(form, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(new JLabel("Status:"));
        statusPanel.add(statusBox);
        completeForm.add(statusPanel, BorderLayout.SOUTH);

        if (existing != null && existing[1].isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "This is an older problem record.\n"
                    + "Please select its correct Equipment ID.\n"
                    + "The equipment name alone is not enough.",
                    "Link Equipment",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        styleForm(completeForm);
        Object[] options = existing == null
                ? new Object[]{"Save", "Cancel"}
                : new Object[]{"Save", "Delete", "Cancel"};

        while (true) {
            int answer = showStyledForm(completeForm,
                    existing == null
                            ? "Add Facility Problem"
                            : "Update Facility Problem",
                    options);

            if (answer < 0 || answer == options.length - 1) {
                return null;
            }

            if (existing != null && answer == 1) {
                deleteExisting(existing);
                return null;
            }

            try {
                Equipment selected =
                        (Equipment) choose.getSelectedItem();

                if (selected == null) {
                    throw new IllegalArgumentException(
                            "Please select the exact Equipment ID.");
                }

                String description =
                        descriptionField.getText().trim();
                validateField(description);

                String dateValue = existing == null
                        ? LocalDate.now().toString() : existing[5];

                String status = String.valueOf(
                        statusBox.getSelectedItem());

                return new String[]{
                    idField.getText(),
                    selected.id,
                    selected.name,
                    selected.location,
                    description,
                    dateValue,
                    status,
                    creatorUID
                };

            } catch (Exception ex) {
                showError(ex.getMessage() == null
                        ? "Please check the input values."
                        : ex.getMessage());
            }
        }
    }

    private void validateField(String value) {
        if (value == null || value.isBlank()
                || value.contains("|")
                || value.contains("\n")
                || value.contains("\r")) {
            throw new IllegalArgumentException(
                    "Complete all fields. Do not use |.");
        }
    }

    private void addRecord() {
        if (section == 2) {
            return;
        }

        String[] result = section == 0
                ? showScheduleForm(null)
                : showProblemForm(null);

        if (result != null) {
            records.add(result);
            if (saveRecords()) {
                try {
                    rememberID(result[0]);
                } catch (IOException ex) {
                    showError("Record saved, but ID counter could not be updated: "
                            + ex.getMessage());
                }
            } else {
                records.remove(result);
            }
        }
    }

    private int selectedIndex() {
        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            showError("Please select a row first.");
            return -1;
        }

        return table.convertRowIndexToModel(viewRow);
    }

    private void editRecord() {
        if (section == 2) {
            return;
        }

        int index = selectedIndex();

        if (index < 0) {
            return;
        }

        String[] original = records.get(index);
        if (!canEdit(original)) return;

        String[] updated = section == 0
                ? showScheduleForm(original)
                : showProblemForm(original);

        if (updated != null) {
            if (section == 0 && "Cancelled".equalsIgnoreCase(original[6])
                    && !"Cancelled".equalsIgnoreCase(updated[6])) {
                showError("Cancelled classes cannot be reopened. Create a new class instead.");
                return;
            }
            if (section == 0 && !"Cancelled".equalsIgnoreCase(original[6])
                    && "Cancelled".equalsIgnoreCase(updated[6])) {
                try {
                    int result = cancelClassAndRefund(original[0], updated);
                    if (result < 0) showError("Class not found.");
                    else JOptionPane.showMessageDialog(this, "Class cancelled. Refunded " + result + " student(s).");
                    loadRecords();
                } catch (IOException ex) { showError("Failed to cancel class: " + ex.getMessage()); }
            } else {
                records.set(index, updated);
                saveRecords();
            }
        }
    }

    private boolean canEdit(String[] record) {
        int ownerIndex = section == 0 ? 9 : 7;
        if (section == 2 || record.length <= ownerIndex) return false;
        String owner = record[ownerIndex] == null ? "" : record[ownerIndex].trim();
        boolean ownerMatches = !creatorUID.isBlank() && (owner.equalsIgnoreCase(creatorUID)
                || (!creatorName.isBlank() && owner.equalsIgnoreCase(creatorName)));
        if (owner.isBlank() || !ownerMatches) {
            showError("Only the creator of this record can modify it.");
            return false;
        }
        return true;
    }

    private void deleteExisting(String[] existing) {
        if (!canEdit(existing)) return;
        if (section == 0) {
            try {
                if (hasBookings(existing[0])) {
                    if ("Cancelled".equalsIgnoreCase(existing[6])) {
                        showError("This class is already cancelled and has booking history.");
                        return;
                    }
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "This class has bookings. Cancel it and refund booked students instead?",
                            "Confirm Cancel", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) return;
                    int result = cancelClassAndRefund(existing[0]);
                    if (result < 0) showError("Class not found.");
                    else JOptionPane.showMessageDialog(this, "Class cancelled. Refunded " + result + " student(s).");
                    loadRecords();
                    return;
                }
            } catch (IOException ex) {
                showError("Cannot cancel class: " + ex.getMessage());
                return;
            }
        }
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete " + existing[0] + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            records.remove(existing);
            saveRecords();
        }
    }

    private void deleteRecord() {
        if (section == 2) {
            return;
        }

        int index = selectedIndex();

        if (index < 0) {
            return;
        }

        String[] record = records.get(index);
        deleteExisting(record);
    }

    private void viewRatingDetails() {
        int index = selectedIndex();

        if (index < 0) {
            return;
        }

        String[] record = records.get(index);
        StringBuilder details = new StringBuilder();

        for (int i = 0; i < ratingColumns.length; i++) {
            details.append(ratingColumns[i])
                    .append(": ")
                    .append(model.getValueAt(index, i))
                    .append("\n");
        }

        JOptionPane.showMessageDialog(
                this,
                details.toString(),
                "Rating Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean saveRecords() {
        try {
            Files.createDirectories(dataDir);

            List<String> lines = new ArrayList<>();

            for (String[] record : records) {
                lines.add(String.join(" | ", record));
            }

            Files.write(
                    currentFile(),
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);

            loadRecords();

            JOptionPane.showMessageDialog(
                    this, "Record saved successfully.");
            return true;

        } catch (IOException ex) {
            showError(
                    "Cannot save records: " + ex.getMessage());
            return false;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Instructor Dashboard",
                JOptionPane.WARNING_MESSAGE);
    }
}
