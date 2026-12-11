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

    public MainFrame(User currentUser) {
        super("System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLocationRelativeTo(null);
        add(container);

        this.currentUser = currentUser;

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
        }
    }

    // ===================== PROFILE PANEL =====================
    private JPanel profilePanel(User user) {
        JPanel outer = new JPanel(new BorderLayout(0, 20));
        outer.setBackground(BG_PAGE);
        outer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Header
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

        // Card with fields
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        String uid = user.getUserID();
        String name = user.getUserName();
        String role = user.getClass().getSimpleName();

        addProfileRow(card, g, 0, "User ID", uid);
        addProfileRow(card, g, 1, "Name", name);
        addProfileRow(card, g, 2, "Role", role);

        // Buttons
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
