package bankqueueapp;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;

/**
 * Main GUI Frame - Bank Queue Management System
 * Designed for NetBeans IDE (Swing)
 * Group 1 - Banking System
 */
public class MainFrame extends JFrame {

    // Colors
    private static final Color BANK_NAVY   = new Color(0, 51, 102);
    private static final Color BANK_GOLD   = new Color(184, 148, 64);
    private static final Color BANK_WHITE  = new Color(255, 255, 255);
    private static final Color PRIORITY_BG = new Color(255, 243, 205);
    private static final Color SERVED_BG   = new Color(212, 237, 218);
    private static final Color PANEL_BG    = new Color(245, 247, 250);
    private static final Color TELLER_OK   = new Color(40, 167, 69);
    private static final Color TELLER_BUSY = new Color(220, 53, 69);

    private QueueManager queueManager;
    private Timer clockTimer;

    // UI Components
    private JLabel clockLabel;
    private JTextField txtName;
    private JComboBox<String> cmbTransaction;
    private JCheckBox chkSeniorPWD;

    private DefaultTableModel priorityTableModel;
    private DefaultTableModel regularTableModel;
    private DefaultTableModel servedTableModel;

    private JTable priorityTable;
    private JTable regularTable;
    private JTable servedTable;

    private JLabel[] tellerStatusLabels;
    private JLabel[] tellerCurrentLabels;
    private JButton[] btnCallNext;
    private JButton[] btnComplete;

    private JLabel lblTotalWaiting;
    private JLabel lblTotalServed;
    private JLabel lblAvgWait;
    private JLabel lblAvgService;

    private static final int NUM_TELLERS = 3;

