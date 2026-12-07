package com.example.queryui;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// db connection settings
// the password lives in db.properties (not in git) - copy db.properties.example to start.
// host/port/database/username can also be overridden there.
public final class DbConfig {

    private static final Properties PROPS = loadProperties();

    // class azure mysql server (team 2)
    public static final String HOST     = PROPS.getProperty("host", "cis3270db.mysql.database.azure.com");
    public static final int    PORT     = Integer.parseInt(PROPS.getProperty("port", "3306"));
    public static final String DATABASE = PROPS.getProperty("database", "");
    public static final String USERNAME = PROPS.getProperty("username", "dbooker8");
    public static final String PASSWORD = PROPS.getProperty("password", "");

    private DbConfig() {
    }

    public static String jdbcUrl() {
        // azure requires an encrypted connection
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                + "?sslMode=REQUIRED&connectTimeout=30000";
    }

    // reads db.properties from the folder the app runs from
    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("db.properties"))) {
            props.load(in);
        } catch (IOException e) {
            // no file - connecting will fail with a login error
        }
        return props;
    }
}
