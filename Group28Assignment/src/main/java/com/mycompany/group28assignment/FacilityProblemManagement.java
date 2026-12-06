package com.mycompany.group28assignment;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class FacilityProblemManagement extends JPanel {

    // ===================== MODERN UI CONSTANTS =====================
    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_CLR = new Color(226, 232, 240);
    private static final Color TEXT_MAIN = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color SOFT_BLUE = new Color(219, 234, 254);
    private static final Color SOFT_RED = new Color(254, 226, 226);
    private static final Color SOFT_GREEN = new Color(220, 252, 231);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    private final Path dataDir = Paths.get("data");
    private final Path problemsFile = dataDir.resolve("facility_problems.txt");
    private final Path equipmentFile = dataDir.resolve("equipment.txt");

    private final String[] columns = {
        "Problem ID", "Equipment ID", "Equipment Name", "Location",
        "Description", "Date", "Status", "Created By"
    };

    private final DefaultTableModel model = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(22);
    private final JLabel countLabel = new JLabel("Showing: 0 / 0");
    private final JButton backButton = new JButton("Back");
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final MainFrame mainFrame;

    public FacilityProblemManagement(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initializeGUI();
        loadRecords();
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
    private class ProblemRowRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                    row, column);

            setFont(FONT_BODY);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));

            Object statusObj = table.getValueAt(row, 6);
            String status = statusObj == null ? "" : statusObj.toString().trim();

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else if (status.equalsIgnoreCase("In Progress")) {
                setBackground(SOFT_RED);
                setForeground(new Color(153, 27, 27));
            } else if (status.equalsIgnoreCase("Resolved")) {
                setBackground(SOFT_GREEN);
                setForeground(new Color(22, 101, 52));
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            return this;
        }
    }

    // ===================== INITIALIZE GUI =====================
    private void initializeGUI() {

        setLayout(new BorderLayout(0, 16));
        setBackground(BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 24));

        styleField(searchField);

        JButton btnRefresh = successBtn("Refresh");

        backButton.setText("← Back");
        backButton.setFont(FONT_BOLD);
        backButton.setForeground(TEXT_MAIN);
        backButton.setBackground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 8, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Search by ID or Name"));
        filters.add(searchField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(backButton);
        actions.add(btnRefresh);

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(filters, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);

        JPanel topBar = new JPanel(new BorderLayout(0, 12));
        topBar.setOpaque(false);
        topBar.add(sectionHeader("Facility Problem Management",
                "Track and resolve facility equipment issues"), BorderLayout.NORTH);
        topBar.add(bar, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);

        styleTable(table);
        table.setDefaultRenderer(Object.class, new ProblemRowRenderer());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(sorter);
        table.setFillsViewportHeight(true);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        table.setRowSelectionInterval(row, row);
                        updateStatus();
                    }
                }
            }
        });

        add(scroll(table), BorderLayout.CENTER);

        countLabel.setFont(FONT_BODY);
        countLabel.setForeground(TEXT_MUTED);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        bottom.add(subtitleLabel("Double-click a row to update its status"),
                BorderLayout.WEST);
        bottom.add(countLabel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        backButton.addActionListener(e -> mainFrame.showPanel("Facility Officer"));

        btnRefresh.addActionListener(e -> {
            searchField.setText("");
            loadRecords();
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterRecords();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterRecords();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterRecords();
            }
        });
    }

    // ===================== UPDATE STATUS DIALOG =====================
    private void updateStatus() {

        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a facility problem first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String problemID = String.valueOf(model.getValueAt(modelRow, 0));
        String equipmentID = String.valueOf(model.getValueAt(modelRow, 1));
        String equipmentName = String.valueOf(model.getValueAt(modelRow, 2));
        String location = String.valueOf(model.getValueAt(modelRow, 3));
        String description = String.valueOf(model.getValueAt(modelRow, 4));
        String date = String.valueOf(model.getValueAt(modelRow, 5));
        String currentStatus = String.valueOf(model.getValueAt(modelRow, 6));
        String createdBy = String.valueOf(model.getValueAt(modelRow, 7));

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner,
                "Facility Problem Details - " + problemID,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addReadOnlyField(form, g, row++, "Problem ID", problemID);
        addReadOnlyField(form, g, row++, "Equipment ID", equipmentID);
        addReadOnlyField(form, g, row++, "Equipment Name", equipmentName);
        addReadOnlyField(form, g, row++, "Location", location);
        addReadOnlyField(form, g, row++, "Description", description);
        addReadOnlyField(form, g, row++, "Date", date);

        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        form.add(formLabel("Status"), g);

        JComboBox<String> statusBox = new JComboBox<>(new String[]{
            "In Progress", "Resolved"
        });
        styleCombo(statusBox);
        statusBox.setSelectedItem(currentStatus);

        g.gridx = 1;
        g.weightx = 1;
        form.add(statusBox, g);
        row++;

        addReadOnlyField(form, g, row++, "Created By", createdBy);

        JPanel cardBox = card(new BorderLayout(0, 20));
        cardBox.add(sectionHeader("Update Problem Status",
                "Change the status and save the record"), BorderLayout.NORTH);
        cardBox.add(form, BorderLayout.CENTER);

        JButton btnSave = primaryBtn("Save");
        JButton btnCancel = ghostBtn("Cancel");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnSave);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(cardBox, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);

        final int fModelRow = modelRow;
        btnSave.addActionListener(e -> {
            String newStatus = String.valueOf(statusBox.getSelectedItem());
            model.setValueAt(newStatus, fModelRow, 6);
            String currentDate = LocalDate.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            model.setValueAt(currentDate, fModelRow, 5);
            dialog.dispose();
            saveRecords();
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setMinimumSize(new Dimension(520, 500));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addReadOnlyField(JPanel form, GridBagConstraints g, int row,
            String label, String value) {

        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        form.add(formLabel(label), g);

        JTextField f = new JTextField(value);
        f.setEditable(false);
        styleField(f);

        g.gridx = 1;
        g.weightx = 1;
        form.add(f, g);
    }

    private void loadRecords() {

        model.setRowCount(0);

        try {

            Files.createDirectories(dataDir);

            if (!Files.exists(problemsFile)) {
                updateCount();
                return;
            }

            List<String> lines = Files.readAllLines(
                    problemsFile,
                    StandardCharsets.UTF_8);

            for (String line : lines) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] record = line.split("\\s*\\|\\s*", -1);

                if (record.length >= 8) {
                    model.addRow(Arrays.copyOf(record, 8));
                } else if (record.length == 5) {
                    model.addRow(new String[]{
                        record[0],
                        "",
                        record[1],
                        "",
                        record[2],
                        record[3],
                        record[4],
                        ""
                    });
                }
            }

            updateCount();

        } catch (IOException ex) {
            showError("Cannot load facility problems: " + ex.getMessage());
        }
    }

    private void filterRecords() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(keyword),
                            0, 2
                    )
            );
        }

        updateCount();
    }

    private void saveRecords() {

        try {

            List<String> lines = new ArrayList<>();

            for (int i = 0; i < model.getRowCount(); i++) {

                String[] record = new String[8];

                for (int j = 0; j < 8; j++) {
                    record[j] = String.valueOf(model.getValueAt(i, j));
                }

                lines.add(String.join(" | ", record));
            }

            Files.write(
                    problemsFile,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

            syncEquipmentStatus();

            JOptionPane.showMessageDialog(
                    this,
                    "Facility problem status updated successfully."
            );

            loadRecords();

        } catch (IOException ex) {

            showError(
                    "Cannot update Facility Problem or Equipment Status:\n"
                    + ex.getMessage()
            );

            loadRecords();
        }
    }

    private void updateCount() {
        countLabel.setText(
                "Showing: " + table.getRowCount()
                + " / " + model.getRowCount());
    }

    private void syncEquipmentStatus() throws IOException {

        if (!Files.exists(equipmentFile)) {
            throw new IOException(
                    "Equipment file not found:\n" + equipmentFile);
        }

        if (!Files.exists(problemsFile)) {
            throw new IOException(
                    "Facility Problem file not found:\n" + problemsFile);
        }

        List<String> problemLines = Files.readAllLines(
                problemsFile, StandardCharsets.UTF_8);

        List<String> equipmentLines = Files.readAllLines(
                equipmentFile, StandardCharsets.UTF_8);

        Set<String> unavailableEquipment = new HashSet<>();

        for (String line : problemLines) {

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] problem = line.split("\\s*\\|\\s*", -1);

            if (problem.length >= 8) {

                String equipmentID = problem[1].trim();
                String problemStatus = problem[6].trim();

                if ("In Progress".equalsIgnoreCase(problemStatus)) {
                    unavailableEquipment.add(equipmentID);
                }
            }
        }

        List<String> updatedEquipmentLines = new ArrayList<>();

        for (String line : equipmentLines) {

            if (line.trim().isEmpty()) {
                updatedEquipmentLines.add(line);
                continue;
            }

            String[] equipment = line.split("\\s*\\|\\s*", -1);

            if (equipment.length == 9) {

                String equipmentID = equipment[0].trim();

                if (unavailableEquipment.contains(equipmentID)) {
                    equipment[5] = "Unavailable";
                } else {
                    equipment[5] = "Available";
                }

                equipment[7] = LocalDate.now().toString();

                line = String.join(" | ", equipment);
            }

            updatedEquipmentLines.add(line);
        }

        Files.write(
                equipmentFile,
                updatedEquipmentLines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Facility Problem Management",
                JOptionPane.WARNING_MESSAGE);
    }
}
