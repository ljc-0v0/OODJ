/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.group28assignment;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class MyBookings extends javax.swing.JFrame {

    // ===================== MODERN UI CONSTANTS (same as BookClasses / Manager) =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(MyBookings.class.getName());

    private final String studentID;
    private final javax.swing.JFrame parentDashboard;
    private final Path bookingsFile  = Paths.get("data", "bookings.txt");
    private final Path schedulesFile = Paths.get("data", "schedules.txt");
    private final Path walletFile    = Paths.get("data", "databalance.txt");
    private final Path paymentFile   = Paths.get("data", "datapayment.txt");
    private static final int DURATION_COL = 3; 

    /**
     * Creates new form MyBookings
     */
    public MyBookings() {
        this("GUEST", null);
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

    public MyBookings(String studentID, javax.swing.JFrame parentDashboard) {
        this.studentID = studentID;
        this.parentDashboard = parentDashboard;
        initComponents();

        setTitle("My Bookings");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        if (cmbBookingID != null) {
         cmbBookingID.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[]{"Current Booking", "Show All"}
         ));
         cmbBookingID.setSelectedIndex(0);
         cmbBookingID.addActionListener(e -> loadBookings());
}

        bookingtable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingtable.setDefaultEditor(Object.class, null);

        btnsearch.addActionListener(e -> loadBookings());
        btnreset.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilter.setSelectedIndex(0);
            if (cmbBookingID != null && cmbBookingID.getItemCount() > 0) {
                cmbBookingID.setSelectedIndex(0);
            }
            loadBookings();
        });
        btnCancel.addActionListener(e -> cancelSelectedBooking()); // it already reloads inside
        if (btnRefresh != null) {
            btnRefresh.addActionListener(e -> loadBookings());
        }

        btnBack.addActionListener(e -> goBackToDashboard());

        loadBookings();
    }

    // ===================== UI HELPERS (same as BookClasses / Manager) =====================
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

    private void styleComboBox(JComboBox<?> cb) {
        cb.setFont(FONT_BODY);
        cb.setForeground(TEXT_MAIN);
        cb.setBackground(new Color(248, 250, 252));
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
        b.setBackground(CARD_BG);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 12, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return p;
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SOFT_BLUE);
        table.setSelectionForeground(TEXT_MAIN);
        table.setIntercellSpacing(new Dimension(0, 2));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false); 
        header.setResizingAllowed(false);   
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
    }
   
    private void configureColumnWidths() {
    // BookingID, ClassID, Class, Instructor, Date, Time, Fee(RM), Duration, Status
    int[] widths = {90, 90, 110, 120, 110, 90, 80, 90, 90};
    bookingtable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    for (int i = 0; i < widths.length && i < bookingtable.getColumnCount(); i++) {
        javax.swing.table.TableColumn col = bookingtable.getColumnModel().getColumn(i);
        col.setPreferredWidth(widths[i]);
        col.setMinWidth(widths[i]);
    }
}

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final int thickness;

        RoundedBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, java.awt.Graphics g, int x, int y, int width, int height) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            for (int i = 0; i < thickness; i++) {
                g2.drawRoundRect(x + i, y + i, width - 1 - 2 * i, height - 1 - 2 * i, radius, radius);
            }
            g2.dispose();
        }
    }

    // ===================== EXISTING BUSINESS LOGIC =====================
    private java.util.Map<String, String> loadInstructorMap() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        if (!Files.exists(schedulesFile)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(schedulesFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] s = line.split("\\s*\\|\\s*", -1);
                if (s.length >= 3) {
                    map.put(s[0].trim(), s[2].trim()); // classID -> instructor
                    map.put(s[1].trim().toLowerCase(), s[2].trim()); // className -> instructor
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private String getStudentName(String uid) {
        try {
            Student s = new Student(uid);
            String name = s.getUserName();
            return (name != null && !name.isBlank()) ? name : uid;
        } catch (Exception e) {
            return uid;
        }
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

    // classID(大写) -> {ClassName, Instructor, Date, Time, Fee, Duration}
    private java.util.Map<String, String[]> loadClassMap() {
        java.util.Map<String, String[]> map = new java.util.HashMap<>();
        if (!Files.exists(schedulesFile)) return map;
        try {
            for (String line : Files.readAllLines(schedulesFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] s = line.split("\\s*\\|\\s*", -1);
                if (s.length >= 9) {
                    map.put(s[0].trim().toUpperCase(),
                            new String[]{s[1].trim(), s[2].trim(), s[3].trim(),
                                         toAmPm(s[4].trim()), s[7].trim(), s[8].trim()});
                }
            }
        } catch (Exception ignored) {}
        return map;
    }

    private void loadBookings() {
    DefaultTableModel model = (DefaultTableModel) bookingtable.getModel();
    model.setRowCount(0);

    String keyword = txtSearch.getText().trim().toLowerCase();
    int filterCol = cmbFilter.getSelectedIndex();
    String bookingFilterMode = (cmbBookingID != null && cmbBookingID.getSelectedItem() != null)
            ? cmbBookingID.getSelectedItem().toString().trim()
            : "Current Booking";
    boolean onlyCurrent = bookingFilterMode.equalsIgnoreCase("Current Booking")
            || bookingFilterMode.equalsIgnoreCase("Current Bookings");

    java.util.Map<String, String[]> classMap = loadClassMap();
    java.time.LocalDate today = java.time.LocalDate.now();   // moved inside the method

    try {
        for (String line : Files.readAllLines(bookingsFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\s*\\|\\s*", -1);
            if (p.length < 4) continue;

            // BookingID | StudentID | ClassID | Status
            String bookingID = p[0].trim();
            String rowStudentID = p[1].trim();
            String classID = p[2].trim();
            String status = p[3].trim();

            if (!rowStudentID.equalsIgnoreCase(studentID)) continue;

            String[] info = classMap.get(classID.toUpperCase());
            String className  = info != null ? info[0] : "-";
            String instructor = info != null ? info[1] : "-";
            String date       = info != null ? info[2] : "-";
            String time       = info != null ? info[3] : "-";
            String fee        = info != null ? formatFee(info[4]) : "0.00";
            String duration   = "60 min";
            if (info != null && !info[5].isEmpty()) {
                duration = info[5].matches("\\d+") ? info[5] + " min" : info[5];
            }

            // Current Booking view: only "Booked" and not in the past
            if (onlyCurrent) {
                if (!"Booked".equalsIgnoreCase(status)) continue;
                try {
                    java.time.LocalDate classDate = java.time.LocalDate.parse(date);
                    if (classDate.isBefore(today)) continue;   // class date passed -> hide
                } catch (Exception ex) {
                    continue; // invalid or missing date
                }
            }

            if (!keyword.isEmpty()) {
                String matchVal;
                switch (filterCol) {
                    case 1: matchVal = className; break;
                    case 2: matchVal = instructor; break;
                    case 3: matchVal = date; break;
                    case 4: matchVal = time; break;
                    case 5: matchVal = fee; break;
                    case 6: matchVal = duration; break;
                    case 7: matchVal = status; break;
                    default: matchVal = bookingID; break;
                }
                if (!matchVal.toLowerCase().contains(keyword)) continue;
            }

            model.addRow(new Object[]{
                bookingID, classID, className, instructor, date, time, fee, duration, status
            });
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Failed to load bookings: " + ex.getMessage());
    }
    applyStatusColors();
    sortByDateOldestFirst();
    
}

    private String formatFee(String rawFee) {
        try {
            return String.format(java.util.Locale.US, "%.2f", Double.parseDouble(rawFee));
        } catch (Exception e) {
            return "60.00";
        }
    }

    private java.util.Map<String, String> loadDurationMap() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        if (!Files.exists(schedulesFile)) return map;
        try {
            for (String line : Files.readAllLines(schedulesFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] s = line.split("\\s*\\|\\s*", -1);
                if (s.length > DURATION_COL) {
                    map.put(s[0].trim(), s[DURATION_COL].trim());
                    map.put(s[1].trim().toLowerCase(), s[DURATION_COL].trim());
                }
            }
        } catch (Exception ignored) {}
        return map;
    }

    /** "1", "2", "1 hour", "2 hours" -> 60, 120. "90 min" -> 90. Default 60. */
    private int parseMinutes(String raw) {
        try {
            String s = raw.toLowerCase().trim();
            double num = Double.parseDouble(s.replaceAll("[^0-9.]", ""));
            if (s.contains("min")) return (int) num;
            return (int) Math.round(num * 60); // hours -> minutes (60 min per hour)
        } catch (Exception e) {
            return 60;
        }
    }

    private void cancelSelectedBooking() {
        int viewRow = bookingtable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking first.");
            return;
        }
        int selectedRow = bookingtable.convertRowIndexToModel(viewRow);

        DefaultTableModel model = (DefaultTableModel) bookingtable.getModel();
        String bookingID = model.getValueAt(selectedRow, 0).toString();
        String classID   = model.getValueAt(selectedRow, 1).toString();
        String className = model.getValueAt(selectedRow, 2).toString();
        String date      = model.getValueAt(selectedRow, 4).toString().trim();
        String time      = model.getValueAt(selectedRow, 5).toString();
        String feeText   = model.getValueAt(selectedRow, 6).toString();
        String status    = model.getValueAt(selectedRow, 8).toString();

        if ("Cancelled".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "This booking is already cancelled.");
            return;
        }
        if ("Attended".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Attended classes cannot be cancelled.");
            return;
        }

       
        java.time.LocalDate today = java.time.LocalDate.now();
        try {
            java.time.LocalDate classDate = java.time.LocalDate.parse(date);
            if (!classDate.isAfter(today)) {
                JOptionPane.showMessageDialog(
                        this,
                        "You cannot cancel a booking on or after the class date (" + classDate + ").",
                        "Cancellation Not Allowed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid class date: " + date);
            return;
        }

        double refund;
        try {
            refund = Double.parseDouble(feeText);
        } catch (Exception e) {
            refund = 0;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Cancel '%s' on %s at %s?%nRM %.2f will be refunded to your e-wallet.",
                        className, date, time, refund),
                "Cancel Booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            List<String> lines = Files.readAllLines(bookingsFile, StandardCharsets.UTF_8);
            List<String> updated = new ArrayList<>();
            boolean changed = false;

            for (String line : lines) {
                if (line.isBlank()) {
                    updated.add(line);
                    continue;
                }
                String[] p = line.split("\\s*\\|\\s*", -1);
                if (!changed && p.length >= 4
                        && p[0].trim().equalsIgnoreCase(bookingID)
                        && p[1].trim().equalsIgnoreCase(studentID)) {
                    int statusIdx = p.length - 1;
                    String lineStatus = p[statusIdx].trim();
                    if (!"Cancelled".equalsIgnoreCase(lineStatus) && !"Attended".equalsIgnoreCase(lineStatus)) {
                        p[statusIdx] = "Cancelled";
                        line = String.join(" | ", p);
                        changed = true;
                    }
                }
                updated.add(line);
            }

            if (!changed) {
                JOptionPane.showMessageDialog(this, "Booking not found or cannot be cancelled.");
                return;
            }

            Files.write(bookingsFile, updated, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            double newBalance = refundToWallet(studentID, refund);
            recordRefund(refund, classID);
            loadBookings();
            applyStatusColors();
            sortByDateOldestFirst();
            JOptionPane.showMessageDialog(this,
                    String.format("Booking cancelled.%nRM %.2f refunded. New e-wallet balance: RM %.2f",
                            refund, newBalance));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to cancel booking: " + ex.getMessage());
        }
    }

    /** Adds refund to the student's wallet and returns the new balance. */
    private double refundToWallet(String id, double amount) throws java.io.IOException {
        List<String> lines = Files.exists(walletFile)
                ? Files.readAllLines(walletFile, StandardCharsets.UTF_8)
                : new ArrayList<>();
        List<String> out = new ArrayList<>();
        double balance = 0;
        boolean found = false;

        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] w = line.split("\\|");
            if (w.length >= 2 && w[0].trim().equals(id)) {
                balance = Double.parseDouble(w[1].trim()) + amount;
                line = id + "|" + String.format(java.util.Locale.US, "%.2f", balance);
                found = true;
            }
            out.add(line);
        }
        if (!found) {
            balance = amount;
            out.add(id + "|" + String.format(java.util.Locale.US, "%.2f", balance));
        }
        Files.createDirectories(walletFile.getParent());
        Files.write(walletFile, out, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return balance;
    }

    private void applyStatusColors() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                // Status is the last column (index 8). Use the view->model conversion
                // so colors stay correct after sorting or filtering.
                int modelRow = table.convertRowIndexToModel(row);
                Object statusObj = table.getModel().getValueAt(modelRow, 8);
                String status = (statusObj == null) ? "" : statusObj.toString().trim();

                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else if ("Booked".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(255, 245, 157));  // yellow
                    c.setForeground(TEXT_MAIN);
                } else if ("Attended".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(165, 214, 167));  // green
                    c.setForeground(TEXT_MAIN);
                } else if ("Cancelled".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(239, 154, 154));  // red
                    c.setForeground(TEXT_MAIN);
                } else {
                    c.setBackground(CARD_BG);
                    c.setForeground(TEXT_MAIN);
                }
                
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); 
                return c;
            }
        };

        // Apply to every column so the whole row is colored
        for (int i = 0; i < bookingtable.getColumnCount(); i++) {
            bookingtable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private void sortByDateOldestFirst() {
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter =
                new javax.swing.table.TableRowSorter<>(bookingtable.getModel());
        bookingtable.setRowSorter(sorter);
        
        sorter.setComparator(4, (a, b) -> {
            String s1 = a == null ? "" : a.toString().trim();
            String s2 = b == null ? "" : b.toString().trim();
            try {
                java.time.LocalDate d1 = java.time.LocalDate.parse(s1);
                java.time.LocalDate d2 = java.time.LocalDate.parse(s2);
                return d1.compareTo(d2);
            } catch (Exception ex) {
                return s1.compareToIgnoreCase(s2);
            }
        });

        java.util.List<javax.swing.RowSorter.SortKey> keys = new java.util.ArrayList<>();
        keys.add(new javax.swing.RowSorter.SortKey(4, javax.swing.SortOrder.ASCENDING));
        keys.add(new javax.swing.RowSorter.SortKey(0, javax.swing.SortOrder.ASCENDING)); // 同日按 BookingID 升序
        sorter.setSortKeys(keys);
        sorter.sort();
    }

    private void recordRefund(double amount, String classID) throws java.io.IOException {
        PaymentUtil.record(studentID, amount, "Refund (" + classID + ")");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    @SuppressWarnings("unchecked")
    private void initComponents() {

        jLabel1 = formLabel("Search");
        bookingtable = new javax.swing.JTable();
        btnCancel = dangerBtn("Cancel Booking");
        btnsearch = primaryBtn("Search");
        btnreset = ghostBtn("Reset");
        btnBack = ghostBtn("Back");
        txtSearch = new javax.swing.JTextField();
        btnRefresh = ghostBtn("Refresh");
        jLabel3 = formLabel("Filter By");
        cmbFilter = new javax.swing.JComboBox<>();
        jLabel4 = formLabel("Booking View");
        cmbBookingID = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        styleField(txtSearch);
        txtSearch.setPreferredSize(new Dimension(220, 36));

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"BookingID", "Class", "Instructor", "Date", "Time", "Fee(RM)", "Duration", "Status"}
        ));
        styleComboBox(cmbFilter);
        cmbFilter.setPreferredSize(new Dimension(150, 36));

        cmbBookingID.setModel(new javax.swing.DefaultComboBoxModel<>(
        new String[]{"Current Booking", "Show All"}
         ));
        styleComboBox(cmbBookingID);
        cmbBookingID.setPreferredSize(new Dimension(150, 36));

        bookingtable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "BookingID", "ClassID", "Class", "Instructor", "Date", "Time", "Fee(RM)", "Duration", "Status"
            }
        ));
        styleTable(bookingtable);
        configureColumnWidths();

        jScrollPane1 = new javax.swing.JScrollPane(bookingtable);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1));
        jScrollPane1.getViewport().setBackground(CARD_BG);

        // ===================== PAGE ROOT & MODERN CARD LAYOUT =====================
        JPanel root = new JPanel();
        root.setBackground(BG_PAGE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Header Card
        JPanel headerCard = cardPanel();
        headerCard.setLayout(new java.awt.BorderLayout(12, 4));
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(titleLabel("My Bookings"));
        titleBlock.add(Box.createVerticalStrut(2));
        titleBlock.add(subtitleLabel("View your booked classes, filter records, or cancel upcoming sessions for an e-wallet refund."));
        headerCard.add(titleBlock, java.awt.BorderLayout.WEST);

        JPanel topRightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topRightActions.setOpaque(false);
        topRightActions.add(btnBack);
        headerCard.add(topRightActions, java.awt.BorderLayout.EAST);
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        // Filter & Search Card
        JPanel filterCard = cardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        JPanel searchGroup = new JPanel();
        searchGroup.setOpaque(false);
        searchGroup.setLayout(new BoxLayout(searchGroup, BoxLayout.Y_AXIS));
        searchGroup.add(jLabel1);
        searchGroup.add(Box.createVerticalStrut(4));
        searchGroup.add(txtSearch);

        JPanel filterColGroup = new JPanel();
        filterColGroup.setOpaque(false);
        filterColGroup.setLayout(new BoxLayout(filterColGroup, BoxLayout.Y_AXIS));
        filterColGroup.add(jLabel3);
        filterColGroup.add(Box.createVerticalStrut(4));
        filterColGroup.add(cmbFilter);

        JPanel bookingModeGroup = new JPanel();
        bookingModeGroup.setOpaque(false);
        bookingModeGroup.setLayout(new BoxLayout(bookingModeGroup, BoxLayout.Y_AXIS));
        bookingModeGroup.add(jLabel4);
        bookingModeGroup.add(Box.createVerticalStrut(4));
        bookingModeGroup.add(cmbBookingID);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 18));
        btnGroup.setOpaque(false);
        btnGroup.add(btnsearch);
        btnGroup.add(btnreset);

        filterCard.add(searchGroup);
        filterCard.add(filterColGroup);
        filterCard.add(bookingModeGroup);
        filterCard.add(btnGroup);
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        // Table & Action Bar Card
        JPanel tableCard = cardPanel();
        tableCard.setLayout(new java.awt.BorderLayout(0, 14));
        tableCard.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        JPanel footerBar = new JPanel(new java.awt.BorderLayout());
        footerBar.setOpaque(false);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBtns.setOpaque(false);
        leftBtns.add(btnRefresh);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        rightBtns.add(btnCancel);

        footerBar.add(leftBtns, java.awt.BorderLayout.WEST);
        footerBar.add(rightBtns, java.awt.BorderLayout.EAST);
        tableCard.add(footerBar, java.awt.BorderLayout.SOUTH);

        root.add(headerCard);
        root.add(Box.createVerticalStrut(14));
        root.add(filterCard);
        root.add(Box.createVerticalStrut(14));
        root.add(tableCard);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(940, 560));
    }// </editor-fold>

    private void formWindowOpened(java.awt.event.WindowEvent evt) {
        // TODO add your handling code here:
        applyStatusColors();
        sortByDateOldestFirst();
    }

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify
    private javax.swing.JTable bookingtable;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnreset;
    private javax.swing.JButton btnsearch;
    private javax.swing.JComboBox<String> cmbBookingID;
    private javax.swing.JComboBox<String> cmbFilter;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration
}