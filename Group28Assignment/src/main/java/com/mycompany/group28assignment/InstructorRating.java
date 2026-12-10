package com.mycompany.group28assignment;

import java.awt.*;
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
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class InstructorRating extends javax.swing.JFrame {

    // ===================== MODERN UI CONSTANTS (same as Manager) =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Color SOFT_GREEN = new Color(220, 252, 231);
    private static final Color SOFT_GREEN_SEL = new Color(167, 243, 208);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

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
        setLocationRelativeTo(null);
    }

    // ===================== UI HELPERS (same as Manager) =====================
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

    private void styleRadio(JRadioButton r) {
        r.setFont(FONT_BODY);
        r.setForeground(TEXT_MAIN);
        r.setBackground(Color.WHITE);
        r.setOpaque(true);
        r.setFocusPainted(false);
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

    // ===================== LOGIC (unchanged, except row colours/border in renderer) =====================
    private void setupRating() {
        JRadioButton[] radios = {btn1, btn2, btn3, btn4, btn5};
        for (JRadioButton r : radios) {
            ratingGroup.add(r);
        }

        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // rated bookings are shown in green
        jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                Object id = t.getValueAt(row, 0);
                boolean rated = id != null && ratedBookings.containsKey(id.toString().trim());
                if (rated) {
                    c.setBackground(isSelected ? SOFT_GREEN_SEL : SOFT_GREEN);
                } else {
                    c.setBackground(isSelected ? t.getSelectionBackground() : t.getBackground());
                }
                c.setForeground(TEXT_MAIN);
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

        // ClassID -> all related AttendanceIDs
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

                // find this student's attendance record for this ClassID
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

                // no attendance record yet -> don't show
                if (matchedAtt == null) {
                    continue;
                }

                String displayAttendance = ("Present".equalsIgnoreCase(matchedAtt) || "Late".equalsIgnoreCase(matchedAtt))
                        ? "Attended"
                        : matchedAtt;
                if (!"Attended".equalsIgnoreCase(displayAttendance)) {
                    continue; // don't show Absent etc.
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

        // not attended: cannot rate or edit; show previous rating read-only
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

        // attended and started: clear, then show existing rating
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
                // edited rating -> replace the old line
                updateRatingInFile(rec);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage());
            return;
        }

        ratedBookings.put(bookingId, rec);

        // repaint so the rated row turns green
        jTable1.repaint();
        btnsubmit.setText("Update");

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
            // old 5 columns: RatingID|BookingID|InstructorID|RatingStar|Description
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

    // ===================== UI (only layout/styling changed) =====================
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnClear = ghostBtn("Clear");
        btnsubmit = primaryBtn("Submit");
        jLabel5 = formLabel("Rating");
        btn1 = new javax.swing.JRadioButton("1");
        btn2 = new javax.swing.JRadioButton("2");
        btn3 = new javax.swing.JRadioButton("3");
        btn4 = new javax.swing.JRadioButton("4");
        btn5 = new javax.swing.JRadioButton("5");
        jLabel6 = formLabel("My feedback");
        txtfeedback = new javax.swing.JTextField(30);
        btnBack = ghostBtn("← Back");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Instructor Rating");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"BookingID", "Class", "Instructor", "Date", "Attendance"}));
        styleTable(jTable1);
        jScrollPane1 = scroll(jTable1);

        styleField(txtfeedback);
        for (JRadioButton r : new JRadioButton[]{btn1, btn2, btn3, btn4, btn5}) {
            styleRadio(r);
        }

        // Rating row
        JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        ratingRow.setBackground(CARD_BG);
        ratingRow.add(btn1);
        ratingRow.add(btn2);
        ratingRow.add(btn3);
        ratingRow.add(btn4);
        ratingRow.add(btn5);

        JPanel formRows = new JPanel(new GridBagLayout());
        formRows.setBackground(CARD_BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 0;
        formRows.add(jLabel5, g);
        g.gridx = 1;
        g.weightx = 1;
        formRows.add(ratingRow, g);
        g.gridx = 0;
        g.gridy = 1;
        g.weightx = 0;
        formRows.add(jLabel6, g);
        g.gridx = 1;
        g.weightx = 1;
        formRows.add(txtfeedback, g);

        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 12, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        formCard.add(formRows, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnBack);
        buttons.add(btnClear);
        buttons.add(btnsubmit);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(formCard, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(BG_PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        page.add(sectionHeader("Instructor Rating",
                "Rate instructors for classes you have attended"), BorderLayout.NORTH);
        page.add(jScrollPane1, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        getContentPane().setBackground(BG_PAGE);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(page, BorderLayout.CENTER);

        setSize(900, 640);
        setMinimumSize(new Dimension(760, 560));
    }

    private javax.swing.JRadioButton btn1;
    private javax.swing.JRadioButton btn2;
    private javax.swing.JRadioButton btn3;
    private javax.swing.JRadioButton btn4;
    private javax.swing.JRadioButton btn5;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnsubmit;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtfeedback;
}
