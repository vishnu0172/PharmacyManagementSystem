package com.pharmacy.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class TestDBConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");
        
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Successfully connected to the database!");
            
            // Get database metadata
            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("\nDatabase Details:");
            System.out.println("Database URL: " + metaData.getURL());
            System.out.println("Database Name: " + conn.getCatalog());
            System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
            System.out.println("Driver Name: " + metaData.getDriverName());
            System.out.println("Driver Version: " + metaData.getDriverVersion());
            
        } catch (SQLException e) {
            System.err.println("\nError connecting to database!");
            System.err.println("Error Message: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
        }
    }
}