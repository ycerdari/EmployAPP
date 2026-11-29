import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DbConfig {
    public static final String URL;
    public static final String USER;
    public static final String PASS;

    static {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Missing db.properties. Copy db.properties.example "
                    + "to db.properties and fill in your password.", e);
        }
        URL  = p.getProperty("db.url");
        USER = p.getProperty("db.user");
        PASS = p.getProperty("db.password");
    }
}