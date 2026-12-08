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
//hi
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

            attendanceRows.sort((a, b) -> {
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

    public JPanel markAttendance(MainFrame mainFrame, String attendanceID) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "Mark Attendance - " + attendanceID,
                JLabel.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 22));

        Map<String, String> statusMap = new LinkedHashMap<>();
        Map<String, JPanel> rowMap = new LinkedHashMap<>();
        Map<String, String> studentNames = new LinkedHashMap<>();

        Set<String> bookedStudents = new LinkedHashSet<>();

        try {
            Path attendancePath = getDataFile("attendanceList.txt");
            Path bookingPath = getDataFile("bookings.txt");
            Path usersPath = getDataFile("users.txt");
            Path studentAttendancePath = getDataFile("studentAttendance.txt");

            if (Files.notExists(attendancePath)) {
                JOptionPane.showMessageDialog(panel, "Attendance list file not found.");
                return panel;
            }

            if (Files.notExists(bookingPath)) {
                JOptionPane.showMessageDialog(panel, "Booking file not found.");
                return panel;
            }

            if (Files.notExists(usersPath)) {
                JOptionPane.showMessageDialog(panel, "Users file not found.");
                return panel;
            }

            if (Files.notExists(studentAttendancePath)) {
                Files.createFile(studentAttendancePath);
            }

            String classID = "";

            List<String> attendanceLines = Files.readAllLines(attendancePath);

            for (String line : attendanceLines) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length >= 2
                        && parts[0].trim().equals(attendanceID)) {
                    classID = parts[1].trim();
                    break;
                }
            }

            if (classID.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Class ID not found.");
                return panel;
            }

            List<String> bookingLines = Files.readAllLines(bookingPath);

            for (String line : bookingLines) {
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

            List<String> userLines = Files.readAllLines(usersPath);

            for (String line : userLines) {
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

                if (role.equalsIgnoreCase("Student")
                        && bookedStudents.contains(userID)) {
                    studentNames.put(userID, userName);
                }
            }

            List<String[]> sortedStudents = new ArrayList<>();

            for (Map.Entry<String, String> entry : studentNames.entrySet()) {
                sortedStudents.add(new String[]{
                    entry.getKey(),
                    entry.getValue()
                });
            }

            sortedStudents.sort((a, b) -> {
                int result = a[1].compareToIgnoreCase(b[1]);

                return result != 0 ? result : a[0].compareTo(b[0]);
            });

            studentNames.clear();

            for (String[] student : sortedStudents) {
                studentNames.put(student[0], student[1]);
            }

            List<String> attendanceRecordLines =
                    Files.readAllLines(studentAttendancePath);

            for (String line : attendanceRecordLines) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length >= 3
                        && parts[0].trim().equals(attendanceID)) {
                    statusMap.put(
                            parts[1].trim(),
                            parts[2].trim().isEmpty() ? "Absent" : parts[2].trim()
                    );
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
                Files.write(
                        studentAttendancePath,
                        newRecords,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            }

            JPanel studentListPanel = new JPanel();
            studentListPanel.setLayout(new BoxLayout(
                    studentListPanel, BoxLayout.Y_AXIS
            ));

            if (studentNames.isEmpty()) {
                JLabel noStudentLabel = new JLabel(
                        "No booked students found for this class."
                );
                noStudentLabel.setHorizontalAlignment(SwingConstants.CENTER);

                studentListPanel.add(noStudentLabel);

            } else {
                for (String studentID : studentNames.keySet()) {
                    String studentName = studentNames.get(studentID);

                    String status = statusMap.get(studentID);

                    JPanel studentRow = new JPanel(new BorderLayout(10, 0));
                    studentRow.setBorder(
                            BorderFactory.createEmptyBorder(10, 10, 10, 10)
                    );
                    studentRow.setMaximumSize(
                            new Dimension(Integer.MAX_VALUE, 55)
                    );
                    studentRow.setOpaque(true);

                    JLabel nameLabel = new JLabel(
                            studentName + " (" + studentID + ")"
                    );

                    nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

                    JPanel buttonPanel = new JPanel(
                            new FlowLayout(FlowLayout.RIGHT, 5, 0)
                    );
                    buttonPanel.setOpaque(false);

                    JButton absentBtn = new JButton("Absent");
                    JButton presentBtn = new JButton("Present");
                    JButton lateBtn = new JButton("Late");

                    JButton[] buttons = {
                        absentBtn, presentBtn, lateBtn
                    };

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
                            studentRow.setBackground(Color.RED);
                            nameLabel.setForeground(Color.WHITE);

                        } else if ("Present".equalsIgnoreCase(currentStatus)) {
                            studentRow.setBackground(Color.GREEN);
                            nameLabel.setForeground(Color.BLACK);

                        } else if ("Late".equalsIgnoreCase(currentStatus)) {
                            studentRow.setBackground(Color.ORANGE);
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

            String[] filterOptions = {
                "All",
                "Student Name",
                "Student ID"
            };

            JComboBox<String> filterBox = new JComboBox<>(filterOptions);
            JTextField searchField = new JTextField(15);
            JButton clearBtn = new JButton("Clear");
            JButton refreshBtn = new JButton("Refresh");

            JPanel searchPanel = new JPanel(new FlowLayout());

            searchPanel.add(new JLabel("Filter By:"));
            searchPanel.add(filterBox);
            searchPanel.add(new JLabel("Search:"));
            searchPanel.add(searchField);
            searchPanel.add(clearBtn);
            searchPanel.add(refreshBtn);

            Runnable filterStudents = () -> {
                String keyword = searchField.getText()
                        .trim()
                        .toLowerCase();

                int selectedFilter = filterBox.getSelectedIndex();

                for (String studentID : rowMap.keySet()) {
                    String studentName = studentNames.getOrDefault(
                            studentID, "Unknown Student"
                    ).toLowerCase();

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

            searchField.getDocument().addDocumentListener(
                    new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    filterStudents.run();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    filterStudents.run();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    filterStudents.run();
                }
            });

            filterBox.addActionListener(e -> filterStudents.run());

            clearBtn.addActionListener(e -> {
                searchField.setText("");
                filterBox.setSelectedIndex(0);
                filterStudents.run();
            });

            JScrollPane scrollPane = new JScrollPane(studentListPanel);

            JButton backBtn = new JButton("Back");
            refreshBtn.addActionListener(e -> {
                mainFrame.showMarkAttendance(attendanceID);
            });

            JPanel bottomPanel = new JPanel();
            bottomPanel.add(backBtn);
    
            backBtn.addActionListener(e -> {
                mainFrame.showPanel("AttendanceList");
            });

            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.add(title, BorderLayout.NORTH);
            topPanel.add(searchPanel, BorderLayout.SOUTH);

            panel.add(topPanel, BorderLayout.NORTH);
            panel.add(scrollPane, BorderLayout.CENTER);
            panel.add(bottomPanel, BorderLayout.SOUTH);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    panel,
                    "Error: " + ex.getMessage()
            );
        }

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
