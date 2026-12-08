package com.mycompany.group28assignment;

import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AttendanceOfficer extends User {

    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color WARN = new Color(217, 119, 6);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Color SOFT_RED = new Color(254, 226, 226);
    private static final Color SOFT_GREEN = new Color(220, 252, 231);
    private static final Color SOFT_ORANGE = new Color(255, 237, 213);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    private MainFrame mainFrame;

    private Path getDataFile(String fileName) {
        return Path.of("data", fileName);
    }

    public AttendanceOfficer(String userID) {
        try {
            List<String> lines = Files.readAllLines(getDataFile("users.txt"));
            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (!userID.isEmpty() && userID.equals(parts[0])) {
                    this.userName = parts[1];
                    this.userEmail = parts[2];
                    this.userRole = parts[5];
                    this.userPhoneNum = parts[4];
                    this.createdBy = parts[6];
                    break;
                }
            }
        } catch (Exception ex) {
        }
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

    private void styleTable(JTable t) {
        t.setFont(FONT_BODY);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(SOFT_BLUE);
        t.setSelectionForeground(TEXT_MAIN);
        t.setGridColor(BORDER_CLR);

        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_BOLD);
        h.setBackground(new Color(248, 250, 252));
        h.setForeground(TEXT_MAIN);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        h.setPreferredSize(new Dimension(0, 36));
        h.setReorderingAllowed(false);

        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(table, v, sel, foc, row, col);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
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

    public JPanel viewClassPanel(MainFrame mainFrame) {
        String[] columns = {"ID", "Instructor"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<String> lines = Files.readAllLines(getDataFile("users.txt"));
            List<String[]> instructorRows = new ArrayList<>();

            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 8
                        && parts[5].trim().equals("Instructor")
                        && parts[7].trim().equalsIgnoreCase("true")) {
                    instructorRows.add(new String[]{
                        parts[0].trim(),
                        parts[1].trim()
                    });
                }
            }

            instructorRows.sort((a, b) -> a[0].compareToIgnoreCase(b[0]));
            for (String[] row : instructorRows) {
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Error reading instructor file: " + ex.getMessage());
        }

        JTable table = new JTable(model);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] filterOptions = {"All", "ID", "Instructor"};
        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        styleCombo(filterBox);

        Runnable applyFilter = () -> {
            String keyword = searchField.getText().trim();
            int selectedFilter = filterBox.getSelectedIndex();
            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);
            } else if (selectedFilter == 0) {
                sorter.setRowFilter(RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(keyword), 0, 1));
            } else {
                sorter.setRowFilter(RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(keyword),
                        selectedFilter - 1));
            }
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
        filterBox.addActionListener(e -> applyFilter.run());

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            sorter.setRowFilter(null);
            table.clearSelection();
        });
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e -> mainFrame.showViewClass());
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("AttendanceOfficer"));

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());
                    if (selectedRow != -1) {
                        int modelRow = table.convertRowIndexToModel(selectedRow);
                        String instructorID = model.getValueAt(modelRow, 0).toString();
                        mainFrame.showAttendanceList(instructorID);
                    }
                }
            }
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Filter by"));
        filters.add(filterBox);
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Instructors", "Select an instructor to view attendance"), BorderLayout.NORTH);
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);
        topBar.add(bar, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();
        return page;
    }

    private void checkAttendanceFile() {
        Path path = getDataFile("attendanceList.txt");
        try {
            if (Files.notExists(path)) {
                Files.createDirectories(path.getParent());
                Files.createFile(path);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void checkStudentAttendanceFile() {
        Path path = getDataFile("studentAttendance.txt");
        try {
            if (Files.notExists(path)) {
                Files.createDirectories(path.getParent());
                Files.createFile(path);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private String createAttendanceRecord(String classID, String date, String instructorID) {
        try {
            List<String> lines = Files.readAllLines(getDataFile("attendanceList.txt"));
            int nextID = 1;
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts[0].startsWith("A")) {
                    try {
                        int number = Integer.parseInt(parts[0].substring(1));
                        if (number >= nextID) {
                            nextID = number + 1;
                        }
                    } catch (NumberFormatException ex) {
                    }
                }
            }
            String attendanceID = String.format("A%06d", nextID);
            String record = attendanceID + "|" + classID + "|" + date + "|" + instructorID;
            Files.write(getDataFile("attendanceList.txt"), List.of(record),
                    StandardOpenOption.APPEND);
            return attendanceID;
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public JPanel viewAttendanceListPanel(MainFrame mainFrame, String instructorID) {
        checkAttendanceFile();
        checkStudentAttendanceFile();

        String[] columns = {"Attendance ID", "Class ID", "Class Name", "Discipline", "Date", "Time"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<String> scheduleLines = Files.readAllLines(getDataFile("schedules.txt"));
            List<String> attendanceLines = Files.readAllLines(getDataFile("attendanceList.txt"));
            LocalDateTime currentDateTime = LocalDateTime.now();
            List<Object[]> attendanceRows = new ArrayList<>();

            for (String line : scheduleLines) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 10) {
                    continue;
                }
                String classID = parts[0].trim();
                String className = parts[1].trim();
                String discipline = parts[2].trim();
                String date = parts[3].trim();
                String time = parts[4].trim();
                String status = parts[6].trim();
                String scheduleInstructorID = parts[9].trim();

                if (!scheduleInstructorID.equals(instructorID)) {
                    continue;
                }
                if (!status.equalsIgnoreCase("Available")) {
                    continue;
                }

                LocalDateTime scheduleDateTime = LocalDateTime.parse(
                        date + "T" + time,
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                if (currentDateTime.isBefore(scheduleDateTime)) {
                    continue;
                }

                String attendanceID = null;
                for (String attendanceLine : attendanceLines) {
                    if (attendanceLine.trim().isEmpty()) {
                        continue;
                    }
                    String[] attendanceParts = attendanceLine.split("\\|", -1);
                    if (attendanceParts.length >= 4
                            && attendanceParts[1].trim().equals(classID)) {
                        attendanceID = attendanceParts[0].trim();
                        break;
                    }
                }

                if (attendanceID == null) {
                    attendanceID = createAttendanceRecord(classID, date, instructorID);
                }
                if (attendanceID != null) {
                    attendanceRows.add(new Object[]{
                        attendanceID, classID, className, discipline, date, time
                    });
                }
            }

            attendanceRows.sort((b, a) -> {
                String first = a[4].toString() + " " + a[5].toString();
                String second = b[4].toString() + " " + b[5].toString();
                return first.compareTo(second);
            });

            for (Object[] row : attendanceRows) {
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Error loading attendance list: " + ex.getMessage());
        }

        JTable table = new JTable(model);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] filterOptions = {"All", "Attendance ID", "Class ID", "Class Name", "Discipline", "Date", "Time"};
        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        styleCombo(filterBox);

        Runnable applyFilter = () -> {
            String keyword = searchField.getText().trim();
            int selectedFilter = filterBox.getSelectedIndex();
            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);
            } else if (selectedFilter == 0) {
                sorter.setRowFilter(RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(keyword)));
            } else {
                sorter.setRowFilter(RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(keyword),
                        selectedFilter - 1));
            }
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
        filterBox.addActionListener(e -> applyFilter.run());

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> applyFilter.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            sorter.setRowFilter(null);
            table.clearSelection();
        });
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e -> mainFrame.showAttendanceList(instructorID));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("viewClass"));

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());
                    if (selectedRow != -1) {
                        int modelRow = table.convertRowIndexToModel(selectedRow);
                        String attendanceID = model.getValueAt(modelRow, 0).toString();
                        mainFrame.showMarkAttendance(attendanceID);
                    }
                }
            }
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Filter by"));
        filters.add(filterBox);
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Attendance List", "Double-click a row to mark attendance"), BorderLayout.NORTH);
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);
        topBar.add(bar, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        applyFilter.run();
        return page;
    }

    public JPanel markAttendance(MainFrame mainFrame, String attendanceID) {
        Map<String, String> statusMap = new LinkedHashMap<>();
        Map<String, JPanel> rowMap = new LinkedHashMap<>();
        Map<String, String> studentNames = new LinkedHashMap<>();
        Set<String> bookedStudents = new LinkedHashSet<>();

        JPanel studentListPanel = new JPanel();
        studentListPanel.setLayout(new BoxLayout(studentListPanel, BoxLayout.Y_AXIS));
        studentListPanel.setBackground(Color.WHITE);

        try {
            Path attendancePath = getDataFile("attendanceList.txt");
            Path bookingPath = getDataFile("bookings.txt");
            Path usersPath = getDataFile("users.txt");
            Path studentAttendancePath = getDataFile("studentAttendance.txt");

            if (Files.notExists(attendancePath)) {
                JOptionPane.showMessageDialog(null, "Attendance list file not found.");
                return pagePanel();
            }
            if (Files.notExists(bookingPath)) {
                JOptionPane.showMessageDialog(null, "Booking file not found.");
                return pagePanel();
            }
            if (Files.notExists(usersPath)) {
                JOptionPane.showMessageDialog(null, "Users file not found.");
                return pagePanel();
            }
            if (Files.notExists(studentAttendancePath)) {
                Files.createFile(studentAttendancePath);
            }

            String classID = "";
            for (String line : Files.readAllLines(attendancePath)) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 2 && parts[0].trim().equals(attendanceID)) {
                    classID = parts[1].trim();
                    break;
                }
            }
            if (classID.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Class ID not found.");
                return pagePanel();
            }

            for (String line : Files.readAllLines(bookingPath)) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 9) {
                    continue;
                }
                String userID = parts[1].trim();
                String bookingClassID = parts[2].trim();
                String bookingStatus = parts[parts.length - 1].trim();
                if (!bookingClassID.equals(classID)) {
                    continue;
                }
                if (!bookingStatus.equalsIgnoreCase("Booked")) {
                    continue;
                }
                bookedStudents.add(userID);
            }

            for (String line : Files.readAllLines(usersPath)) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 6) {
                    continue;
                }
                String userID = parts[0].trim();
                String userName = parts[1].trim();
                String role = parts[5].trim();
                if (role.equalsIgnoreCase("Student") && bookedStudents.contains(userID)) {
                    studentNames.put(userID, userName);
                }
            }

            List<String[]> sortedStudents = new ArrayList<>();
            for (Map.Entry<String, String> entry : studentNames.entrySet()) {
                sortedStudents.add(new String[]{entry.getKey(), entry.getValue()});
            }
            sortedStudents.sort((a, b) -> {
                int result = a[1].compareToIgnoreCase(b[1]);
                return result != 0 ? result : a[0].compareTo(b[0]);
            });
            studentNames.clear();
            for (String[] student : sortedStudents) {
                studentNames.put(student[0], student[1]);
            }

            for (String line : Files.readAllLines(studentAttendancePath)) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 3 && parts[0].trim().equals(attendanceID)) {
                    statusMap.put(parts[1].trim(),
                            parts[2].trim().isEmpty() ? "Absent" : parts[2].trim());
                }
            }

            List<String> newRecords = new ArrayList<>();
            for (String userID : studentNames.keySet()) {
                if (!statusMap.containsKey(userID)) {
                    statusMap.put(userID, "Absent");
                    newRecords.add(attendanceID + "|" + userID + "|Absent");
                }
            }
            if (!newRecords.isEmpty()) {
                Files.write(studentAttendancePath, newRecords,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }

            if (studentNames.isEmpty()) {
                JLabel noStudentLabel = new JLabel("No booked students found for this class.");
                noStudentLabel.setHorizontalAlignment(SwingConstants.CENTER);
                noStudentLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
                studentListPanel.add(noStudentLabel);
            } else {
                for (String studentID : studentNames.keySet()) {
                    String studentName = studentNames.get(studentID);
                    String status = statusMap.get(studentID);

                    JPanel studentRow = new JPanel(new BorderLayout(10, 0));
                    studentRow.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                    studentRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
                    studentRow.setOpaque(true);

                    JLabel nameLabel = new JLabel(studentName + " (" + studentID + ")");
                    nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

                    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
                    buttonPanel.setOpaque(false);

                    JButton absentBtn = new JButton("Absent");
                    JButton presentBtn = new JButton("Present");
                    JButton lateBtn = new JButton("Late");

                    JButton[] buttons = {absentBtn, presentBtn, lateBtn};
                    for (JButton button : buttons) {
                        button.setFocusPainted(false);
                        button.setOpaque(false);
                        button.setContentAreaFilled(false);
                        button.setBorderPainted(false);
                    }

                    buttonPanel.add(absentBtn);
                    buttonPanel.add(presentBtn);
                    buttonPanel.add(lateBtn);

                    Runnable updateRowColor = () -> {
                        String currentStatus = statusMap.get(studentID);
                        if ("Absent".equalsIgnoreCase(currentStatus)) {
                            studentRow.setBackground(new Color(239, 154, 154));
                            nameLabel.setForeground(Color.BLACK);
                        } else if ("Present".equalsIgnoreCase(currentStatus)) {
                            studentRow.setBackground(new Color(165, 214, 167));
                            nameLabel.setForeground(Color.BLACK);
                        } else if ("Late".equalsIgnoreCase(currentStatus)) {
                            studentRow.setBackground(new Color(240, 208, 110));
                            nameLabel.setForeground(Color.BLACK);
                        }
                        studentRow.repaint();
                    };

                    absentBtn.addActionListener(e -> {
                        updateStudentStatus(attendanceID, studentID, "Absent");
                        statusMap.put(studentID, "Absent");
                        updateRowColor.run();
                    });
                    presentBtn.addActionListener(e -> {
                        updateStudentStatus(attendanceID, studentID, "Present");
                        statusMap.put(studentID, "Present");
                        updateRowColor.run();
                    });
                    lateBtn.addActionListener(e -> {
                        updateStudentStatus(attendanceID, studentID, "Late");
                        statusMap.put(studentID, "Late");
                        updateRowColor.run();
                    });

                    studentRow.add(nameLabel, BorderLayout.WEST);
                    studentRow.add(buttonPanel, BorderLayout.EAST);

                    updateRowColor.run();

                    rowMap.put(studentID, studentRow);
                    studentListPanel.add(studentRow);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            return pagePanel();
        }

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] filterOptions = {"All", "Student Name", "Student ID"};
        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        styleCombo(filterBox);

        Runnable filterStudents = () -> {
            String keyword = searchField.getText().trim().toLowerCase();
            int selectedFilter = filterBox.getSelectedIndex();
            for (String studentID : rowMap.keySet()) {
                String studentName = studentNames.getOrDefault(studentID, "Unknown Student").toLowerCase();
                boolean matches;
                if (keyword.isEmpty()) {
                    matches = true;
                } else if (selectedFilter == 1) {
                    matches = studentName.contains(keyword);
                } else if (selectedFilter == 2) {
                    matches = studentID.toLowerCase().contains(keyword);
                } else {
                    matches = studentName.contains(keyword)
                            || studentID.toLowerCase().contains(keyword);
                }
                rowMap.get(studentID).setVisible(matches);
            }
            studentListPanel.revalidate();
            studentListPanel.repaint();
        };

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filterStudents.run();
            }

            public void removeUpdate(DocumentEvent e) {
                filterStudents.run();
            }

            public void changedUpdate(DocumentEvent e) {
                filterStudents.run();
            }
        });
        filterBox.addActionListener(e -> filterStudents.run());

        JButton searchBtn = primaryBtn("Search");
        searchBtn.addActionListener(e -> filterStudents.run());
        JButton clearBtn = ghostBtn("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            filterStudents.run();
        });
        JButton refreshBtn = successBtn("Refresh");
        refreshBtn.addActionListener(e -> mainFrame.showMarkAttendance(attendanceID));
        JButton backBtn = ghostBtn("← Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("AttendanceList"));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Filter by"));
        filters.add(filterBox);
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Mark Attendance", "Attendance ID: " + attendanceID), BorderLayout.NORTH);
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);
        topBar.add(bar, BorderLayout.SOUTH);

        JScrollPane scrollPane = scroll(studentListPanel);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);

        return page;
    }

    private JPanel buildStudentRow(String attendanceID, String studentID,
            String studentName, Map<String, String> statusMap) {
        JPanel card = card(new BorderLayout(12, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(studentName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_MAIN);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel idLabel = subtitleLabel(studentID);
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(nameLabel);
        info.add(Box.createVerticalStrut(2));
        info.add(idLabel);

        JButton absentBtn = makeStatusBtn("Absent", DANGER, SOFT_RED);
        JButton lateBtn = makeStatusBtn("Late", WARN, SOFT_ORANGE);
        JButton presentBtn = makeStatusBtn("Present", SUCCESS, SOFT_GREEN);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(absentBtn);
        buttonPanel.add(lateBtn);
        buttonPanel.add(presentBtn);

        Runnable updateRowColor = () -> {
            String currentStatus = statusMap.get(studentID);
            styleStatusBtn(absentBtn, "Absent".equalsIgnoreCase(currentStatus), DANGER, SOFT_RED);
            styleStatusBtn(lateBtn, "Late".equalsIgnoreCase(currentStatus), WARN, SOFT_ORANGE);
            styleStatusBtn(presentBtn, "Present".equalsIgnoreCase(currentStatus), SUCCESS, SOFT_GREEN);
            card.repaint();
        };

        absentBtn.addActionListener(e -> {
            updateStudentStatus(attendanceID, studentID, "Absent");
            statusMap.put(studentID, "Absent");
            updateRowColor.run();
        });
        lateBtn.addActionListener(e -> {
            updateStudentStatus(attendanceID, studentID, "Late");
            statusMap.put(studentID, "Late");
            updateRowColor.run();
        });
        presentBtn.addActionListener(e -> {
            updateStudentStatus(attendanceID, studentID, "Present");
            statusMap.put(studentID, "Present");
            updateRowColor.run();
        });

        card.add(info, BorderLayout.WEST);
        card.add(buttonPanel, BorderLayout.EAST);

        updateRowColor.run();
        return card;
    }

    private JButton makeStatusBtn(String text, Color accent, Color soft) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBackground(Color.WHITE);
        b.setForeground(TEXT_MAIN);
        b.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        return b;
    }

    private void styleStatusBtn(JButton b, boolean selected, Color accent, Color soft) {
        if (selected) {
            b.setBackground(accent);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(accent, 8, 1),
                    BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(TEXT_MAIN);
            b.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(BORDER_CLR, 8, 1),
                    BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        }
        b.repaint();
    }

    private void updateStudentStatus(String attendanceID, String studentID, String newStatus) {
        Path studentAttendancePath = getDataFile("studentAttendance.txt");
        try {
            if (Files.notExists(studentAttendancePath)) {
                Files.createFile(studentAttendancePath);
            }
            List<String> lines = Files.readAllLines(studentAttendancePath);
            List<String> updatedLines = new ArrayList<>();
            boolean found = false;
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 3
                        && parts[0].trim().equals(attendanceID)
                        && parts[1].trim().equals(studentID)) {
                    updatedLines.add(attendanceID + "|" + studentID + "|" + newStatus);
                    found = true;
                } else {
                    updatedLines.add(line);
                }
            }
            if (!found) {
                updatedLines.add(attendanceID + "|" + studentID + "|" + newStatus);
            }
            Files.write(studentAttendancePath, updatedLines,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Error updating attendance: " + ex.getMessage());
        }
    }

    public JPanel generateStudentReportPanel(MainFrame mainFrame) {
        checkAttendanceFile();
        checkStudentAttendanceFile();

        String[] columns = {"Student ID", "Student Name", "Total Classes", "Absent", "Present", "Late", "Attendance Rate"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                if (!sel && v != null) {
                    String colName = t.getColumnName(col);
                    Color bg = null;
                    if ("Absent".equals(colName)) {
                        bg = new Color(239, 154, 154);
                    } else if ("Present".equals(colName)) {
                        bg = new Color(165, 214, 167);
                    } else if ("Late".equals(colName)) {
                        bg = new Color(240, 208, 110);
                    }
                    if (bg != null) {
                        setBackground(bg);
                        setForeground(Color.BLACK);
                    } else {
                        setBackground(Color.WHITE);
                        setForeground(TEXT_MAIN);
                    }
                }
                return this;
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JTextField searchField = new JTextField(22);
        styleField(searchField);
        String[] filterOptions = {"All", "Student ID", "Student Name"};
        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        styleCombo(filterBox);
        JButton clearBtn = ghostBtn("Reset");
        JButton refreshBtn = successBtn("Refresh");
        JButton backBtn = ghostBtn("← Back");

        Map<String, List<String[]>> detailMap = new HashMap<>();

        Runnable generateReport = () -> {
            model.setRowCount(0);
            detailMap.clear();
            try {
                Path schedulePath = getDataFile("schedules.txt");
                Path usersPath = getDataFile("users.txt");
                Path attendancePath = getDataFile("attendanceList.txt");
                Path studentAttendancePath = getDataFile("studentAttendance.txt");

                if (!Files.exists(schedulePath) || !Files.exists(usersPath)
                        || !Files.exists(attendancePath) || !Files.exists(studentAttendancePath)) {
                    JOptionPane.showMessageDialog(null, "Required file not found.");
                    return;
                }

                Map<String, String> studentNames = new HashMap<>();
                for (String line : Files.readAllLines(usersPath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 6 && parts[5].trim().equalsIgnoreCase("Student")) {
                        studentNames.put(parts[0].trim(), parts[1].trim());
                    }
                }

                Map<String, String[]> classes = new HashMap<>();
                for (String line : Files.readAllLines(schedulePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 10) {
                        continue;
                    }
                    classes.put(parts[0].trim(), new String[]{
                        parts[1].trim(), parts[3].trim()
                    });
                }

                Map<String, String> attendanceClass = new HashMap<>();
                for (String line : Files.readAllLines(attendancePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 2) {
                        attendanceClass.put(parts[0].trim(), parts[1].trim());
                    }
                }

                Map<String, List<String[]>> studentRecords = new HashMap<>();
                for (String line : Files.readAllLines(studentAttendancePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 3) {
                        continue;
                    }
                    String classID = attendanceClass.get(parts[0].trim());
                    if (classID == null) {
                        continue;
                    }
                    String[] info = classes.getOrDefault(classID, new String[]{"-", "-"});
                    String status = parts[2].trim();
                    if (status.equalsIgnoreCase("Present")) {
                        status = "Present";
                    } else if (status.equalsIgnoreCase("Late")) {
                        status = "Late";
                    } else {
                        status = "Absent";
                    }
                    studentRecords.computeIfAbsent(parts[1].trim(), k -> new ArrayList<>())
                            .add(new String[]{classID, info[0], info[1], status});
                }

                List<String> studentIDs = new ArrayList<>(studentNames.keySet());
                studentIDs.sort((a, b) -> {
                    int result = studentNames.get(a).compareToIgnoreCase(studentNames.get(b));
                    return result != 0 ? result : a.compareTo(b);
                });

                for (String studentID : studentIDs) {
                    int present = 0;
                    int absent = 0;
                    int late = 0;
                    List<String[]> details = studentRecords.getOrDefault(studentID, new ArrayList<>());
                    details.sort((a, b) -> a[2].compareTo(b[2]));
                    for (String[] record : details) {
                        if (record[3].equals("Present")) {
                            present++;
                        } else if (record[3].equals("Late")) {
                            late++;
                        } else {
                            absent++;
                        }
                    }
                    int totalClasses = details.size();
                    String rate = totalClasses == 0 ? "-"
                            : String.format("%.0f%%", (present + late) * 100.0 / totalClasses);
                    model.addRow(new Object[]{
                        studentID, studentNames.get(studentID),
                        totalClasses, absent, present, late, rate
                    });
                    detailMap.put(studentID, details);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        };

        refreshBtn.addActionListener(e -> generateReport.run());

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            sorter.setRowFilter(null);
            table.clearSelection();
        });

        Runnable searchStudent = () -> {
            String keyword = searchField.getText().trim();
            int selectedFilter = filterBox.getSelectedIndex();
            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);
            } else if (selectedFilter == 0) {
                sorter.setRowFilter(RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(keyword), 0, 1));
            } else {
                sorter.setRowFilter(RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(keyword),
                        selectedFilter - 1));
            }
        };

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                searchStudent.run();
            }

            public void removeUpdate(DocumentEvent e) {
                searchStudent.run();
            }

            public void changedUpdate(DocumentEvent e) {
                searchStudent.run();
            }
        });
        filterBox.addActionListener(e -> searchStudent.run());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());
                    if (selectedRow == -1) {
                        return;
                    }
                    int modelRow = table.convertRowIndexToModel(selectedRow);
                    String studentID = model.getValueAt(modelRow, 0).toString();
                    String studentName = model.getValueAt(modelRow, 1).toString();
                    List<String[]> details = detailMap.get(studentID);
                    if (details == null || details.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "No classes found for this student.");
                        return;
                    }
                    String[] detailColumns = {"Class ID", "Class Name", "Date", "Status"};
                    DefaultTableModel detailModel = new DefaultTableModel(detailColumns, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };
                    for (String[] row : details) {
                        detailModel.addRow(row);
                    }
                    JTable detailTable = new JTable(detailModel);
                    styleTable(detailTable);
                    int statusColIndex = detailTable.getColumnModel().getColumnIndex("Status");
                    detailTable.getColumnModel().getColumn(statusColIndex).setCellRenderer(new DefaultTableCellRenderer() {
                        @Override
                        public Component getTableCellRendererComponent(JTable t, Object v,
                                boolean sel, boolean foc, int row, int col) {
                            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                            setBorder(BorderFactory.createCompoundBorder(
                                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                            if (!sel && v != null) {
                                String s = v.toString();
                                if ("Absent".equalsIgnoreCase(s)) {
                                    setBackground(new Color(239, 154, 154));
                                    setForeground(Color.BLACK);
                                } else if ("Present".equalsIgnoreCase(s)) {
                                    setBackground(new Color(165, 214, 167));
                                    setForeground(Color.BLACK);
                                } else if ("Late".equalsIgnoreCase(s)) {
                                    setBackground(new Color(240, 208, 110));
                                    setForeground(Color.BLACK);
                                } else {
                                    setBackground(Color.WHITE);
                                    setForeground(TEXT_MAIN);
                                }
                            }
                            return this;
                        }
                    });
                    JScrollPane detailScroll = new JScrollPane(detailTable);
                    detailScroll.setPreferredSize(new Dimension(500, 250));
                    JOptionPane.showMessageDialog(null, detailScroll,
                            studentID + " - " + studentName, JOptionPane.PLAIN_MESSAGE);
                }
            }
        });

        backBtn.addActionListener(e -> mainFrame.showPanel("AttendanceOfficer"));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Filter by"));
        filters.add(filterBox);
        filters.add(searchField);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Attendance Report (By Student)", "Double-click a row for details"), BorderLayout.NORTH);
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);
        topBar.add(bar, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scroll(table), BorderLayout.CENTER);

        generateReport.run();
        return page;
    }

    public JPanel generateReportPanel(MainFrame mainFrame) {
        checkAttendanceFile();
        checkStudentAttendanceFile();

        String[] filterOptions = {"All", "Class ID", "Instructor"};
        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        styleCombo(filterBox);
        JTextField searchField = new JTextField(22);
        styleField(searchField);
        JButton clearBtn = ghostBtn("Reset");
        JButton refreshBtn = successBtn("Refresh");
        JButton backBtn = ghostBtn("← Back");

        String[] columns = {"Class ID", "Class Name", "Date", "Instructor", "Present", "Absent", "Late"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                if (!sel && v != null) {
                    String colName = t.getColumnName(col);
                    Color bg = null;
                    if ("Absent".equals(colName)) {
                        bg = new Color(239, 154, 154);
                    } else if ("Present".equals(colName)) {
                        bg = new Color(165, 214, 167);
                    } else if ("Late".equals(colName)) {
                        bg = new Color(240, 208, 110);
                    }
                    if (bg != null) {
                        setBackground(bg);
                        setForeground(Color.BLACK);
                    } else {
                        setBackground(Color.WHITE);
                        setForeground(TEXT_MAIN);
                    }
                }
                return this;
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = scroll(table);
        Map<String, List<String[]>> detailMap = new HashMap<>();

        Runnable generateReport = () -> {
            model.setRowCount(0);
            detailMap.clear();
            try {
                Path schedulePath = getDataFile("schedules.txt");
                Path bookingPath = getDataFile("bookings.txt");
                Path usersPath = getDataFile("users.txt");
                Path attendancePath = getDataFile("attendanceList.txt");
                Path studentAttendancePath = getDataFile("studentAttendance.txt");

                if (!Files.exists(schedulePath) || !Files.exists(bookingPath)
                        || !Files.exists(usersPath) || !Files.exists(attendancePath)
                        || !Files.exists(studentAttendancePath)) {
                    JOptionPane.showMessageDialog(null, "Required file not found.");
                    return;
                }

                Map<String, String> studentNames = new HashMap<>();
                Map<String, String> instructorNames = new HashMap<>();
                for (String line : Files.readAllLines(usersPath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 6) {
                        continue;
                    }
                    String role = parts[5].trim();
                    if (role.equalsIgnoreCase("Student")) {
                        studentNames.put(parts[0].trim(), parts[1].trim());
                    } else if (role.equalsIgnoreCase("Instructor")) {
                        instructorNames.put(parts[0].trim(), parts[1].trim());
                    }
                }

                Map<String, Set<String>> classBookings = new HashMap<>();
                for (String line : Files.readAllLines(bookingPath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 9) {
                        continue;
                    }
                    if (!parts[parts.length - 1].trim().equalsIgnoreCase("Booked")) {
                        continue;
                    }
                    classBookings.computeIfAbsent(parts[2].trim(), k -> new LinkedHashSet<>())
                            .add(parts[1].trim());
                }

                Map<String, String> classAttendance = new HashMap<>();
                for (String line : Files.readAllLines(attendancePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 2) {
                        classAttendance.putIfAbsent(parts[1].trim(), parts[0].trim());
                    }
                }

                Map<String, Map<String, String>> attendanceStatus = new HashMap<>();
                for (String line : Files.readAllLines(studentAttendancePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 3) {
                        continue;
                    }
                    attendanceStatus.computeIfAbsent(parts[0].trim(), k -> new HashMap<>())
                            .put(parts[1].trim(), parts[2].trim());
                }

                String keyword = searchField.getText().trim().toLowerCase();
                int selectedFilter = filterBox.getSelectedIndex();
                List<Object[]> rows = new ArrayList<>();

                for (String line : Files.readAllLines(schedulePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 10) {
                        continue;
                    }
                    String classID = parts[0].trim();
                    String className = parts[1].trim();
                    String date = parts[3].trim();
                    String status = parts[6].trim();
                    String instructorID = parts[9].trim();

                    if (status.equalsIgnoreCase("Cancelled")) {
                        continue;
                    }

                    String instructorName = instructorNames.getOrDefault(instructorID, instructorID);

                    if (!keyword.isEmpty()) {
                        String classText = classID.toLowerCase();
                        String instructorText = (instructorID + " - " + instructorName).toLowerCase();
                        boolean matches;
                        if (selectedFilter == 1) {
                            matches = classText.contains(keyword);
                        } else if (selectedFilter == 2) {
                            matches = instructorText.contains(keyword);
                        } else {
                            matches = classText.contains(keyword) || instructorText.contains(keyword);
                        }
                        if (!matches) {
                            continue;
                        }
                    }

                    String attendanceID = classAttendance.get(classID);
                    if (attendanceID == null) {
                        continue;
                    }
                    Map<String, String> statuses = attendanceStatus.get(attendanceID);
                    if (statuses == null) {
                        continue;
                    }

                    int present = 0;
                    int absent = 0;
                    int late = 0;
                    List<String[]> details = new ArrayList<>();
                    Set<String> booked = classBookings.getOrDefault(classID, new LinkedHashSet<>());

                    for (String studentID : booked) {
                        if (!studentNames.containsKey(studentID)) {
                            continue;
                        }
                        String studentStatus = statuses.getOrDefault(studentID, "Absent");
                        if (studentStatus.equalsIgnoreCase("Present")) {
                            studentStatus = "Present";
                            present++;
                        } else if (studentStatus.equalsIgnoreCase("Late")) {
                            studentStatus = "Late";
                            late++;
                        } else {
                            studentStatus = "Absent";
                            absent++;
                        }
                        details.add(new String[]{studentID, studentNames.get(studentID), studentStatus});
                    }

                    rows.add(new Object[]{
                        classID, className, date, instructorName, present, absent, late
                    });
                    detailMap.put(classID, details);
                }

                rows.sort((a, b) -> a[0].toString().compareToIgnoreCase(b[0].toString()));
                for (Object[] row : rows) {
                    model.addRow(row);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        };

        refreshBtn.addActionListener(e -> generateReport.run());
        filterBox.addActionListener(e -> generateReport.run());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            table.clearSelection();
            generateReport.run();
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                generateReport.run();
            }

            public void removeUpdate(DocumentEvent e) {
                generateReport.run();
            }

            public void changedUpdate(DocumentEvent e) {
                generateReport.run();
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());
                    if (selectedRow == -1) {
                        return;
                    }
                    String classID = model.getValueAt(selectedRow, 0).toString();
                    String className = model.getValueAt(selectedRow, 1).toString();
                    List<String[]> details = detailMap.get(classID);
                    if (details == null || details.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "No booked students for this class.");
                        return;
                    }
                    String[] detailColumns = {"Student ID", "Student Name", "Status"};
                    DefaultTableModel detailModel = new DefaultTableModel(detailColumns, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };
                    for (String[] row : details) {
                        detailModel.addRow(row);
                    }
                    JTable detailTable = new JTable(detailModel);
                    styleTable(detailTable);
                    int statusColIndex = detailTable.getColumnModel().getColumnIndex("Status");
                    detailTable.getColumnModel().getColumn(statusColIndex).setCellRenderer(new DefaultTableCellRenderer() {
                        @Override
                        public Component getTableCellRendererComponent(JTable t, Object v,
                                boolean sel, boolean foc, int row, int col) {
                            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                            setBorder(BorderFactory.createCompoundBorder(
                                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                            if (!sel && v != null) {
                                String s = v.toString();
                                if ("Absent".equalsIgnoreCase(s)) {
                                    setBackground(new Color(239, 154, 154));
                                    setForeground(Color.BLACK);
                                } else if ("Present".equalsIgnoreCase(s)) {
                                    setBackground(new Color(165, 214, 167));
                                    setForeground(Color.BLACK);
                                } else if ("Late".equalsIgnoreCase(s)) {
                                    setBackground(new Color(240, 208, 110));
                                    setForeground(Color.BLACK);
                                } else {
                                    setBackground(Color.WHITE);
                                    setForeground(TEXT_MAIN);
                                }
                            }
                            return this;
                        }
                    });
                    JScrollPane detailScroll = new JScrollPane(detailTable);
                    detailScroll.setPreferredSize(new Dimension(450, 250));
                    JOptionPane.showMessageDialog(null, detailScroll,
                            classID + " - " + className, JOptionPane.PLAIN_MESSAGE);
                }
            }
        });

        backBtn.addActionListener(e -> mainFrame.showPanel("AttendanceOfficer"));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Filter by"));
        filters.add(filterBox);
        filters.add(searchField);
        filters.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backBtn);
        actions.add(refreshBtn);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Attendance Report (By Class)", "Double-click a row for details"), BorderLayout.NORTH);
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);
        topBar.add(bar, BorderLayout.SOUTH);

        JPanel page = pagePanel();
        page.add(topBar, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);

        generateReport.run();
        return page;
    }
}