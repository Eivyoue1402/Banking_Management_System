package banking.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Holds PostgreSQL connection configuration loaded from db.properties.
 */
public class DatabaseConfig {
    public static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/banking_db";
    public static final String DEFAULT_USERNAME = "postgres";
    public static final String DEFAULT_PASSWORD = "postgres";

    private String url;
    private String username;
    private String password;
    private final File configFile;

    public DatabaseConfig() {
        this("db.properties");
    }

    public DatabaseConfig(String configPath) {
        this.configFile = new File(configPath);
        this.url = DEFAULT_URL;
        this.username = DEFAULT_USERNAME;
        this.password = DEFAULT_PASSWORD;
        load();
    }

    public DatabaseConfig(String url, String username, String password) {
        this.configFile = new File("db.properties");
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public void load() {
        if (!configFile.exists()) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(configFile)) {
            props.load(in);
            url = props.getProperty("db.url", DEFAULT_URL).trim();
            username = props.getProperty("db.username", DEFAULT_USERNAME).trim();
            password = props.getProperty("db.password", DEFAULT_PASSWORD);
        } catch (IOException e) {
            System.err.println("Warning: Could not read " + configFile.getPath() + ": " + e.getMessage());
        }
    }

    public void save() throws IOException {
        Properties props = new Properties();
        props.setProperty("db.url", url);
        props.setProperty("db.username", username);
        props.setProperty("db.password", password);
        try (FileOutputStream out = new FileOutputStream(configFile)) {
            props.store(out, "PostgreSQL Connection Settings for Banking Management System");
        }
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = (url != null) ? url.trim() : DEFAULT_URL;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = (username != null) ? username.trim() : DEFAULT_USERNAME;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = (password != null) ? password : "";
    }
}
