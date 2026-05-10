import java.sql.*;
public class TempDBTest3 {
    public static void main(String[] args) {
        String url = "jdbc:oracle:thin:@localhost:1522:xe";
        String user = "EV_USER";
        String pass = "EV_PASS";
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection c = DriverManager.getConnection(url, user, pass);
            System.out.println("Connected as " + user);
            DatabaseMetaData md = c.getMetaData();
            ResultSet rs = md.getTables(null, user, "USERS", new String[]{"TABLE"});
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("FOUND TABLE: " + rs.getString("TABLE_NAME") + " schema=" + rs.getString("TABLE_SCHEM"));
            }
            rs.close();
            if (!found) {
                System.out.println("USERS table not found in " + user + " schema.");
            }
            Statement s = c.createStatement();
            try {
                ResultSet rs2 = s.executeQuery("SELECT column_name, data_type FROM all_tab_columns WHERE owner='EV_USER' AND table_name='USERS'");
                System.out.println("USERS columns:");
                while (rs2.next()) {
                    System.out.println(rs2.getString(1) + " " + rs2.getString(2));
                }
                rs2.close();
            } catch (SQLException e) {
                System.out.println("Column query failed: " + e.getMessage());
            }
            s.close();
            c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
