package com.mycompany.group28assignment;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class mainStudent extends javax.swing.JFrame {

    // ===================== MODERN UI CONSTANTS (same as MainFrame) =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT = new Color(37, 99, 235);

    private Student currentStudent;
    private JLabel subtitleLabel;

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(mainStudent.class.getName());

    public mainStudent(Student student) {
        initComponents();
        this.currentStudent = student;
        Namelabel.setText("Student Dashboard");
        if (subtitleLabel != null && student != null) {
            subtitleLabel.setText("Welcome, " + student.getUserName());
        }
        setSize(1280, 860);
        setLocationRelativeTo(null);
    }

    // ===================== UI HELPERS (same as MainFrame) =====================
    private void styleCardButton(JButton btn) {
        btn.setLayout(new BorderLayout());
        btn.setBackground(CARD_BG);
        btn.setForeground(TEXT_MAIN);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(38, 24, 38, 24)));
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
                        BorderFactory.createEmptyBorder(38, 24, 38, 24)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(CARD_BG);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        BorderFactory.createEmptyBorder(38, 24, 38, 24)));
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

    // ===================== UI (same structure & styling as MainFrame) =====================
    private void initComponents() {

        Namelabel = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        btnProfile = new javax.swing.JButton("Profile");
        btnrateinstructor = new javax.swing.JButton("Rate Instructor");
        btnbookclasses = new javax.swing.JButton("Book Classes");
        btnmybooking = new javax.swing.JButton("My Bookings");
        btnTopUpEwallet = new javax.swing.JButton("Top Up E-Wallet");
        btnLogout = new javax.swing.JButton("Log out");
        

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Student Dashboard");

        btnrateinstructor.addActionListener(this::btnrateinstructorActionPerformed);
        btnbookclasses.addActionListener(this::btnbookclassesActionPerformed);
        btnmybooking.addActionListener(this::btnmybookingActionPerformed);
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        btnTopUpEwallet.addActionListener(this::btnTopUpEwalletActionPerformed);
        btnProfile.addActionListener(this::btnProfileActionPerformed);
        
        // ---- Header ----
        Namelabel.setText("Student Dashboard");
        Namelabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        Namelabel.setForeground(TEXT_MAIN);
        Namelabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subtitleLabel = new JLabel("Welcome");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(Namelabel);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitleLabel);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        header.add(titleBlock, BorderLayout.WEST);

        // ---- Card Grid ----
        jPanel1.setLayout(new GridLayout(0, 3, 20, 20));
        jPanel1.setOpaque(false);
        
        styleCardButton(btnProfile);
        styleCardButton(btnbookclasses);
        styleCardButton(btnmybooking);
        styleCardButton(btnrateinstructor);
        styleCardButton(btnTopUpEwallet);
        
        jPanel1.add(btnProfile);
        jPanel1.add(btnbookclasses);
        jPanel1.add(btnmybooking);
        jPanel1.add(btnrateinstructor);
        jPanel1.add(btnTopUpEwallet);

        // ---- Logout ----
        styleLogoutButton(btnLogout);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottom.add(btnLogout);

        // ---- Outer Container ----
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        outer.add(header, BorderLayout.NORTH);
        outer.add(jPanel1, BorderLayout.CENTER);
        outer.add(bottom, BorderLayout.SOUTH);

        setContentPane(outer);
        pack();
        setMinimumSize(new Dimension(1100, 720));
        setSize(1280, 860);
        setLocationRelativeTo(null);
    }

    // ===================== FUNCTIONS (unchanged) =====================
    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {
        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?", "Log Out",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            Group28Assignment.login();
        }
    }

    private void btnmybookingActionPerformed(java.awt.event.ActionEvent evt) {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Student information is missing.");
            return;
        }
        MyBookings page = new MyBookings(currentStudent.getStudentID(), this);
        page.setLocationRelativeTo(null);
        page.setVisible(true);
        this.setVisible(false);
    }

    private void btnbookclassesActionPerformed(java.awt.event.ActionEvent evt) {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Student information is missing.");
            return;
        }
        BookClasses page = new BookClasses(currentStudent.getStudentID(), this);
        page.setLocationRelativeTo(null);
        page.setVisible(true);
        this.setVisible(false);
    }

    private void btnrateinstructorActionPerformed(java.awt.event.ActionEvent evt) {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Student information is missing.");
            return;
        }
        InstructorRating page = new InstructorRating(this, currentStudent.getStudentID());
        page.setLocationRelativeTo(null);
        page.setVisible(true);
        this.setVisible(false);   // Back or X on the rating page shows it again
    }
