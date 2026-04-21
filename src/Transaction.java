import java.awt.*;
import javax.swing.*;
import java.sql.*;

public class Transaction extends JDialog {
    private Dashboard dashboard;
    private String user, type, accountType, branch;

    public Transaction(String user, String type, String accountType, String branch, Dashboard dashboard) {
        super(dashboard, "Transaction - " + type.toUpperCase(), true);
        this.user = user; this.type = type;
        this.accountType = accountType; this.branch = branch;
        this.dashboard = dashboard;

        setSize(420, 280);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 245, 245));

        JLabel l = new JLabel("Amount to " + type + " (₹):");
        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setBounds(30, 20, 360, 35);
        add(l);

        JTextField amountField = new JTextField();
        amountField.setBounds(30, 65, 340, 50);
        amountField.setFont(new Font("Segoe UI", Font.BOLD, 28));
        add(amountField);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setBounds(30, 130, 340, 22);
        bar.setStringPainted(true); bar.setString("Ready");
        add(bar);

        JButton actionBtn = createBtn(type.toUpperCase(), new Color(46, 204, 113), 30, 170);
        JButton cancelBtn = createBtn("CANCEL", new Color(192, 57, 43), 225, 170);
        add(actionBtn); add(cancelBtn);

        actionBtn.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amountField.getText());
                if (amt <= 0) throw new Exception();
                actionBtn.setEnabled(false);
                bar.setString("Processing...");
                new Thread(() -> {
                    for (int i = 0; i <= 100; i += 10) {
                        final int v = i;
                        SwingUtilities.invokeLater(() -> bar.setValue(v));
                        try { Thread.sleep(80); } catch (Exception ex) {}
                    }
                    SwingUtilities.invokeLater(() -> processTransaction(amt, bar));
                }).start();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Enter a valid amount."); }
        });

        cancelBtn.addActionListener(e -> dispose());
        setLocationRelativeTo(dashboard);
        setVisible(true);
    }

    private JButton createBtn(String text, Color c, int x, int y) {
        JButton b = new JButton(text);
        b.setBounds(x, y, 180, 50);
        b.setFont(new Font("Segoe UI", Font.BOLD, 20));
        b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void processTransaction(double amt, JProgressBar bar) {
        try {
            DBConnection c = new DBConnection();
            ResultSet rs = c.st.executeQuery("SELECT balance FROM users WHERE username='" + user + "'");
            if (rs.next()) {
                double bal = rs.getDouble("balance");
                if (type.equals("deposit")) bal += amt;
                else if (bal >= amt) bal -= amt;
                else { bar.setString("Insufficient Balance!"); JOptionPane.showMessageDialog(this, "Insufficient Balance!"); return; }
                c.st.executeUpdate("UPDATE users SET balance=" + bal + " WHERE username='" + user + "'");
                c.st.executeUpdate("INSERT INTO txn_history (username,type,amount,branch,account_type) VALUES ('" +
                    user + "','" + type + "'," + amt + ",'" + branch + "','" + accountType + "')");
                bar.setString("Done! Balance: ₹" + bal);
                dashboard.log("Transaction successful! New Balance: ₹" + bal);
                dashboard.loadHistory();
                JOptionPane.showMessageDialog(this, "Success! New Balance: ₹" + bal);
                dispose();
            }
        } catch (Exception e) { bar.setString("Error!"); JOptionPane.showMessageDialog(this, "Transaction failed."); }
    }
}
