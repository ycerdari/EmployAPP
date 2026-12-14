import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Single connection factory; credentials remain outside source control. */
public final class DbConfig {
    private DbConfig() {}

    public static Connection connect() throws SQLException {
        Properties p = new Properties();
        Path path = Path.of(System.getProperty("employapp.config", "db.properties"));
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
        } catch (IOException ex) {
            throw new SQLException("Cannot read database configuration. Copy db.properties.example to db.properties.", ex);
        }
        String url = p.getProperty("db.url");
        String user = p.getProperty("db.user");
        String pass = p.getProperty("db.password");
        if (url == null || url.isBlank() || user == null || user.isBlank() || pass == null)
            throw new SQLException("Database configuration requires db.url, db.user and db.password.");
        return DriverManager.getConnection(url, user, pass);
    }
}
