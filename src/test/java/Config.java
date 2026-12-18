import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {

    private static final Properties properties = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Can't read config.properties", e);
        }
    }

    public static String baseUrl() {
        return properties.getProperty("base.url");
    }

    public static String userName() {
        return properties.getProperty("auth.username");
    }

    public static String userPassword() {
        return properties.getProperty("auth.password");
    }
}