    public MainFrame() {
        queueManager = new QueueManager(NUM_TELLERS);
        initComponents();
        startClock();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("National Bank - Queue Management System");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        getContentPane().setBackground(PANEL_BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainPanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    // ===================== HEADER =====================
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BANK_NAVY);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("🏦  National Bank — Queue Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(BANK_WHITE);

        clockLabel = new JLabel();
        clockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clockLabel.setForeground(BANK_GOLD);
        clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel subtitle = new JLabel("Group 1 — Computational Science: Queueing Application");
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        subtitle.setForeground(new Color(180, 200, 220));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        left.add(title);
        left.add(subtitle);

        header.add(left, BorderLayout.WEST);
        header.add(clockLabel, BorderLayout.EAST);

        return header;
    }

    // ===================== MAIN PANEL =====================
    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(PANEL_BG);
        main.setBorder(new EmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.BOTH;

        // Left column: registration + tellers
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.28; gbc.weighty = 0.45;
        main.add(buildRegistrationPanel(), gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.28; gbc.weighty = 0.55;
        main.add(buildTellerPanel(), gbc);

        // Center: queues
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.38; gbc.weighty = 0.5; gbc.gridheight = 1;
        main.add(buildQueuePanel("🚨  Priority Queue (Senior / PWD)", priorityTableModel = makeQueueModel(), true), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weighty = 0.5;
        main.add(buildQueuePanel("👥  Regular Queue", regularTableModel = makeQueueModel(), false), gbc);

        // Right: served + stats
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.34; gbc.weighty = 0.7; gbc.gridheight = 1;
        main.add(buildServedPanel(), gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weighty = 0.3;
        main.add(buildStatsPanel(), gbc);

        return main;
    }

    // ===================== REGISTRATION =====================
    private JPanel buildRegistrationPanel() {
        JPanel p = titledPanel("📋  Customer Registration");
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(fieldLabel("Customer Name:"), g);

        g.gridy = 1;
        txtName = new JTextField();
        txtName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.add(txtName, g);

        g.gridy = 2;
        p.add(fieldLabel("Transaction Type:"), g);

        g.gridy = 3;
        cmbTransaction = new JComboBox<>(Customer.TRANSACTION_TYPES);
        cmbTransaction.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.add(cmbTransaction, g);

        g.gridy = 4;
        chkSeniorPWD = new JCheckBox("Senior Citizen / PWD (Priority)");
        chkSeniorPWD.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkSeniorPWD.setBackground(BANK_WHITE);
        p.add(chkSeniorPWD, g);

        g.gridy = 5;
        JButton btnEnqueue = new JButton("Get Queue Number");
        styleButton(btnEnqueue, BANK_NAVY, BANK_WHITE);
        btnEnqueue.addActionListener(e -> handleEnqueue());
        p.add(btnEnqueue, g);

        g.gridy = 6;
        JButton btnReset = new JButton("Reset All / New Session");
        styleButton(btnReset, new Color(108, 117, 125), BANK_WHITE);
        btnReset.addActionListener(e -> handleReset());
        p.add(btnReset, g);

        return p;
    }

    // ===================== TELLER PANEL =====================
    private JPanel buildTellerPanel() {
        JPanel p = titledPanel("🪟  Teller Windows");
        p.setLayout(new GridLayout(NUM_TELLERS, 1, 5, 5));
        p.setBorder(BorderFactory.createCompoundBorder(
            p.getBorder(), new EmptyBorder(5, 5, 5, 5)));

        tellerStatusLabels  = new JLabel[NUM_TELLERS];
        tellerCurrentLabels = new JLabel[NUM_TELLERS];
        btnCallNext  = new JButton[NUM_TELLERS];
        btnComplete  = new JButton[NUM_TELLERS];

        for (int i = 0; i < NUM_TELLERS; i++) {
            final int idx = i;
            JPanel row = new JPanel(new GridBagLayout());
            row.setBackground(BANK_WHITE);
            row.setBorder(new LineBorder(new Color(200, 210, 220), 1, true));
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(2, 4, 2, 4);

            JLabel tellerLbl = new JLabel("Teller " + (i + 1));
            tellerLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.gridx=0; g.gridy=0; g.weightx=0.3; g.fill=GridBagConstraints.HORIZONTAL;
            row.add(tellerLbl, g);

            tellerStatusLabels[i] = statusBadge("Available", TELLER_OK);
            g.gridx=1; g.weightx=0.4;
            row.add(tellerStatusLabels[i], g);

            tellerCurrentLabels[i] = new JLabel("---");
            tellerCurrentLabels[i].setFont(new Font("Segoe UI", Font.ITALIC, 11));
            tellerCurrentLabels[i].setForeground(Color.GRAY);
            g.gridx=0; g.gridy=1; g.gridwidth=2; g.weightx=1.0;
            row.add(tellerCurrentLabels[i], g);

            btnCallNext[i] = new JButton("Call Next");
            styleButton(btnCallNext[i], BANK_GOLD, BANK_NAVY);
            btnCallNext[i].setFont(new Font("Segoe UI", Font.BOLD, 10));
            btnCallNext[i].addActionListener(e -> handleCallNext(idx));
            g.gridx=0; g.gridy=2; g.gridwidth=1; g.weightx=0.5;
            row.add(btnCallNext[i], g);

            btnComplete[i] = new JButton("Done");
            styleButton(btnComplete[i], TELLER_OK, BANK_WHITE);
            btnComplete[i].setFont(new Font("Segoe UI", Font.BOLD, 10));
            btnComplete[i].setEnabled(false);
            btnComplete[i].addActionListener(e -> handleComplete(idx));
            g.gridx=1; g.weightx=0.5;
            row.add(btnComplete[i], g);

            p.add(row);
        }
        return p;
    }

    // ===================== QUEUE TABLES =====================
    private DefaultTableModel makeQueueModel() {
        return new DefaultTableModel(
            new String[]{"Ticket", "Name", "Transaction", "Type", "Arrival"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JPanel buildQueuePanel(String title, DefaultTableModel model, boolean isPriority) {
        JPanel p = titledPanel(title);
        p.setLayout(new BorderLayout(3, 3));

        JTable table = new JTable(model);
        if (isPriority) {
            priorityTable = table;
            table.setBackground(PRIORITY_BG);
        } else {
            regularTable = table;
        }
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        p.add(scroll, BorderLayout.CENTER);

        JLabel countLbl = new JLabel("Waiting: 0");
        countLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        countLbl.setForeground(Color.GRAY);
        p.add(countLbl, BorderLayout.SOUTH);

        // update count when model changes
        model.addTableModelListener(e -> countLbl.setText("Waiting: " + model.getRowCount()));
        return p;
    }

    // ===================== SERVED PANEL =====================
    private JPanel buildServedPanel() {
        JPanel p = titledPanel("✅  Served Customers");
        p.setLayout(new BorderLayout(3, 3));

        servedTableModel = new DefaultTableModel(
            new String[]{"Ticket", "Name", "Transaction", "Wait (s)", "Service (s)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        servedTable = new JTable(servedTableModel);
        servedTable.setBackground(SERVED_BG);
        styleTable(servedTable);

        p.add(new JScrollPane(servedTable), BorderLayout.CENTER);
        return p;
    }

    // ===================== STATS PANEL =====================
    private JPanel buildStatsPanel() {
        JPanel p = titledPanel("📊  Statistics");
        p.setLayout(new GridLayout(4, 2, 5, 5));
        p.setBorder(BorderFactory.createCompoundBorder(p.getBorder(), new EmptyBorder(8, 8, 8, 8)));

        lblTotalWaiting = statLabel("0");
        lblTotalServed  = statLabel("0");
        lblAvgWait      = statLabel("0.0 s");
        lblAvgService   = statLabel("0.0 s");

        p.add(fieldLabel("Total Waiting:")); p.add(lblTotalWaiting);
        p.add(fieldLabel("Total Served:")); p.add(lblTotalServed);
        p.add(fieldLabel("Avg Wait Time:")); p.add(lblAvgWait);
        p.add(fieldLabel("Avg Service Time:")); p.add(lblAvgService);
        return p;
    }

    // ===================== STATUS BAR =====================
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.setBackground(BANK_NAVY);
        JLabel lbl = new JLabel("Group 1 — Nature of Science | Banking Queue Simulation  |  © 2026");
        lbl.setForeground(new Color(180, 200, 220));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bar.add(lbl);
        return bar;
    }

    // ===================== LOGIC =====================
    private void handleEnqueue() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the customer's name.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String txn = (String) cmbTransaction.getSelectedItem();
        boolean priority = chkSeniorPWD.isSelected();
        Customer c = new Customer(name, txn, priority);
        queueManager.enqueue(c);

        // Add to correct table
        DefaultTableModel model = priority ? priorityTableModel : regularTableModel;
        model.addRow(new Object[]{
            c.getTicketDisplay(), c.getName(), c.getTransactionType(),
            c.getPriorityLabel(), c.getFormattedArrival()
        });

        showTicket(c);
        txtName.setText("");
        chkSeniorPWD.setSelected(false);
        updateStats();
    }

    private void showTicket(Customer c) {
        String msg = String.format(
            "═══════════════════════════════\n" +
            "       🏦 NATIONAL BANK\n" +
            "       QUEUE TICKET\n" +
            "═══════════════════════════════\n" +
            "  Ticket No. : %s\n" +
            "  Name        : %s\n" +
            "  Transaction : %s\n" +
            "  Type        : %s\n" +
            "  Arrived     : %s\n" +
            "═══════════════════════════════\n" +
            "  Please wait for your number\n" +
            "  to be called. Thank you! 😊\n" +
            "═══════════════════════════════",
            c.getTicketDisplay(), c.getName(), c.getTransactionType(),
            c.getPriorityLabel(), c.getFormattedArrival()
        );
        JTextArea ta = new JTextArea(msg);
        ta.setFont(new Font("Courier New", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(new Color(255, 255, 240));
        JOptionPane.showMessageDialog(this, ta, "Queue Ticket", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleCallNext(int tellerIdx) {
        if (queueManager.getNowServing(tellerIdx) != null) {
            JOptionPane.showMessageDialog(this, "Teller " + (tellerIdx+1) + " is still serving a customer.\nClick 'Done' first.", "Teller Busy", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Customer c = queueManager.callNext(tellerIdx);
        if (c == null) {
            JOptionPane.showMessageDialog(this, "No customers waiting in queue.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Remove from queue table
        removeFromModel(c, priorityTableModel);
        removeFromModel(c, regularTableModel);

        // Update teller UI
        tellerStatusLabels[tellerIdx].setText("Serving");
        tellerStatusLabels[tellerIdx].setBackground(TELLER_BUSY);
        tellerCurrentLabels[tellerIdx].setText(c.getTicketDisplay() + " — " + c.getName());
        btnComplete[tellerIdx].setEnabled(true);

        JOptionPane.showMessageDialog(this,
            "Now calling: " + c.getTicketDisplay() + "\n" +
            "Name: " + c.getName() + "\n" +
            "Transaction: " + c.getTransactionType() + "\n" +
            "Please proceed to Teller " + (tellerIdx+1),
            "Customer Called", JOptionPane.INFORMATION_MESSAGE);

        updateStats();
    }

    private void handleComplete(int tellerIdx) {
        Customer c = queueManager.completeService(tellerIdx);
        if (c == null) return;

        servedTableModel.addRow(new Object[]{
            c.getTicketDisplay(), c.getName(), c.getTransactionType(),
            c.getWaitingSeconds(), c.getServiceSeconds()
        });

        tellerStatusLabels[tellerIdx].setText("Available");
        tellerStatusLabels[tellerIdx].setBackground(TELLER_OK);
        tellerCurrentLabels[tellerIdx].setText("---");
        btnComplete[tellerIdx].setEnabled(false);

        updateStats();
    }

    private void handleReset() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Reset all queues and start a new session?\nThis will clear all data.",
            "Confirm Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        queueManager.clearAll();
        priorityTableModel.setRowCount(0);
        regularTableModel.setRowCount(0);
        servedTableModel.setRowCount(0);

        for (int i = 0; i < NUM_TELLERS; i++) {
            tellerStatusLabels[i].setText("Available");
            tellerStatusLabels[i].setBackground(TELLER_OK);
            tellerCurrentLabels[i].setText("---");
            btnComplete[i].setEnabled(false);
        }
        updateStats();
    }

    private void removeFromModel(Customer c, DefaultTableModel model) {
        for (int r = 0; r < model.getRowCount(); r++) {
            if (model.getValueAt(r, 0).equals(c.getTicketDisplay())) {
                model.removeRow(r);
                return;
            }
        }
    }

    private void updateStats() {
        lblTotalWaiting.setText(String.valueOf(queueManager.getTotalWaiting()));
        lblTotalServed.setText(String.valueOf(queueManager.getServedList().size()));
        lblAvgWait.setText(String.format("%.1f s", queueManager.getAverageWaitTime()));
        lblAvgService.setText(String.format("%.1f s", queueManager.getAverageServiceTime()));
    }

    private void startClock() {
        clockTimer = new Timer(1000, e -> {
            clockLabel.setText(java.time.LocalTime.now()
                .format(DateTimeFormatter.ofPattern("hh:mm:ss a  |  ")) +
                java.time.LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        });
        clockTimer.start();
    }

    // ===================== STYLE HELPERS =====================
    private JPanel titledPanel(String title) {
        JPanel p = new JPanel();
        p.setBackground(BANK_WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BANK_NAVY, 1, true),
                " " + title + " ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), BANK_NAVY),
            new EmptyBorder(4, 4, 4, 4)));
        return p;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(BANK_NAVY);
        return l;
    }

    private JLabel statLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(BANK_GOLD);
        return l;
    }

    private JLabel statusBadge(String text, Color bg) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(BANK_WHITE);
        l.setBackground(bg);
        l.setOpaque(true);
        l.setBorder(new EmptyBorder(2, 8, 2, 8));
        return l;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(BANK_NAVY);
        table.getTableHeader().setForeground(BANK_WHITE);
        table.setSelectionBackground(BANK_GOLD);
        table.setGridColor(new Color(220, 225, 230));
        table.setShowGrid(true);
    }
}
