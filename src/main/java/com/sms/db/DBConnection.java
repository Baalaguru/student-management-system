package com.sms.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() {
        createConnection();
    }

    public static synchronized Connection getConnection() {
        try {
            if (instance == null || instance.connection == null || instance.connection.isClosed()) {
                instance = new DBConnection();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            instance = new DBConnection();
        }

        return instance.connection;
    }

    public static synchronized Connection reconnect() {
        if (instance != null) {
            try {
                if (instance.connection != null && !instance.connection.isClosed()) {
                    instance.connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        instance = null;
        instance = new DBConnection();
        return instance.connection;
    }

    private void createConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Properties properties = loadProperties();
            String host = properties.getProperty("db.host");
            String port = properties.getProperty("db.port");
            String dbName = properties.getProperty("db.name");
            String user = properties.getProperty("db.user");
            String pass = properties.getProperty("db.password");
            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                    + "?useSSL=false&serverTimezone=UTC";

            connection = DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Properties loadProperties() throws IOException {
        Properties properties = new Properties();

        try (InputStream inputStream = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (inputStream == null) {
                throw new IOException("db.properties file not found in classpath");
            }
            properties.load(inputStream);
        }

        return properties;
    }
}
