package com.minishoppingbillingsystem.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class DBTest {
    public static void main(String[] args) {
        try {
            // optional: print the DBUtil values for debugging (be careful with passwords in logs)
            System.out.println("Trying to connect using DB URL in DBUtil...");
            Connection c = DBUtil.getConnection();
            DatabaseMetaData md = c.getMetaData();
            System.out.println("Connected to: " + md.getURL());
            System.out.println("Driver: " + md.getDriverName() + " v" + md.getDriverVersion());
            System.out.println("Database product: " + md.getDatabaseProductName() + " v" + md.getDatabaseProductVersion());
            c.close();
            System.out.println("Connection successful -- DBUtil works!");
        } catch (Exception e) {
            System.err.println("Connection failed — full stack trace below:");
            e.printStackTrace();
        }
    }
}
