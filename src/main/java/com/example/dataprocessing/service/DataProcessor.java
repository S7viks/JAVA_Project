package com.example.dataprocessing.service;

import com.example.dataprocessing.model.DataModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DataProcessor class responsible for processing and analyzing data.
 * Demonstrates use of Java Collections (Lists, Maps) and Stream API.
 */
public class DataProcessor {
    private static final Logger logger = LoggerFactory.getLogger(DataProcessor.class);

    /**
     * Processes a list of data models and calculates statistics.
     * 
     * @param dataList List of DataModel objects to process
     * @return Map containing processed statistics
     */
    public Map<String, Object> processData(List<DataModel> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            logger.warn("Empty or null data list provided for processing");
            return new HashMap<>();
        }

        logger.info("Processing {} data records", dataList.size());

        Map<String, Object> statistics = new HashMap<>();

        // Calculate basic statistics using Stream API
        double sum = dataList.stream()
                .mapToDouble(DataModel::getValue)
                .sum();
        
        double average = dataList.stream()
                .mapToDouble(DataModel::getValue)
                .average()
                .orElse(0.0);
        
        double max = dataList.stream()
                .mapToDouble(DataModel::getValue)
                .max()
                .orElse(0.0);
        
        double min = dataList.stream()
                .mapToDouble(DataModel::getValue)
                .min()
                .orElse(0.0);

        // Group data by category using Map
        Map<String, List<DataModel>> dataByCategory = dataList.stream()
                .collect(Collectors.groupingBy(DataModel::getCategory));

        // Calculate statistics per category
        Map<String, Double> categoryAverages = new HashMap<>();
        for (Map.Entry<String, List<DataModel>> entry : dataByCategory.entrySet()) {
            double categoryAvg = entry.getValue().stream()
                    .mapToDouble(DataModel::getValue)
                    .average()
                    .orElse(0.0);
            categoryAverages.put(entry.getKey(), categoryAvg);
        }

        // Store statistics in map
        statistics.put("totalRecords", dataList.size());
        statistics.put("sum", sum);
        statistics.put("average", average);
        statistics.put("max", max);
        statistics.put("min", min);
        statistics.put("dataByCategory", dataByCategory);
        statistics.put("categoryAverages", categoryAverages);

        logger.info("Processing complete. Total records: {}, Average: {:.2f}", 
                   dataList.size(), average);

        return statistics;
    }

    /**
     * Filters data based on a minimum value threshold.
     * 
     * @param dataList List of DataModel objects to filter
     * @param minValue Minimum value threshold
     * @return Filtered list of DataModel objects
     */
    public List<DataModel> filterByMinValue(List<DataModel> dataList, double minValue) {
        return dataList.stream()
                .filter(data -> data.getValue() >= minValue)
                .collect(Collectors.toList());
    }

    /**
     * Sorts data by value in descending order.
     * 
     * @param dataList List of DataModel objects to sort
     * @return Sorted list of DataModel objects
     */
    public List<DataModel> sortByValueDescending(List<DataModel> dataList) {
        return dataList.stream()
                .sorted(Comparator.comparing(DataModel::getValue).reversed())
                .collect(Collectors.toList());
    }
}

