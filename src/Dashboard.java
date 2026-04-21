import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.sql.*;

public class Dashboard extends JFrame {
    private String user;
    private JTextArea displayArea;
    private JTable txnTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> branchBox;
    private JRadioButton savings, current;

    public Dashboard(String user) {
        this.user = user;
        setTitle("Dashboard - " + user.toUpperCase());
        setSize(850, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setJMenuBar(buildMenuBar());
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
        setLocationRelativeTo(null);
        loadHistory();
        setVisible(true);
    }

    // ── Menu Bar ────────────────────────────────────────────────────────────
    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);

        JMenu account = new JMenu("Account");
        JMenuItem refresh = new JMenuItem("Refresh History");
        refresh.addActionListener(e -> loadHistory());
        account.add(refresh);

        mb.add(file);
        mb.add(account);
        return mb;
    }

    // ── Top Panel (Account Type + Branch) ───────────────────────────────────
    private JPanel buildTopPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        p.setBackground(new Color(41, 128, 185));

        JLabel title = new JLabel("BANK DASHBOARD  |  " + user.toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        p.add(title);

        savings = new JRadioButton("Savings", true);
        current = new JRadioButton("Current");
        styleRadio(savings); styleRadio(current);
        ButtonGroup bg = new ButtonGroup();
        bg.add(savings); bg.add(current);
        p.add(new JLabel("  Account:") {{ setForeground(Color.WHITE); setFont(new Font("Segoe UI", Font.BOLD, 14)); }});
        p.add(savings); p.add(current);

        branchBox = new JComboBox<>(new String[]{"Main Branch", "North Branch", "South Branch", "East Branch", "West Branch"});
        branchBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(new JLabel("  Branch:") {{ setForeground(Color.WHITE); setFont(new Font("Segoe UI", Font.BOLD, 14)); }});
        p.add(branchBox);
        return p;
    }

    private void styleRadio(JRadioButton rb) {
        rb.setBackground(new Color(41, 128, 185));
        rb.setForeground(Color.WHITE);
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    // ── Center Panel (Buttons + Table) ──────────────────────────────────────
    private JPanel buildCenterPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        // Buttons row
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        btnPanel.add(createBtn("DEPOSIT", new Color(46, 204, 113), () -> new Transaction(user, "deposit", getAccountType(), getBranch(), this)));
        btnPanel.add(createBtn("WITHDRAW", new Color(231, 76, 60), () -> new Transaction(user, "withdraw", getAccountType(), getBranch(), this)));
        btnPanel.add(createBtn("CHECK BALANCE", new Color(52, 152, 219), () -> showBalance()));
        p.add(btnPanel, BorderLayout.NORTH);

        // Transaction history table
        tableModel = new DefaultTableModel(new String[]{"#", "Type", "Amount ($)", "Branch", "Account", "Time"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        txnTable = new JTable(tableModel);
        txnTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txnTable.setRowHeight(26);
        txnTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        txnTable.getTableHeader().setBackground(new Color(52, 73, 94));
        txnTable.getTableHeader().setForeground(Color.WHITE);
        p.add(new JScrollPane(txnTable), BorderLayout.CENTER);
        return p;
    }

    // ── Bottom Panel (Display Area) ─────────────────────────────────────────
    private JPanel buildBottomPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        displayArea = new JTextArea(3, 40);
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        displayArea.setBackground(new Color(236, 240, 241));
        displayArea.setBorder(BorderFactory.createTitledBorder("Info"));
        p.add(new JScrollPane(displayArea));
        return p;
    }

    // ── Helpers ─────────────────────────────────────────────────────────────
    private JButton createBtn(String text, Color c, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.addActionListener(e -> action.run());
        return b;
    }

    private String getAccountType() { return savings.isSelected() ? "Savings" : "Current"; }
    private String getBranch() { return (String) branchBox.getSelectedItem(); }

    private void showBalance() {
        try {
            ResultSet rs = new DBConnection().st.executeQuery("SELECT balance FROM users WHERE username='" + user + "'");
            if (rs.next()) displayArea.setText("Account Balance: ₹" + rs.getDouble("balance") +
                    "\nAccount Type: " + getAccountType() + "  |  Branch: " + getBranch());
        } catch (Exception e) { displayArea.setText("Error fetching balance."); }
    }

    public void loadHistory() {
        tableModel.setRowCount(0);
        try {
            ResultSet rs = new DBConnection().st.executeQuery(
                "SELECT * FROM txn_history WHERE username='" + user + "' ORDER BY time DESC LIMIT 20");
            int i = 1;
            while (rs.next())
                tableModel.addRow(new Object[]{i++, rs.getString("type"), rs.getDouble("amount"),
                    rs.getString("branch"), rs.getString("account_type"), rs.getTimestamp("time")});
        } catch (Exception e) { displayArea.setText("Could not load history."); }
    }

    public void log(String msg) { displayArea.setText(msg); }
}