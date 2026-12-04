/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.group28assignment;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class MyBookings extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(MyBookings.class.getName());

    private final String studentID;
    private final javax.swing.JFrame parentDashboard;
    private final Path bookingsFile  = Paths.get("data", "bookings.txt");
    private final Path schedulesFile = Paths.get("data", "schedules.txt");
    private final Path walletFile    = Paths.get("data", "databalance.txt");
    private final Path paymentFile   = Paths.get("data", "datapayment.txt");
    private static final int DURATION_COL = 3; // 按你的 schedules.txt 调整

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

        if (txtTotalBookings != null) {
            txtTotalBookings.setEditable(false);
        }

        if (cmbBookingID != null) {
            cmbBookingID.setModel(new javax.swing.DefaultComboBoxModel<>(
                    new String[]{"Show All", "Current Booking"}
            ));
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
            : "Show All";
    boolean onlyCurrent = bookingFilterMode.equalsIgnoreCase("Current Booking")
            || bookingFilterMode.equalsIgnoreCase("Current Bookings");

    java.util.Map<String, String[]> classMap = loadClassMap();
    int activeTotal = 0;

    if (!Files.exists(bookingsFile)) {
        txtTotalBookings.setText("0");
        return;
    }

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

            if (!"Cancelled".equalsIgnoreCase(status)) activeTotal++;
            if (onlyCurrent && !"Booked".equalsIgnoreCase(status)) continue;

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
        txtTotalBookings.setText(String.valueOf(activeTotal));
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

    // 校验：当天或已过课程日期不允许取消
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
        recordRefund(refund, className);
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
                c.setForeground(Color.BLACK);
            } else if ("Attended".equalsIgnoreCase(status)) {
                c.setBackground(new Color(165, 214, 167));  // green
                c.setForeground(Color.BLACK);
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                c.setBackground(new Color(239, 154, 154));  // red
                c.setForeground(Color.BLACK);
            } else {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }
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
    // 按日期升序（最旧 -> 最新）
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
    private void recordRefund(double amount, String className) throws java.io.IOException {
        int max = 0;
        if (Files.exists(paymentFile)) {
            for (String line : Files.readAllLines(paymentFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String id = line.split("\\|")[0].trim();
                if (id.matches("T\\d+")) {
                    max = Math.max(max, Integer.parseInt(id.substring(1)));
                }
            }
        }
        String newId = String.format("T%06d", max + 1);
        String now = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String record = String.format(java.util.Locale.US, "%s|%s|%s|+RM%.2f|Refund - %s",
                newId, studentID, now, amount, className);

        Files.createDirectories(paymentFile.getParent());
        Files.write(paymentFile, java.util.Collections.singletonList(record), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        bookingtable = new javax.swing.JTable();
        btnCancel = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        btnsearch = new javax.swing.JButton();
        btnreset = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        txtTotalBookings = new javax.swing.JTextField();
        txtSearch = new javax.swing.JTextField();
        btnRefresh = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        cmbFilter = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cmbBookingID = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jLabel1.setText("Search:");

        bookingtable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "BookingID", "ClassID", "Class ", "Intructor", "Date", "Time", "Fee(RM)", "Duration", "Status"
            }
        ));
        jScrollPane1.setViewportView(bookingtable);

        btnCancel.setText("Cancel");

        jLabel2.setText("Total Bookings:");

        btnsearch.setText("Search");

        btnreset.setText("Reset ");

        btnBack.setText("Back");

        btnRefresh.setText("Refresh ");

        jLabel3.setText("Filter:");

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "BookingID", "Class", "Instructor", "Date", "Time", "Fee(RM)", "Duration", "Status" }));

        jLabel4.setText("Booking filter:");

        cmbBookingID.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Show All", "Current Booking" }));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(btnRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTotalBookings, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(74, 74, 74))
            .addGroup(layout.createSequentialGroup()
                .addGap(176, 176, 176)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 577, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSearch)
                            .addComponent(cmbFilter, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbBookingID, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnsearch)
                        .addGap(34, 34, 34)
                        .addComponent(btnreset)))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbBookingID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnsearch)
                    .addComponent(btnreset))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefresh)
                    .addComponent(btnCancel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTotalBookings, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBack)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>                        

    private void formWindowOpened(java.awt.event.WindowEvent evt) {                                  
        // TODO add your handling code here:
          applyStatusColors();
          sortByDateOldestFirst();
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

       java.awt.EventQueue.invokeLater(() -> {
        JOptionPane.showMessageDialog(null, "Please open this page through Student Login.");
    });
    }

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
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtTotalBookings;
    // End of variables declaration                   
}
