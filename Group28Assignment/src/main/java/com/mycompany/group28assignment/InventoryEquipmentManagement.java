package com.mycompany.group28assignment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.AbstractBorder;
import javax.swing.table.JTableHeader;

public class InventoryEquipmentManagement extends User{
    
    private MainFrame mainFrame;
    private String currentUserID;
    
    public InventoryEquipmentManagement(String userID) {
    super(userID);
    this.currentUserID = userID;

    try {
        List<String> lines = Files.readAllLines(Path.of("data/users.txt"));

        for (String line : lines) {
            String[] parts = line.split("\\|", -1);

            if (parts.length >= 7 && userID.equals(parts[0])) {
                this.userName = parts[1];
                this.userEmail = parts[2];
                this.userRole = parts[5];
                this.userPhoneNum = parts[4];
                this.createdBy = parts[6];
                break;
            }
        }

    } catch (Exception ex) {
        ex.printStackTrace();
    }
}

    private final Path dataDir = Paths.get("data");
    private final Path dataFile =
            dataDir.resolve("equipment.txt").toAbsolutePath();

    private final Path nextIdFile =
            dataDir.resolve("equipment_next_id.txt").toAbsolutePath();
    
    private final Path problemFile =
        dataDir.resolve("facility_problems.txt");

    private final List<Equipment> equipmentList = new ArrayList<>();

    private Equipment selectedEquipment;

    private JTextField txtId;
    private JComboBox<String> cmbName;
    private JComboBox<String> cmbCategory;
    private JTextArea txtDescription;
    private JComboBox<String> cmbStatus;
    private JComboBox<String> cmbLocation;
    private JTextField txtUpdatedDate;
    private JTextField txtAddedBy;
    private JTextField txtSearch;

    private String selectedCategoryFilter = "All";
    private String selectedStatusFilter = "All";
    private String selectedLocationFilter = "All";

    private JTable equipmentTable;
    private DefaultTableModel tableModel;
    private JLabel lblMessage;
    private JDialog addDialog;
    private JSpinner spnNumberOfItems;
    private JLabel lblNumberOfItems;

    private final String[] clothesEquipment = {
        "Martial Arts Uniform (Gi)",
        "Belt",
        "Training T-Shirt",
        "Training Shorts",
        "Rash Guard"
    };

    private final String[] protectionEquipment = {
        "Boxing Gloves",
        "Protective Mask",
        "Hand Wraps",
        "Head Guard",
        "Mouth Guard",
        "Shin Guards",
        "Chest Protector",
        "Groin Guard"
    };

    private final String[] trainingEquipment = {
        "Punching Bag",
        "Focus Mitts",
        "Kick Shield",
        "Speed Bag",
        "Jump Rope",
        "Agility Ladder",
        "Nunchaku",
        "Training Staff"
    };

    // ===================== MODERN UI CONSTANTS =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Color SOFT_RED = new Color(254, 226, 226);
    private static final Color SOFT_GREEN = new Color(220, 252, 231);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    
    private static class Equipment {

        String id;
        String name;
        String category;
        String description;
        int quantity;
        String status;
        String location;
        String updatedDate;
        String addedBy;

        Equipment(String id, String name, String category,
                  String description, int quantity, String status,
                  String location, String updatedDate, String addedBy) {

            this.id = id;
            this.name = name;
            this.category = category;
            this.description = description;
            this.quantity = 1;
            this.status = status;
            this.location = location;
            this.updatedDate = updatedDate;
            this.addedBy = addedBy;
        }
    }

    // ===================== UI HELPERS =====================
    private JPanel card() {
        return card(new BorderLayout());
    }

