import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseTest {
    // Correct connection details for your Oracle 11g (Port 1522)
    private static final String URL = "jdbc:oracle:thin:@localhost:1522:xe";
    private static final String USER = "EV_USER";
    private static final String PASS = "EV_PASS";

    public static void main(String[] args) {
        System.out.println("-------- Oracle JDBC Connection Testing ------");

        try {
            // Step 1: Load the Oracle Driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            System.out.println("Where is your Oracle JDBC Driver? Check your lib folder.");
            e.printStackTrace();
            return;
        }

        System.out.println("Oracle JDBC Driver Registered!");

        Connection connection = null;

        try {
            // Step 2: Attempt to establish connection
            connection = DriverManager.getConnection(URL, USER, PASS);

        } catch (SQLException e) {
            System.out.println("Connection Failed! Check if the Oracle Service is running.");
            e.printStackTrace();
            return;
        }

        if (connection != null) {
            System.out.println("----------------------------------------------");
            System.out.println("SUCCESS! You successfully connected to Oracle 11g.");
            System.out.println("The EV Charging System database is ready.");
            System.out.println("----------------------------------------------");
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Failed to make connection!");
        }
    }
}