import java.awt.*;
import javax.swing.*;
import java.sql.*;

public class Transaction extends JDialog {
    private final Dashboard dashboard;
    private final String user, type, acType, branch;

    public Transaction(String user, String type, String acType, String branch, Dashboard dashboard) {
        super(dashboard, "Transaction - " + type.toUpperCase(), true);
        this.user = user; this.type = type;
        this.acType = acType; this.branch = branch;
        this.dashboard = dashboard;

        setSize(420, 220);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 245, 245));

        JLabel label = new JLabel("Amount to " + type + " (₹):");
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setBounds(30, 15, 360, 35);
        add(label);

        JTextField amtField = new JTextField();
        amtField.setBounds(30, 55, 340, 50);
        amtField.setFont(new Font("Segoe UI", Font.BOLD, 28));
        add(amtField);

        JButton ok = createBtn(type.toUpperCase(), new Color(46, 204, 113), 30, 120);
        JButton cancel = createBtn("CANCEL", new Color(192, 57, 43), 220, 120);
        ok.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amtField.getText());
                if (amt <= 0) throw new NumberFormatException();
                process(amt);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid amount.");
            }
        });
        cancel.addActionListener(e -> dispose());
        add(ok); add(cancel);
        setLocationRelativeTo(dashboard);
        setVisible(true);
    }

    private JButton createBtn(String text, Color color, int x, int y) {
        JButton b = new JButton(text);
        b.setBounds(x, y, 180, 50);
        b.setFont(new Font("Segoe UI", Font.BOLD, 20));
        b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void process(double amt) {
        try {
            ResultSet rs = DBConnection.st.executeQuery(
                "SELECT balance FROM users WHERE username='" + user + "'");
            if (!rs.next()) return;
            double bal = rs.getDouble("balance");
            if (type.equals("withdraw") && bal < amt) {
                JOptionPane.showMessageDialog(this, "Insufficient Balance!");
                return;
            }
            bal += type.equals("deposit") ? amt : -amt;
            DBConnection.st.executeUpdate(
                "UPDATE users SET balance=" + bal + " WHERE username='" + user + "'");
            DBConnection.st.executeUpdate(
                "INSERT INTO txn_history(username,type,amount,branch,account_type) VALUES('" +
                user + "','" + type + "'," + amt + ",'" + branch + "','" + acType + "')");
            dashboard.log("Transaction successful! New Balance: ₹" + bal);
            dashboard.loadHistory();
            JOptionPane.showMessageDialog(this, "Success! New Balance: ₹" + bal);
            dispose();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Transaction failed."); }
    }
}
