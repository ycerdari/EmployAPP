import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mariadb://localhost:3306/hrdb";
        try (Connection con = DriverManager.getConnection(url, "root", "")) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

