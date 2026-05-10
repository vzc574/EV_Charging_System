import java.sql.*;
public class TempDBTest {
    public static void main(String[] args) {
        String url = "jdbc:oracle:thin:@localhost:1522:xe";
        String user = "SYSTEM";
        String pass = "123";
        System.out.println("URL=" + url + " USER=" + user + " PASS=" + pass);
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection c = DriverManager.getConnection(url, user, pass);
            System.out.println("Connected as SYSTEM");
            Statement s = c.createStatement();
            ResultSet rs = s.executeQuery("SELECT table_name FROM user_tables ORDER BY table_name");
            System.out.println("Tables:");
            while (rs.next()) System.out.println(rs.getString(1));
            rs.close();
            s.close();
            c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
