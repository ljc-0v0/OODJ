/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.group28assignment;

import java.awt.Color;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class InstructorRating extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(InstructorRating.class.getName());

    // One saved rating (one line of ratings.txt)
    private static class Rec {
        String ratingId = "";
        String studentId = "";
        String bookingId = "";
        String instructorId = "";
        String star = "";
        String desc = "";
    }

    private final Map<String, String> instructorNameToId = new HashMap<>();
    private final ButtonGroup ratingGroup = new ButtonGroup();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    // BookingID -> saved rating (used for green rows, and to show the previous rating/feedback)
    private final Map<String, Rec> ratedBookings = new HashMap<>();
    private static final String RATING_FILE = "data/ratings.txt";
    private final Path bookingsPath = Paths.get("data", "bookings.txt");
    private final Path schedulesPath = Paths.get("data", "schedules.txt");

    private javax.swing.JFrame previousFrame;
    private String studentID;

    public InstructorRating(JFrame parent, String studentID) {
        this(parent);
        this.studentID = studentID;
        loadInstructorMappings();
        loadRatedBookings();      // load ratings first so the table can show them
        reloadBookingsTable();
        setRatingEnabled(false);
    }

    public InstructorRating(javax.swing.JFrame previous) {
        this.previousFrame = previous;
        initComponents();
        setupRating();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (previousFrame != null) {
                    previousFrame.setLocationRelativeTo(null);
                    previousFrame.setVisible(true);
                }
            }
        });
    }

    private void setupRating() {
        JRadioButton[] radios = {btn1, btn2, btn3, btn4, btn5};
        for (JRadioButton r : radios) {
            ratingGroup.add(r);
        }

        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // (2) rated bookings are shown in green
        jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                Object id = t.getValueAt(row, 0);
                boolean rated = id != null && ratedBookings.containsKey(id.toString().trim());
                if (rated) {
                    c.setBackground(isSelected ? new Color(120, 190, 130) : new Color(198, 239, 206));
                } else {
                    c.setBackground(isSelected ? t.getSelectionBackground() : t.getBackground());
                }
                c.setForeground(Color.BLACK);
                return c;
            }
        });

        loadInstructorMappings();
        loadRatedBookings();
        reloadBookingsTable();
        setRatingEnabled(false);

        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                checkCanRate();
            }
        });

        btnsubmit.addActionListener(e -> submitRating());
        btnClear.addActionListener(e -> clearForm());
        btnBack.addActionListener(e -> goBack());
    }

    private void reloadBookingsTable() {
        String[] cols = {"BookingID", "Class", "Instructor", "Date", "Attendance"};
        List<Object[]> rows = loadStudentBookingsFromFiles();
        Object[][] data = rows.toArray(new Object[0][]);

        jTable1.setModel(new DefaultTableModel(data, cols) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        });
    }
    
    private void loadInstructorMappings() {
    instructorNameToId.clear();

    if (Files.exists(schedulesPath)) {
        try {
            for (String line : Files.readAllLines(schedulesPath, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] s = line.split("\\s*\\|\\s*", -1);
                // s[2] = Instructor Name, s[9] = InstructorID (UID...)
                if (s.length >= 10) {
                    String instName = s[2].trim();
                    String instId = s[9].trim();
                    if (!instName.isEmpty() && !"-".equals(instName)
                            && !instId.isEmpty() && !"-".equals(instId)) {
                        instructorNameToId.putIfAbsent(instName.toLowerCase(), instId);
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }
}
    private String resolveInstructorId(String instructorName) {
    if (instructorName == null || instructorName.isBlank() || "-".equals(instructorName.trim())) {
        return "-";
    }
    String trimmed = instructorName.trim();
    if (trimmed.matches("(?i)UID\\d+")) {
        return trimmed.toUpperCase();
    }
    return instructorNameToId.getOrDefault(trimmed.toLowerCase(), "-");
}
    private List<Object[]> loadStudentBookingsFromFiles() {
        loadInstructorMappings();
        List<Object[]> result = new ArrayList<>();
        if (!Files.exists(bookingsPath)) {
            return result;
        }

        // ClassID -> [ClassName, Instructor, Date, Time]
        Map<String, String[]> scheduleMap = new HashMap<>();
        Set<String> cancelledClasses = new HashSet<>();
        if (Files.exists(schedulesPath)) {
            try {
                for (String line : Files.readAllLines(schedulesPath, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] s = line.split("\\s*\\|\\s*", -1);
                    if (s.length >= 5) {
                        String classId = s[0].trim();
                        String className = s[1].trim();
                        String instructor = s[2].trim();
                        String date = s[3].trim();
                        String time = s[4].trim();
                        scheduleMap.put(classId, new String[]{className, instructor, date, time});
                    }
                    if (s.length >= 7 && s[6].trim().equalsIgnoreCase("Cancelled")) {
                        cancelledClasses.add(s[0].trim());
                    }
                }
            } catch (IOException ignored) {
            }
        }

        // ClassID -> 所有相关的 AttendanceID 列表
        Map<String, List<String>> classToAttendances = new HashMap<>();
        Path attListPath = Paths.get("data", "attendanceList.txt");
        if (Files.exists(attListPath)) {
            try {
                for (String line : Files.readAllLines(attListPath, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] a = line.split("\\s*\\|\\s*", -1);
                    if (a.length >= 2) {
                        classToAttendances
                                .computeIfAbsent(a[1].trim(), k -> new ArrayList<>())
                                .add(a[0].trim());
                    }
                }
            } catch (IOException ignored) {
            }
        }

        // "AttendanceID|StudentID" -> Present / Late / Absent
        Map<String, String> studentAttendance = new HashMap<>();
        Path stuAttPath = Paths.get("data", "studentAttendance.txt");
        if (Files.exists(stuAttPath)) {
            try {
                for (String line : Files.readAllLines(stuAttPath, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] a = line.split("\\s*\\|\\s*", -1);
                    if (a.length >= 3) {
                        studentAttendance.put(a[0].trim() + "|" + a[1].trim(), a[2].trim());
                    }
                }
            } catch (IOException ignored) {
            }
        }

        try {
            for (String line : Files.readAllLines(bookingsPath, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] raw = line.split("\\s*\\|\\s*", -1);
                if (raw.length < 4) {
                    continue;
                }

                String bookingID = raw[0].trim();
                String stuId = raw[1].trim();
                if (studentID != null && !studentID.isBlank() && !stuId.equalsIgnoreCase(studentID.trim())) {
                    continue;
                }

                String classID = raw[2].trim();
                String status = raw[raw.length - 1].trim();
                if (status.toLowerCase().startsWith("cancel") || cancelledClasses.contains(classID)) {
                    continue;
                }

                // 查找当前学生在当前 ClassID 下的考勤记录
                String matchedAtt = null;
                List<String> attIds = classToAttendances.get(classID);
                if (attIds != null) {
                    for (String attID : attIds) {
                        String att = studentAttendance.get(attID + "|" + stuId);
                        if (att != null && !att.isBlank()) {
                            matchedAtt = att.trim();
                            break;
                        }
                    }
                }

                // 还没有考勤记录 -> 不显示
                if (matchedAtt == null) {
                    continue;
                }

                String displayAttendance = ("Present".equalsIgnoreCase(matchedAtt) || "Late".equalsIgnoreCase(matchedAtt))
                        ? "Attended"
                        : matchedAtt;
                if (!"Attended".equalsIgnoreCase(displayAttendance)) {
                    continue; // 不显示 Absent 等未签到记录
                }
                String[] sch = scheduleMap.get(classID);
                String className = (sch != null && !sch[0].isEmpty()) ? sch[0] : classID;
                String instructor = (sch != null && !sch[1].isEmpty() && !sch[1].equals("-")) ? sch[1] : "-";
                String formattedDate = (sch != null && !sch[2].isEmpty())
                        ? formatBookingDateTime(sch[2], sch[3])
                        : "-";

                result.add(new Object[]{bookingID, className, instructor, formattedDate, displayAttendance});
            }
        } catch (IOException ignored) {
        }

        result.sort((a, b) -> {
            String sA = a[3] != null ? a[3].toString().trim() : "";
            String sB = b[3] != null ? b[3].toString().trim() : "";
            try {
                LocalDateTime dtA = LocalDateTime.parse(sA, FMT);
                LocalDateTime dtB = LocalDateTime.parse(sB, FMT);
                return dtB.compareTo(dtA);
            } catch (Exception ex) {
                return sB.compareTo(sA);
            }
        });

        return result;
    }

    private String formatBookingDateTime(String dateStr, String timeStr) {
        try {
            LocalDate d = LocalDate.parse(dateStr);
            DateTimeFormatter[] timePatterns = {
                DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH),
                DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH),
                DateTimeFormatter.ofPattern("HH:mm")
            };
            for (DateTimeFormatter tf : timePatterns) {
                try {
                    LocalTime t = LocalTime.parse(timeStr.toUpperCase(java.util.Locale.ENGLISH), tf);
                    return LocalDateTime.of(d, t).format(FMT);
                } catch (Exception ignored) {
                }
            }
            return d + " 00:00";
        } catch (Exception ex) {
            return dateStr + " " + timeStr;
        }
    }

    private void goBack() {
        dispose();
    }

    private void setRatingEnabled(boolean enabled) {
        btn1.setEnabled(enabled);
        btn2.setEnabled(enabled);
        btn3.setEnabled(enabled);
        btn4.setEnabled(enabled);
        btn5.setEnabled(enabled);
        txtfeedback.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        btnsubmit.setEnabled(enabled);   // can't submit for a row that can't be rated
    }

    private void checkCanRate() {
        btnsubmit.setText("Submit");
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            clearForm();
            setRatingEnabled(false);
            return;
        }

        Object idObj = jTable1.getValueAt(row, 0);
        Object dateObj = jTable1.getValueAt(row, 3);
        Object attObj = jTable1.getValueAt(row, 4);

        if (idObj == null || dateObj == null || attObj == null) {
            clearForm();
            setRatingEnabled(false);
            return;
        }

        String id = idObj.toString().trim();
        String dateStr = dateObj.toString().trim();
        String attendance = attObj.toString().trim();
        Rec existing = ratedBookings.get(id);

        // 未签到：不能评分或修改；若之前有评分则只读展示
        if (!attendance.equalsIgnoreCase("Attended")) {
            clearForm();
            setRatingEnabled(false);
            if (existing != null) {
                for (JRadioButton r : new JRadioButton[]{btn1, btn2, btn3, btn4, btn5}) {
                    if (r.getText().trim().equals(existing.star)) {
                        r.setSelected(true);
                    }
                }
                txtfeedback.setText(existing.desc);
            }
            JOptionPane.showMessageDialog(this,
                    "Your attendance has not been confirmed by the attendance officer yet.\n"
                    + "You can rate once it is marked as Attended.");
            return;
        }

        LocalDateTime classStart;
        try {
            classStart = LocalDateTime.parse(dateStr, FMT);
        } catch (Exception ex) {
            clearForm();
            setRatingEnabled(false);
            JOptionPane.showMessageDialog(this, "Invalid date format: " + dateStr);
            return;
        }

        if (LocalDateTime.now().isBefore(classStart)) {
            clearForm();
            setRatingEnabled(false);
            JOptionPane.showMessageDialog(this,
                    "The class has not started yet.\nYou can rate after your attendance is confirmed.");
            return;
        }

        // 已签到且已开课：先清空，再回显已有评分
        clearForm();
        setRatingEnabled(true);
        if (existing != null) {
            for (JRadioButton r : new JRadioButton[]{btn1, btn2, btn3, btn4, btn5}) {
                if (r.getText().trim().equals(existing.star)) {
                    r.setSelected(true);
                }
            }
            txtfeedback.setText(existing.desc);
            btnsubmit.setText("Update");
        }
    }

    private void submitRating() {
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking first.");
            return;
        }
        if (ratingGroup.getSelection() == null) {
            JOptionPane.showMessageDialog(this, "Please choose a rating star (1-5).");
            return;
        }

        String ratingStar = "";
        for (JRadioButton r : new JRadioButton[]{btn1, btn2, btn3, btn4, btn5}) {
            if (r.isSelected()) {
                ratingStar = r.getText().trim();
            }
        }

        String bookingId = jTable1.getValueAt(row, 0).toString().trim();
        String instructorName = jTable1.getValueAt(row, 2).toString().trim();
        Rec existing = ratedBookings.get(bookingId);

        Rec rec = new Rec();
        rec.ratingId = (existing != null) ? existing.ratingId : generateNextRatingId();
        rec.studentId = (studentID != null && !studentID.isBlank()) ? studentID.trim() : "GUEST";
        rec.bookingId = bookingId;
        rec.instructorId = resolveInstructorId(instructorName);
        rec.star = ratingStar;
        rec.desc = txtfeedback.getText().trim().replace("|", "/");

        File outFile = new File(RATING_FILE);
        if (outFile.getParentFile() != null && !outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }

        try {
            if (existing == null) {
                // new rating -> append a line
                Files.write(outFile.toPath(), (formatLine(rec) + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                // (3) edited rating -> replace the old line
                updateRatingInFile(rec);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage());
            return;
        }

        ratedBookings.put(bookingId, rec);

        // (2) repaint so the rated row turns green
        jTable1.repaint();
        btnsubmit.setText("Update");

        // (4) just say thank you - no file path
        JOptionPane.showMessageDialog(this, "Thank you for your feedback!");
  
    }

    private String formatLine(Rec r) {
        // Format: RatingID|StudentID|BookingID|InstructorID|RatingStar|Description
        return r.ratingId + "|" + r.studentId + "|" + r.bookingId + "|"
                + r.instructorId + "|" + r.star + "|" + r.desc;
        
    }

    private void updateRatingInFile(Rec rec) throws IOException {
        Path path = Paths.get(RATING_FILE);
        List<String> out = new ArrayList<>();
        boolean replaced = false;
        int[] fallback = {1};
        if (Files.exists(path)) {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                Rec r = parseRatingLine(line, fallback);
                if (!replaced && r != null && r.bookingId.equals(rec.bookingId) && belongsToCurrentStudent(r)) {
                    out.add(formatLine(rec));
                    replaced = true;
                } else {
                    out.add(line);
                }
            }
        }
        if (!replaced) {
            out.add(formatLine(rec));
        }
        Files.write(path, out, StandardCharsets.UTF_8);
    }

    private void clearForm() {
        ratingGroup.clearSelection();
        txtfeedback.setText("");
    }

    private String generateNextRatingId() {
        int maxNum = 0;
        Path path = Paths.get(RATING_FILE);
        if (Files.exists(path)) {
            try {
                for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String firstCol = line.split("\\|")[0].trim();
                    if (firstCol.matches("R\\d+")) {
                        int num = Integer.parseInt(firstCol.substring(1));
                        if (num > maxNum) {
                            maxNum = num;
                        }
                    }
                }
            } catch (IOException ignored) {
            }
        }
        return String.format("R%06d", maxNum + 1);
    }

    // Understands all the old and new line formats of ratings.txt
    private Rec parseRatingLine(String line, int[] fallback) {
        if (line.isBlank()) {
            return null;
        }
        String[] p = line.split("\\|", -1);
        String first = p[0].trim();
        Rec r = new Rec();

        if (p.length >= 6 && first.matches("R\\d+")) {
            // RatingID|StudentID|BookingID|InstructorID|RatingStar|Description
            r.ratingId = first;
            r.studentId = p[1].trim();
            r.bookingId = p[2].trim();
            r.instructorId = p[3].trim();
            r.star = p[4].trim();
            r.desc = p[5].trim();
        } else if (p.length >= 5 && first.matches("R\\d+")) {
            // 兼容旧 5 列：RatingID|BookingID|InstructorID|RatingStar|Description
            r.ratingId = first;
            r.bookingId = p[1].trim();
            r.instructorId = p[2].trim();
            r.star = p[3].trim();
            r.desc = p[4].trim();
        } else if (p.length >= 5 && first.startsWith("S")) {
            r.ratingId = String.format("R%03d", fallback[0]++);
            r.studentId = first;
            r.bookingId = p[1].trim();
            r.instructorId = p[2].trim();
            r.star = p[3].trim();
            r.desc = p[4].trim();
        } else if (p.length >= 4) {
            r.ratingId = String.format("R%03d", fallback[0]++);
            r.bookingId = first;
            r.instructorId = p[1].trim();
            r.star = p[2].trim();
            r.desc = p[3].trim();
        } else {
            return null;
        }
        return r.bookingId.isEmpty() ? null : r;
    }

    private boolean belongsToCurrentStudent(Rec r) {
        if (studentID == null || studentID.isBlank() || r.studentId.isEmpty()) {
            return true;
        }
        return r.studentId.equals(studentID.trim());
    }

    private void loadRatedBookings() {
        ratedBookings.clear();
        Path path = Paths.get(RATING_FILE);
        if (!Files.exists(path)) {
            return;
        }

        int[] fallback = {1};
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                Rec r = parseRatingLine(line, fallback);
                if (r != null && belongsToCurrentStudent(r)) {
                    ratedBookings.put(r.bookingId, r);
                }
            }
        } catch (IOException ignored) {
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnClear = new javax.swing.JButton();
        btnsubmit = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btn1 = new javax.swing.JRadioButton();
        btn2 = new javax.swing.JRadioButton();
        btn4 = new javax.swing.JRadioButton();
        btn5 = new javax.swing.JRadioButton();
        btn3 = new javax.swing.JRadioButton();
        jLabel6 = new javax.swing.JLabel();
        txtfeedback = new javax.swing.JTextField();
        btnBack = new javax.swing.JButton();

        jLabel2.setText("jLabel2");

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable2);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Instructor Rating ");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "BookingID", "Class", "Instructor", "Data"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btnClear.setText("Clear");

        btnsubmit.setText("Submit");

        jLabel5.setText("Rating:");

        btn1.setText("1");

        btn2.setText("2");
        btn2.addActionListener(this::btn2ActionPerformed);

        btn4.setText("4");

        btn5.setText("5");

        btn3.setText("3");
        btn3.addActionListener(this::btn3ActionPerformed);

        jLabel6.setText("My feedback");

        txtfeedback.addActionListener(this::txtfeedbackActionPerformed);

        btnBack.setText("Back");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(txtfeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 540, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnsubmit)
                            .addGap(18, 18, 18)
                            .addComponent(btnClear)
                            .addGap(18, 18, 18)
                            .addComponent(btnBack))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 540, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(72, 72, 72)
                        .addComponent(btn1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn3, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn4, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel1))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btn1)
                        .addComponent(btn2)
                        .addComponent(btn3)
                        .addComponent(btn4)
                        .addComponent(btn5))
                    .addComponent(jLabel5))
                .addGap(11, 11, 11)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtfeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnClear)
                    .addComponent(btnsubmit)
                    .addComponent(btnBack))
                .addContainerGap(80, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>                        

    private void btn2ActionPerformed(java.awt.event.ActionEvent evt) {                                     
        // TODO add your handling code here:
    }                                    

    private void txtfeedbackActionPerformed(java.awt.event.ActionEvent evt) {                                            
        // TODO add your handling code here:
    }                                           

    private void btn3ActionPerformed(java.awt.event.ActionEvent evt) {                                     
        // TODO add your handling code here:
    }                                    

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
         java.awt.EventQueue.invokeLater(() ->
                JOptionPane.showMessageDialog(null, "Please open this page through Student Login."));
    }

    // Variables declaration - do not modify                     
    private javax.swing.JRadioButton btn1;
    private javax.swing.JRadioButton btn2;
    private javax.swing.JRadioButton btn3;
    private javax.swing.JRadioButton btn4;
    private javax.swing.JRadioButton btn5;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnsubmit;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField txtfeedback;
    // End of variables declaration                   
}
