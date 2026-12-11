package com.mycompany.group28assignment;

import static com.mycompany.group28assignment.Group28Assignment.login;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.*;

public class MainFrame extends JFrame {

    private User currentUser;
    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(cards);
    protected final Deque<String> history = new ArrayDeque<>();
    private final Map<String, JPanel> cardMap = new HashMap<>();

    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT = new Color(37, 99, 235);
    
    private JFrame studentHome;
    
    public MainFrame(User currentUser) {
        this(currentUser, null);
    }
      
    public MainFrame(User currentUser, JFrame studentHome) {
        this.currentUser = currentUser;
        this.studentHome = studentHome;
        if (currentUser instanceof Manager m) {

            JPanel managerPanel = managerPanel(m);
            JPanel profilePanel = profilePanel(currentUser);

            cardMap.put("Manager", managerPanel);
            cardMap.put("Profile", profilePanel);
            cardMap.put("CreateManager", m.createManagerPanel(this));
            cardMap.put("ViewManager", m.loadManagerPanel(this));
            cardMap.put("ViewStaff", m.loadStaffPanel(this));
            cardMap.put("ViewInstructor", m.loadInstructorPanel(this));
            cardMap.put("ViewRevenue", m.revenueDashboardPanel(this));

            container.add(managerPanel, "Manager");
            container.add(profilePanel, "Profile");
            container.add(cardMap.get("CreateManager"), "CreateManager");
            container.add(cardMap.get("ViewManager"), "ViewManager");
            container.add(m.createAdminPanel(this), "CreateAdmin");
            container.add(m.loadAdminPanel(this), "ViewAdmin");
            container.add(cardMap.get("ViewStaff"), "ViewStaff");
            container.add(cardMap.get("ViewInstructor"), "ViewInstructor");
            container.add(cardMap.get("ViewRevenue"), "ViewRevenue");

            cards.show(container, "Manager");

        } else if (currentUser instanceof AttendanceOfficer o) {

            JPanel attendanceOfficerPanel = attendance_officerPanel(o);
            JPanel viewClassPanel = o.viewClassPanel(this);
            JPanel profilePanel = profilePanel(currentUser);

            cardMap.put("AttendanceOfficer", attendanceOfficerPanel);
            cardMap.put("viewClass", viewClassPanel);
            cardMap.put("Profile", profilePanel);

            container.add(attendanceOfficerPanel, "AttendanceOfficer");
            container.add(viewClassPanel, "viewClass");
            container.add(profilePanel, "Profile");

            cards.show(container, "AttendanceOfficer");

        } else if (currentUser instanceof InventoryEquipmentManagement f) {

            JPanel facilityOfficerPanel = facility_OfficerPanel(f);
            JPanel equipmentPanel = f.createFacilityOfficerPanel(this);
            JPanel problemPanel = new FacilityProblemManagement(this);
            JPanel stockReportPanel = new EquipmentInventoryStockReport(this);
            JPanel profilePanel = profilePanel(currentUser);

            cardMap.put("Facility Officer", facilityOfficerPanel);
            cardMap.put("View Equipment Inventory", equipmentPanel);
            cardMap.put("Facility Problem Management", problemPanel);
            cardMap.put("Equipment Stock Report", stockReportPanel);
            cardMap.put("Profile", profilePanel);

            container.add(facilityOfficerPanel, "Facility Officer");
            container.add(equipmentPanel, "View Equipment Inventory");
            container.add(problemPanel, "Facility Problem Management");
            container.add(stockReportPanel, "Equipment Stock Report");
            container.add(profilePanel, "Profile");

            cards.show(container, "Facility Officer");

        } else if (currentUser instanceof Instructor i) {

            JPanel instructorPanel = instructorPanel(i);
            JPanel schedulePanel = i.createSchedulePanel(this);
            JPanel facilityProblemPanel = i.createFacilityProblemPanel(this);
            JPanel ratingPanel = i.createRatingPanel(this);
            JPanel profilePanel = profilePanel(currentUser);

            cardMap.put("Instructor", instructorPanel);
            cardMap.put("Schedule", schedulePanel);
            cardMap.put("Facility Problems", facilityProblemPanel);
            cardMap.put("Ratings", ratingPanel);
            cardMap.put("Profile", profilePanel);

            container.add(instructorPanel, "Instructor");
            container.add(schedulePanel, "Schedule");
            container.add(facilityProblemPanel, "Facility Problems");
            container.add(ratingPanel, "Ratings");
            container.add(profilePanel, "Profile");

            cards.show(container, "Instructor");

        } else if (currentUser instanceof Administrator a) {

            JPanel adminHome = a.createDashboard(this);
            JPanel adminStaff = a.createStaffPanel(this);
            JPanel adminStudents = a.createStudentPanel(this);
            JPanel adminPayments = a.createPaymentPanel(this);
            JPanel profilePanel = profilePanel(currentUser);

            cardMap.put("AdminHome", adminHome);
            cardMap.put("AdminStaff", adminStaff);
            cardMap.put("AdminStudents", adminStudents);
            cardMap.put("AdminPayments", adminPayments);
            cardMap.put("Profile", profilePanel);

            container.add(adminHome, "AdminHome");
            container.add(adminStaff, "AdminStaff");
            container.add(adminStudents, "AdminStudents");
            container.add(adminPayments, "AdminPayments");
            container.add(profilePanel, "Profile");

            cards.show(container, "AdminHome");
        
        } else if (currentUser instanceof Student) {

        JPanel profilePanel = profilePanel(currentUser);

        cardMap.put("Profile", profilePanel);
        container.add(profilePanel, "Profile");
        cards.show(container, "Profile");
        setTitle("My Profile");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosing(WindowEvent e) {
            showRoleHome();
        }
    });
    }
     setContentPane(container);
     setSize(900, 700);
     setLocationRelativeTo(null);
    }
    // ===================== PROFILE PANEL =====================
    private JPanel profilePanel(User user) {
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // ---- Header ----
        JLabel title = new JLabel("Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel("Your account details");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        // ---- Read user details from users.txt ----
        String uid = user.getUserID();
        String name = user.getUserName();
        String role = user.getClass().getSimpleName();

        String email = "-";
        String phone = "-";
        String status = "-";
        String createdBy = "-";

        try {
            java.nio.file.Path path = java.nio.file.Path.of("data/users.txt");
            if (java.nio.file.Files.exists(path)) {
                for (String line : java.nio.file.Files.readAllLines(path)) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] p = line.split("\\|", -1);
                    if (p.length >= 8 && p[0].trim().equals(uid)) {
                        email = p[2].trim();
                        phone = p[4].trim();
                        status = p[7].trim().equals("true") ? "Active" : "Deactivated";
                        createdBy = p[6].trim();
                        break;
                    }
                }
            }
        } catch (java.io.IOException ignored) {
        }

        // ---- Read-only fields ----
        JTextField uidInput = new JTextField(15);
        JTextField usernameInput = new JTextField(15);
        JPasswordField passwordInput = new JPasswordField(15);
        JTextField emailInput = new JTextField(15);
        JTextField roleInput = new JTextField(15);
        JTextField phoneInput = new JTextField(15);
        JTextField createdByInput = new JTextField(15);
        JTextField statusInput = new JTextField(15);

        uidInput.setText(uid);
        usernameInput.setText(name);
        passwordInput.setText("*******");
        emailInput.setText(email);
        roleInput.setText(role);
        phoneInput.setText(phone);
        createdByInput.setText(createdBy);
        statusInput.setText(status);

        // Style all read-only text fields
        for (JTextField f : new JTextField[]{
            uidInput, usernameInput, emailInput, roleInput,
            phoneInput, createdByInput, statusInput}) {
            f.setEditable(false);
            f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            f.setForeground(TEXT_MAIN);
            f.setBackground(new Color(248, 250, 252));
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        }
        passwordInput.setEditable(false);
        passwordInput.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordInput.setForeground(TEXT_MAIN);
        passwordInput.setBackground(new Color(248, 250, 252));
        passwordInput.setEchoChar('•');
        passwordInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        // ---- Change Password button (beside password field) ----
        JButton changePassBtn = new JButton("Change Password");
        changePassBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        changePassBtn.setForeground(TEXT_MAIN);
        changePassBtn.setBackground(Color.WHITE);
        changePassBtn.setFocusPainted(false);
        changePassBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        changePassBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        changePassBtn.addActionListener(e -> changePasswordDialog());

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);
        passRow.add(passwordInput, BorderLayout.CENTER);
        passRow.add(changePassBtn, BorderLayout.EAST);

        // ---- Form grid ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "User ID", uidInput);
        addFormRow(form, g, 1, "Username", usernameInput);
        addFormRow(form, g, 2, "Password", passRow);
        addFormRow(form, g, 3, "Email", emailInput);
        addFormRow(form, g, 4, "Role", roleInput);
        addFormRow(form, g, 5, "Phone No", phoneInput);
        addFormRow(form, g, 6, "Modified By", createdByInput);
        addFormRow(form, g, 7, "Status", statusInput);

        // ---- Card ----
        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        card.add(form, BorderLayout.CENTER);

        // ---- Bottom buttons ----
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        backBtn.setForeground(TEXT_MAIN);
        backBtn.setBackground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        backBtn.addActionListener(e -> showRoleHome());

        JButton logout = logoutBtn();
        styleLogoutButton(logout);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(backBtn);
        bottom.add(logout);

        outer.add(header, BorderLayout.NORTH);
        outer.add(card, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        return outer;
    }

