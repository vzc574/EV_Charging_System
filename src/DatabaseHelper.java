import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {

    private static final String DEFAULT_URL = "jdbc:oracle:thin:@localhost:1522:xe";
    private static final String DEFAULT_USER = "EV_USER";
    private static final String DEFAULT_PASS = "EV_PASS";

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            System.out.println("Oracle JDBC Driver not found.");
        }

        return DriverManager.getConnection(
            envOrDefault("EV_DB_URL", DEFAULT_URL),
            envOrDefault("EV_DB_USER", DEFAULT_USER),
            envOrDefault("EV_DB_PASS", DEFAULT_PASS)
        );
    }

    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    private String stationNameFromDisplay(String stationDisplay) {
        if (stationDisplay == null) {
            return "";
        }

        String value = stationDisplay.trim();

        if (value.contains(" - ")) {
            return value.substring(0, value.indexOf(" - ")).trim();
        }

        if (value.contains("|")) {
            return value.substring(0, value.indexOf("|")).trim();
        }

        return value;
    }

    // ================= LOGIN =================

    public String authenticate(String name, String password) {
        String sql =
            "SELECT TRIM(role) FROM users " +
            "WHERE LOWER(TRIM(name)) = LOWER(?) AND password = ?";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(name));
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ================= USER =================

    public boolean registerUser(
            int id,
            String name,
            String car,
            String charger,
            String password,
            String role
    ) {
        String sql =
            "INSERT INTO users " +
            "(user_id, name, car_model, charger_type, password, role) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, id);
            pstmt.setString(2, safe(name));
            pstmt.setString(3, safe(car));
            pstmt.setString(4, safe(charger));
            pstmt.setString(5, password);
            pstmt.setString(6, safe(role).toUpperCase());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(String name) {
        String sql =
            "DELETE FROM users WHERE LOWER(TRIM(name)) = LOWER(?)";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(name));
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getUserId(String username) {
        String sql =
            "SELECT user_id FROM users WHERE LOWER(TRIM(name)) = LOWER(?)";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(username));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public List<String> getAllUsers() {
        List<String> users = new ArrayList<>();

        String sql =
            "SELECT name, role FROM users ORDER BY name";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                users.add(
                    rs.getString("name") +
                    " (" +
                    rs.getString("role") +
                    ")"
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    // ================= STATION =================

    public boolean addChargingStation(String stationName, String location) {
        return addStation(
            stationName,
            location,
            0.0,
            0.0,
            "Fast Charger",
            5.0,
            0
        );
    }

    public boolean addChargingStation(
            String stationName,
            String location,
            String chargerType,
            double pricePerMinute
    ) {
        return addStation(
            stationName,
            location,
            0.0,
            0.0,
            chargerType,
            pricePerMinute,
            0
        );
    }

    public boolean addStation(
            String stationName,
            String location,
            double latitude,
            double longitude,
            String chargerType,
            double price,
            int ownerId
    ) {
        String sql =
            "INSERT INTO charging_stations " +
            "(station_id, station_name, location, latitude, longitude, charger_type, price_per_min, owner_id, status) " +
            "VALUES (session_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, 'Available')";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(stationName));
            pstmt.setString(2, safe(location));
            pstmt.setDouble(3, latitude);
            pstmt.setDouble(4, longitude);
            pstmt.setString(5, safe(chargerType));
            pstmt.setDouble(6, price);
            pstmt.setInt(7, ownerId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getAvailableStations() {
        List<String> stations = new ArrayList<>();

        String sql =
            "SELECT station_name, location, charger_type, price_per_min " +
            "FROM charging_stations " +
            "WHERE UPPER(TRIM(status)) = 'AVAILABLE' " +
            "AND station_name IS NOT NULL " +
            "ORDER BY station_name";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                stations.add(
                    rs.getString("station_name") +
                    " - " +
                    rs.getString("location") +
                    " | " +
                    rs.getString("charger_type") +
                    " | " +
                    rs.getDouble("price_per_min") +
                    " ETB/min"
                );
            }

            System.out.println("Available stations loaded: " + stations.size());

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stations;
    }

    public void updateStationStatus(String stationDisplayOrName, String newStatus) {
        String stationName = stationNameFromDisplay(stationDisplayOrName);

        String sql =
            "UPDATE charging_stations SET status = ? WHERE station_name = ?";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(newStatus));
            pstmt.setString(2, safe(stationName));
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<String> getAllStationDetails() {
        List<String> stations = new ArrayList<>();

        String sql =
            "SELECT station_name, location, charger_type, price_per_min, status " +
            "FROM charging_stations " +
            "ORDER BY station_name";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                stations.add(
                    rs.getString("station_name") +
                    " | " +
                    rs.getString("location") +
                    " | " +
                    rs.getString("charger_type") +
                    " | " +
                    rs.getDouble("price_per_min") +
                    " ETB/min | " +
                    rs.getString("status")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stations;
    }

    public List<String> getOwnerStations(int ownerId) {
        List<String> stations = new ArrayList<>();

        String sql =
            "SELECT station_name, location, status, charger_type, price_per_min " +
            "FROM charging_stations " +
            "WHERE owner_id = ? " +
            "ORDER BY station_name";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    stations.add(
                        rs.getString("station_name") +
                        " | " +
                        rs.getString("location") +
                        " | " +
                        rs.getString("status") +
                        " | " +
                        rs.getString("charger_type") +
                        " | " +
                        rs.getDouble("price_per_min") +
                        " ETB/min"
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stations;
    }

    public List<String> getAllStations() {
        return getAllStationDetails();
    }

    // ================= CHARGING SESSION =================

    public boolean startSession(
            String name,
            String car,
            String charger,
            java.time.LocalDateTime start
    ) {
        String stationName = stationNameFromDisplay(charger);

        if (stationName.isEmpty() || stationName.equalsIgnoreCase("null")) {
            System.out.println("Invalid station selected: " + charger);
            return false;
        }

        String sql =
            "INSERT INTO charging_sessions " +
            "(session_id, driver_name, car_model, charger_type, start_time, station_name) " +
            "VALUES (session_seq.NEXTVAL, ?, ?, ?, ?, ?)";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(name));
            pstmt.setString(2, safe(car));
            pstmt.setString(3, "Fast Charger");
            pstmt.setTimestamp(4, Timestamp.valueOf(start));
            pstmt.setString(5, stationName);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean stopSession(
            String name,
            java.time.LocalDateTime end,
            double cost
    ) {
        String sql =
            "UPDATE charging_sessions " +
            "SET end_time = ?, total_cost = ? " +
            "WHERE LOWER(TRIM(driver_name)) = LOWER(?) " +
            "AND end_time IS NULL";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setTimestamp(1, Timestamp.valueOf(end));
            pstmt.setDouble(2, cost);
            pstmt.setString(3, safe(name));

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getChargingHistory(String driverName) {
        List<String> history = new ArrayList<>();

        String sql =
            "SELECT station_name, start_time, end_time, total_cost " +
            "FROM charging_sessions " +
            "WHERE LOWER(TRIM(driver_name)) = LOWER(?) " +
            "ORDER BY start_time DESC";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(driverName));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    history.add(
                        "Station: " +
                        rs.getString("station_name") +
                        " | Start: " +
                        rs.getTimestamp("start_time") +
                        " | End: " +
                        rs.getTimestamp("end_time") +
                        " | Cost: " +
                        rs.getDouble("total_cost") +
                        " ETB"
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return history;
    }

    // ================= RESERVATION =================

    public boolean makeReservation(
            String driverName,
            String stationDisplay,
            java.time.LocalDateTime reserveTime
    ) {
        String stationName = stationNameFromDisplay(stationDisplay);

        String sql =
            "INSERT INTO reservations " +
            "(reservation_id, driver_name, station_name, reserve_time, status) " +
            "VALUES (session_seq.NEXTVAL, ?, ?, ?, 'Pending')";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(driverName));
            pstmt.setString(2, safe(stationName));
            pstmt.setTimestamp(3, Timestamp.valueOf(reserveTime));

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reserveStation(
            String username,
            String stationDisplay,
            String reserveTime
    ) {
        return makeReservation(
            username,
            stationDisplay,
            java.time.LocalDateTime.now().plusHours(1)
        );
    }

    public List<String> getReservationsForDriver(String driverName) {
        List<String> reservations = new ArrayList<>();

        String sql =
            "SELECT station_name, reserve_time, status " +
            "FROM reservations " +
            "WHERE LOWER(TRIM(driver_name)) = LOWER(?) " +
            "ORDER BY reserve_time DESC";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(driverName));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(
                        rs.getString("station_name") +
                        " | " +
                        rs.getTimestamp("reserve_time") +
                        " | " +
                        rs.getString("status")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reservations;
    }

    public List<String> getAllReservations() {
        List<String> rows = new ArrayList<>();

        String sql =
            "SELECT driver_name, station_name, reserve_time, status " +
            "FROM reservations " +
            "ORDER BY reserve_time DESC";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                rows.add(
                    rs.getString("driver_name") +
                    " | " +
                    rs.getString("station_name") +
                    " | " +
                    rs.getTimestamp("reserve_time") +
                    " | " +
                    rs.getString("status")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rows;
    }

    // ================= FEEDBACK =================

    public boolean addFeedback(
            String driverName,
            String stationDisplay,
            int rating,
            String feedbackText
    ) {
        String stationName = stationNameFromDisplay(stationDisplay);

        String sql =
            "INSERT INTO station_feedback " +
            "(feedback_id, driver_name, station_name, rating, feedback_text) " +
            "VALUES (session_seq.NEXTVAL, ?, ?, ?, ?)";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, safe(driverName));
            pstmt.setString(2, safe(stationName));
            pstmt.setInt(3, rating);
            pstmt.setString(4, safe(feedbackText));

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= PAYMENT =================

    public boolean processTelebirrPayment(
            String driverName,
            double amount,
            String phone
    ) {
        String transactionId = "TBR-" + System.currentTimeMillis();

        String sql =
            "INSERT INTO telebirr_payments " +
            "(trans_id, driver_name, amount, status, pay_time) " +
            "VALUES (?, ?, ?, 'SUCCESS', CURRENT_TIMESTAMP)";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, transactionId);
            pstmt.setString(2, safe(driverName));
            pstmt.setDouble(3, amount);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= REPORTS =================

    public List<String> getAllTransactions() {
        List<String> transactions = new ArrayList<>();

        String sql =
            "SELECT driver_name, total_cost, end_time, station_name " +
            "FROM charging_sessions " +
            "WHERE end_time IS NOT NULL " +
            "ORDER BY end_time DESC";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                transactions.add(
                    "Driver: " +
                    rs.getString("driver_name") +
                    " | Station: " +
                    rs.getString("station_name") +
                    " | Paid: " +
                    rs.getDouble("total_cost") +
                    " ETB | Date: " +
                    rs.getTimestamp("end_time")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }

    public double getTotalRevenue() {
        String sql =
            "SELECT NVL(SUM(total_cost), 0) FROM charging_sessions";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    public double getOwnerRevenue(int ownerId) {
        String sql =
            "SELECT NVL(SUM(s.total_cost), 0) " +
            "FROM charging_sessions s " +
            "JOIN charging_stations c ON s.station_name = c.station_name " +
            "WHERE c.owner_id = ?";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    public List<String> getOwnerTransactions(int ownerId) {
        List<String> transactions = new ArrayList<>();

        String sql =
            "SELECT s.driver_name, s.total_cost, s.end_time, s.station_name " +
            "FROM charging_sessions s " +
            "JOIN charging_stations c ON s.station_name = c.station_name " +
            "WHERE c.owner_id = ? " +
            "AND s.end_time IS NOT NULL " +
            "ORDER BY s.end_time DESC";

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(
                        "Driver: " +
                        rs.getString("driver_name") +
                        " | Station: " +
                        rs.getString("station_name") +
                        " | Paid: " +
                        rs.getDouble("total_cost") +
                        " ETB | Date: " +
                        rs.getTimestamp("end_time")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }

    public int countUsers() {
        return countTable("users");
    }

    public int countStations() {
        return countTable("charging_stations");
    }

    public int countReservations() {
        return countTable("reservations");
    }

    public int getTotalUsers() {
        return countUsers();
    }

    public int getTotalStations() {
        return countStations();
    }

    private int countTable(String tableName) {
        String sql = "SELECT COUNT(*) FROM " + tableName;

        try (
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    public List<String[]> getMapStations() {

    List<String[]> stations = new ArrayList<>();

    String sql =
        "SELECT station_name, latitude, longitude, status, charger_type, price_per_min " +
        "FROM charging_stations";

    try (
        Connection conn = getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery()
    ) {

        while (rs.next()) {

            String[] row = new String[] {
                rs.getString("station_name"),
                String.valueOf(rs.getDouble("latitude")),
                String.valueOf(rs.getDouble("longitude")),
                rs.getString("status"),
                rs.getString("charger_type"),
                String.valueOf(rs.getDouble("price_per_min"))
            };

            stations.add(row);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return stations;
}
    public String[] getProfile(String username) {
        String sql = "SELECT photo_path, bio, display_name FROM user_profiles WHERE LOWER(TRIM(user_name)) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new String[]{rs.getString("photo_path"), rs.getString("bio"), rs.getString("display_name")};
                }
            }
        } catch (SQLException e) {
            System.out.println("Profile table might not exist yet.");
        }
        return new String[]{null, "", username};
    }

    public boolean saveProfilePhoto(String username, String photoPath) {
        String sql = "UPDATE user_profiles SET photo_path = ? WHERE LOWER(TRIM(user_name)) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, photoPath);
            pstmt.setString(2, username.trim());
            if (pstmt.executeUpdate() == 0) {
                String insertSql = "INSERT INTO user_profiles (user_name, photo_path) VALUES (?, ?)";
                try (PreparedStatement insertPstmt = conn.prepareStatement(insertSql)) {
                    insertPstmt.setString(1, username.trim());
                    insertPstmt.setString(2, photoPath);
                    return insertPstmt.executeUpdate() > 0;
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveProfile(String username, String displayName, String bio) {
        String sql = "UPDATE user_profiles SET display_name = ?, bio = ? WHERE LOWER(TRIM(user_name)) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, displayName);
            pstmt.setString(2, bio);
            pstmt.setString(3, username.trim());
            if (pstmt.executeUpdate() == 0) {
                String insertSql = "INSERT INTO user_profiles (user_name, display_name, bio) VALUES (?, ?, ?)";
                try (PreparedStatement insertPstmt = conn.prepareStatement(insertSql)) {
                    insertPstmt.setString(1, username.trim());
                    insertPstmt.setString(2, displayName);
                    insertPstmt.setString(3, bio);
                    return insertPstmt.executeUpdate() > 0;
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}