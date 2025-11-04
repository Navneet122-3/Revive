package model;

import java.sql.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Database abstraction layer for REVIVE App using SQLite.
 * All operations are persisted to the SQLite database.
 */
public class Database {
    private static final Logger logger = Logger.getLogger(Database.class.getName());
    private static boolean initialized = false;
    
    // Currently logged-in user for this session
    private static User currentUser = null;
    
    public static class User {
        public int id;
        public String name;
        public String contact;
        public String role;
        public String password;
    }
    
    /**
     * Initializes the database connection and schema.
     * This should be called once at application startup.
     */
    public static void initialize() {
        if (initialized) return;
        
        try {
            // Initialize database connection and schema
            DatabaseHelper.getConnection();
            initialized = true;
            logger.info("Database initialized successfully");
        } catch (SQLException e) {
            logger.severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Sets the current logged-in user.
     */
    public static void setCurrentUser(String contact) {
        try {
            String sql = "SELECT id, name, contact, role, password FROM users WHERE contact = ?";
            try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(sql, contact)) {
                ResultSet rs = qr.getResultSet();
                if (rs.next()) {
                    currentUser = new User();
                    currentUser.id = rs.getInt("id");
                    currentUser.name = rs.getString("name");
                    currentUser.contact = rs.getString("contact");
                    currentUser.role = rs.getString("role");
                    currentUser.password = rs.getString("password");
                    logger.info("Current user set: " + currentUser.contact);
                } else {
                    currentUser = null;
                }
            }
        } catch (SQLException e) {
            logger.severe("Failed to set current user: " + e.getMessage());
            currentUser = null;
        }
    }
    
    /**
     * Gets the currently logged-in user.
     */
    public static User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Gets the current user's display name.
     */
    public static String getCurrentUserName() {
        if (currentUser == null) return null;
        return currentUser.name != null && !currentUser.name.isEmpty() ? currentUser.name : currentUser.contact;
    }
    
    /**
     * Registers a new user in the database.
     * Returns true if successful, false if contact already exists or validation fails.
     */
    public static boolean registerUser(String name, String contact, String role, String password) {
        String normalizedName = name == null ? null : name.trim();
        String normalizedContact = contact == null ? null : contact.trim();
        String normalizedRole = role == null ? null : role.trim();
        String normalizedPassword = password == null ? null : password;

        if (normalizedContact == null || normalizedContact.isEmpty()) {
            logger.info("Registration failed: empty contact");
            return false;
        }
        if (normalizedPassword == null || normalizedPassword.isEmpty()) {
            logger.info("Registration failed: empty password");
            return false;
        }

        try {
            // Try direct insert; rely on UNIQUE constraint to prevent duplicates
            String insertSql = "INSERT INTO users (name, contact, role, password) VALUES (?, ?, ?, ?)";
            int rowsAffected = DatabaseHelper.executeUpdate(insertSql, normalizedName, normalizedContact, normalizedRole, normalizedPassword);
            if (rowsAffected > 0) {
                logger.info("User registered successfully: " + normalizedContact);
                return true;
            }
            return false;
        } catch (SQLException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("UNIQUE") && msg.contains("users") && msg.contains("contact")) {
                logger.info("Registration failed due to duplicate contact: " + normalizedContact);
                return false;
            }
            logger.severe("Failed to register user: " + msg);
            return false;
        }
    }

