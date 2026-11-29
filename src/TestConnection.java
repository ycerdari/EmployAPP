import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mariadb://localhost:3306/hrdb?sslMode=trust";
        try (Connection con = DriverManager.getConnection(url, "hrapp", "Saysaysay#01")) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

