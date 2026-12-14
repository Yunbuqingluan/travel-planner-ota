package edu.travel.platform.dao;
import java.sql.*;
import java.io.InputStream;
import java.util.Properties;
public final class DBUtil {
    private static final String URL;
    private static final String USER;
    private static final String PASS;
    static {
        try {
            Properties p = new Properties();
            InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("db.properties");
            p.load(in);
            URL = p.getProperty("db.url");
            USER = p.getProperty("db.user");
            PASS = p.getProperty("db.password");
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) { throw new RuntimeException("DB init failed", e); }
    }
    private DBUtil() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
