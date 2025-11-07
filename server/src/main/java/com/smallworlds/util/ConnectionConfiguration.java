package com.smallworlds.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionConfiguration {
    public static final String SERVERIP = DotenvLoader.get("SERVERIP");
    public static final String LOCALIP = DotenvLoader.get("LOCALIP");
    public static final String TS_NAS = DotenvLoader.get("TS_NAS");
    public static final String LOCAL_NAS = DotenvLoader.get("LOCAL_NAS");
    public static final String WEBSITE = DotenvLoader.get("WEBSITE");
    public static final String LOCAL = DotenvLoader.get("LOCAL");
    public static final String WS_SECRET = DotenvLoader.get("WS_SECRET");

    public static Connection getConnection() {
        String dbHost = DotenvLoader.get("DB_HOST");
        String dbPort = DotenvLoader.get("DB_PORT");
        String dbName = DotenvLoader.get("DB_NAME");
        String dbUser = DotenvLoader.get("DB_USER");
        String dbPass = DotenvLoader.get("DB_PASS");

        String url = String.format("jdbc:mariadb://%s:%s/%s", dbHost, dbPort, dbName);

        try {
            return DriverManager.getConnection(url, dbUser, dbPass);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to obtain DB connection", e);
        }
    }
}
