package com.mycompany.group28assignment;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class BookClasses extends javax.swing.JFrame {

    // ===================== MODERN UI CONSTANTS (same as Manager) =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(BookClasses.class.getName());
    private static final Pattern BOOKING_ID_PATTERN = Pattern.compile("^B(\\d+)$", Pattern.CASE_INSENSITIVE);

    // Shown when no instructor can be found (users lookup failed and no s[10])
    private static final String DEFAULT_INSTRUCTOR = "TBA";
    // Shown when schedules.txt has no 11th field (Discipline)
    private static final String DEFAULT_DISCIPLINE = "General";
    // Table columns (shared by initComponents and configureTableColumns)
    private static final String[] TABLE_COLUMNS = {
        "ClassID", "ClassName", "Discipline", "Instructor",
        "Date", "Time", "Capacity", "Fee(RM)"
    };

    private final String studentID;
    private final javax.swing.JFrame parentDashboard;
    private final Path classFile = Paths.get("data", "schedules.txt");
    private final Path bookingFile = Paths.get("data", "bookings.txt");
    private final Path userFile = Paths.get("data", "users.txt"); // change if your users file has another name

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
        h.setResizingAllowed(false);
        h.setReorderingAllowed(false);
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
        t.setDefaultRenderer(String.class, r);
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

    // ===================== DATA / LOGIC =====================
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

    // UserID(upper) -> username. Only active users with role Instructor.
    // users file format: UID | username | email | passwordHash | phone | role | createdBy | active
    private Map<String, String> loadInstructorMap() {
        Map<String, String> map = new HashMap<>();
        if (!Files.exists(userFile)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(userFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] u = line.split("\\s*\\|\\s*", -1);
                if (u.length >= 8
                        && "Instructor".equalsIgnoreCase(u[5].trim())
                        && "true".equalsIgnoreCase(u[7].trim())) {
                    map.put(u[0].trim().toUpperCase(), u[1].trim());
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private void openDatePicker() {
        JDialog dialog = new JDialog(this, "Select Date", true);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.getContentPane().setBackground(BG_PAGE);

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
        lblMonth.setFont(FONT_BOLD);
        lblMonth.setForeground(TEXT_MAIN);
        JButton btnPrev = ghostBtn("<");
        JButton btnNext = ghostBtn(">");

        JPanel topBar = new JPanel(new BorderLayout(6, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        topBar.add(btnPrev, BorderLayout.WEST);
        topBar.add(lblMonth, BorderLayout.CENTER);
        topBar.add(btnNext, BorderLayout.EAST);

        JPanel gridPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        gridPanel.setBackground(BG_PAGE);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        Runnable renderCalendar = () -> {
            gridPanel.removeAll();
            LocalDate monthStart = currentMonth[0];
            lblMonth.setText(monthStart.getYear() + "-" + String.format("%02d", monthStart.getMonthValue()));

            String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            for (String d : days) {
                JLabel dl = new JLabel(d, SwingConstants.CENTER);
                dl.setFont(FONT_LABEL);
                dl.setForeground(TEXT_MUTED);
                gridPanel.add(dl);
            }

            int leadingBlanks = monthStart.getDayOfWeek().getValue() - 1;
            for (int i = 0; i < leadingBlanks; i++) {
                gridPanel.add(new JLabel(""));
            }

            int daysInMonth = monthStart.lengthOfMonth();
            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate dateObj = monthStart.withDayOfMonth(day);
                JButton dayBtn = new JButton(String.valueOf(day));
                dayBtn.setFont(FONT_BODY);
                dayBtn.setFocusPainted(false);
                dayBtn.setOpaque(true);
                dayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                dayBtn.setBorder(new RoundedBorder(BORDER_CLR, 8, 1));
                if (dateObj.equals(today)) {
                    dayBtn.setToolTipText("Today");
                    dayBtn.setBackground(SOFT_BLUE);
                    dayBtn.setForeground(PRIMARY);
                } else {
                    dayBtn.setBackground(Color.WHITE);
                    dayBtn.setForeground(TEXT_MAIN);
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

        JButton btnClearDate = ghostBtn("Clear Date");
        btnClearDate.addActionListener(e -> {
            DateField.setText("");
            dialog.dispose();
            loadClasses();
        });
        JPanel clearRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        clearRow.setOpaque(false);
        clearRow.add(btnClearDate);

        renderCalendar.run();

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(gridPanel, BorderLayout.CENTER);
        dialog.add(clearRow, BorderLayout.SOUTH);
        dialog.setSize(520, 380);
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
            Set<String> studentBookedClasses = getStudentBookedClassIDs();
            Map<String, String> instructorMap = loadInstructorMap();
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

                // ClassID | ClassName | Instructor | Date | Time | Capacity | Status | Fee | Duration | UserID | [Discipline]
                String classID = s[0].trim();

                if (studentBookedClasses.contains(classID.toUpperCase())) {
                    continue; // Already booked by this student -> hide from list
                }

                String className = s[1].trim();

                // Discipline: 11th field (s[10]), default "General" if missing
                String discipline = (s.length > 10 && !s[10].trim().isEmpty())
                        ? s[10].trim() : DEFAULT_DISCIPLINE;

                // Instructor: 1) look up by UserID (s[9]) in users file
                //             2) fall back to the old Instructor field s[2]
                //             3) otherwise DEFAULT_INSTRUCTOR
                String userID = s[9].trim().toUpperCase();
                String instructor = instructorMap.get(userID);
                if (instructor == null || instructor.isEmpty()) {
                    instructor = !s[2].trim().isEmpty() ? s[2].trim() : DEFAULT_INSTRUCTOR;
                }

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
                java.time.LocalTime classTime = parseClassTime(s[4].trim());
                java.time.LocalDateTime classStart = (classTime != null)
                        ? parsed.atTime(classTime)
                        : parsed.atTime(23, 59); // if time cannot be parsed, expire at end of that day
                if (classStart.isBefore(java.time.LocalDateTime.now())) {
                    continue; // class already started or passed -> hide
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
                    continue; // fully booked, hide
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
                        case "Discipline":
                            target = discipline;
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
                    classID, className, discipline, instructor,
                    date, time, capacityDisplay, fee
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

    // classID(upper) -> {ClassName, Date, Time}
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

        // 0=ClassID, 1=ClassName, 2=Discipline, 3=Instructor, 4=Date, 5=Time, 6=Capacity, 7=Fee(RM)
        String classID = model.getValueAt(selectedRow, 0).toString();
        String className = model.getValueAt(selectedRow, 1).toString();
        String discipline = model.getValueAt(selectedRow, 2).toString();
        String instructor = model.getValueAt(selectedRow, 3).toString();
        String date = model.getValueAt(selectedRow, 4).toString();
        String time = model.getValueAt(selectedRow, 5).toString();
        String slotsText = model.getValueAt(selectedRow, 6).toString();

        double fee;
        try {
            fee = Double.parseDouble(model.getValueAt(selectedRow, 7).toString().trim());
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

        try {
            java.time.LocalTime ct = parseClassTime(time);
            if (ct != null && LocalDate.parse(date).atTime(ct).isBefore(java.time.LocalDateTime.now())) {
                JOptionPane.showMessageDialog(this, "Sorry, this class has already started or passed.");
                loadClasses();
                return;
            }
        } catch (Exception ignored) {
        }

        String conflict = findConflict(classID, date, time);
        if (conflict != null) {
            JOptionPane.showMessageDialog(this, conflict);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Confirm booking for:\nClass: %s (%s)\nDiscipline: %s\nInstructor: %s\nDate: %s at %s\nFee: RM%.2f\n\nProceed to payment?",
                        className, classID, discipline, instructor, date, time, fee),
                "Confirm Booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        paymentOpen = true;
        String formattedFee = String.format(java.util.Locale.US, "%.2f", fee);
        Payment payment = new Payment(studentID, classID, className, instructor, date, time, fee);
        payment.setBeforeCharge(() -> saveBooking(classID, className, instructor, date, time, formattedFee));
        payment.addWindowListener(new java.awt.event.WindowAdapter() {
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

    // Supports "12:30", "12:30 PM", "09:00 am" etc.; returns null if it cannot be parsed
    private java.time.LocalTime parseClassTime(String t) {
        String s = t.trim().toUpperCase();
        String[] patterns = {"HH:mm", "H:mm", "HH:mm:ss", "hh:mm a", "h:mm a"};
        for (String p : patterns) {
            try {
                return java.time.LocalTime.parse(s,
                        java.time.format.DateTimeFormatter.ofPattern(p, java.util.Locale.US));
            } catch (Exception ignored) {
            }
        }
        return null;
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

    // remaining slots for a class
    private int remainingSlots(String classID) {
        try {
            for (String line : Files.readAllLines(classFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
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

    /// true = booking saved; false = failed (no charge)
    private boolean saveBooking(String classID, String className, String instructor,
            String date, String time, String fee) {
        String conflict = findConflict(classID, date, time);
        if (conflict != null) {
            JOptionPane.showMessageDialog(this, conflict);
            loadClasses();
            return false;
        }

        if (remainingSlots(classID) <= 0) {
            JOptionPane.showMessageDialog(this, "Sorry, this class has just been fully booked.");
            loadClasses();
            return false;
        }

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

    // ===================== UI =====================
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        SearchField = new javax.swing.JTextField(16);
        jLabel2 = new javax.swing.JLabel();
        btnSearch = primaryBtn("Search");
        btnReset = ghostBtn("Reset");
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        DateField = new javax.swing.JTextField(9);
        btnBook = primaryBtn("Book");
        btnBack = ghostBtn("← Back");
        jLabel3 = new javax.swing.JLabel();
        cmbFilter = new javax.swing.JComboBox<>();
        btnRefresh = successBtn("Refresh");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Search");
        jLabel1.setFont(FONT_LABEL);
        jLabel1.setForeground(TEXT_MUTED);
        jLabel2.setText("Date");
        jLabel2.setFont(FONT_LABEL);
        jLabel2.setForeground(TEXT_MUTED);
        jLabel3.setText("Filter by");
        jLabel3.setFont(FONT_LABEL);
        jLabel3.setForeground(TEXT_MUTED);

        styleField(SearchField);
        styleField(DateField);
        DateField.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"ClassID", "ClassName", "Instructor", "Discipline", "Date", "Time", "Capacity", "Fee(RM)"}));
        styleCombo(cmbFilter);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                TABLE_COLUMNS));
        styleTable(jTable1);
        jScrollPane1 = scroll(jTable1);

        btnBack.addActionListener(this::btnBackActionPerformed);
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        // Filter bar
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(jLabel3);
        filters.add(cmbFilter);
        filters.add(SearchField);
        filters.add(jLabel2);
        filters.add(DateField);
        filters.add(btnSearch);
        filters.add(btnReset);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Book Classes", "Browse available classes and book your spot"), BorderLayout.NORTH);
        topBar.add(filters, BorderLayout.SOUTH);

        // Bottom actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnBack);
        actions.add(btnRefresh);
        actions.add(btnBook);

        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(BG_PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        page.add(topBar, BorderLayout.NORTH);
        page.add(jScrollPane1, BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);

        getContentPane().setBackground(BG_PAGE);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(page, BorderLayout.CENTER);

        setSize(1000, 640);
        setMinimumSize(new Dimension(900, 520));
    }

    private void configureTableColumns() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{},
                TABLE_COLUMNS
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
        goBackToDashboard();
    }

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {
        loadClasses();
    }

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
}
