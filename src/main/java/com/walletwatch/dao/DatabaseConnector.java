package com.walletwatch.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * DatabaseConnector handles PostgreSQL connection management and schema initialization.
 */
public class DatabaseConnector {
    private static final String CONFIG_FILE = "database.properties";
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/walletwatch";
    private static final String DEFAULT_USERNAME = "postgres";
    private static final String DEFAULT_PASSWORD = "Vamp@2102";
    
    private static DatabaseConnector instance;
    private String url;
    private String username;
    private String password;
    
    private DatabaseConnector() {
        loadConfiguration();
    }
    
    public static DatabaseConnector getInstance() {
        if (instance == null) {
            instance = new DatabaseConnector();
        }
        return instance;
    }
    
    private void loadConfiguration() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            this.url = props.getProperty("db.url", DEFAULT_URL);
            this.username = props.getProperty("db.username", DEFAULT_USERNAME);
            this.password = props.getProperty("db.password", DEFAULT_PASSWORD);
        } catch (IOException e) {
            System.out.println("Configuration file not found, using defaults");
            this.url = DEFAULT_URL;
            this.username = DEFAULT_USERNAME;
            this.password = DEFAULT_PASSWORD;
        }
    }
    
    public Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver not found", e);
        }
    }
    
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
    
    public void initializeDatabase() {
        try (Connection conn = getConnection()) {
            createTables(conn);
            System.out.println("Database initialized successfully");
            
            // Verify tables were created
            verifyTables(conn);
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void verifyTables(Connection conn) throws SQLException {
        String[] tables = {"users", "expenses", "incomes"};
        for (String table : tables) {
            String sql = "SELECT COUNT(*) FROM " + table;
            try (var stmt = conn.createStatement();
                 var rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("Table '" + table + "' exists with " + count + " records");
                }
            } catch (SQLException e) {
                System.err.println("Table '" + table + "' verification failed: " + e.getMessage());
            }
        }
    }
    
    private void createTables(Connection conn) throws SQLException {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
        "id SERIAL PRIMARY KEY, " +
        "name VARCHAR(100) NOT NULL, " +
        "email VARCHAR(100) UNIQUE NOT NULL, " +
        "password VARCHAR(200) NOT NULL, " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);" ;
        
        String createExpensesTable = "CREATE TABLE IF NOT EXISTS expenses (" +
        "id SERIAL PRIMARY KEY, " +
        "user_id INTEGER REFERENCES users(id) ON DELETE CASCADE, " +
        "category VARCHAR(50) NOT NULL, " +
        "amount NUMERIC(10,2) NOT NULL, " +
        "date DATE NOT NULL, " +
        "notes TEXT, " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);";
        
        String createIncomesTable = "CREATE TABLE IF NOT EXISTS incomes (" +
        "id SERIAL PRIMARY KEY, " +
        "user_id INTEGER REFERENCES users(id) ON DELETE CASCADE, " +
        "source VARCHAR(50) NOT NULL, " +
        "amount NUMERIC(10,2) NOT NULL, " +
        "date DATE NOT NULL, " +
        "notes TEXT, " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);";
        
        try (Statement stmt = conn.createStatement()) {
            System.out.println("Creating users table...");
            stmt.execute(createUsersTable);
            System.out.println("Creating expenses table...");
            stmt.execute(createExpensesTable);
            System.out.println("Creating incomes table...");
            stmt.execute(createIncomesTable);
            System.out.println("All tables created successfully");
        }
    }
}


