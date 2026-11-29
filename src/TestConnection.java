import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASS)) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

