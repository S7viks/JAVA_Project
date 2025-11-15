package com.example.dataprocessing.service;

import com.example.dataprocessing.database.DataDAO;
import com.example.dataprocessing.model.DataModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * DataService class that coordinates data collection, processing, and storage.
 * Demonstrates multithreading using ExecutorService and Future.
 */
public class DataService {
    private static final Logger logger = LoggerFactory.getLogger(DataService.class);
    
    private final DataCollector dataCollector;
    private final DataProcessor dataProcessor;
    private final DataDAO dataDAO;
    private ExecutorService executorService;

    public DataService() {
        this.dataProcessor = new DataProcessor();
        this.dataDAO = new DataDAO();
        // Create thread pool for multithreading
        this.executorService = Executors.newFixedThreadPool(4);
    }

    /**
     * Collects data from multiple categories in parallel using multithreading.
     * 
     * @param categories List of categories to collect data for
     * @param recordsPerCategory Number of records to collect per category
     * @return Combined list of all collected data
     */
    public List<DataModel> collectDataParallel(List<String> categories, int recordsPerCategory) {
        logger.info("Starting parallel data collection for {} categories", categories.size());
        
        List<Future<List<DataModel>>> futures = new ArrayList<>();
        List<DataModel> allData = new ArrayList<>();

        // Submit collection tasks for each category (multithreading)
        for (String category : categories) {
            DataCollector collector = new DataCollector(recordsPerCategory, category);
            Future<List<DataModel>> future = executorService.submit(collector);
            futures.add(future);
        }

        // Collect results from all threads
        for (Future<List<DataModel>> future : futures) {
            try {
                List<DataModel> categoryData = future.get(); // Wait for thread to complete
                allData.addAll(categoryData);
                logger.info("Collected {} records from thread", categoryData.size());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Thread interrupted while collecting data", e);
            } catch (ExecutionException e) {
                logger.error("Error executing data collection task", e);
            }
        }

        logger.info("Parallel collection complete. Total records: {}", allData.size());
        return allData;
    }

    /**
     * Processes collected data and returns statistics.
     * 
     * @param dataList List of data to process
     * @return Map containing processing statistics
     */
    public Map<String, Object> processData(List<DataModel> dataList) {
        return dataProcessor.processData(dataList);
    }

    /**
     * Saves data to database in a separate thread (non-blocking).
     * 
     * @param dataList List of data to save
     * @return Future representing the save operation
     */
    public Future<Integer> saveDataAsync(List<DataModel> dataList) {
        return executorService.submit(() -> {
            try {
                return dataDAO.saveBatch(dataList);
            } catch (SQLException e) {
                logger.error("Error saving data to database", e);
                throw new RuntimeException("Database save failed", e);
            }
        });
    }

    /**
     * Loads data from database.
     * 
     * @return List of DataModel objects from database
     */
    public List<DataModel> loadDataFromDatabase() {
        try {
            return dataDAO.findAll();
        } catch (SQLException e) {
            logger.error("Error loading data from database", e);
            return new ArrayList<>();
        }
    }

    /**
     * Shuts down the executor service gracefully.
     * Should be called when the application is closing.
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            logger.info("Shutting down executor service...");
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
            logger.info("Executor service shut down");
        }
    }
}

