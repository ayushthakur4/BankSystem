import java.awt.*;
import javax.swing.*;
import java.sql.ResultSet;

public class Login extends JFrame {

    public Login() {
        setTitle("Bank Secure Login");
        setSize(600, 450);
        setLayout(null);
        getContentPane().setBackground(new Color(236, 240, 241));

        JLabel title = new JLabel("SECURE BANKING", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(new Color(41, 128, 185));
        title.setBounds(0, 30, 600, 50);
        add(title);

        addLabel("Username:", 80, 120);
        JTextField userField = createField(230, 120);

        addLabel("Password:", 80, 190);
        JPasswordField passField = new JPasswordField();
        passField.setBounds(230, 190, 270, 45);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        add(passField);

        JButton loginBtn = createBtn("LOGIN", new Color(39, 174, 96), 80, 280);
        JButton clearBtn = createBtn("CLEAR", new Color(192, 57, 43), 300, 280);
        loginBtn.addActionListener(e -> login(userField.getText(), new String(passField.getPassword())));
        clearBtn.addActionListener(e -> { userField.setText(""); passField.setText(""); });

        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private JTextField createField(int x, int y) {
        JTextField f = new JTextField();
        f.setBounds(x, y, 270, 45);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        add(f);
        return f;
    }

    private void addLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 26));
        l.setForeground(new Color(52, 73, 94));
        l.setBounds(x, y, 150, 45);
        add(l);
    }

    private JButton createBtn(String text, Color color, int x, int y) {
        JButton b = new JButton(text);
        b.setBounds(x, y, 200, 55);
        b.setFont(new Font("Segoe UI", Font.BOLD, 24));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        add(b);
        return b;
    }

    private void login(String user, String pass) {
        try {
            ResultSet rs = DBConnection.st.executeQuery(
                "SELECT * FROM users WHERE username='" + user + "' AND password='" + pass + "'");
            if (rs.next()) { setVisible(false); new Dashboard(user); }
            else JOptionPane.showMessageDialog(this, "Incorrect Username or Password");
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Database Error!"); }
    }

    public static void main(String[] args) { new Login(); }
}
