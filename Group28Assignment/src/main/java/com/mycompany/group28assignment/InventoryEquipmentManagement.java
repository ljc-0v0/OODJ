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

public class InventoryEquipmentManagement extends User{
    private MainFrame mainFrame;
    private String currentUserID;
    
    public InventoryEquipmentManagement(String userID) {
    super(userID);
    this.currentUserID = userID;

    try {
        List<String> lines = Files.readAllLines(Path.of("users.txt"));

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
    private JPanel formPanel;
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

        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(5, 5));

        JButton btnBack = new JButton("Back");

        btnBack.addActionListener(e -> {
            mainFrame.showPanel("Facility Officer");
        });
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> {
            refreshEquipmentRecords();

            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Equipment Inventory refreshed successfully!",
                    "Refresh Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        JLabel title = new JLabel(
                "Equipment Inventory Management",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(
                5, 10, 15, 10
        ));

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(btnBack, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(btnRefresh, BorderLayout.EAST);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        formPanel = new JPanel(new GridBagLayout());

        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Equipment Information"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(15);
        txtId.setEditable(false);

        String[] categories = {
            "Clothes",
            "Protection",
            "Training"
        };

        cmbCategory = new JComboBox<>(categories);
        cmbName = new JComboBox<>();
        cmbCategory.addActionListener(e -> updateEquipmentNames());
        updateEquipmentNames();

        txtDescription = new JTextArea(3, 15);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        String[] statuses = {
            "Available",
            "Unavailable"
        };

        cmbStatus = new JComboBox<>(statuses);
        spnNumberOfItems = new JSpinner(
                new SpinnerNumberModel(1, 1, 1000, 1)
        );
        lblNumberOfItems = new JLabel("Number of Items:");
        cmbLocation = createLocationComboBox();

        txtUpdatedDate = new JTextField(15);
        txtUpdatedDate.setEditable(false);

        txtAddedBy = new JTextField();
        txtAddedBy.setText(userName);
        txtAddedBy.setEditable(false);

        addFormField(formPanel, gbc, 0, "Equipment ID:", txtId);
        addFormComboField(formPanel, gbc, 1, "Equipment Name:", cmbName);
        addFormComboField(formPanel, gbc, 2, "Category:", cmbCategory);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;

        formPanel.add(new JLabel("Description:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        formPanel.add(new JScrollPane(txtDescription), gbc);

        addFormComboField(formPanel, gbc, 4, "Status:", cmbStatus);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;
        formPanel.add(lblNumberOfItems, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(spnNumberOfItems, gbc);

        addFormComboField(formPanel, gbc, 6, "Location:", cmbLocation);
        addFormField(formPanel, gbc, 7, "Updated Date:", txtUpdatedDate);
        addFormField(formPanel, gbc, 8, "Added By:", txtAddedBy);

        String[] columns = {
            "Equipment ID",
            "Equipment Name",
            "Category",
            "Description",
            "Quantity",
            "Status",
            "Location",
            "Updated Date",
            "Added By"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        equipmentTable = new JTable(tableModel);

    equipmentTable.setDefaultRenderer(
            Object.class,
            new DefaultTableCellRenderer() {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            Component component =
                    super.getTableCellRendererComponent(
                            table,
                            value,
                            isSelected,
                            hasFocus,
                            row,
                            column
                    );

            String status = String.valueOf(
                    table.getValueAt(row, 5)
            ).trim();

            if (isSelected) {

                component.setBackground(
                        table.getSelectionBackground()
                );

                component.setForeground(
                        table.getSelectionForeground()
                );

            } else if (status.equalsIgnoreCase("Available")) {

                component.setBackground(
                        new Color(220, 252, 231)
                );

                component.setForeground(
                        new Color(22, 101, 52)
                );

            } else if (status.equalsIgnoreCase("Unavailable")) {

                component.setBackground(
                        new Color(254, 226, 226)
                );

                component.setForeground(
                        new Color(153, 27, 27)
                );

            } else {

                component.setBackground(table.getBackground());
                component.setForeground(table.getForeground());
            }

            return component;
        }
    });
        
        equipmentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        equipmentTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS
        );
        equipmentTable.setRowHeight(24);

        int[] widths = {
            100, 150, 110, 200, 70, 100, 130, 110, 120
        };

        for (int i = 0; i < widths.length; i++) {

            equipmentTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane tableScrollPane = new JScrollPane(equipmentTable);

        tableScrollPane.setBorder(BorderFactory.createTitledBorder(
                "Equipment Records"
        ));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        txtSearch = new JTextField(20);

        JButton btnSearch = new JButton("Search");
        JButton btnFilter = new JButton("Filter");
        JButton btnAdd = new JButton("Add");

        buttonPanel.add(new JLabel("Search by ID or Name:"));
        buttonPanel.add(txtSearch);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnFilter);
        buttonPanel.add(btnAdd);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));

        rightPanel.add(buttonPanel, BorderLayout.NORTH);
        rightPanel.add(tableScrollPane, BorderLayout.CENTER);

        lblMessage = new JLabel("Ready");

        lblMessage.setBorder(BorderFactory.createEmptyBorder(
                5, 10, 10, 10
        ));

        JPanel contentPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        contentPanel.setBorder(BorderFactory.createEmptyBorder(
                0, 10, 0, 10
        ));

        contentPanel.add(rightPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(lblMessage, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> showAddDialog(false));
        btnSearch.addActionListener(e -> searchEquipment());
        btnFilter.addActionListener(e -> showFilterDialog());

        txtSearch.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                searchEquipment();
            }

            @Override
            public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                searchEquipment();
            }

            @Override
            public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                searchEquipment();
            }
        });

        equipmentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int viewRow = equipmentTable.rowAtPoint(e.getPoint());

                if (viewRow >= 0) {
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
        }

        addDialog = new JDialog(
                mainFrame,
                isUpdate ? "Update Equipment" : "Add Equipment",
                true
        );
        addDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        addDialog.setLayout(new BorderLayout(10, 10));

        JPanel dialogButtonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton btnSave = new JButton(isUpdate ? "Update" : "Save");
        JButton btnDelete = new JButton("Delete");

        if (isUpdate) {
            dialogButtonPanel.add(btnDelete);
        }

        dialogButtonPanel.add(btnSave);

        lblNumberOfItems.setVisible(!isUpdate);
        spnNumberOfItems.setVisible(!isUpdate);
        if (!isUpdate) {
            spnNumberOfItems.setValue(1);
        }

        addDialog.add(formPanel, BorderLayout.CENTER);
        addDialog.add(dialogButtonPanel, BorderLayout.SOUTH);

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

        addDialog.pack();
        addDialog.setMinimumSize(new Dimension(450, 480));
        addDialog.setLocationRelativeTo(mainFrame);
        addDialog.setVisible(true);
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

        panel.add(new JLabel(label), gbc);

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

        panel.add(new JLabel(label), gbc);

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

        JDialog filterDialog = new JDialog(
                mainFrame,
                "Filter Equipment",
                true
        );

        filterDialog.setLayout(new BorderLayout(10, 10));

        JPanel filterPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        String[] categoryOptions = {
            "All", "Clothes", "Protection", "Training"
        };
        JComboBox<String> filterCategory =
                new JComboBox<>(categoryOptions);
        filterCategory.setSelectedItem(selectedCategoryFilter);

        String[] statusOptions = {
            "All", "Available", "Unavailable"
        };
        JComboBox<String> filterStatus =
                new JComboBox<>(statusOptions);
        filterStatus.setSelectedItem(selectedStatusFilter);

        JComboBox<String> filterLocation = new JComboBox<>();
        filterLocation.addItem("All");

        for (int i = 0; i < cmbLocation.getItemCount(); i++) {
            filterLocation.addItem(cmbLocation.getItemAt(i));
        }
        filterLocation.setSelectedItem(selectedLocationFilter);

        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(filterCategory);

        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(filterStatus);

        filterPanel.add(new JLabel("Location:"));
        filterPanel.add(filterLocation);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton btnApply = new JButton("Apply");
        JButton btnReset = new JButton("Reset");

        buttonPanel.add(btnApply);
        buttonPanel.add(btnReset);

        filterDialog.add(filterPanel, BorderLayout.CENTER);
        filterDialog.add(buttonPanel, BorderLayout.SOUTH);

        btnApply.addActionListener(e -> {

            selectedCategoryFilter =
                    filterCategory.getSelectedItem().toString();

            selectedStatusFilter =
                    filterStatus.getSelectedItem().toString();

            selectedLocationFilter =
                    filterLocation.getSelectedItem().toString();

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

        filterDialog.pack();
        filterDialog.setMinimumSize(new Dimension(350, 220));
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
                    Path.of("users.txt"),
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
