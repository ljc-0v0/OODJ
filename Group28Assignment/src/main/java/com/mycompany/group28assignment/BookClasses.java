/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.group28assignment;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.util.HashSet;
import java.util.Set;

public class BookClasses extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(BookClasses.class.getName());
    private static final Pattern BOOKING_ID_PATTERN = Pattern.compile("^B(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final String studentID;
    private final javax.swing.JFrame parentDashboard;
    private final Path classFile   = Paths.get("data", "schedules.txt");
    private final Path bookingFile = Paths.get("data", "bookings.txt");

    private boolean paymentOpen = false;

    private static class ClassEntry {
        final LocalDate parsedDate;
        final String dateString;
        final Object[] rowData;

        ClassEntry(LocalDate parsedDate, String dateString, Object[] rowData) {
            this.parsedDate = parsedDate;
            this.dateString = dateString;
            this.rowData = rowData;
        }
    }

    public BookClasses() {
        this("GUEST", null);
    }

    public BookClasses(String studentID) {
        this(studentID, null);
    }

    public BookClasses(String studentID, javax.swing.JFrame parentDashboard) {
        this.studentID = studentID;
        this.parentDashboard = parentDashboard;
        initComponents();
        configureTableColumns();

        setTitle("Book Classes");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.setDefaultEditor(Object.class, null);

        cleanFilterComboBox();

        DateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openDatePicker();
            }
        });

        btnSearch.addActionListener(e -> loadClasses());
        btnReset.addActionListener(e -> {
            SearchField.setText("");
            DateField.setText("");
            if (cmbFilter.getItemCount() > 0) {
                cmbFilter.setSelectedIndex(0);
            }
            loadClasses();
        });
        btnBook.addActionListener(e -> bookClass());
        loadClasses();
    }
    private Set<String> getStudentBookedClassIDs() {
    Set<String> bookedByStudent = new HashSet<>();
    if (!Files.exists(bookingFile) || studentID == null || studentID.isBlank() || "GUEST".equalsIgnoreCase(studentID)) {
        return bookedByStudent;
    }
    try {
        for (String line : Files.readAllLines(bookingFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] p = line.split("\\s*\\|\\s*", -1);
            if (p.length >= 4) {
                String bookedStudentID = p[1].trim();
                String bookedClassID = p[2].trim().toUpperCase();
                String status = p[3].trim();
                if ("Booked".equalsIgnoreCase(status) && bookedStudentID.equalsIgnoreCase(studentID)) {
                    bookedByStudent.add(bookedClassID);
                }
            }
        }
    } catch (Exception ignored) {
    }
    System.out.println("Current studentID: [" + studentID + "]");
System.out.println("Booked by student: " + bookedByStudent);
    return bookedByStudent;
}
    private void openDatePicker() {
        JDialog dialog = new JDialog(this, "Select Date", true);
        dialog.setLayout(new BorderLayout(8, 8));

        LocalDate today = LocalDate.now();
        LocalDate initialDate;
        try {
            initialDate = DateField.getText().trim().isEmpty()
                    ? today
                    : LocalDate.parse(DateField.getText().trim());
        } catch (Exception ex) {
            initialDate = today;
        }

        final LocalDate[] currentMonth = {initialDate.withDayOfMonth(1)};

        JLabel lblMonth = new JLabel("", SwingConstants.CENTER);
        JButton btnPrev = new JButton("<");
        JButton btnNext = new JButton(">");

        JPanel topBar = new JPanel(new BorderLayout(6, 0));
        topBar.add(btnPrev, BorderLayout.WEST);
        topBar.add(lblMonth, BorderLayout.CENTER);
        topBar.add(btnNext, BorderLayout.EAST);

        JPanel gridPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        gridPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));

        Runnable renderCalendar = () -> {
            gridPanel.removeAll();
            LocalDate monthStart = currentMonth[0];
            lblMonth.setText(monthStart.getYear() + "-" + String.format("%02d", monthStart.getMonthValue()));

            String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            for (String d : days) {
                gridPanel.add(new JLabel(d, SwingConstants.CENTER));
            }

            int leadingBlanks = monthStart.getDayOfWeek().getValue() - 1;
            for (int i = 0; i < leadingBlanks; i++) {
                gridPanel.add(new JLabel(""));
            }

            int daysInMonth = monthStart.lengthOfMonth();
            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate dateObj = monthStart.withDayOfMonth(day);
                JButton dayBtn = new JButton(String.valueOf(day));
                dayBtn.setMargin(new java.awt.Insets(2, 2, 2, 2));
                dayBtn.setFont(dayBtn.getFont().deriveFont(12f));

                if (dateObj.equals(today)) {
                    dayBtn.setToolTipText("Today");
                }

                dayBtn.addActionListener(e -> {
                    DateField.setText(dateObj.toString());
                    dialog.dispose();
                    loadClasses();
                });
                gridPanel.add(dayBtn);
            }

            gridPanel.revalidate();
            gridPanel.repaint();
        };

        btnPrev.addActionListener(e -> {
            currentMonth[0] = currentMonth[0].minusMonths(1);
            renderCalendar.run();
        });
        btnNext.addActionListener(e -> {
            currentMonth[0] = currentMonth[0].plusMonths(1);
            renderCalendar.run();
        });

        JButton btnClearDate = new JButton("Clear Date");
        btnClearDate.addActionListener(e -> {
            DateField.setText("");
            dialog.dispose();
            loadClasses();
        });

        renderCalendar.run();

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(gridPanel, BorderLayout.CENTER);
        dialog.add(btnClearDate, BorderLayout.SOUTH);
        dialog.setSize(520, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void goBackToDashboard() {
        dispose();
        if (parentDashboard != null) {
            parentDashboard.setLocationRelativeTo(null);
            parentDashboard.setVisible(true);
        } else if (studentID != null && !studentID.isBlank() && !"GUEST".equals(studentID)) {
            try {
                Student student = new Student(studentID);
                mainStudent dashboard = new mainStudent(student);
                dashboard.setLocationRelativeTo(null);
                dashboard.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Unable to return to dashboard: " + ex.getMessage());
            }
        }
    }

    private void loadClasses() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        String keyword = SearchField.getText().trim().toLowerCase();
        String dateFilter = DateField.getText().trim().toLowerCase();
        Object selectedItem = cmbFilter.getSelectedItem();
        String selectedFilter = (selectedItem != null) ? selectedItem.toString().trim() : "ClassID";

        try {
            Files.createDirectories(Paths.get("data"));
            if (!Files.exists(classFile)) {
                Files.createFile(classFile);
            }
            if (!Files.exists(bookingFile)) {
                Files.createFile(bookingFile);
            }

            Map<String, Integer> bookedCounts = getBookedCounts();
            Set<String> studentBookedClasses = getStudentBookedClassIDs(); // 1. 放在循环前
            List<String> lines = Files.readAllLines(classFile, StandardCharsets.UTF_8);
            List<ClassEntry> rows = new ArrayList<>();
            LocalDate today = LocalDate.now();

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] s = line.split("\\s*\\|\\s*", -1);
                if (s.length < 10) {
                    continue;
                }

                // ClassID | ClassName | Instructor | Date | Time | Capacity | Status | Fee | Duration | UserID
                String classID = s[0].trim();

                // 2. 放在拿到 classID 之后，循环内部
                if (studentBookedClasses.contains(classID.toUpperCase())) {
                    continue; // Already booked by this student -> hide from list
                }

                String className = s[1].trim();
                String instructor = s[2].trim();
                String date = s[3].trim();
                String time = toAmPm(s[4].trim());
                String status = s[6].trim().isEmpty() ? "Available" : s[6].trim();
                String feeStr = s[7].trim().isEmpty() ? "0.00" : s[7].trim();

                if ("Cancelled".equalsIgnoreCase(status) || "Inactive".equalsIgnoreCase(status)) {
                    continue;
                }

                LocalDate parsed;
                try {
                    parsed = LocalDate.parse(date);
                } catch (Exception ex) {
                    continue;
                }
                if (parsed.isBefore(today)) {
                    continue;
                }

                int totalCapacity;
                double feeVal;
                try {
                    totalCapacity = Integer.parseInt(s[5].trim());
                    feeVal = Double.parseDouble(feeStr);
                } catch (NumberFormatException ex) {
                    continue;
                }
                String fee = String.format(java.util.Locale.US, "%.2f", feeVal);

                int currentBooked = bookedCounts.getOrDefault(classID.toUpperCase(), 0);
                int remaining = Math.max(0, totalCapacity - currentBooked);
                if (remaining <= 0) {
                    continue; // 已满员，不显示
                }
                String capacityDisplay = remaining + " / " + totalCapacity;

                if (!dateFilter.isEmpty() && !date.toLowerCase().contains(dateFilter)) {
                    continue;
                }

                if (!keyword.isEmpty()) {
                    String target;
                    switch (selectedFilter) {
                        case "ClassName":
                            target = className;
                            break;
                        case "Instructor":
                            target = instructor;
                            break;
                        case "Date":
                            target = date;
                            break;
                        case "Time":
                            target = time;
                            break;
                        case "Capacity":
                            target = capacityDisplay;
                            break;
                        case "Fee":
                        case "Fee(RM)":
                            target = fee;
                            break;
                        default:
                            target = classID;
                            break;
                    }
                    if (!target.toLowerCase().contains(keyword)) {
                        continue;
                    }
                }

                Object[] row = new Object[]{
                    classID, className, instructor, date, time, capacityDisplay, fee
                };
                rows.add(new ClassEntry(parsed, date, row));
            }

            rows.sort(Comparator.comparing((ClassEntry entry) -> entry.parsedDate).reversed()
                    .thenComparing(entry -> entry.dateString, Comparator.reverseOrder()));

            for (ClassEntry entry : rows) {
                model.addRow(entry.rowData);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot load classes: " + ex.getMessage());
        }
    }

    // classID(大写) -> {ClassName, Date, Time}
    private Map<String, String[]> loadClassMap() {
        Map<String, String[]> map = new HashMap<>();
        if (!Files.exists(classFile)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(classFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] s = line.split("\\s*\\|\\s*", -1);
                if (s.length >= 8) {
                    map.put(s[0].trim().toUpperCase(),
                            new String[]{s[1].trim(), s[3].trim(), toAmPm(s[4].trim())});
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private Map<String, Integer> getBookedCounts() {
        Map<String, Integer> counts = new HashMap<>();
        if (!Files.exists(bookingFile)) {
            return counts;
        }
        try {
            for (String line : Files.readAllLines(bookingFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\s*\\|\\s*", -1);
                if (p.length >= 4 && "Booked".equalsIgnoreCase(p[3].trim())) {
                    counts.merge(p[2].trim().toUpperCase(), 1, Integer::sum);
                }
            }
        } catch (Exception ignored) {
        }
        return counts;
    }

    public void bookClass() {
        if (paymentOpen) {
            JOptionPane.showMessageDialog(this, "Please finish or close the payment window first.");
            return;
        }

        int viewRow = jTable1.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a class first.");
            return;
        }
        int selectedRow = jTable1.convertRowIndexToModel(viewRow);
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();

        // 0=ClassID, 1=ClassName, 2=Instructor, 3=Date, 4=Time, 5=Capacity, 6=Fee(RM)
        String classID = model.getValueAt(selectedRow, 0).toString();
        String className = model.getValueAt(selectedRow, 1).toString();
        String instructor = model.getValueAt(selectedRow, 2).toString();
        String date = model.getValueAt(selectedRow, 3).toString();
        String time = model.getValueAt(selectedRow, 4).toString();
        String slotsText = model.getValueAt(selectedRow, 5).toString();

        double fee;
        try {
            fee = Double.parseDouble(model.getValueAt(selectedRow, 6).toString().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid fee for this class.");
            return;
        }

        int remainingSlots;
        try {
            remainingSlots = Integer.parseInt(slotsText.split("/")[0].trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid class capacity format.");
            return;
        }
        if (remainingSlots <= 0) {
            JOptionPane.showMessageDialog(this, "Sorry, this class is fully booked.");
            return;
        }

        String conflict = findConflict(classID, date, time);
        if (conflict != null) {
            JOptionPane.showMessageDialog(this, conflict);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Confirm booking for:\nClass: %s (%s)\nDate: %s at %s\nFee: RM%.2f\n\nProceed to payment?",
                        className, classID, date, time, fee),
                "Confirm Booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        paymentOpen = true;
        String formattedFee = String.format(java.util.Locale.US, "%.2f", fee);
        Payment payment = new Payment(studentID, classID, className, instructor, date, time, fee);
        payment.setBeforeCharge(() -> saveBooking(classID, className, instructor, date, time, formattedFee));        payment.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                paymentOpen = false;
            }
        });
        payment.setLocationRelativeTo(null);
        payment.setVisible(true);
    }

    private String findConflict(String classID, String date, String time) {
        if (!Files.exists(bookingFile)) {
            return null;
        }
        Map<String, String[]> classMap = loadClassMap();
        try {
            for (String booking : Files.readAllLines(bookingFile, StandardCharsets.UTF_8)) {
                if (booking.isBlank()) {
                    continue;
                }
                String[] p = booking.split("\\s*\\|\\s*", -1);
                if (p.length < 4) {
                    continue;
                }
                // BookingID | StudentID | ClassID | Status
                String bookedStudentID = p[1].trim();
                String bookedClassID = p[2].trim();
                String status = p[3].trim();

                if ("Booked".equalsIgnoreCase(status) && bookedStudentID.equalsIgnoreCase(studentID)) {
                    if (bookedClassID.equalsIgnoreCase(classID)) {
                        return "You have already booked this class.";
                    }
                    String[] info = classMap.get(bookedClassID.toUpperCase());
                    if (info != null && info[1].equals(date) && info[2].equalsIgnoreCase(time)) {
                        return "Time clash! You already booked '" + info[0]
                                + "' on " + date + " at " + time + ".";
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private String generateNextBookingID() {
        int maxId = 0;
        if (Files.exists(bookingFile)) {
            try {
                for (String line : Files.readAllLines(bookingFile, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] p = line.split("\\s*\\|\\s*", -1);
                    if (p.length >= 1) {
                        Matcher matcher = BOOKING_ID_PATTERN.matcher(p[0].trim());
                        if (matcher.matches()) {
                            int num = Integer.parseInt(matcher.group(1));
                            if (num > maxId) {
                                maxId = num;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return String.format("B%06d", maxId + 1);
    }

    private String toAmPm(String time) {
        String t = time.trim();
        if (t.toUpperCase().contains("AM") || t.toUpperCase().contains("PM")) {
            return t;
        }
        try {
            java.time.LocalTime lt = java.time.LocalTime.parse(t);
            return lt.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US));
        } catch (Exception ex) {
            return t;
        }
    }

    // 查这个课程现在还剩几个名额
private int remainingSlots(String classID) {
    try {
        for (String line : Files.readAllLines(classFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            String[] s = line.split("\\s*\\|\\s*", -1);
            if (s.length >= 6 && s[0].trim().equalsIgnoreCase(classID)) {
                int total = Integer.parseInt(s[5].trim());
                int booked = getBookedCounts().getOrDefault(classID.toUpperCase(), 0);
                return total - booked;
            }
        }
    } catch (Exception ignored) {
    }
    return 0;
}

/// 返回 true = 预约成功；false = 预约失败（这时不会扣钱）
private boolean saveBooking(String classID, String className, String instructor,
                            String date, String time, String fee) {
    // 检查1：时间冲突 / 重复预约
    String conflict = findConflict(classID, date, time);
    if (conflict != null) {
        JOptionPane.showMessageDialog(this, conflict);
        loadClasses();
        return false;
    }

    // 检查2：名额是否已满
    if (remainingSlots(classID) <= 0) {
        JOptionPane.showMessageDialog(this, "Sorry, this class has just been fully booked.");
        loadClasses();
        return false;
    }

    // 保存预约（自动清理空行，保证每条记录紧凑排列）
    try {
        Files.createDirectories(Paths.get("data"));
        String bookingID = generateNextBookingID();
        String record = String.join(" | ", bookingID, studentID, classID, "Booked");

        List<String> lines = new ArrayList<>();
        if (Files.exists(bookingFile) && Files.size(bookingFile) > 0) {
            for (String line : Files.readAllLines(bookingFile, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        }
        lines.add(record);
        Files.write(bookingFile, lines, StandardCharsets.UTF_8);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Failed to save booking: " + ex.getMessage());
        return false;
    }

    loadClasses();
    return true;
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
  
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        SearchField = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btnSearch = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        DateField = new javax.swing.JTextField();
        btnBook = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        cmbFilter = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Search:");

        jLabel2.setText("Date:");

        btnSearch.setText("Search");

        btnReset.setText("Reset");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ClassID", "ClassName", "Instructor", "Date", "Time", "Capacity", "Fee(RM)"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        btnBook.setText("Book");

        btnBack.setText("Back");
        btnBack.addActionListener(this::btnBackActionPerformed);

        jLabel3.setText("Filter");

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ClassID", "ClassName", "Instructor", "Date", "Time", "Capacity", "Fee", " " }));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(76, 76, 76)
                .addComponent(btnBook, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 116, Short.MAX_VALUE)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(107, 107, 107))
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(DateField, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRefresh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSearch)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReset)
                        .addGap(25, 25, 25))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(SearchField, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(SearchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(btnSearch)
                    .addComponent(btnReset)
                    .addComponent(DateField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBack)
                    .addComponent(btnBook))
                .addGap(29, 29, 29))
        );

        pack();
    }// </editor-fold>                        

     private void configureTableColumns() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{},
                new String[]{"ClassID", "ClassName", "Instructor", "Date", "Time", "Capacity", "Fee(RM)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jTable1.setModel(model);
    }

    private void cleanFilterComboBox() {
        List<String> validItems = new ArrayList<>();
        for (int i = 0; i < cmbFilter.getItemCount(); i++) {
            String item = cmbFilter.getItemAt(i);
            if (item != null && !item.isBlank()) {
                validItems.add(item.trim());
            }
        }
        if (!validItems.isEmpty()) {
            cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(validItems.toArray(new String[0])));
        }
    }

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {                                        
        // TODO add your handling code here:
        goBackToDashboard();
    }                                       

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {                                           
      loadClasses();
    }                                          
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new BookClasses().setVisible(true));
    }

    // V

    // Variables declaration - do not modify                     
    private javax.swing.JTextField DateField;
    private javax.swing.JTextField SearchField;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnBook;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbFilter;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration                   
}

