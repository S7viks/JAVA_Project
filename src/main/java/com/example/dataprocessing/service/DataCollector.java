package com.example.dataprocessing.service;

import com.example.dataprocessing.model.DataModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;

/**
 * DataCollector class responsible for collecting data.
 * Demonstrates OOP and can be used with multithreading.
 */
public class DataCollector implements Callable<List<DataModel>> {
    private static final Logger logger = LoggerFactory.getLogger(DataCollector.class);
    
    private final int numberOfRecords;
    private final String category;
    private final Random random;

    /**
     * Constructor for DataCollector
     * @param numberOfRecords Number of records to collect
     * @param category Category of data to collect
     */
    public DataCollector(int numberOfRecords, String category) {
        this.numberOfRecords = numberOfRecords;
        this.category = category;
        this.random = new Random();
    }

    /**
     * Collects data and returns a list of DataModel objects.
     * This method simulates data collection from various sources.
     * 
     * @return List of collected DataModel objects
     */
    public List<DataModel> collect() {
        List<DataModel> dataList = new ArrayList<>();
        
        try {
            logger.info("Starting data collection for category: {}", category);
            
            for (int i = 0; i < numberOfRecords; i++) {
                // Simulate data collection delay
                Thread.sleep(50);
                
                // Generate sample data
                double value = random.nextDouble() * 100;
                String description = String.format("Data point %d for %s", i + 1, category);
                
                DataModel data = new DataModel(category, value, description);
                dataList.add(data);
            }
            
            logger.info("Collected {} records for category: {}", dataList.size(), category);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Data collection interrupted for category: {}", category, e);
            throw new RuntimeException("Data collection was interrupted", e);
        }
        
        return dataList;
    }

    /**
     * Call method for use with ExecutorService (multithreading)
     * @return List of collected DataModel objects
     */
    @Override
    public List<DataModel> call() throws Exception {
        return collect();
    }
}