    private JPanel card(LayoutManager lm) {
        JPanel c = new JPanel(lm);
        c.setBackground(CARD_BG);
        c.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 12, 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        return c;
    }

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
        f.setBackground(FIELD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    private void styleTextArea(JTextArea a) {
        a.setFont(FONT_BODY);
        a.setForeground(TEXT_MAIN);
        a.setBackground(FIELD_BG);
        a.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    private void styleSpinner(JSpinner s) {
        s.setFont(FONT_BODY);
        s.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) s.getEditor();
        editor.getTextField().setFont(FONT_BODY);
        editor.getTextField().setForeground(TEXT_MAIN);
        editor.getTextField().setBackground(FIELD_BG);
    }

    private void styleCombo(JComboBox<?> c) {
        c.setFont(FONT_BODY);
        c.setBackground(Color.WHITE);
        c.setForeground(TEXT_MAIN);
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
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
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
        h.setBackground(FIELD_BG);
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

    // ===================== ROUNDED BORDER =====================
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2,
                    w - thickness, h - thickness, radius, radius);
            g2.dispose();
        }
    }

    // ===================== TABLE RENDERER =====================
    private class EquipmentRowRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                    row, column);

            setFont(FONT_BODY);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));

            int modelRow = table.convertRowIndexToModel(row);
            Object statusObj = table.getModel().getValueAt(modelRow, 5);
            String status = statusObj == null ? "" : statusObj.toString().trim();

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else if (status.equalsIgnoreCase("Available")) {
                setBackground(SOFT_GREEN);
                setForeground(new Color(22, 101, 52));
            } else if (status.equalsIgnoreCase("Unavailable")) {
                setBackground(SOFT_RED);
                setForeground(new Color(153, 27, 27));
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            return this;
        }
    }
    
    public JPanel createFacilityOfficerPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        loadFromFile();

        initializeGUI();

        saveToFile();

        displayAllRecords();

        return mainPanel;
    }

    public void refreshEquipmentRecords() {

        loadFromFile();

        if (tableModel != null) {
            applyFilters();
        }
    }

    private JPanel mainPanel;

    private void initializeGUI() {

        mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(BG_PAGE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        txtId = new JTextField(15);
        txtId.setEditable(false);
        styleField(txtId);

        String[] categories = {"Clothes", "Protection", "Training"};
        cmbCategory = new JComboBox<>(categories);
        styleCombo(cmbCategory);

        cmbName = new JComboBox<>();
        styleCombo(cmbName);
        cmbCategory.addActionListener(e -> updateEquipmentNames());
        updateEquipmentNames();

        txtDescription = new JTextArea(3, 15);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        styleTextArea(txtDescription);

        String[] statuses = {"Available", "Unavailable"};
        cmbStatus = new JComboBox<>(statuses);
        styleCombo(cmbStatus);

        spnNumberOfItems = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        styleSpinner(spnNumberOfItems);

        lblNumberOfItems = formLabel("Number of Items");

        cmbLocation = createLocationComboBox();
        styleCombo(cmbLocation);

        txtUpdatedDate = new JTextField(15);
        txtUpdatedDate.setEditable(false);
        styleField(txtUpdatedDate);

        txtAddedBy = new JTextField();
        txtAddedBy.setText(userName);
        txtAddedBy.setEditable(false);
        styleField(txtAddedBy);
        
        String[] columns = {
            "Equipment ID", "Equipment Name", "Category", "Description",
            "Quantity", "Status", "Location", "Updated Date", "Added By"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        equipmentTable = new JTable(tableModel);
        styleTable(equipmentTable);
        equipmentTable.setDefaultRenderer(Object.class, new EquipmentRowRenderer());
        equipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        equipmentTable.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        int[] widths = {100, 150, 110, 200, 70, 100, 130, 110, 120};
        for (int i = 0; i < widths.length; i++) {
            equipmentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        equipmentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int viewRow = equipmentTable.rowAtPoint(e.getPoint());
                    if (viewRow < 0) {
                        return;
                    }
                    int modelRow = equipmentTable.convertRowIndexToModel(viewRow);
                    Object idValue = tableModel.getValueAt(modelRow, 0);
                    if (idValue != null) {
                        Equipment item = findEquipmentById(idValue.toString());
                        if (item != null) {
                            selectedEquipment = item;
                            showAddDialog(true);
                        }
                    }
                }
            }
        });

        txtSearch = new JTextField(22);
        styleField(txtSearch);

        JButton btnSearch = primaryBtn("Search");
        JButton btnFilter = ghostBtn("Filter");
        JButton btnReset = ghostBtn("Reset");
        JButton btnBack = ghostBtn("← Back");
        JButton btnRefresh = successBtn("Refresh");
        JButton btnAdd = primaryBtn("+ Add Equipment");

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Search by ID or Name"));
        filters.add(txtSearch);
        filters.add(btnSearch);
        filters.add(btnFilter);
        filters.add(btnReset);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnBack);
        actions.add(btnRefresh);
        actions.add(btnAdd);

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Equipment Inventory",
                "Manage equipment records, locations and availability"),
                BorderLayout.NORTH);
        topBar.add(bar, BorderLayout.SOUTH);

        lblMessage = subtitleLabel("Ready");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        bottom.add(lblMessage, BorderLayout.WEST);

        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(scroll(equipmentTable), BorderLayout.CENTER);
        mainPanel.add(bottom, BorderLayout.SOUTH);

        btnBack.addActionListener(e -> mainFrame.showPanel("Facility Officer"));

        btnRefresh.addActionListener(e -> {
            refreshEquipmentRecords();
            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Equipment Inventory refreshed successfully!",
                    "Refresh Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnAdd.addActionListener(e -> showAddDialog(false));
        btnSearch.addActionListener(e -> searchEquipment());
        btnFilter.addActionListener(e -> showFilterDialog());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            selectedCategoryFilter = "All";
            selectedStatusFilter = "All";
            selectedLocationFilter = "All";
            applyFilters();
            txtSearch.requestFocus();
        });

        txtSearch.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchEquipment();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchEquipment();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchEquipment();
            }
        });
    }

    private void showAddDialog(boolean isUpdate) {

        if (isUpdate) {
            if (selectedEquipment == null) {
                return;
            }

            txtId.setText(selectedEquipment.id);
            cmbCategory.setSelectedItem(selectedEquipment.category);
            updateEquipmentNames();
            if (!containsEquipmentName(selectedEquipment.name)) {
                cmbName.addItem(selectedEquipment.name);
            }
            cmbName.setSelectedItem(selectedEquipment.name);
            txtDescription.setText(selectedEquipment.description);
            cmbStatus.setSelectedItem(selectedEquipment.status);
            cmbLocation.setSelectedItem(selectedEquipment.location);
            txtUpdatedDate.setText(selectedEquipment.updatedDate);
            txtAddedBy.setText(getUsernameById(selectedEquipment.addedBy));

        } else {
            selectedEquipment = null;
            txtId.setText("");
            cmbCategory.setSelectedIndex(0);
            updateEquipmentNames();
            txtDescription.setText("");
            cmbStatus.setSelectedItem("Available");
            cmbLocation.setSelectedIndex(0);
            txtUpdatedDate.setText(LocalDate.now().toString());
            txtAddedBy.setText(userName);
            spnNumberOfItems.setValue(1);
        }

        addDialog = new JDialog(
                mainFrame,
                isUpdate ? "Update Equipment" : "Add Equipment",
                true
        );
        addDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel formPanel = buildFormPanel(!isUpdate);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader(
                isUpdate ? "Update Equipment" : "Add Equipment",
                isUpdate ? "Modify the selected equipment record"
                         : "Register new equipment into the inventory"),
                BorderLayout.NORTH);
        cardBox.add(formPanel, BorderLayout.CENTER);

        JButton btnSave = primaryBtn(isUpdate ? "Update" : "Save");
        JButton btnDelete = dangerBtn("Delete");
        JButton btnCancel = ghostBtn("Cancel");

        JPanel dialogButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        dialogButtons.setOpaque(false);
        if (isUpdate) {
            dialogButtons.add(btnDelete);
        }
        dialogButtons.add(btnCancel);
        dialogButtons.add(btnSave);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(cardBox, BorderLayout.CENTER);
        content.add(dialogButtons, BorderLayout.SOUTH);

        addDialog.setContentPane(content);

        btnSave.addActionListener(e -> {
            if (isUpdate) {
                updateEquipment();
            } else {
                addEquipment();
            }
        });

        btnDelete.addActionListener(e -> {
            if (isUpdate) {
                deleteEquipment();
            }
        });

        btnCancel.addActionListener(e -> addDialog.dispose());

        addDialog.pack();
        addDialog.setMinimumSize(new Dimension(540, 620));
        addDialog.setLocationRelativeTo(mainFrame);
        addDialog.setVisible(true);
    }
    
    private JPanel buildFormPanel(boolean showItemCount) {

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addFormField(form, gbc, row++, "Equipment ID", txtId);
        addFormComboField(form, gbc, row++, "Equipment Name", cmbName);
        addFormComboField(form, gbc, row++, "Category", cmbCategory);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(formLabel("Description"), gbc);

        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setBorder(new RoundedBorder(BORDER_CLR, 8, 1));
        descScroll.getViewport().setBackground(FIELD_BG);
        descScroll.setPreferredSize(new Dimension(280, 80));

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        form.add(descScroll, gbc);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        row++;

        addFormComboField(form, gbc, row++, "Status", cmbStatus);

        if (showItemCount) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            form.add(lblNumberOfItems, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(spnNumberOfItems, gbc);
            row++;
        }

        addFormComboField(form, gbc, row++, "Location", cmbLocation);
        addFormField(form, gbc, row++, "Updated Date", txtUpdatedDate);
        addFormField(form, gbc, row++, "Added By", txtAddedBy);

        return form;
    }

    private void updateEquipmentNames() {

        if (cmbName == null || cmbCategory == null) {
            return;
        }

        cmbName.removeAllItems();

        String category = String.valueOf(cmbCategory.getSelectedItem());
        String[] names;

        switch (category) {
            case "Clothes":
                names = clothesEquipment;
                break;
            case "Protection":
                names = protectionEquipment;
                break;
            case "Training":
                names = trainingEquipment;
                break;
            default:
                names = new String[0];
                break;
        }

        for (String name : names) {
            cmbName.addItem(name);
        }
    }

    private boolean containsEquipmentName(String name) {
        if (name == null) {
            return false;
        }

        for (int i = 0; i < cmbName.getItemCount(); i++) {
            if (name.equalsIgnoreCase(cmbName.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void addFormField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JTextField field) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        panel.add(formLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(field, gbc);
    }

    private void addFormComboField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComboBox<String> comboBox) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        panel.add(formLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(comboBox, gbc);
    }

    private JComboBox<String> createLocationComboBox() {

        String[] locations = new String[45];
        int index = 0;

        for (char section = 'A'; section <= 'E'; section++) {

            for (int row = 1; row <= 3; row++) {

                for (int shelf = 1; shelf <= 3; shelf++) {

                    locations[index] =
                            section + "" + row + "-" + shelf;

                    index++;
                }
            }
        }

        return new JComboBox<>(locations);
    }

    private String generateEquipmentId() {

        int nextId = 1;

        try {

            if (Files.exists(nextIdFile)) {

                String saved = new String(
                        Files.readAllBytes(nextIdFile),
                        StandardCharsets.UTF_8
                ).trim();

                if (!saved.isEmpty()) {
                    nextId = Integer.parseInt(saved);
                }
            }

        } catch (IOException | NumberFormatException ex) {

            nextId = 1;
        }

        for (Equipment item : equipmentList) {

            try {

                String cleanId = item.id.replace("E", "");
                int currentId = Integer.parseInt(cleanId);

                if (currentId >= nextId) {
                    nextId = currentId + 1;
                }

            } catch (NumberFormatException ex) {
            }
        }

        try {

            Files.write(
                    nextIdFile,
                    String.valueOf(nextId + 1)
                            .getBytes(StandardCharsets.UTF_8)
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Unable to save the next equipment ID."
            );
        }

        return String.format("E%03d", nextId);
    }

    private boolean validateInput() {

        if (cmbName.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Please select an equipment name."
            );
            cmbName.requestFocus();
            return false;
        }

        if (txtAddedBy.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    mainFrame,
                    "The logged-in user's name is unavailable."
            );
            return false;
        }

        return true;
    }

    private void addEquipment() {

        if (!validateInput()) {
            return;
        }

        int numberOfItems = 1;

        if (spnNumberOfItems != null) {
            numberOfItems = (Integer) spnNumberOfItems.getValue();
        }

        List<Equipment> newlyAddedItems = new ArrayList<>();

        for (int i = 0; i < numberOfItems; i++) {

            String id = generateEquipmentId();

            Equipment item = new Equipment(
                    id,
                    cmbName.getSelectedItem().toString(),
                    cmbCategory.getSelectedItem().toString(),
                    txtDescription.getText().trim(),
                    1,
                    cmbStatus.getSelectedItem().toString(),
                    cmbLocation.getSelectedItem().toString(),
                    LocalDate.now().toString(),
                    currentUserID
            );

            equipmentList.add(item);
            newlyAddedItems.add(item);
        }

        if (saveToFile()) {

            applyFilters();
            clearForm();

            if (addDialog != null && addDialog.isVisible()) {
                addDialog.dispose();
            }

            selectedEquipment = null;

            lblMessage.setText(
                    numberOfItems + " equipment record(s) added successfully."
            );

            String firstId = newlyAddedItems.get(0).id;
            String lastId = newlyAddedItems.get(newlyAddedItems.size() - 1).id;

            JOptionPane.showMessageDialog(
                    mainFrame,
                    numberOfItems + " equipment record(s) added successfully!\n"
            );

        } else {

            equipmentList.removeAll(newlyAddedItems);
        }
    }

    private void displayAllRecords() {

        selectedEquipment = null;
        tableModel.setRowCount(0);

        for (Equipment item : equipmentList) {
            addTableRow(item);
        }

        lblMessage.setText("");
    }

    private void addTableRow(Equipment item) {

        tableModel.addRow(new Object[]{
            item.id,
            item.name,
            item.category,
            item.description,
            1,
            item.status,
            item.location,
            item.updatedDate,
            getUsernameById(item.addedBy)
        });
    }

    private void searchEquipment() {
        applyFilters();
    }

    private void applyFilters() {

        String keyword = txtSearch.getText().trim().toLowerCase();

        selectedEquipment = null;
        tableModel.setRowCount(0);

        for (Equipment item : equipmentList) {

            boolean matchesSearch =
                    keyword.isEmpty()
                    || item.id.toLowerCase().contains(keyword)
                    || item.name.toLowerCase().contains(keyword);

            boolean matchesCategory =
                    selectedCategoryFilter.equals("All")
                    || item.category.equalsIgnoreCase(selectedCategoryFilter);

            boolean matchesStatus =
                    selectedStatusFilter.equals("All")
                    || item.status.equalsIgnoreCase(selectedStatusFilter);

            boolean matchesLocation =
                    selectedLocationFilter.equals("All")
                    || item.location.equalsIgnoreCase(selectedLocationFilter);

            if (matchesSearch && matchesCategory
                    && matchesStatus && matchesLocation) {
                addTableRow(item);
            }
        }

        lblMessage.setText(
                "Matching records: " + tableModel.getRowCount()
        );
    }

    private void showFilterDialog() {

        JDialog filterDialog = new JDialog(mainFrame, "Filter Equipment", true);
        filterDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel filterPanel = new JPanel(new GridLayout(3, 2, 12, 12));
        filterPanel.setBackground(CARD_BG);

        String[] categoryOptions = {"All", "Clothes", "Protection", "Training"};
        JComboBox<String> filterCategory = new JComboBox<>(categoryOptions);
        styleCombo(filterCategory);
        filterCategory.setSelectedItem(selectedCategoryFilter);

        String[] statusOptions = {"All", "Available", "Unavailable"};
        JComboBox<String> filterStatus = new JComboBox<>(statusOptions);
        styleCombo(filterStatus);
        filterStatus.setSelectedItem(selectedStatusFilter);

        JComboBox<String> filterLocation = new JComboBox<>();
        styleCombo(filterLocation);
        filterLocation.addItem("All");
        for (int i = 0; i < cmbLocation.getItemCount(); i++) {
            filterLocation.addItem(cmbLocation.getItemAt(i));
        }
        filterLocation.setSelectedItem(selectedLocationFilter);

        filterPanel.add(formLabel("Category"));
        filterPanel.add(filterCategory);
        filterPanel.add(formLabel("Status"));
        filterPanel.add(filterStatus);
        filterPanel.add(formLabel("Location"));
        filterPanel.add(filterLocation);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader("Filter Equipment",
                "Narrow down the equipment list"), BorderLayout.NORTH);
        cardBox.add(filterPanel, BorderLayout.CENTER);

        JButton btnApply = primaryBtn("Apply");
        JButton btnReset = ghostBtn("Reset");
        JButton btnCancel = ghostBtn("Cancel");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnReset);
        buttons.add(btnApply);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(cardBox, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        filterDialog.setContentPane(content);

        btnApply.addActionListener(e -> {
            selectedCategoryFilter = filterCategory.getSelectedItem().toString();
            selectedStatusFilter = filterStatus.getSelectedItem().toString();
            selectedLocationFilter = filterLocation.getSelectedItem().toString();
            applyFilters();
            filterDialog.dispose();
        });

        btnReset.addActionListener(e -> {
            selectedCategoryFilter = "All";
            selectedStatusFilter = "All";
            selectedLocationFilter = "All";
            applyFilters();
            filterDialog.dispose();
        });

        btnCancel.addActionListener(e -> filterDialog.dispose());

        filterDialog.pack();
        filterDialog.setMinimumSize(new Dimension(420, 300));
        filterDialog.setLocationRelativeTo(mainFrame);
        filterDialog.setVisible(true);
    }

    private void syncFacilityProblemStatus(
            String equipmentId,
            String equipmentStatus) throws IOException {

        if (!Files.exists(problemFile)) {
            throw new IOException(
                    "Facility Problem file not found:\n"
                    + problemFile.toAbsolutePath()
            );
        }

        List<String> lines = Files.readAllLines(
                problemFile,
                StandardCharsets.UTF_8
        );

        String problemStatus;

        if ("Unavailable".equalsIgnoreCase(equipmentStatus.trim())) {
            problemStatus = "In Progress";
        } else if ("Available".equalsIgnoreCase(equipmentStatus.trim())) {
            problemStatus = "Resolved";
        } else {
            throw new IOException(
                    "Unknown Equipment Status: " + equipmentStatus
            );
        }

        int updatedCount = 0;

        for (int i = 0; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] data = line.split("\\s*\\|\\s*", -1);

            if (data.length < 8) {
                continue;
            }

            String problemEquipmentId = data[1].trim();

            if (problemEquipmentId.equalsIgnoreCase(
                    equipmentId.trim())) {

                data[6] = problemStatus;
                data[5] = LocalDate.now().toString();

                lines.set(i, String.join(" | ", data));

                updatedCount++;
            }
        }

        if (updatedCount == 0) {
            throw new IOException(
                    "No Facility Problem found for Equipment ID: "
                    + equipmentId
                    + "\nPlease check the Equipment ID in both files."
            );
        }

        Files.write(
                problemFile,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );

        System.out.println(
                "Facility Problem synchronization successful."
        );

        System.out.println("Equipment ID: " + equipmentId);
        System.out.println("New Problem Status: " + problemStatus);
        System.out.println("Updated Records: " + updatedCount);
        System.out.println("File: " + problemFile.toAbsolutePath());
    }
    
    private void updateEquipment() {

        if (selectedEquipment == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please select an equipment record.");
            return;
        }

        if (!validateInput()) {
            return;
        }

        Equipment backup = copyEquipment(selectedEquipment);

        selectedEquipment.name = cmbName.getSelectedItem().toString();
        selectedEquipment.category = cmbCategory.getSelectedItem().toString();
        selectedEquipment.description = txtDescription.getText().trim();
        selectedEquipment.quantity = 1;
        selectedEquipment.status = cmbStatus.getSelectedItem().toString();
        selectedEquipment.location = cmbLocation.getSelectedItem().toString();
        selectedEquipment.updatedDate = LocalDate.now().toString();

        if (saveToFile()) {

            try {
                syncFacilityProblemStatus(
                        selectedEquipment.id,
                        selectedEquipment.status
                );
            } catch (IOException ex) {
                ex.printStackTrace();
            }

            applyFilters();

            if (addDialog != null && addDialog.isVisible()) {
                addDialog.dispose();
            }
            selectedEquipment = null;
            lblMessage.setText("Equipment updated successfully.");
            JOptionPane.showMessageDialog(mainFrame, "Equipment updated successfully!");
        } else {
            selectedEquipment.name = backup.name;
            selectedEquipment.category = backup.category;
            selectedEquipment.description = backup.description;
            selectedEquipment.quantity = 1;
            selectedEquipment.status = backup.status;
            selectedEquipment.location = backup.location;
            selectedEquipment.updatedDate = backup.updatedDate;
            selectedEquipment.addedBy = backup.addedBy;
        }
    }

    private void deleteEquipment() {

        if (selectedEquipment == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please select an equipment record to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                addDialog,
                "Delete this equipment?\nID: " + selectedEquipment.id
                        + "\nName: " + selectedEquipment.name,
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        Equipment itemToDelete = selectedEquipment;
        int oldIndex = equipmentList.indexOf(itemToDelete);
        equipmentList.remove(itemToDelete);

        if (saveToFile()) {
            applyFilters();

            if (addDialog != null && addDialog.isVisible()) {
                addDialog.dispose();
            }
            selectedEquipment = null;
            lblMessage.setText("Equipment deleted successfully.");
            JOptionPane.showMessageDialog(mainFrame, "Equipment deleted successfully!");
        } else {
            if (oldIndex >= 0 && oldIndex <= equipmentList.size()) {
                equipmentList.add(oldIndex, itemToDelete);
            } else {
                equipmentList.add(itemToDelete);
            }
            displayAllRecords();
        }
    }

    private Equipment findEquipmentById(String id) {

        for (Equipment item : equipmentList) {

            if (item.id.equals(id)) {
                return item;
            }
        }

        return null;
    }

    private Equipment copyEquipment(Equipment item) {

        return new Equipment(
                item.id,
                item.name,
                item.category,
                item.description,
                1,
                item.status,
                item.location,
                item.updatedDate,
                item.addedBy
        );
    }

    private void clearForm() {

        equipmentTable.clearSelection();
        selectedEquipment = null;

        txtId.setText("");
        cmbCategory.setSelectedIndex(0);
        updateEquipmentNames();
        txtDescription.setText("");
        cmbStatus.setSelectedItem("Available");
        cmbLocation.setSelectedIndex(0);
        txtUpdatedDate.setText(LocalDate.now().toString());
        txtAddedBy.setText(userName);
    }

    private String getUsernameById(String id) {

        if (id == null || id.trim().isEmpty()) {
            return "";
        }

        try {
            List<String> lines = Files.readAllLines(
                    Path.of("data/users.txt"),
                    StandardCharsets.UTF_8
            );

            for (String line : lines) {
                String[] parts = line.split("\\|", -1);

                if (parts.length >= 2
                        && id.trim().equals(parts[0].trim())) {

                    return parts[1].trim();
                }
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return id;
    }

    private void loadFromFile() {

        equipmentList.clear();

        if (!Files.exists(dataFile)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                dataFile,
                StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {

                    String[] data = line.split("\\|", -1);

                    if (data.length != 9) {
                        continue;
                    }

                    Equipment item = new Equipment(
                            data[0],
                            data[1],
                            data[2],
                            data[3],
                            1,
                            data[5],
                            data[6],
                            data[7],
                            data[8]
                    );

                    equipmentList.add(item);

                } catch (IllegalArgumentException ex) {
                }
            }

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Error loading equipment file:\n"
                            + ex.getMessage()
            );
        }
    }

    private boolean saveToFile() {

        try (BufferedWriter writer = Files.newBufferedWriter(
                dataFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            for (Equipment item : equipmentList) {

                String[] data = {
                    item.id,
                    item.name,
                    item.category,
                    item.description,
                    "1",
                    item.status,
                    item.location,
                    item.updatedDate,
                    item.addedBy
                };

                for (int i = 0; i < data.length; i++) {

                    if (i > 0) {
                        writer.write("|");
                    }

                    writer.write(data[i]);
                }

                writer.newLine();
            }

            return true;

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Error saving equipment file:\n"
                            + ex.getMessage()
            );

            return false;
        }
    }
}
