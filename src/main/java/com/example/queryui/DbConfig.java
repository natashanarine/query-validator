package com.example.queryui;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// db connection settings
// the password lives in db.properties (not in git) - copy db.properties.example to start
public final class DbConfig {

    // local mysql running on this machine
    // note: was supposed to be azure sql but my azure subscription wouldn't let me
    // create a database. tried google cloud sql next but my carrier kept changing my ip
    // so the firewall kept blocking me, so i had to pivot to mysql
    public static final String HOST     = "127.0.0.1";
    public static final int    PORT     = 3307;
    public static final String DATABASE = "dbo";
    public static final String USERNAME = "queryapp";
    public static final String PASSWORD = loadPassword();

    private DbConfig() {
    }

    public static String jdbcUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                + "?connectTimeout=30000";
    }

    // reads password=... from db.properties in the folder the app runs from
    private static String loadPassword() {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("db.properties"))) {
            props.load(in);
        } catch (IOException e) {
            return ""; // no file - connecting will fail with a login error
        }
        return props.getProperty("password", "");
    }
}
