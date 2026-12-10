package com.mycompany.group28assignment;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class Topupframe extends javax.swing.JFrame {

    // ===================== MODERN UI CONSTANTS (same as Manager) =====================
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
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Topupframe.class.getName());

    private static final String BALANCE_FILE = "data/databalance.txt";
    private static final String PAYMENT_FILE = "data/datapayment.txt";
    private static final String CLASS_FILE = "data/schedules.txt";

    private java.util.Map<String, String> loadClassNames() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        File file = new File(CLASS_FILE);
        if (!file.exists()) {
            return map;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\|");
                if (p.length >= 2) {
                    map.put(p[0].trim(), p[1].trim());   // p[0] = class ID, p[1] = class name
                }
            }
        } catch (IOException e) {
            logger.log(java.util.logging.Level.WARNING, "Failed to read class names", e);
        }
        return map;
    }

    // "Payment (C000009)" -> "Payment Yoga", "Refund (C000009)" -> "Refund Yoga"
    private String formatDescription(String desc, java.util.Map<String, String> classNames) {
        Matcher m = Pattern.compile("^(Payment|Refund)\\s*(?:.*?)\\s*\\((C\\d+)\\)\\s*$",
                Pattern.CASE_INSENSITIVE).matcher(desc.trim());
        if (m.matches()) {
            String name = classNames.get(m.group(2));
            return name != null ? m.group(1) + " " + name : m.group(1);
        }
        return desc;   // Top Up E-Wallet stays the same
    }
    private final String studentID;

    public Topupframe(String studentID) {
        this.studentID = studentID;
        initComponents();
        tblHistory.setDefaultEditor(Object.class, null);
        setupReceiptView();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        btnBack.addActionListener(e -> dispose());

        btnRefresh.addActionListener(e -> {
            refreshBalanceDisplay();
            loadTransactionHistory();
        });

        initTopUpPage();
    }

    // ===================== UI HELPERS (same as Manager) =====================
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
        h.setBackground(new Color(248, 250, 252));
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2,
                    w - thickness, h - thickness, radius, radius);
            g2.dispose();
        }
    }

    // ===================== LOGIC (unchanged) =====================
    private void initTopUpPage() {
        if (txtBalance != null) {
            txtBalance.setEditable(false);
        }
        refreshBalanceDisplay();
        loadTransactionHistory();
    }

    private double getCurrentBalance() {
        File file = new File(BALANCE_FILE);
        if (!file.exists()) {
            return 0.0;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length >= 2 && p[0].trim().equals(studentID)) {
                    return Double.parseDouble(p[1].trim());
                }
            }
        } catch (Exception e) {
            logger.log(java.util.logging.Level.WARNING, "Failed to read balance", e);
        }
        return 0.0;
    }

    private void saveBalance(double balance) {
        try {
            File file = new File(BALANCE_FILE);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            String newLine = studentID + "|" + String.format(Locale.US, "%.2f", Math.max(0.0, balance));
            List<String> lines = new ArrayList<>();
            boolean found = false;
            if (file.exists()) {
                for (String line : Files.readAllLines(file.toPath())) {
                    if (line.isBlank()) {
                        continue;
                    }
                    if (line.split("\\|")[0].trim().equals(studentID)) {
                        lines.add(newLine);
                        found = true;
                    } else {
                        lines.add(line);
                    }
                }
            }
            if (!found) {
                lines.add(newLine);
            }
            Files.write(file.toPath(), lines);
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to save balance.");
        }
    }

    private void refreshBalanceDisplay() {
        if (txtBalance != null) {
            txtBalance.setText(String.format(Locale.US, "RM%.2f", getCurrentBalance()));
        }
    }

    private void handleTopUpEWallet() {
        String input = JOptionPane.showInputDialog(this,
                "Enter Top Up Amount (RM):", "Top Up", JOptionPane.PLAIN_MESSAGE);
        if (input == null) {
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(input.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            return;
        }

        if (!(amount > 0) || Double.isInfinite(amount)) {
            JOptionPane.showMessageDialog(this, "Amount must be greater than 0.");
            return;
        }

        double newBalance = getCurrentBalance() + amount;
        saveBalance(newBalance);
        recordTopUpTransaction(amount);

        refreshBalanceDisplay();
        loadTransactionHistory();

        JOptionPane.showMessageDialog(this, String.format(Locale.US,
                "Top up successful!\nAmount: RM%.2f\nCurrent Balance: RM%.2f", amount, newBalance));
    }

    private String generateNextRecordID() {
        int max = 0;
        File file = new File(PAYMENT_FILE);
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String id = line.split("\\|")[0].trim();
                    if (id.matches("T\\d+")) {
                        max = Math.max(max, Integer.parseInt(id.substring(1)));
                    }
                }
            } catch (IOException e) {
                logger.log(java.util.logging.Level.WARNING, "Failed to read record IDs", e);
            }
        }
        return String.format("T%07d", max + 1);
    }

    private void recordTopUpTransaction(double amount) {
        try {
            File file = new File(PAYMENT_FILE);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            String id = generateNextRecordID();
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            String line = String.format(Locale.US, "%s|%s|%s|+RM%.2f|Top Up E-Wallet",
                    id, studentID, now, amount);

            boolean needNewLine = false;
            if (file.exists() && file.length() > 0) {
                try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                    raf.seek(file.length() - 1);
                    int last = raf.read();
                    needNewLine = (last != '\n');
                }
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                if (needNewLine) {
                    bw.newLine();
                }
                bw.write(line);
                bw.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to save transaction record.");
        }
    }

    private void loadTransactionHistory() {
        DefaultTableModel model = (DefaultTableModel) tblHistory.getModel();
        model.setRowCount(0);

        File file = new File(PAYMENT_FILE);
        if (!file.exists()) {
            return;
        }

        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        java.util.Map<String, String> classNames = loadClassNames();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 5 && parts[1].trim().equals(studentID)) {
                    rows.add(new Object[]{
                        parts[0].trim(), parts[2].trim(), parts[3].trim(),
                        formatDescription(parts[4].trim(), classNames)
                    });
                }
            }
        } catch (IOException e) {
            logger.log(java.util.logging.Level.WARNING, "Failed to load transaction history", e);
            return;
        }

        rows.sort((a, b) -> {
            String idA = a[0] != null ? a[0].toString().trim() : "";
            String idB = b[0] != null ? b[0].toString().trim() : "";
            return idB.compareToIgnoreCase(idA);
        });

        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    // Turns "Payment Chinese (C000007)" into "Chinese", while keeping "Refund - ..." as-is
    private String toSubject(String full) {
        if (full == null) {
            return "";
        }
        String text = full.trim();

        if (text.toLowerCase(Locale.ROOT).startsWith("refund")) {
            return text;
        }

        Matcher pay = Pattern.compile("^Payment\\s+(.+?)\\s*\\(.*\\)\\s*$", Pattern.CASE_INSENSITIVE).matcher(text);
        if (pay.matches()) {
            return pay.group(1).trim();
        }

        return text;
    }

    private void setupReceiptView() {
        DefaultTableCellRenderer rowRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, false, row, column);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));

                int modelRow = table.convertRowIndexToModel(row);
                Object amountObj = table.getModel().getValueAt(modelRow, 2);
                String amountText = amountObj == null ? "" : amountObj.toString().trim();

                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else if (amountText.startsWith("+")) {
                    c.setBackground(SOFT_GREEN);
                    c.setForeground(TEXT_MAIN);
                } else if (amountText.startsWith("-")) {
                    c.setBackground(SOFT_RED);
                    c.setForeground(TEXT_MAIN);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(TEXT_MAIN);
                }
                return c;
            }
        };

        for (int i = 0; i < tblHistory.getColumnCount(); i++) {
            tblHistory.getColumnModel().getColumn(i).setCellRenderer(rowRenderer);
        }
        tblHistory.removeColumn(tblHistory.getColumnModel().getColumn(0));

        tblHistory.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblHistory.getSelectedRow() >= 0) {
                    showReceipt();
                }
            }
        });
    }

    private void showReceipt() {
        int row = tblHistory.convertRowIndexToModel(tblHistory.getSelectedRow());
        Object[] v = new Object[4];
        for (int i = 0; i < 4; i++) {
            v[i] = tblHistory.getModel().getValueAt(row, i);
        }

        String receipt = String.format(
                "========== RECEIPT ==========%n"
                + "Record ID   : %s%n"
                + "Date/Time   : %s%n"
                + "Amount      : %s%n"
                + "Description : %s%n"
                + "=============================",
                v[0], v[1], v[2], v[3]);

        JOptionPane.showMessageDialog(this, receipt, "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {
        refreshBalanceDisplay();
        loadTransactionHistory();
    }

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {
        this.dispose();
    }

    // ===================== UI (only layout/styling changed) =====================
    private void initComponents() {

        lblTopUp = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHistory = new javax.swing.JTable();
        btnRefresh = successBtn("Refresh");
        btnBack = ghostBtn("← Back");
        jLabel1 = formLabel("Transaction History");
        btnTopUpEWallet = primaryBtn("+ Top Up E-Wallet");
        lblBalance = formLabel("Balance");
        txtBalance = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Top Up");

        btnTopUpEWallet.addActionListener(this::btnTopUpEWalletActionPerformed);

        // Table (same 4-column model as before; first column is hidden in setupReceiptView)
        tblHistory.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"RecordID", "Date/Time", "CashIn/Out", "Description"}));
        styleTable(tblHistory);
        jScrollPane1 = scroll(tblHistory);

        // Balance card (same look as Manager's summary box)
        txtBalance.setFont(new Font("Segoe UI", Font.BOLD, 28));
        txtBalance.setForeground(PRIMARY);
        txtBalance.setBorder(null);
        txtBalance.setOpaque(false);
        txtBalance.setEditable(false);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(PRIMARY);
        accentBar.setPreferredSize(new Dimension(4, 0));

        JPanel balanceText = new JPanel(new BorderLayout(0, 4));
        balanceText.setOpaque(false);
        balanceText.add(lblBalance, BorderLayout.NORTH);
        balanceText.add(txtBalance, BorderLayout.CENTER);

        JPanel balanceCard = new JPanel(new BorderLayout(14, 0));
        balanceCard.setBackground(CARD_BG);
        balanceCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_CLR, 12, 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        balanceCard.add(accentBar, BorderLayout.WEST);
        balanceCard.add(balanceText, BorderLayout.CENTER);
        JPanel topUpWrap = new JPanel(new GridBagLayout());
        topUpWrap.setOpaque(false);
        topUpWrap.add(btnTopUpEWallet);
        balanceCard.add(topUpWrap, BorderLayout.EAST);

        JPanel topBlock = new JPanel(new BorderLayout(0, 16));
        topBlock.setOpaque(false);
        topBlock.add(sectionHeader("Top Up", "Manage your e-wallet balance"), BorderLayout.NORTH);
        topBlock.add(balanceCard, BorderLayout.CENTER);
        JPanel historyLabelRow = new JPanel(new BorderLayout());
        historyLabelRow.setOpaque(false);
        historyLabelRow.add(jLabel1, BorderLayout.WEST);
        topBlock.add(historyLabelRow, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnBack);
        buttons.add(btnRefresh);

        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(BG_PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        page.add(topBlock, BorderLayout.NORTH);
        page.add(jScrollPane1, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);

        getContentPane().setBackground(BG_PAGE);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(page, BorderLayout.CENTER);

        setSize(780, 640);
        setMinimumSize(new Dimension(680, 520));
    }

    private void btnTopUpEWalletActionPerformed(java.awt.event.ActionEvent evt) {
        handleTopUpEWallet();
    }

    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTopUpEWallet;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBalance;
    private javax.swing.JLabel lblTopUp;
    private javax.swing.JTable tblHistory;
    private javax.swing.JTextField txtBalance;
}
