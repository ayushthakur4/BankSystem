import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.sql.*;

public class Dashboard extends JFrame {
    private final String user;
    private JTextArea info;
    private DefaultTableModel model;
    private JComboBox<String> branch;
    private JRadioButton savings, current;

    public Dashboard(String user) {
        this.user = user;
        setTitle("Dashboard - " + user.toUpperCase());
        setSize(850, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setJMenuBar(buildMenu());
        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
        setLocationRelativeTo(null);
        loadHistory();
        setVisible(true);
    }

    private JMenuBar buildMenu() {
        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File"), account = new JMenu("Account");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        JMenuItem refresh = new JMenuItem("Refresh History");
        refresh.addActionListener(e -> loadHistory());
        file.add(exit); account.add(refresh);
        mb.add(file); mb.add(account);
        return mb;
    }

    private JPanel buildTop() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        p.setBackground(new Color(41, 128, 185));
        JLabel title = new JLabel("BANK DASHBOARD  |  " + user.toUpperCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        p.add(title);
        savings = radio("Savings", true);
        current = radio("Current", false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(savings); bg.add(current);
        p.add(wl("  Account:")); p.add(savings); p.add(current);
        branch = new JComboBox<>(new String[]{"Main Branch","North Branch","South Branch","East Branch","West Branch"});
        branch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(wl("  Branch:")); p.add(branch);
        return p;
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.add(btn("DEPOSIT",       new Color(46, 204, 113), () -> new Transaction(user, "deposit",  ac(), br(), this)));
        buttons.add(btn("WITHDRAW",      new Color(231, 76, 60),  () -> new Transaction(user, "withdraw", ac(), br(), this)));
        buttons.add(btn("CHECK BALANCE", new Color(52, 152, 219), this::showBalance));
        p.add(buttons, BorderLayout.NORTH);
        model = new DefaultTableModel(new String[]{"#","Type","Amount (₹)","Branch","Account","Time"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.WHITE);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBottom() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        info = new JTextArea(3, 40);
        info.setEditable(false);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        info.setBackground(new Color(236, 240, 241));
        info.setBorder(BorderFactory.createTitledBorder("Info"));
        p.add(new JScrollPane(info));
        return p;
    }

    private JLabel wl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    private JRadioButton radio(String text, boolean selected) {
        JRadioButton r = new JRadioButton(text, selected);
        r.setBackground(new Color(41, 128, 185));
        r.setForeground(Color.WHITE);
        r.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return r;
    }

    private JButton btn(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.addActionListener(e -> action.run());
        return b;
    }

    private String ac() { return savings.isSelected() ? "Savings" : "Current"; }
    private String br() { return (String) branch.getSelectedItem(); }

    private void showBalance() {
        try {
            ResultSet rs = DBConnection.st.executeQuery(
                "SELECT balance FROM users WHERE username='" + user + "'");
            if (rs.next())
                info.setText("Balance: ₹" + rs.getDouble("balance") + "\nAccount: " + ac() + "  |  Branch: " + br());
        } catch (Exception e) { info.setText("Error fetching balance."); }
    }

    public void loadHistory() {
        model.setRowCount(0);
        try {
            ResultSet rs = DBConnection.st.executeQuery(
                "SELECT * FROM txn_history WHERE username='" + user + "' ORDER BY time DESC LIMIT 20");
            for (int i = 1; rs.next(); i++)
                model.addRow(new Object[]{i, rs.getString("type"), rs.getDouble("amount"),
                    rs.getString("branch"), rs.getString("account_type"), rs.getTimestamp("time")});
        } catch (Exception e) { info.setText("Could not load history."); }
    }

    public void log(String msg) { info.setText(msg); }
}