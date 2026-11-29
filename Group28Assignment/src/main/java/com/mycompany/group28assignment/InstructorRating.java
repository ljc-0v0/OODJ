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
import java.util.List;
import java.util.Map;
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
        String instructor = "";
        String star = "";
        String desc = "";
    }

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

    private List<Object[]> loadStudentBookingsFromFiles() {
        List<Object[]> result = new ArrayList<>();
        if (!Files.exists(bookingsPath)) {
            return result;
        }

        Map<String, String> instructorMap = new HashMap<>();
        if (Files.exists(schedulesPath)) {
            try {
                for (String line : Files.readAllLines(schedulesPath, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] s = line.split("\\s*\\|\\s*", -1);
                    if (s.length >= 3) {
                        instructorMap.put(s[0].trim(), s[2].trim());
                        instructorMap.put(s[1].trim().toLowerCase(), s[2].trim());
                    }
                }
            } catch (IOException ignored) {
            }
        }

        try {
            int idx = 1;
            for (String line : Files.readAllLines(bookingsPath, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] raw = line.split("\\s*\\|\\s*", -1);

                // Format: BookingID | StudentID | ClassID | Class | Instructor | Date | Time | Duration | Status
                String bookingID = null;
                String[] p;
                if (raw.length >= 7 && raw[0].trim().matches("B\\d+")) {
                    bookingID = raw[0].trim();
                    p = java.util.Arrays.copyOfRange(raw, 1, raw.length);
                } else {
                    p = raw;
                }
                if (p.length < 7) {
                    continue;
                }
                if (studentID != null && !studentID.isBlank() && !p[0].trim().equals(studentID)) {
                    continue;
                }

                if (bookingID == null) {
                    bookingID = "B" + String.format("%03d", idx++);
                }

                // Status is the last column
                String status = p[p.length - 1].trim();
                if (status.toLowerCase().startsWith("cancel")) {
                    continue;
                }

                String classID = p[1].trim();
                String className = p[2].trim();
                String bookingInstructor = p[3].trim();
                String datePart = p[4].trim();
                String timePart = p[5].trim();

                String instructor = (!bookingInstructor.isEmpty() && !bookingInstructor.equals("-"))
                        ? bookingInstructor
                        : instructorMap.getOrDefault(classID,
                                instructorMap.getOrDefault(className.toLowerCase(), "-"));

                String formattedDate = formatBookingDateTime(datePart, timePart);

                // Status is shown exactly as written in bookings.txt.
                // "Attended" only appears after the attendance officer has signed.
                result.add(new Object[]{bookingID, className, instructor, formattedDate, status});
            }
        } catch (IOException ignored) {
        }

        // newest first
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

    // (3) already rated -> show the previous rating + feedback, and allow editing
    Rec existing = ratedBookings.get(id);
        // 没有被签到就一律不能评分（包括修改旧评分）
    if (!attendance.equalsIgnoreCase("Attended")) {
        Rec old = ratedBookings.get(id);
        clearForm();
        setRatingEnabled(false);
        if (old != null) {
            // 仍然显示旧评分，但不能修改
            for (JRadioButton r : new JRadioButton[]{btn1, btn2, btn3, btn4, btn5}) {
                if (r.getText().trim().equals(old.star)) {
                    r.setSelected(true);
                }
            }
            txtfeedback.setText(old.desc);
        }
        JOptionPane.showMessageDialog(this,
                "Your attendance has not been confirmed by the attendance officer yet.\n"
              + "You can rate once it is marked as Attended.");
        return;
    }

    clearForm();

        LocalDateTime classStart;
    try {
        classStart = LocalDateTime.parse(dateStr, FMT);
    } catch (Exception ex) {
        setRatingEnabled(false);
        JOptionPane.showMessageDialog(this, "Invalid date format: " + dateStr);
        return;
    }

    if (!attendance.equalsIgnoreCase("Attended")) {
        setRatingEnabled(false);
        if (LocalDateTime.now().isBefore(classStart)) {
            JOptionPane.showMessageDialog(this,
                    "The class has not started yet.\nYou can rate after your attendance is confirmed.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Your attendance has not been confirmed by the attendance officer yet.\n"
                  + "You can rate once it is marked as Attended.");
        }
        return;
    }

    setRatingEnabled(true);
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
        Rec existing = ratedBookings.get(bookingId);

        Rec rec = new Rec();
        rec.ratingId = (existing != null) ? existing.ratingId : generateNextRatingId();
        rec.studentId = (studentID != null && !studentID.isBlank()) ? studentID.trim() : "GUEST";
        rec.bookingId = bookingId;
        rec.instructor = jTable1.getValueAt(row, 2).toString().trim();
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
    // Format: RatingID|StudentID|BookingID|Instructor|RatingStar|Description
    return r.ratingId + "|" + r.studentId + "|" + r.bookingId + "|" + r.instructor + "|" + r.star + "|" + r.desc;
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
    return String.format("R%03d", maxNum + 1);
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
        // RatingID|StudentID|BookingID|Instructor|RatingStar|Description
        r.ratingId = first;
        r.studentId = p[1].trim();
        r.bookingId = p[2].trim();
        r.instructor = p[3].trim();
        r.star = p[4].trim();
        r.desc = p[5].trim();
    } else if (p.length >= 5 && first.matches("R\\d+")) {
        // RatingID|BookingID|Instructor|RatingStar|Description
        r.ratingId = first;
        r.bookingId = p[1].trim();
        r.instructor = p[2].trim();
        r.star = p[3].trim();
        r.desc = p[4].trim();
    } else if (p.length >= 5 && first.startsWith("S")) {
        // StudentID|BookingID|Instructor|RatingStar|Description
        r.ratingId = String.format("R%03d", fallback[0]++);
        r.studentId = first;
        r.bookingId = p[1].trim();
        r.instructor = p[2].trim();
        r.star = p[3].trim();
        r.desc = p[4].trim();
    } else if (p.length >= 4) {
        // BookingID|Instructor|RatingStar|Description
        r.ratingId = String.format("R%03d", fallback[0]++);
        r.bookingId = first;
        r.instructor = p[1].trim();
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
