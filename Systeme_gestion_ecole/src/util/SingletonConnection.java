package util;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class SingletonConnection {
    private static Connection connect;

    private SingletonConnection() {
        try {
            // Essaie d'abord dans le classpath, puis en chemin relatif
            Properties props = new Properties();
            InputStream is = SingletonConnection.class.getClassLoader()
                                 .getResourceAsStream("conf.properties");
            if (is != null) {
                props.load(is);
            } else {
                props.load(new FileInputStream("conf.properties"));
            }
            String url      = props.getProperty("jdbc.url");
            String user     = props.getProperty("jdbc.user");
            String password = props.getProperty("jdbc.password");
            Class.forName("com.mysql.cj.jdbc.Driver");
            connect = DriverManager.getConnection(url, user, password);
            System.out.println("Connexion établie.");
        } catch (Exception e) {
            System.err.println("Erreur de connexion : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getInstance() {
        try {
            if (connect == null || connect.isClosed()) {
                new SingletonConnection();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connect;
    }
}