    /**
     * Updates basic village fields by ID. Returns true if any row updated.
     */
    public static boolean updateVillageBasic(int id, String name, String state, String district, String revivalPotential) {
        try {
            String sql = "UPDATE villages SET name = ?, state = ?, district = ?, revival_potential = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
            int rows = DatabaseHelper.executeUpdate(sql, name, state, district, revivalPotential, id);
            return rows > 0;
        } catch (SQLException e) {
            logger.severe("Failed to update village: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Authenticates a user by contact and password.
     * Returns true if credentials are valid.
     */
    public static boolean authUser(String contact, String password) {
        try {
            String sql = "SELECT COUNT(*) FROM users WHERE contact = ? AND password = ?";
            try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(sql, contact, password)) {
                ResultSet rs = qr.getResultSet();
                if (rs.next() && rs.getInt(1) > 0) {
                    logger.info("User authenticated: " + contact);
                    return true;
                }
            }
            logger.info("Authentication failed for: " + contact);
            return false;
        } catch (SQLException e) {
            logger.severe("Failed to authenticate user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Inserts a new village into the database.
     * Returns the generated village ID, or -1 on failure.
     */
    public static int insertVillage(String name, String state, String district, 
                                   String gpsCoords, String resourcesNotes, String revivalPotential) {
        try {
            String createdBy = getCurrentUserName();
            if (createdBy == null) createdBy = "Anonymous";
            
            // Parse GPS coordinates if provided
            Double latitude = null;
            Double longitude = null;
            if (gpsCoords != null && !gpsCoords.trim().isEmpty()) {
                try {
                    String[] coords = gpsCoords.split(",");
                    if (coords.length == 2) {
                        latitude = Double.parseDouble(coords[0].trim());
                        longitude = Double.parseDouble(coords[1].trim());
                    }
                } catch (NumberFormatException e) {
                    logger.warning("Invalid GPS coordinates format: " + gpsCoords);
                }
            }
            
            String sql = "INSERT INTO villages (name, state, district, latitude, longitude, " +
                        "gps_coords, resources_notes, revival_potential, created_by) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            int rowsAffected = DatabaseHelper.executeUpdate(sql, name, state, district, 
                    latitude, longitude, gpsCoords, resourcesNotes, revivalPotential, createdBy);
            
            if (rowsAffected > 0) {
                // Get the generated ID
                String getIdSql = "SELECT last_insert_rowid()";
                try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(getIdSql)) {
                    ResultSet rs = qr.getResultSet();
                    if (rs.next()) {
                        int villageId = rs.getInt(1);
                        logger.info("Village inserted successfully with ID: " + villageId);
                        return villageId;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            logger.severe("Failed to insert village: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
    
    /**
     * Gets all villages from the database.
     */
    public static List<DatabaseHelper.Village> getAllVillages() {
        List<DatabaseHelper.Village> villages = new ArrayList<>();
        try {
            String sql = "SELECT id, name, state, district, latitude, longitude, gps_coords, " +
                        "resources_notes, revival_potential, created_by, created_at " +
                        "FROM villages ORDER BY created_at DESC";
            try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(sql)) {
                ResultSet rs = qr.getResultSet();
                while (rs.next()) {
                    DatabaseHelper.Village v = new DatabaseHelper.Village();
                    v.id = rs.getInt("id");
                    v.name = rs.getString("name");
                    v.state = rs.getString("state");
                    v.district = rs.getString("district");
                    v.latitude = rs.getObject("latitude") != null ? rs.getDouble("latitude") : null;
                    v.longitude = rs.getObject("longitude") != null ? rs.getDouble("longitude") : null;
                    v.gpsCoords = rs.getString("gps_coords");
                    v.resourcesNotes = rs.getString("resources_notes");
                    v.revivalPotential = rs.getString("revival_potential");
                    v.createdBy = rs.getString("created_by");
                    v.createdAt = rs.getString("created_at");
                    villages.add(v);
                }
            }
            logger.info("Loaded " + villages.size() + " villages from database");
        } catch (SQLException e) {
            logger.severe("Failed to get villages: " + e.getMessage());
            e.printStackTrace();
        }
        return villages;
    }
    
    /**
     * Searches villages by state, district, and/or revival potential.
     */
    public static List<DatabaseHelper.Village> searchVillages(String state, String district, String potential) {
        List<DatabaseHelper.Village> villages = new ArrayList<>();
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT id, name, state, district, latitude, longitude, gps_coords, " +
                "resources_notes, revival_potential, created_by, created_at " +
                "FROM villages WHERE 1=1"
            );
            List<Object> params = new ArrayList<>();
            
            if (state != null && !state.trim().isEmpty()) {
                sql.append(" AND state LIKE ?");
                params.add("%" + state.trim() + "%");
            }
            if (district != null && !district.trim().isEmpty()) {
                sql.append(" AND district LIKE ?");
                params.add("%" + district.trim() + "%");
            }
            if (potential != null && !potential.trim().isEmpty() && !potential.equalsIgnoreCase("Any")) {
                sql.append(" AND revival_potential = ?");
                params.add(potential.trim());
            }
            
            sql.append(" ORDER BY created_at DESC");
            
            try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(sql.toString(), params.toArray())) {
                ResultSet rs = qr.getResultSet();
                while (rs.next()) {
                    DatabaseHelper.Village v = new DatabaseHelper.Village();
                    v.id = rs.getInt("id");
                    v.name = rs.getString("name");
                    v.state = rs.getString("state");
                    v.district = rs.getString("district");
                    v.latitude = rs.getObject("latitude") != null ? rs.getDouble("latitude") : null;
                    v.longitude = rs.getObject("longitude") != null ? rs.getDouble("longitude") : null;
                    v.gpsCoords = rs.getString("gps_coords");
                    v.resourcesNotes = rs.getString("resources_notes");
                    v.revivalPotential = rs.getString("revival_potential");
                    v.createdBy = rs.getString("created_by");
                    v.createdAt = rs.getString("created_at");
                    villages.add(v);
                }
            }
            logger.info("Search returned " + villages.size() + " villages");
        } catch (SQLException e) {
            logger.severe("Failed to search villages: " + e.getMessage());
            e.printStackTrace();
        }
        return villages;
    }
    
    /**
     * Deletes a village by ID.
     */
    public static boolean deleteVillage(int villageId) {
        try {
            String sql = "DELETE FROM villages WHERE id = ?";
            int rowsAffected = DatabaseHelper.executeUpdate(sql, villageId);
            if (rowsAffected > 0) {
                logger.info("Village deleted: ID " + villageId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.severe("Failed to delete village: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Inserts a forum post into the database.
     * Returns the generated post ID, or -1 on failure.
     */
    public static int insertForumPost(String author, String content) {
        try {
            String sql = "INSERT INTO forum_posts (author, content) VALUES (?, ?)";
            int rowsAffected = DatabaseHelper.executeUpdate(sql, author, content);
            
            if (rowsAffected > 0) {
                // Get the generated ID
                String getIdSql = "SELECT last_insert_rowid()";
                try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(getIdSql)) {
                    ResultSet rs = qr.getResultSet();
                    if (rs.next()) {
                        int postId = rs.getInt(1);
                        logger.info("Forum post inserted successfully with ID: " + postId);
                        return postId;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            logger.severe("Failed to insert forum post: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
    
    /**
     * Gets all forum posts from the database, ordered by most recent first.
     */
    public static List<DatabaseHelper.ForumPost> getAllForumPosts() {
        List<DatabaseHelper.ForumPost> posts = new ArrayList<>();
        try {
            String sql = "SELECT id, author, content, created_at FROM forum_posts ORDER BY created_at DESC";
            try (DatabaseHelper.QueryResult qr = DatabaseHelper.executeQuery(sql)) {
                ResultSet rs = qr.getResultSet();
                while (rs.next()) {
                    DatabaseHelper.ForumPost post = new DatabaseHelper.ForumPost();
                    post.id = rs.getInt("id");
                    post.author = rs.getString("author");
                    post.content = rs.getString("content");
                    post.createdAt = rs.getString("created_at");
                    posts.add(post);
                }
            }
            logger.info("Loaded " + posts.size() + " forum posts from database");
        } catch (SQLException e) {
            logger.severe("Failed to get forum posts: " + e.getMessage());
            e.printStackTrace();
        }
        return posts;
    }
    
    /**
     * Legacy method for backward compatibility.
     * Returns the SQLite connection.
     */
    public static Connection getConnection(String url, String user, String pass) {
        try {
            return DatabaseHelper.getConnection();
        } catch (SQLException e) {
            logger.severe("Failed to get connection: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Closes the database connection.
     * Should be called on application shutdown.
     */
    public static void close() {
        DatabaseHelper.closeConnection();
    }
}

