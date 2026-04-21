import java.sql.*;

public class DBConnection {
    static Statement st;
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bankdb", "root", "1231");
            st = con.createStatement();
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS txn_history (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50), " +
                "type VARCHAR(20), amount DOUBLE, branch VARCHAR(50), " +
                "account_type VARCHAR(20), time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
