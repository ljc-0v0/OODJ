package com.mycompany.group28assignment;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class EquipmentInventoryStockReport extends JPanel {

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
    private static final Font FONT_STAT = new Font("Segoe UI", Font.BOLD, 28);

    private final MainFrame mainFrame;

    private final Path equipmentFile = Paths.get("data", "equipment.txt");

    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageContainer = new JPanel(pageLayout);

    private DefaultTableModel summaryModel;
    private DefaultTableModel detailModel;

    private JTable summaryTable;
    private JTable detailTable;

    private JTextField txtSearch;

    private JLabel lblTotalQuantity;
    private JLabel lblTotalTypes;
    private JLabel lblAvailable;
    private JLabel lblUnavailable;
    private JLabel lblMessage;
    private String activeStatusFilter = "";

    private final java.util.List<Object[]> allRecords = new ArrayList<>();
    private final Map<String, java.util.List<Object[]>> groupedRecords = new LinkedHashMap<>();
    private final Map<String, String> displayNames = new LinkedHashMap<>();

    public EquipmentInventoryStockReport(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(BG_PAGE);
        initializeGUI();
        loadEquipmentData();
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
        h.setReorderingAllowed(false);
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

    // ===================== DETAIL ROW RENDERER =====================
    private class DetailRowRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                    row, column);

            setFont(FONT_BODY);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));

            Object statusObj = table.getValueAt(row, 5);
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

    // ===================== INITIALIZE GUI =====================
    private void initializeGUI() {

        pageContainer.setBackground(BG_PAGE);

        JPanel reportPanel = new JPanel(new BorderLayout(0, 16));
        reportPanel.setBackground(BG_PAGE);
        reportPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel headerStack = new JPanel();
        headerStack.setOpaque(false);
        headerStack.setLayout(new BoxLayout(headerStack, BoxLayout.Y_AXIS));

        JPanel sectionBlock = sectionHeader("Equipment Stock Report",
                "Overview of stock quantity grouped by equipment type");
        sectionBlock.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSearch = new JTextField(22);
        styleField(txtSearch);

        JButton btnSearch = primaryBtn("Search");
        JButton btnRefresh = successBtn("Refresh");
        JButton btnBack = ghostBtn("← Back");

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(formLabel("Search by ID or Name"));
        filters.add(txtSearch);
        filters.add(btnSearch);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnBack);
        actions.add(btnRefresh);

        JPanel barWrapper = new JPanel(new BorderLayout(10, 0));
        barWrapper.setOpaque(false);
        barWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        barWrapper.add(filters, BorderLayout.CENTER);
        barWrapper.add(actions, BorderLayout.EAST);

        lblTotalQuantity = new JLabel("0");
        lblTotalTypes = new JLabel("0");
        lblAvailable = new JLabel("0");
        lblUnavailable = new JLabel("0");

        JPanel summaryWrapper = new JPanel(new GridLayout(1, 4, 16, 0));
        summaryWrapper.setOpaque(false);
        summaryWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryWrapper.add(createSummaryCard(
                "Total Stock Quantity", lblTotalQuantity, PRIMARY));
        summaryWrapper.add(createSummaryCard(
                "Equipment Types", lblTotalTypes, TEXT_MAIN));

        JPanel availableCard = createSummaryCard(
                "Available Stock", lblAvailable, SUCCESS);
        availableCard.setToolTipText("Click to filter Available only");
        makeCardClickable(availableCard, () -> {
            if (activeStatusFilter.equals("Available")) {
                activeStatusFilter = "";
            } else {
                activeStatusFilter = "Available";
            }
            displayGroupedRecords(txtSearch.getText().trim());
            lblMessage.setText(
                    activeStatusFilter.isEmpty()
                    ? "Showing all equipment stock."
                    : "Showing Available equipment only.");
        });
        summaryWrapper.add(availableCard);

        JPanel unavailableCard = createSummaryCard(
                "Unavailable Stock", lblUnavailable, DANGER);
        unavailableCard.setToolTipText("Click to filter Unavailable only");
        makeCardClickable(unavailableCard, () -> {
            if (activeStatusFilter.equals("Unavailable")) {
                activeStatusFilter = "";
            } else {
                activeStatusFilter = "Unavailable";
            }
            displayGroupedRecords(txtSearch.getText().trim());
            lblMessage.setText(
                    activeStatusFilter.isEmpty()
                    ? "Showing all equipment stock."
                    : "Showing Unavailable equipment only.");
        });
        summaryWrapper.add(unavailableCard);

        headerStack.add(sectionBlock);
        headerStack.add(Box.createVerticalStrut(12));
        headerStack.add(barWrapper);
        headerStack.add(Box.createVerticalStrut(16));
        headerStack.add(summaryWrapper);

        reportPanel.add(headerStack, BorderLayout.NORTH);

        String[] summaryColumns = {"Equipment Name", "Total Quantity"};

        summaryModel = new DefaultTableModel(summaryColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        summaryTable = new JTable(summaryModel);
        styleTable(summaryTable);
        summaryTable.getColumnModel().getColumn(0).setPreferredWidth(300);
        summaryTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        summaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        summaryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int viewRow = summaryTable.rowAtPoint(e.getPoint());
                    if (viewRow < 0) {
                        return;
                    }
                    int modelRow = summaryTable.convertRowIndexToModel(viewRow);
                    Object nameObj = summaryModel.getValueAt(modelRow, 0);
                    if (nameObj != null) {
                        showEquipmentDetails(nameObj.toString());
                    }
                }
            }
        });

        reportPanel.add(scroll(summaryTable), BorderLayout.CENTER);

        lblMessage = subtitleLabel("Ready");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        bottom.add(lblMessage, BorderLayout.WEST);
        reportPanel.add(bottom, BorderLayout.SOUTH);

        JPanel detailPanel = new JPanel(new BorderLayout(0, 16));
        detailPanel.setBackground(BG_PAGE);
        detailPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel detailTopBar = new JPanel(new BorderLayout(0, 12));
        detailTopBar.setOpaque(false);
        detailTopBar.add(sectionHeader("Equipment Details",
                "Equipment records grouped by type"), BorderLayout.NORTH);

        JButton btnDetailBack = ghostBtn("← Back to Report");
        btnDetailBack.addActionListener(e -> pageLayout.show(pageContainer, "Report"));

        JPanel detailActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        detailActions.setOpaque(false);
        detailActions.add(btnDetailBack);
        detailTopBar.add(detailActions, BorderLayout.SOUTH);

        detailPanel.add(detailTopBar, BorderLayout.NORTH);

        String[] detailColumns = {
            "Equipment ID", "Equipment Name", "Category", "Description",
            "Quantity", "Status", "Location", "Updated Date", "Added By"
        };

        detailModel = new DefaultTableModel(detailColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        detailTable = new JTable(detailModel);
        styleTable(detailTable);
        detailTable.setDefaultRenderer(Object.class, new DetailRowRenderer());
        detailTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        detailTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {100, 160, 110, 200, 80, 110, 100, 110, 120};
        for (int i = 0; i < widths.length; i++) {
            detailTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        detailPanel.add(scroll(detailTable), BorderLayout.CENTER);

        pageContainer.add(reportPanel, "Report");
        pageContainer.add(detailPanel, "Details");

        add(pageContainer, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> searchEquipment());

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchEquipment();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchEquipment();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchEquipment();
            }
        });

        btnRefresh.addActionListener(e -> {
            activeStatusFilter = "";
            txtSearch.setText("");
            loadEquipmentData();
        });

        btnBack.addActionListener(e -> mainFrame.showPanel("Facility Officer"));
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color valueColor) {

        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 12, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        JLabel t = new JLabel(title);
        t.setFont(FONT_LABEL);
        t.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_STAT);
        valueLabel.setForeground(valueColor);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);

        p.add(t, BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    private void makeCardClickable(JPanel card, Runnable action) {

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        };

        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(mouseAdapter);

        for (Component component : card.getComponents()) {
            component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            component.addMouseListener(mouseAdapter);
        }
    }

    private void loadEquipmentData() {

        allRecords.clear();
        groupedRecords.clear();
        displayNames.clear();

        summaryModel.setRowCount(0);

        int totalQuantity = 0;
        int availableQuantity = 0;
        int unavailableQuantity = 0;

        Set<String> equipmentTypes = new HashSet<>();

        try {

            if (!Files.exists(equipmentFile)) {

                updateSummary(0, 0, 0, 0);

                lblMessage.setText("equipment.txt was not found.");

                JOptionPane.showMessageDialog(
                        this,
                        "equipment.txt was not found!",
                        "File Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            for (String line : Files.readAllLines(
                    equipmentFile, StandardCharsets.UTF_8)) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length < 9) {
                    continue;
                }

                String id = data[0].trim();
                String name = data[1].trim();
                String status = data[5].trim();

                if (name.isEmpty()) {
                    continue;
                }

                int quantity;
                try {
                    quantity = Integer.parseInt(data[4].trim());
                } catch (NumberFormatException ex) {
                    quantity = 0;
                }

                Object[] record = {
                    id,
                    name,
                    data[2].trim(),
                    data[3].trim(),
                    quantity,
                    status,
                    data[6].trim(),
                    data[7].trim(),
                    data[8].trim()
                };

                allRecords.add(record);

                totalQuantity += quantity;

                if (status.equalsIgnoreCase("Available")) {
                    availableQuantity += quantity;
                } else if (status.equalsIgnoreCase("Unavailable")) {
                    unavailableQuantity += quantity;
                }

                equipmentTypes.add(name.toLowerCase(Locale.ROOT));

                String groupKey = name.toLowerCase(Locale.ROOT);
                groupedRecords.putIfAbsent(groupKey, new ArrayList<>());
                groupedRecords.get(groupKey).add(record);
                displayNames.putIfAbsent(groupKey, name);
            }

            updateSummary(
                    totalQuantity,
                    equipmentTypes.size(),
                    availableQuantity,
                    unavailableQuantity
            );

            displayGroupedRecords("");

            lblMessage.setText(
                    "Successfully loaded " + allRecords.size()
                    + " equipment records."
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error reading equipment.txt:\n" + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );

            lblMessage.setText("Error loading equipment records.");
        }
    }

    private void displayGroupedRecords(String keyword) {

        summaryModel.setRowCount(0);

        String search = keyword.toLowerCase(Locale.ROOT);

        for (String groupKey : groupedRecords.keySet()) {

            java.util.List<Object[]> records = groupedRecords.get(groupKey);
            String equipmentName = displayNames.get(groupKey);

            int total = 0;
            boolean matched = false;

            for (Object[] record : records) {

                int quantity = (int) record[4];
                String id = record[0].toString();
                String status = record[5].toString().trim();

                boolean statusMatched =
                        activeStatusFilter.isEmpty()
                        || status.equalsIgnoreCase(activeStatusFilter);

                boolean searchMatched =
                        search.isEmpty()
                        || id.toLowerCase(Locale.ROOT).contains(search)
                        || equipmentName.toLowerCase(Locale.ROOT).contains(search);

                if (statusMatched && searchMatched) {
                    total += quantity;
                    matched = true;
                }
            }

            if (matched) {
                summaryModel.addRow(new Object[]{equipmentName, total});
            }
        }
    }

    private void searchEquipment() {

        String keyword = txtSearch.getText().trim();

        displayGroupedRecords(keyword);

        if (keyword.isEmpty()) {
            lblMessage.setText("Showing all equipment stock groups.");
        } else {
            lblMessage.setText(
                    summaryModel.getRowCount()
                    + " matching equipment type(s) found."
            );
        }
    }

    private void showEquipmentDetails(String equipmentName) {

        detailModel.setRowCount(0);

        String groupKey = equipmentName.toLowerCase(Locale.ROOT);

        java.util.List<Object[]> records = groupedRecords.get(groupKey);

        if (records == null) {
            return;
        }

        for (Object[] record : records) {

            String status = record[5].toString().trim();

            if (activeStatusFilter.isEmpty()
                    || status.equalsIgnoreCase(activeStatusFilter)) {

                Object[] displayRecord = record.clone();
                displayRecord[8] = getUsernameById(record[8].toString());
                detailModel.addRow(displayRecord);
            }
        }

        pageLayout.show(pageContainer, "Details");
    }

    private void updateSummary(int total, int types, int available, int unavailable) {
        lblTotalQuantity.setText(String.valueOf(total));
        lblTotalTypes.setText(String.valueOf(types));
        lblAvailable.setText(String.valueOf(available));
        lblUnavailable.setText(String.valueOf(unavailable));
    }

    private String getUsernameById(String id) {

        if (id == null || id.trim().isEmpty()) {
            return "";
        }

        try {
            java.util.List<String> lines = Files.readAllLines(
                    Paths.get("data/users.txt"),
                    StandardCharsets.UTF_8
            );

            for (String line : lines) {
                String[] parts = line.split("\\|", -1);

                if (parts.length >= 2 && id.trim().equals(parts[0].trim())) {
                    return parts[1].trim();
                }
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }

        return id;
    }
}
