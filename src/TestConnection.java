import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        try (Connection con = DbConfig.connect()) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

