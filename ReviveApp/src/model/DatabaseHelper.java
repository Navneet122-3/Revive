package model;

import java.sql.*;
import java.io.File;
import java.util.logging.Logger;

/**
 * SQLite Database Helper class for REVIVE App.
 * Handles all database operations with proper commit/autocommit management.
 */
public class DatabaseHelper {
    private static final Logger logger = Logger.getLogger(DatabaseHelper.class.getName());
    private static final String DB_FILE_NAME = "revive.db";
    private static String dbPath = null;
    private static Connection connection = null;
    
    /**
     * Gets the absolute path to the database file.
     * Creates the database file in the ReviveApp directory (where the application runs).
     */
    private static String getDatabasePath() {
        if (dbPath == null) {
            // Get the current working directory (usually ReviveApp or project root)
            File currentDir = new File(System.getProperty("user.dir"));
            File dbFile;
            
            // If we're in the ReviveApp directory, use it directly
            if (currentDir.getName().equals("ReviveApp")) {
                dbFile = new File(currentDir, DB_FILE_NAME);
            } else {
                // Otherwise, look for ReviveApp subdirectory or use current directory
                File reviveAppDir = new File(currentDir, "ReviveApp");
                if (reviveAppDir.exists() && reviveAppDir.isDirectory()) {
                    dbFile = new File(reviveAppDir, DB_FILE_NAME);
                } else {
                    // Fallback: use current directory
                    dbFile = new File(currentDir, DB_FILE_NAME);
                }
            }
            
            dbPath = dbFile.getAbsolutePath();
            logger.info("Database path: " + dbPath);
            
            // Ensure parent directory exists
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
        }
        return dbPath;
    }
    
    /**
     * Gets or creates a SQLite database connection.
     * Ensures autoCommit is enabled for automatic transaction management.
     */
    public static Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }
        
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            
            String url = "jdbc:sqlite:" + getDatabasePath();
            connection = DriverManager.getConnection(url);
            
            // Enable autoCommit for automatic transaction management
            connection.setAutoCommit(true);
            
            logger.info("Connected to SQLite database at: " + getDatabasePath());
            logger.info("AutoCommit enabled: " + connection.getAutoCommit());
            
            // Initialize database schema
            initializeSchema();
            
            return connection;
        } catch (ClassNotFoundException e) {
            logger.severe("SQLite JDBC driver not found: " + e.getMessage());
            throw new SQLException("SQLite JDBC driver not found", e);
        } catch (SQLException e) {
            logger.severe("Failed to connect to database: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Initializes the database schema by creating necessary tables.
     */
    private static void initializeSchema() {
        try (Connection conn = getConnection()) {
            // Create users table
            String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "contact TEXT UNIQUE NOT NULL, " +
                    "role TEXT NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            // Create villages table
            String createVillages = "CREATE TABLE IF NOT EXISTS villages (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "state TEXT, " +
                    "district TEXT, " +
                    "latitude REAL, " +
                    "longitude REAL, " +
                    "gps_coords TEXT, " +
                    "resources_notes TEXT, " +
                    "revival_potential TEXT, " +
                    "created_by TEXT, " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            // Create forum_posts table
            String createForumPosts = "CREATE TABLE IF NOT EXISTS forum_posts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "author TEXT NOT NULL, " +
                    "content TEXT NOT NULL, " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createUsers);
                logger.info("Users table created/verified");
                
                stmt.execute(createVillages);
                logger.info("Villages table created/verified");
                
                stmt.execute(createForumPosts);
                logger.info("Forum posts table created/verified");
            }
            
            // Seed default admin user if not exists
            seedDefaultUser(conn);
            
        } catch (SQLException e) {
            logger.severe("Failed to initialize schema: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Seeds the database with a default admin user if it doesn't exist.
     */
    private static void seedDefaultUser(Connection conn) {
        try {
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE contact = 'admin'";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(checkAdmin)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertAdmin = "INSERT INTO users (name, contact, role, password) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(insertAdmin)) {
                        pstmt.setString(1, "Admin");
                        pstmt.setString(2, "admin");
                        pstmt.setString(3, "NGO");
                        pstmt.setString(4, "admin");
                        pstmt.executeUpdate();
                        logger.info("Default admin user created");
                    }
                }
            }
        } catch (SQLException e) {
            logger.warning("Failed to seed default user: " + e.getMessage());
        }
    }
    
    /**
     * Closes the database connection.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.warning("Error closing connection: " + e.getMessage());
            }
            connection = null;
        }
    }
    
    /**
     * QueryResult wrapper to keep PreparedStatement and ResultSet together.
     * Both must be closed by the caller.
     */
    public static class QueryResult implements AutoCloseable {
        private final PreparedStatement statement;
        private final ResultSet resultSet;
        
        public QueryResult(PreparedStatement statement, ResultSet resultSet) {
            this.statement = statement;
            this.resultSet = resultSet;
        }
        
        public ResultSet getResultSet() {
            return resultSet;
        }
        
        @Override
        public void close() throws SQLException {
            if (resultSet != null) resultSet.close();
            if (statement != null) statement.close();
        }
    }
    
    /**
     * Executes a SELECT query and returns a QueryResult wrapper.
     * Caller must close the QueryResult using try-with-resources.
     */
    public static QueryResult executeQuery(String sql, Object... params) throws SQLException {
        Connection conn = getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        
        logger.info("Executing query: " + sql + " with params: " + java.util.Arrays.toString(params));
        ResultSet rs = pstmt.executeQuery();
        return new QueryResult(pstmt, rs);
    }
    
    /**
     * Executes an INSERT, UPDATE, or DELETE statement.
     * Returns the number of rows affected.
     */
    public static int executeUpdate(String sql, Object... params) throws SQLException {
        Connection conn = getConnection();
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            logger.info("Executing update: " + sql + " with params: " + java.util.Arrays.toString(params));
            
            int rowsAffected = pstmt.executeUpdate();
            
            // Since autoCommit is true, changes are automatically committed
            // But we can explicitly commit for safety
            if (!conn.getAutoCommit()) {
                conn.commit();
            }
            
            logger.info("Update successful. Rows affected: " + rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.severe("Update failed: " + e.getMessage());
            if (!conn.getAutoCommit()) {
                conn.rollback();
            }
            throw e;
        }
    }
    
    /**
     * Village data model
     */
    public static class Village {
        public int id;
        public String name;
        public String state;
        public String district;
        public Double latitude;
        public Double longitude;
        public String gpsCoords;
        public String resourcesNotes;
        public String revivalPotential;
        public String createdBy;
        public String createdAt;
        
        @Override
        public String toString() {
            return String.format("Village{id=%d, name='%s', state='%s', district='%s'}", 
                    id, name, state, district);
        }
    }
    
    /**
     * Forum post data model
     */
    public static class ForumPost {
        public int id;
        public String author;
        public String content;
        public String createdAt;
    }
}