private void btnProfileActionPerformed(java.awt.event.ActionEvent evt) {
    if (currentStudent == null) {
        JOptionPane.showMessageDialog(this, "Student information is missing.");
        return;
    }

    JFrame profileFrame = new JFrame("Profile");
    profileFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

    // ---- Header ----
    JLabel title = new JLabel("Profile");
    title.setFont(new Font("Segoe UI", Font.BOLD, 26));
    title.setForeground(TEXT_MAIN);
    title.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel subtitle = new JLabel("Your account details");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitle.setForeground(TEXT_MUTED);
    subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

    JPanel titleBlock = new JPanel();
    titleBlock.setOpaque(false);
    titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
    titleBlock.add(title);
    titleBlock.add(Box.createVerticalStrut(4));
    titleBlock.add(subtitle);

    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);
    header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
    header.add(titleBlock, BorderLayout.WEST);

    // ---- Card ----
    JPanel card = new JPanel(new GridBagLayout());
    card.setBackground(CARD_BG);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)));

    GridBagConstraints g = new GridBagConstraints();
    g.insets = new Insets(6, 6, 6, 6);
    g.fill = GridBagConstraints.HORIZONTAL;
    g.anchor = GridBagConstraints.WEST;

    addProfileRow(card, g, 0, "User ID", currentStudent.getStudentID());
    addProfileRow(card, g, 1, "Name", currentStudent.getUserName());
    addProfileRow(card, g, 2, "Role", "Student");

    // ---- Buttons ----
    Runnable goBack = () -> {
        profileFrame.dispose();
        this.setVisible(true);
    };

    JButton backBtn = new JButton("← Back");
    backBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    backBtn.setForeground(TEXT_MAIN);
    backBtn.setBackground(Color.WHITE);
    backBtn.setFocusPainted(false);
    backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    backBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));
    backBtn.addActionListener(e -> goBack.run());

    JButton logout = new JButton("Logout");
    styleLogoutButton(logout);
    logout.addActionListener(e -> {
        int answer = JOptionPane.showConfirmDialog(profileFrame,
                "Are you sure you want to log out?", "Log Out",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            profileFrame.dispose();
            dispose();
            Group28Assignment.login();
        }
    });

    JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    bottom.setOpaque(false);
    bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
    bottom.add(backBtn);
    bottom.add(logout);

    // ---- Outer ----
    JPanel outer = new JPanel(new BorderLayout(0, 20));
    outer.setBackground(BG_PAGE);
    outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
    outer.add(header, BorderLayout.NORTH);
    outer.add(card, BorderLayout.CENTER);
    outer.add(bottom, BorderLayout.SOUTH);

    profileFrame.addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosing(WindowEvent e) {
            goBack.run();   // X also returns to dashboard
        }
    });

    profileFrame.setContentPane(outer);
    profileFrame.setSize(1000, 800);
    profileFrame.setLocationRelativeTo(null);
    profileFrame.setVisible(true);
    this.setVisible(false);
}

private void addProfileRow(JPanel parent, GridBagConstraints g,
        int row, String label, String value) {
    g.gridx = 0;
    g.gridy = row;
    g.weightx = 0;
    JLabel l = new JLabel(label + ":");
    l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    l.setForeground(TEXT_MUTED);
    parent.add(l, g);

    g.gridx = 1;
    g.weightx = 1;
    JLabel v = new JLabel(value);
    v.setFont(new Font("Segoe UI", Font.BOLD, 14));
    v.setForeground(TEXT_MAIN);
    parent.add(v, g);
}
    private void btnTopUpEwalletActionPerformed(java.awt.event.ActionEvent evt) {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Student information is missing.");
            return;
        }
        Topupframe page = new Topupframe(currentStudent.getStudentID());
        page.setLocationRelativeTo(null);
        page.setVisible(true);
    }

    private javax.swing.JLabel Namelabel;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnTopUpEwallet;
    private javax.swing.JButton btnbookclasses;
    private javax.swing.JButton btnmybooking;
    private javax.swing.JButton btnrateinstructor;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton btnProfile;
}