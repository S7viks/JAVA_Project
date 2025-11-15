package com.example.dataprocessing.database;

import com.example.dataprocessing.model.DataModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for database operations.
 * Demonstrates JDBC usage and exception handling.
 */
public class DataDAO {
    private static final Logger logger = LoggerFactory.getLogger(DataDAO.class);
    private final DatabaseConnection dbConnection;

    public DataDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Saves a DataModel to the database.
     * 
     * @param data DataModel to save
     * @return Generated ID of the saved record
     * @throws SQLException if save operation fails
     */
    public int save(DataModel data) throws SQLException {
        String insertSQL = """
            INSERT INTO data_entries (category, value, timestamp, description)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, data.getCategory());
            pstmt.setDouble(2, data.getValue());
            pstmt.setTimestamp(3, Timestamp.valueOf(data.getTimestamp()));
            pstmt.setString(4, data.getDescription());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Saving data failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    data.setId(id);
                    logger.debug("Data saved with ID: {}", id);
                    return id;
                } else {
                    throw new SQLException("Saving data failed, no ID obtained.");
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error saving data to database", e);
            throw e;
        }
    }

    /**
     * Saves multiple DataModel objects in a batch operation.
     * 
     * @param dataList List of DataModel objects to save
     * @return Number of records saved
     * @throws SQLException if batch save fails
     */
    public int saveBatch(List<DataModel> dataList) throws SQLException {
        String insertSQL = """
            INSERT INTO data_entries (category, value, timestamp, description)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            
            conn.setAutoCommit(false);
            
            for (DataModel data : dataList) {
                pstmt.setString(1, data.getCategory());
                pstmt.setDouble(2, data.getValue());
                pstmt.setTimestamp(3, Timestamp.valueOf(data.getTimestamp()));
                pstmt.setString(4, data.getDescription());
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);
            
            int savedCount = results.length;
            logger.info("Batch saved {} records to database", savedCount);
            return savedCount;
            
        } catch (SQLException e) {
            logger.error("Error in batch save operation", e);
            throw e;
        }
    }

    /**
     * Retrieves all data entries from the database.
     * 
     * @return List of DataModel objects
     * @throws SQLException if retrieval fails
     */
    public List<DataModel> findAll() throws SQLException {
        String selectSQL = "SELECT id, category, value, timestamp, description FROM data_entries ORDER BY timestamp DESC";
        List<DataModel> dataList = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSQL)) {
            
            while (rs.next()) {
                DataModel data = new DataModel(
                    rs.getInt("id"),
                    rs.getString("category"),
                    rs.getDouble("value"),
                    rs.getTimestamp("timestamp").toLocalDateTime(),
                    rs.getString("description")
                );
                dataList.add(data);
            }
            
            logger.info("Retrieved {} records from database", dataList.size());
            
        } catch (SQLException e) {
            logger.error("Error retrieving data from database", e);
            throw e;
        }
        
        return dataList;
    }

    /**
     * Retrieves data entries by category.
     * 
     * @param category Category to filter by
     * @return List of DataModel objects matching the category
     * @throws SQLException if retrieval fails
     */
    public List<DataModel> findByCategory(String category) throws SQLException {
        String selectSQL = "SELECT id, category, value, timestamp, description FROM data_entries WHERE category = ?";
        List<DataModel> dataList = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            
            pstmt.setString(1, category);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    DataModel data = new DataModel(
                        rs.getInt("id"),
                        rs.getString("category"),
                        rs.getDouble("value"),
                        rs.getTimestamp("timestamp").toLocalDateTime(),
                        rs.getString("description")
                    );
                    dataList.add(data);
                }
            }
            
            logger.info("Retrieved {} records for category: {}", dataList.size(), category);
            
        } catch (SQLException e) {
            logger.error("Error retrieving data by category", e);
            throw e;
        }
        
        return dataList;
    }

    /**
     * Deletes all data entries from the database.
     * 
     * @return Number of records deleted
     * @throws SQLException if deletion fails
     */
    public int deleteAll() throws SQLException {
        String deleteSQL = "DELETE FROM data_entries";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            int deletedCount = stmt.executeUpdate(deleteSQL);
            logger.info("Deleted {} records from database", deletedCount);
            return deletedCount;
            
        } catch (SQLException e) {
            logger.error("Error deleting data from database", e);
            throw e;
        }
    }
}