// ---- Helper: label + field row ----
    private void addFormRow(JPanel parent, GridBagConstraints g,
            int row, String label, JComponent field) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT_MUTED);
        parent.add(l, g);

        g.gridx = 1;
        g.weightx = 1;
        parent.add(field, g);
    }

// ===================== CHANGE PASSWORD DIALOG =====================
    private JDialog changePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        CardLayout cards = new CardLayout();
        JPanel container = new JPanel(cards);
        container.setOpaque(false);

        // ---- STEP 1: verify current password ----
        JPanel step1Card = new JPanel(new GridBagLayout());
        step1Card.setBackground(CARD_BG);
        step1Card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;

        JLabel step1Title = new JLabel("Verify Password");
        step1Title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        step1Title.setForeground(TEXT_MAIN);
        step1Card.add(step1Title, g);

        g.gridy = 1;
        JLabel step1Hint = new JLabel("Enter your current password:");
        step1Hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        step1Hint.setForeground(TEXT_MUTED);
        step1Card.add(step1Hint, g);

        JPasswordField currentPass = new JPasswordField(20);
        styleDialogPasswordField(currentPass);
        g.gridy = 2;
        step1Card.add(currentPass, g);

        JButton verifyBtn = primaryDialogBtn("Verify");
        JButton cancelBtn1 = ghostDialogBtn("Cancel");
        JPanel step1Buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        step1Buttons.setOpaque(false);
        step1Buttons.add(cancelBtn1);
        step1Buttons.add(verifyBtn);
        g.gridy = 3;
        step1Card.add(step1Buttons, g);

        // ---- STEP 2: enter new password ----
        JPanel step2Card = new JPanel(new GridBagLayout());
        step2Card.setBackground(CARD_BG);
        step2Card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));

        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(6, 6, 6, 6);
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.gridx = 0;
        g2.gridy = 0;
        g2.gridwidth = 2;

        JLabel step2Title = new JLabel("New Password");
        step2Title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        step2Title.setForeground(TEXT_MAIN);
        step2Card.add(step2Title, g2);

        g2.gridy = 1;
        JLabel newHint = new JLabel("New password:");
        newHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        newHint.setForeground(TEXT_MUTED);
        step2Card.add(newHint, g2);

        JPasswordField newPass = new JPasswordField(20);
        styleDialogPasswordField(newPass);
        g2.gridy = 2;
        step2Card.add(newPass, g2);

        g2.gridy = 3;
        JLabel confirmHint = new JLabel("Confirm new password:");
        confirmHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        confirmHint.setForeground(TEXT_MUTED);
        step2Card.add(confirmHint, g2);

        JPasswordField confirmPass = new JPasswordField(20);
        styleDialogPasswordField(confirmPass);
        g2.gridy = 4;
        step2Card.add(confirmPass, g2);

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setOpaque(false);
        showPassword.setForeground(TEXT_MUTED);
        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : '•';
            newPass.setEchoChar(echo);
            confirmPass.setEchoChar(echo);
        });
        g2.gridy = 5;
        step2Card.add(showPassword, g2);

        JButton saveBtn = primaryDialogBtn("Save");
        JButton cancelBtn2 = ghostDialogBtn("Cancel");
        JPanel step2Buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        step2Buttons.setOpaque(false);
        step2Buttons.add(cancelBtn2);
        step2Buttons.add(saveBtn);
        g2.gridy = 6;
        step2Card.add(step2Buttons, g2);

        verifyBtn.addActionListener(e -> {
            String entered = new String(currentPass.getPassword());
            if (entered.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Password should not be blank!",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                currentPass.requestFocus();
                return;
            }

            String stored = currentUser.userPassword;
            if (stored == null) {
                JOptionPane.showMessageDialog(dialog,
                        "Could not find your account in users.txt.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String enteredHash = org.apache.commons.codec.digest.DigestUtils.md5Hex(entered);
            if (!stored.equals(enteredHash)) {
                JOptionPane.showMessageDialog(dialog,
                        "Incorrect password. Try again.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                currentPass.setText("");
                currentPass.requestFocus();
                return;
            }

            cards.show(container, "STEP2");
            newPass.requestFocus();
        });

        // ---- Save action ----
        saveBtn.addActionListener(e -> {
            String np = new String(newPass.getPassword());
            String cp = new String(confirmPass.getPassword());
            String passwordRegex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$";

            if (!np.matches(passwordRegex)) {
                JOptionPane.showMessageDialog(dialog,
                        "New password must be at least 8 characters and contain\n"
                        + "an uppercase letter, a lowercase letter, and a digit.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                newPass.requestFocus();
                return;
            }
            if (!np.equals(cp)) {
                JOptionPane.showMessageDialog(dialog,
                        "Passwords do not match.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                confirmPass.setText("");
                confirmPass.requestFocus();
                return;
            }

            try {
                boolean ok = updatePasswordInFile(
                        currentUser.getUserID(),
                        org.apache.commons.codec.digest.DigestUtils.md5Hex(np));
                if (ok) {
                    JOptionPane.showMessageDialog(dialog,
                            "Password updated successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Could not find your account in users.txt.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Failed to save password: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn1.addActionListener(e -> dialog.dispose());
        cancelBtn2.addActionListener(e -> dialog.dispose());

        container.add(step1Card, "STEP1");
        container.add(step2Card, "STEP2");
        cards.show(container, "STEP1");

        content.add(container, BorderLayout.CENTER);
        dialog.setContentPane(content);
        dialog.setVisible(true);
        return dialog;
    }

    private boolean updatePasswordInFile(String uid, String newHash) throws java.io.IOException {
        java.nio.file.Path source = java.nio.file.Path.of("data/users.txt");
        java.nio.file.Path temp = java.nio.file.Path.of("data/users.txt.tmp");

        java.util.List<String> lines = java.nio.file.Files.readAllLines(source);
        boolean found = false;

        try (java.io.BufferedWriter w = java.nio.file.Files.newBufferedWriter(temp,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length >= 8 && p[0].trim().equals(uid)) {
                    p[3] = newHash;
                    w.write(String.join("|", p));
                    found = true;
                } else {
                    w.write(line);
                }
                w.newLine();
            }
        }

        if (found) {
            java.nio.file.Files.move(temp, source,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } else {
            java.nio.file.Files.deleteIfExists(temp);
        }
        return found;
    }

    private JButton primaryDialogBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(ACCENT);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return b;
    }

    private JButton ghostDialogBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(TEXT_MAIN);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
    }

    private void styleDialogPasswordField(JPasswordField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(TEXT_MAIN);
        f.setBackground(new Color(248, 250, 252));
        f.setEchoChar('•');
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    // Navigate back to the correct role's home card
    private void showRoleHome() {
    if (currentUser instanceof Manager) {
        showPanel("Manager");
    } else if (currentUser instanceof AttendanceOfficer) {
        showPanel("AttendanceOfficer");
    } else if (currentUser instanceof InventoryEquipmentManagement) {
        showPanel("Facility Officer");
    } else if (currentUser instanceof Instructor) {
        showPanel("Instructor");
    } else if (currentUser instanceof Administrator) {
        showPanel("AdminHome");
    } else if (currentUser instanceof Student) {
        dispose();
        if (studentHome != null) {
            studentHome.setVisible(true);
        }
    }
}

    // ===================== MANAGER DASHBOARD =====================
    private JPanel managerPanel(Manager m) {
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Manager Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel("Welcome, " + m.getUserName());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setOpaque(false);

        JButton profileBtn = new JButton("Profile");
        JButton loadManagerBtn = new JButton("Manage Managers");
        JButton loadAdminBtn = new JButton("Manage Administrators");
        JButton loadStaffBtn = new JButton("Manage Staff");
        JButton loadInstructorBtn = new JButton("View Comments");
        JButton loadRevenueBtn = new JButton("View Revenue");

        profileBtn.addActionListener(e -> showPanel("Profile"));
        loadManagerBtn.addActionListener(e -> showPanel("ViewManager"));
        loadAdminBtn.addActionListener(e -> showPanel("ViewAdmin"));
        loadStaffBtn.addActionListener(e -> showPanel("ViewStaff"));
        loadInstructorBtn.addActionListener(e -> showPanel("ViewInstructor"));
        loadRevenueBtn.addActionListener(e -> showPanel("ViewRevenue"));

        styleCardButton(profileBtn);
        styleCardButton(loadManagerBtn);
        styleCardButton(loadAdminBtn);
        styleCardButton(loadStaffBtn);
        styleCardButton(loadInstructorBtn);
        styleCardButton(loadRevenueBtn);

        grid.add(profileBtn);
        grid.add(loadManagerBtn);
        grid.add(loadAdminBtn);
        grid.add(loadStaffBtn);
        grid.add(loadInstructorBtn);
        grid.add(loadRevenueBtn);

        JButton logout = logoutBtn();
        styleLogoutButton(logout);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(logout);

        outer.add(header, BorderLayout.NORTH);
        outer.add(grid, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        return outer;
    }

    // ===================== CARD BUTTON =====================
    private void styleCardButton(JButton btn) {
        btn.setLayout(new BorderLayout());
        btn.setBackground(CARD_BG);
        btn.setForeground(TEXT_MAIN);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel label = new JLabel(btn.getText(), SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(TEXT_MAIN);

        btn.removeAll();
        btn.add(label, BorderLayout.CENTER);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(248, 250, 252));
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 1, true),
                        BorderFactory.createEmptyBorder(30, 20, 30, 20)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(CARD_BG);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        BorderFactory.createEmptyBorder(30, 20, 30, 20)));
            }
        });
    }

    private void styleLogoutButton(JButton btn) {
        btn.setBackground(new Color(220, 53, 69));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        btn.setOpaque(true);
    }

    // ===================== EDIT PANELS =====================
    public void showEditManagerPanel(String uid) {
        Manager manager = (Manager) currentUser;
        JPanel editManagerPanel = manager.editManagerPanel(this, uid);
        container.add(editManagerPanel, "EditManagerPanel");
        cardMap.put("EditManagerPanel", editManagerPanel);
        cards.show(container, "EditManagerPanel");
    }

    public void showEditAdminPanel(String uid) {
        Manager manager = (Manager) currentUser;
        JPanel editAdminPanel = manager.editAdminPanel(this, uid);
        container.add(editAdminPanel, "EditAdminPanel");
        cardMap.put("EditAdminPanel", editAdminPanel);
        cards.show(container, "EditAdminPanel");
    }

    public void showInstructorDetailPanel(String instructorUID) {
        Manager manager = (Manager) currentUser;
        JPanel detail = manager.instructorDetailPanel(this, instructorUID);
        cardMap.put("InstructorDetail", detail);
        container.add(detail, "InstructorDetail");
        cards.show(container, "InstructorDetail");
    }

    // ===================== ATTENDANCE OFFICER =====================
    private JPanel attendance_officerPanel(AttendanceOfficer o) {
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Attendance Officer Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel("Welcome, " + o.getUserName());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setOpaque(false);

        JButton profileBtn = new JButton("Profile");
        JButton viewBtn = new JButton("View Attendance Records");
        JButton classReportBtn = new JButton("Generate Class Report");
        JButton studentReportBtn = new JButton("Generate Student Report");

        profileBtn.addActionListener(e -> showPanel("Profile"));
        viewBtn.addActionListener(e -> showViewClass());
        classReportBtn.addActionListener(e -> showReport());
        studentReportBtn.addActionListener(e -> showStudentReport());

        styleCardButton(profileBtn);
        styleCardButton(viewBtn);
        styleCardButton(classReportBtn);
        styleCardButton(studentReportBtn);

        grid.add(profileBtn);
        grid.add(viewBtn);
        grid.add(classReportBtn);
        grid.add(studentReportBtn);

        JButton logout = logoutBtn();
        styleLogoutButton(logout);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(logout);

        outer.add(header, BorderLayout.NORTH);
        outer.add(grid, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        return outer;
    }

    public void showViewClass() {
        AttendanceOfficer officer = (AttendanceOfficer) currentUser;
        refresh("viewClass", () -> officer.viewClassPanel(this));
    }

    public void showAttendanceList(String classID) {
        AttendanceOfficer officer = (AttendanceOfficer) currentUser;
        refresh("AttendanceList", () -> officer.viewAttendanceListPanel(this, classID));
    }

    public void showMarkAttendance(String attendanceID) {
        AttendanceOfficer officer = (AttendanceOfficer) currentUser;
        refresh("MarkAttendance", () -> officer.markAttendance(this, attendanceID));
    }

    public void showStudentReport() {
        AttendanceOfficer officer = (AttendanceOfficer) currentUser;
        refresh("GenerateStudentReport", () -> officer.generateStudentReportPanel(this));
    }

    public void showReport() {
        AttendanceOfficer officer = (AttendanceOfficer) currentUser;
        refresh("GenerateReport", () -> officer.generateReportPanel(this));
    }

    // ===================== FACILITY OFFICER =====================
    private JPanel facility_OfficerPanel(InventoryEquipmentManagement f) {
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Facility Officer Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel("Welcome, " + f.getUserName());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setOpaque(false);

        JButton profileBtn = new JButton("Profile");
        JButton inventoryBtn = new JButton("View Equipment Inventory");
        JButton problemBtn = new JButton("Facility Problem Management");
        JButton stockReportBtn = new JButton("Equipment Stock Report");

        profileBtn.addActionListener(e -> showPanel("Profile"));
        inventoryBtn.addActionListener(e
                -> refresh("View Equipment Inventory", () -> f.createFacilityOfficerPanel(this)));
        problemBtn.addActionListener(e
                -> refresh("Facility Problem Management", () -> new FacilityProblemManagement(this)));
        stockReportBtn.addActionListener(e
                -> refresh("Equipment Stock Report", () -> new EquipmentInventoryStockReport(this)));

        styleCardButton(profileBtn);
        styleCardButton(inventoryBtn);
        styleCardButton(problemBtn);
        styleCardButton(stockReportBtn);

        grid.add(profileBtn);
        grid.add(inventoryBtn);
        grid.add(problemBtn);
        grid.add(stockReportBtn);

        JButton logout = logoutBtn();
        styleLogoutButton(logout);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(logout);

        outer.add(header, BorderLayout.NORTH);
        outer.add(grid, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        return outer;
    }

    // ===================== INSTRUCTOR =====================
    private JPanel instructorPanel(Instructor i) {
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Instructor Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_MAIN);

        JLabel subtitle = new JLabel("Welcome, " + i.getUserName());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setOpaque(false);

        JButton profileBtn = new JButton("Profile");
        JButton scheduleBtn = new JButton("Manage Schedule");
        JButton facilityBtn = new JButton("Manage Facility Problems");
        JButton ratingBtn = new JButton("View Ratings");

        profileBtn.addActionListener(e -> showPanel("Profile"));
        scheduleBtn.addActionListener(e -> refresh("Schedule", () -> i.createSchedulePanel(this)));
        facilityBtn.addActionListener(e -> refresh("Facility Problems", () -> i.createFacilityProblemPanel(this)));
        ratingBtn.addActionListener(e -> refresh("Ratings", () -> i.createRatingPanel(this)));

        styleCardButton(profileBtn);
        styleCardButton(scheduleBtn);
        styleCardButton(facilityBtn);
        styleCardButton(ratingBtn);

        grid.add(profileBtn);
        grid.add(scheduleBtn);
        grid.add(facilityBtn);
        grid.add(ratingBtn);

        JButton logout = logoutBtn();
        styleLogoutButton(logout);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(logout);

        outer.add(header, BorderLayout.NORTH);
        outer.add(grid, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        return outer;
    }

    // ===================== LOGOUT =====================
    private JButton logoutBtn() {
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            this.currentUser = null;
            dispose();
            login();
        });
        return logoutBtn;
    }

    // ===================== NAVIGATION =====================
    public void showPanel(String name) {
        cards.show(container, name);
    }

    public void back() {
        if (!history.isEmpty()) {
            String previous = history.pop();
            showPanel(previous);
        }
    }

    public void refresh(String name, Supplier<JPanel> builder) {
        JPanel old = cardMap.get(name);
        if (old != null) {
            container.remove(old);
        }
        JPanel fresh = builder.get();
        cardMap.put(name, fresh);
        container.add(fresh, name);
        cards.show(container, name);
        container.revalidate();
        container.repaint();
    }
}
