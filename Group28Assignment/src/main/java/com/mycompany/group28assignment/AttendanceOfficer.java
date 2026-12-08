package com.mycompany.group28assignment;
import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
import javax.swing.table.TableRowSorter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AttendanceOfficer extends User{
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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Instructor", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JTextField searchField = new JTextField(15);

        String[] filterOptions = {
            "All",
            "ID",
            "Instructor"
        };

        JComboBox<String> filterBox = new JComboBox<>(filterOptions);

        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");

        JPanel searchPanel = new JPanel(new FlowLayout());

        searchPanel.add(new JLabel("Filter By:"));
        searchPanel.add(filterBox);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(clearBtn);
        searchPanel.add(refreshBtn);

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(model);

        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton backBtn = new JButton("Back");

        refreshBtn.addActionListener(e -> {
            mainFrame.showViewClass();
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backBtn);

        Runnable searchInstructor = () -> {
            String keyword = searchField.getText().trim();
            int selectedFilter = filterBox.getSelectedIndex();

            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);

            } else if (selectedFilter == 0) {
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword),
                                0, 1
                        )
                );

            } else {
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword),
                                selectedFilter - 1
                        )
                );
            }
        };

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchInstructor.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchInstructor.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchInstructor.run();
            }
        });

        filterBox.addActionListener(e -> searchInstructor.run());

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            sorter.setRowFilter(null);
            table.clearSelection();
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());

                    if (selectedRow != -1) {
                        int modelRow = table.convertRowIndexToModel(selectedRow);

                        String instructorID = model.getValueAt(
                                modelRow, 0
                        ).toString();

                        mainFrame.showAttendanceList(instructorID);
                    }
                }
            }
        });

        backBtn.addActionListener(e -> {
            mainFrame.showPanel("AttendanceOfficer");
        });

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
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

    private String createAttendanceRecord(
            String classID, String date, String instructorID) {
        try {
            List<String> lines = Files.readAllLines(
                    getDataFile("attendanceList.txt"));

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

            String record = attendanceID + "|"
                    + classID + "|"
                    + date + "|"
                    + instructorID;

            Files.write(
                    getDataFile("attendanceList.txt"),
                    List.of(record),
                    StandardOpenOption.APPEND
            );

            return attendanceID;

        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public JPanel viewAttendanceListPanel(MainFrame mainFrame, String instructorID) {
        checkAttendanceFile();
        checkStudentAttendanceFile();

        String[] columns = {
            "Attendance ID",
            "Class ID",
            "Class Name",
            "Discipline",
            "Date",
            "Time"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<String> scheduleLines = Files.readAllLines(
                    getDataFile("schedules.txt"));

            List<String> attendanceLines = Files.readAllLines(
                    getDataFile("attendanceList.txt"));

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
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
                );

                if (currentDateTime.isBefore(scheduleDateTime)) {
                    continue;
                }

                String attendanceID = null;

                for (String attendanceLine : attendanceLines) {
                    if (attendanceLine.trim().isEmpty()) {
                        continue;
                    }

                    String[] attendanceParts =
                            attendanceLine.split("\\|", -1);

                    if (attendanceParts.length >= 4
                            && attendanceParts[1].trim().equals(classID)) {
                        attendanceID = attendanceParts[0].trim();
                        break;
                    }
                }

                if (attendanceID == null) {
                    attendanceID = createAttendanceRecord(
                            classID, date, instructorID
                    );
                }

                if (attendanceID != null) {
                    attendanceRows.add(new Object[]{
                        attendanceID,
                        classID,
                        className,
                        discipline,
                        date,
                        time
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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Attendance List", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JTextField searchField = new JTextField(15);

        String[] filterOptions = {
            "All",
            "Attendance ID",
            "Class ID",
            "Class Name",
            "Discipline",
            "Date",
            "Time"
        };

        JComboBox<String> filterBox = new JComboBox<>(filterOptions);

        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");

        JPanel searchPanel = new JPanel(new FlowLayout());

        searchPanel.add(new JLabel("Filter By:"));
        searchPanel.add(filterBox);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(clearBtn);
        searchPanel.add(refreshBtn);

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(model);

        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton backBtn = new JButton("Back");
        refreshBtn.addActionListener(e -> {
            mainFrame.showAttendanceList(instructorID);
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backBtn);

        Runnable searchAttendance = () -> {
            String keyword = searchField.getText().trim();
            int selectedFilter = filterBox.getSelectedIndex();

            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);

            } else if (selectedFilter == 0) {
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword)
                        )
                );

            } else {
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword),
                                selectedFilter - 1
                        )
                );
            }
        };

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchAttendance.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchAttendance.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchAttendance.run();
            }
        });

        filterBox.addActionListener(e -> searchAttendance.run());

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            sorter.setRowFilter(null);
            table.clearSelection();
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());

                    if (selectedRow != -1) {
                        int modelRow = table.convertRowIndexToModel(selectedRow);

                        String attendanceID = model.getValueAt(
                                modelRow, 0
                        ).toString();

                        mainFrame.showMarkAttendance(attendanceID);
                    }
                }
            }
        });

        backBtn.addActionListener(e -> {
            mainFrame.showPanel("viewClass");
        });

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private static final Color BG = new Color(244, 246, 249);
    private static final Color BORDER = new Color(222, 227, 234);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color ABSENT = new Color(239, 154, 154);  // 浅红
    private static final Color PRESENT = new Color(165, 214, 167); // 浅绿
    private static final Color LATE = new Color(240, 208, 110);    // 柔和黄

    private void styleButton(AbstractButton b, Color bg, Color fg, Color line) {
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setOpaque(true);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(line),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
    }

    public JPanel markAttendance(MainFrame mainFrame, String attendanceID) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        Path recordPath = getDataFile("studentAttendance.txt");
        Map<String, String> statusMap = new HashMap<>();
        Map<String, JPanel> rowMap = new LinkedHashMap<>();
        Map<String, String> studentNames = new LinkedHashMap<>();

        try {
            checkStudentAttendanceFile();

            String classID = "";
            for (String line : Files.readAllLines(getDataFile("attendanceList.txt"))) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 2 && p[0].trim().equals(attendanceID)) {
                    classID = p[1].trim();
                    break;
                }
            }
            if (classID.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Class ID not found.");
                return panel;
            }

            Set<String> booked = new HashSet<>();
            for (String line : Files.readAllLines(getDataFile("bookings.txt"))) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 9 && p[2].trim().equals(classID)
                        && p[p.length - 1].trim().equalsIgnoreCase("Booked")) {
                    booked.add(p[1].trim());
                }
            }

            List<String[]> students = new ArrayList<>();
            for (String line : Files.readAllLines(getDataFile("users.txt"))) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 6 && p[5].trim().equalsIgnoreCase("Student")
                        && booked.contains(p[0].trim())) {
                    students.add(new String[]{p[0].trim(), p[1].trim()});
                }
            }
            students.sort((a, b) -> {
                int r = a[1].compareToIgnoreCase(b[1]);
                return r != 0 ? r : a[0].compareTo(b[0]);
            });
            for (String[] s : students) {
                studentNames.put(s[0], s[1]);
            }

            for (String line : Files.readAllLines(recordPath)) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 3 && p[0].trim().equals(attendanceID)) {
                    statusMap.put(p[1].trim(),
                            p[2].trim().isEmpty() ? "Absent" : p[2].trim());
                }
            }

            List<String> newRecords = new ArrayList<>();
            for (String id : studentNames.keySet()) {
                if (!statusMap.containsKey(id)) {
                    statusMap.put(id, "Absent");
                    newRecords.add(attendanceID + "|" + id + "|Absent");
                }
            }
            if (!newRecords.isEmpty()) {
                Files.write(recordPath, newRecords, StandardOpenOption.APPEND);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage());
            return panel;
        }

        // ===== 标题 + 统计 =====
        JLabel title = new JLabel("Mark Attendance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Attendance ID: " + attendanceID);
        subtitle.setForeground(MUTED);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);

        JLabel summary = new JLabel();
        summary.setFont(new Font("Segoe UI", Font.BOLD, 14));
        Runnable updateSummary = () -> {
            int present = 0, late = 0, absent = 0;
            for (String id : studentNames.keySet()) {
                String s = statusMap.get(id);
                if ("Present".equalsIgnoreCase(s)) present++;
                else if ("Late".equalsIgnoreCase(s)) late++;
                else absent++;
            }
            summary.setText("Present " + present + "    Late " + late
                    + "    Absent " + absent);
        };

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titleBox, BorderLayout.WEST);
        header.add(summary, BorderLayout.EAST);

        // ===== 搜索栏 =====
        JComboBox<String> filterBox = new JComboBox<>(
                new String[]{"All", "Student Name", "Student ID"});
        JTextField searchField = new JTextField(18);
        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");
        styleButton(clearBtn, Color.WHITE, TEXT, BORDER);
        styleButton(refreshBtn, Color.WHITE, TEXT, BORDER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Filter by"));
        searchPanel.add(filterBox);
        searchPanel.add(searchField);
        searchPanel.add(clearBtn);
        searchPanel.add(refreshBtn);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        // ===== 学生列表 =====
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);

        if (studentNames.isEmpty()) {
            list.add(new JLabel("No booked students found for this class."));
        }

        String[] statuses = {"Present", "Late", "Absent"};
        Color[] colors = {PRESENT, LATE, ABSENT};

        for (String studentID : studentNames.keySet()) {
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(true);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, Color.WHITE),
                    BorderFactory.createEmptyBorder(9, 16, 9, 12)));

            JLabel name = new JLabel(studentNames.get(studentID));
            name.setFont(new Font("Segoe UI", Font.BOLD, 15));
            name.setForeground(Color.WHITE);
            JLabel idLabel = new JLabel(studentID);
            idLabel.setForeground(Color.WHITE);

            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            info.add(name);
            info.add(idLabel);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
            buttons.setOpaque(false);
            JButton[] btns = new JButton[statuses.length];

            // 整行变色,选中的按钮显示白底
                        Runnable refreshRow = () -> {
                Color rowColor = ABSENT;
                for (int i = 0; i < statuses.length; i++) {
                    if (statuses[i].equalsIgnoreCase(statusMap.get(studentID))) {
                        rowColor = colors[i];
                    }
                }

                row.setBackground(rowColor);
                name.setForeground(TEXT);
                idLabel.setForeground(TEXT);

                // 选中的按钮是白底,其他按钮跟行同色
                for (int i = 0; i < statuses.length; i++) {
                    boolean on = statuses[i].equalsIgnoreCase(statusMap.get(studentID));
                    styleButton(btns[i], on ? Color.WHITE : rowColor,
                            TEXT, Color.WHITE);
                }
                row.repaint();
            };

            for (int i = 0; i < statuses.length; i++) {
                String status = statuses[i];
                btns[i] = new JButton(status);
                btns[i].addActionListener(e -> {
                    updateStudentStatus(attendanceID, studentID, status);
                    statusMap.put(studentID, status);
                    refreshRow.run();
                    updateSummary.run();
                });
                buttons.add(btns[i]);
            }

            row.add(info, BorderLayout.CENTER);
            row.add(buttons, BorderLayout.EAST);
            refreshRow.run();

            rowMap.put(studentID, row);
            list.add(row);
        }
        updateSummary.run();

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(list, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // ===== 搜索功能 =====
        Runnable filter = () -> {
            String key = searchField.getText().trim().toLowerCase();
            int type = filterBox.getSelectedIndex();
            for (String id : rowMap.keySet()) {
                boolean byName = studentNames.get(id).toLowerCase().contains(key);
                boolean byID = id.toLowerCase().contains(key);
                rowMap.get(id).setVisible(
                        type == 1 ? byName : type == 2 ? byID : byName || byID);
            }
            list.revalidate();
            list.repaint();
        };
        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter.run(); }
        });
        filterBox.addActionListener(e -> filter.run());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
        });
        refreshBtn.addActionListener(e -> mainFrame.showMarkAttendance(attendanceID));

        // ===== 底部 =====
        JButton backBtn = new JButton("Back");
        styleButton(backBtn, Color.WHITE, TEXT, BORDER);
        backBtn.addActionListener(e -> mainFrame.showPanel("AttendanceList"));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(backBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    
    }

    private void updateStudentStatus(
            String attendanceID,
            String studentID,
            String newStatus) {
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
                    updatedLines.add(
                            attendanceID + "|" + studentID + "|" + newStatus
                    );

                    found = true;

                } else {
                    updatedLines.add(line);
                }
            }

            if (!found) {
                updatedLines.add(
                        attendanceID + "|" + studentID + "|" + newStatus
                );
            }

            Files.write(
                    studentAttendancePath,
                    updatedLines,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error updating attendance: " + ex.getMessage()
            );
        }
    }

    public JPanel generateStudentReportPanel(MainFrame mainFrame) {
        checkAttendanceFile();
        checkStudentAttendanceFile();

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Attendance Report (By Student)", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
            "Student ID",
            "Student Name",
            "Total Classes",
            "Absent",
            "Present",
            "Late",
            "Attendance Rate"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(model);

        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);

        String[] filterOptions = {
            "All",
            "Student ID",
            "Student Name"
        };

        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");
        JButton backBtn = new JButton("Back");

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Filter By:"));
        searchPanel.add(filterBox);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(clearBtn);
        searchPanel.add(refreshBtn);

        Map<String, List<String[]>> detailMap = new HashMap<>();

        Runnable generateReport = () -> {
            model.setRowCount(0);
            detailMap.clear();

            try {
                Path schedulePath = getDataFile("schedules.txt");
                Path usersPath = getDataFile("users.txt");
                Path attendancePath = getDataFile("attendanceList.txt");
                Path studentAttendancePath = getDataFile("studentAttendance.txt");

                if (!Files.exists(schedulePath)
                        || !Files.exists(usersPath)
                        || !Files.exists(attendancePath)
                        || !Files.exists(studentAttendancePath)) {
                    JOptionPane.showMessageDialog(
                            panel, "Required file not found."
                    );
                    return;
                }

                Map<String, String> studentNames = new HashMap<>();

                for (String line : Files.readAllLines(usersPath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\|", -1);

                    if (parts.length >= 6
                            && parts[5].trim().equalsIgnoreCase("Student")) {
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
                        parts[1].trim(),
                        parts[3].trim()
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

                    String[] info = classes.getOrDefault(
                            classID, new String[]{"-", "-"}
                    );

                    String status = parts[2].trim();

                    if (status.equalsIgnoreCase("Present")) {
                        status = "Present";

                    } else if (status.equalsIgnoreCase("Late")) {
                        status = "Late";

                    } else {
                        status = "Absent";
                    }

                    studentRecords
                            .computeIfAbsent(
                                    parts[1].trim(),
                                    k -> new ArrayList<>())
                            .add(new String[]{
                                classID,
                                info[0],
                                info[1],
                                status
                            });
                }

                List<String> studentIDs = new ArrayList<>(studentNames.keySet());

                studentIDs.sort((a, b) -> {
                    int result = studentNames.get(a)
                            .compareToIgnoreCase(studentNames.get(b));

                    return result != 0 ? result : a.compareTo(b);
                });

                for (String studentID : studentIDs) {
                    int present = 0;
                    int absent = 0;
                    int late = 0;

                    List<String[]> details = studentRecords.getOrDefault(
                            studentID, new ArrayList<>()
                    );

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

                    String rate = totalClasses == 0
                            ? "-"
                            : String.format(
                                    "%.0f%%",
                                    (present + late) * 100.0 / totalClasses
                            );

                    model.addRow(new Object[]{
                        studentID,
                        studentNames.get(studentID),
                        totalClasses,
                        absent,
                        present,
                        late,
                        rate
                    });

                    detailMap.put(studentID, details);
                }

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        panel, "Error: " + ex.getMessage()
                );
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
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword),
                                0, 1
                        )
                );

            } else {
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword),
                                selectedFilter - 1
                        )
                );
            }
        };

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchStudent.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchStudent.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchStudent.run();
            }
        });

        filterBox.addActionListener(e -> searchStudent.run());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());

                    if (selectedRow == -1) {
                        return;
                    }

                    int modelRow = table.convertRowIndexToModel(selectedRow);

                    String studentID = model.getValueAt(modelRow, 0).toString();
                    String studentName = model.getValueAt(modelRow, 1).toString();

                    List<String[]> details = detailMap.get(studentID);

                    if (details == null || details.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                panel, "No classes found for this student."
                        );
                        return;
                    }

                    String[] detailColumns = {
                        "Class ID", "Class Name", "Date", "Status"
                    };

                    DefaultTableModel detailModel =
                            new DefaultTableModel(detailColumns, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };

                    for (String[] row : details) {
                        detailModel.addRow(row);
                    }

                    JTable detailTable = new JTable(detailModel);
                    detailTable.setRowHeight(25);

                    JScrollPane detailScroll = new JScrollPane(detailTable);
                    detailScroll.setPreferredSize(new Dimension(500, 250));

                    JOptionPane.showMessageDialog(
                            panel,
                            detailScroll,
                            studentID + " - " + studentName,
                            JOptionPane.PLAIN_MESSAGE
                    );
                }
            }
        });

        backBtn.addActionListener(e -> {
            mainFrame.showPanel("AttendanceOfficer");
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        generateReport.run();

        return panel;
    }

    public JPanel generateReportPanel(MainFrame mainFrame) {
        checkAttendanceFile();
        checkStudentAttendanceFile();

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Attendance Report (By Class)", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        String[] filterOptions = {
            "All",
            "Class ID",
            "Instructor"
        };

        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        JTextField searchField = new JTextField(15);
        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");
        JButton backBtn = new JButton("Back");

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Filter By:"));
        searchPanel.add(filterBox);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(clearBtn);
        searchPanel.add(refreshBtn);

        String[] columns = {
            "Class ID",
            "Class Name",
            "Date",
            "Instructor",
            "Present",
            "Absent",
            "Late"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);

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

                if (!Files.exists(schedulePath)
                        || !Files.exists(bookingPath)
                        || !Files.exists(usersPath)
                        || !Files.exists(attendancePath)
                        || !Files.exists(studentAttendancePath)) {
                    JOptionPane.showMessageDialog(
                            panel, "Required file not found."
                    );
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

                    if (!parts[parts.length - 1].trim()
                            .equalsIgnoreCase("Booked")) {
                        continue;
                    }

                    classBookings
                            .computeIfAbsent(
                                    parts[2].trim(),
                                    k -> new LinkedHashSet<>())
                            .add(parts[1].trim());
                }

                Map<String, String> classAttendance = new HashMap<>();

                for (String line : Files.readAllLines(attendancePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\|", -1);

                    if (parts.length >= 2) {
                        classAttendance.putIfAbsent(
                                parts[1].trim(), parts[0].trim()
                        );
                    }
                }

                Map<String, Map<String, String>> attendanceStatus =
                        new HashMap<>();

                for (String line : Files.readAllLines(studentAttendancePath)) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\|", -1);

                    if (parts.length < 3) {
                        continue;
                    }

                    attendanceStatus
                            .computeIfAbsent(
                                    parts[0].trim(),
                                    k -> new HashMap<>())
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

                    String instructorName = instructorNames.getOrDefault(
                            instructorID, instructorID
                    );

                    if (!keyword.isEmpty()) {
                        String classText = classID.toLowerCase();
                        String instructorText = (instructorID + " - "
                                + instructorName).toLowerCase();

                        boolean matches;

                        if (selectedFilter == 1) {
                            matches = classText.contains(keyword);

                        } else if (selectedFilter == 2) {
                            matches = instructorText.contains(keyword);

                        } else {
                            matches = classText.contains(keyword)
                                    || instructorText.contains(keyword);
                        }

                        if (!matches) {
                            continue;
                        }
                    }

                    String attendanceID = classAttendance.get(classID);

                    if (attendanceID == null) {
                        continue;
                    }

                    Map<String, String> statuses =
                            attendanceStatus.get(attendanceID);

                    if (statuses == null) {
                        continue;
                    }

                    int present = 0;
                    int absent = 0;
                    int late = 0;

                    List<String[]> details = new ArrayList<>();

                    Set<String> booked = classBookings.getOrDefault(
                            classID, new LinkedHashSet<>()
                    );

                    for (String studentID : booked) {
                        if (!studentNames.containsKey(studentID)) {
                            continue;
                        }

                        String studentStatus = statuses == null
                                ? "Absent"
                                : statuses.getOrDefault(studentID, "Absent");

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

                        details.add(new String[]{
                            studentID,
                            studentNames.get(studentID),
                            studentStatus
                        });
                    }

                    rows.add(new Object[]{
                        classID,
                        className,
                        date,
                        instructorName,
                        present,
                        absent,
                        late
                    });

                    detailMap.put(classID, details);

                }

                rows.sort((a, b) ->
                        a[0].toString().compareToIgnoreCase(b[0].toString())
                );

                for (Object[] row : rows) {
                    model.addRow(row);
                }

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        panel, "Error: " + ex.getMessage()
                );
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

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                generateReport.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                generateReport.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                generateReport.run();
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e)) {
                    int selectedRow = table.rowAtPoint(e.getPoint());

                    if (selectedRow == -1) {
                        return;
                    }

                    String classID = model.getValueAt(selectedRow, 0).toString();
                    String className = model.getValueAt(selectedRow, 1).toString();

                    List<String[]> details = detailMap.get(classID);

                    if (details == null || details.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                panel, "No booked students for this class."
                        );
                        return;
                    }

                    String[] detailColumns = {
                        "Student ID", "Student Name", "Status"
                    };

                    DefaultTableModel detailModel =
                            new DefaultTableModel(detailColumns, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };

                    for (String[] row : details) {
                        detailModel.addRow(row);
                    }

                    JTable detailTable = new JTable(detailModel);
                    detailTable.setRowHeight(25);

                    JScrollPane detailScroll = new JScrollPane(detailTable);
                    detailScroll.setPreferredSize(new Dimension(450, 250));

                    JOptionPane.showMessageDialog(
                            panel,
                            detailScroll,
                            classID + " - " + className,
                            JOptionPane.PLAIN_MESSAGE
                    );
                }
            }
        });

        backBtn.addActionListener(e -> {
            mainFrame.showPanel("AttendanceOfficer");
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(backBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        generateReport.run();

        return panel;
    }
}