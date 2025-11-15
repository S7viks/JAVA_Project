package com.example.dataprocessing.ui;

import com.example.dataprocessing.database.DatabaseConnection;
import com.example.dataprocessing.model.DataModel;
import com.example.dataprocessing.service.DataService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.Future;

/**
 * Main JavaFX Application class.
 * Demonstrates JavaFX UI with charts and tables.
 */
public class MainApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApplication.class);
    
    private DataService dataService;
    private ObservableList<DataModel> tableData;
    private TableView<DataModel> dataTable;
    private BarChart<String, Number> barChart;
    private PieChart pieChart;
    private Label statusLabel;
    private ProgressBar progressBar;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize database connection
            initializeDatabase();
            
            // Initialize data service
            dataService = new DataService();
            
            // Initialize UI components
            primaryStage.setTitle("Data Processing Application");
            primaryStage.setScene(createScene());
            primaryStage.setOnCloseRequest(e -> {
                if (dataService != null) {
                    dataService.shutdown();
                }
                DatabaseConnection.getInstance().closeConnection();
                Platform.exit();
            });
            
            primaryStage.show();
            logger.info("Application started successfully");
            
        } catch (Exception e) {
            logger.error("Error starting application", e);
            showErrorDialog("Application Error", "Failed to start application: " + e.getMessage());
        }
    }

    /**
     * Initializes the database connection and creates tables.
     */
    private void initializeDatabase() {
        try {
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            dbConnection.createTableIfNotExists();
            logger.info("Database initialized successfully");
        } catch (SQLException e) {
            logger.error("Database initialization failed", e);
            showErrorDialog("Database Error", 
                "Failed to connect to database. Please check your MySQL connection settings.\n" +
                "The application will continue but database features will be limited.");
        }
    }

    /**
     * Creates the main scene with all UI components.
     */
    private Scene createScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Top: Controls
        root.setTop(createControlPanel());

        // Center: Charts and Table
        TabPane tabPane = new TabPane();
        
        Tab chartTab = new Tab("Charts", createChartPane());
        chartTab.setClosable(false);
        
        Tab tableTab = new Tab("Data Table", createTablePane());
        tableTab.setClosable(false);
        
        tabPane.getTabs().addAll(chartTab, tableTab);
        root.setCenter(tabPane);

        // Bottom: Status bar
        root.setBottom(createStatusBar());

        return new Scene(root, 1200, 800);
    }

    /**
     * Creates the control panel with buttons.
     */
    private VBox createControlPanel() {
        VBox controlPanel = new VBox(10);
        controlPanel.setPadding(new Insets(10));
        controlPanel.setStyle("-fx-background-color: #f0f0f0;");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button collectButton = new Button("Collect Data");
        collectButton.setPrefWidth(150);
        collectButton.setOnAction(e -> handleCollectData());

        Button processButton = new Button("Process Data");
        processButton.setPrefWidth(150);
        processButton.setOnAction(e -> handleProcessData());

        Button loadButton = new Button("Load from Database");
        loadButton.setPrefWidth(150);
        loadButton.setOnAction(e -> handleLoadFromDatabase());

        Button clearButton = new Button("Clear Data");
        clearButton.setPrefWidth(150);
        clearButton.setOnAction(e -> handleClearData());

        buttonBox.getChildren().addAll(collectButton, processButton, loadButton, clearButton);
        controlPanel.getChildren().add(buttonBox);

        return controlPanel;
    }

    /**
     * Creates the chart pane with bar chart and pie chart.
     */
    private VBox createChartPane() {
        VBox chartPane = new VBox(20);
        chartPane.setPadding(new Insets(10));

        // Bar Chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Data Values by Category");
        barChart.setLegendVisible(true);
        barChart.setPrefHeight(300);

        // Pie Chart
        pieChart = new PieChart();
        pieChart.setTitle("Data Distribution by Category");
        pieChart.setPrefHeight(300);

        chartPane.getChildren().addAll(barChart, pieChart);
        return chartPane;
    }

    /**
     * Creates the table pane with data table.
     */
    private VBox createTablePane() {
        VBox tablePane = new VBox(10);
        tablePane.setPadding(new Insets(10));

        // Initialize table data
        tableData = FXCollections.observableArrayList();

        // Create table
        dataTable = new TableView<>(tableData);
        dataTable.setPrefHeight(700);

        // Create columns
        TableColumn<DataModel, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(80);

        TableColumn<DataModel, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryColumn.setPrefWidth(150);

        TableColumn<DataModel, Double> valueColumn = new TableColumn<>("Value");
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueColumn.setPrefWidth(120);
        valueColumn.setCellFactory(column -> new TableCell<DataModel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f", item));
                }
            }
        });

        TableColumn<DataModel, String> timestampColumn = new TableColumn<>("Timestamp");
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        timestampColumn.setPrefWidth(200);

        TableColumn<DataModel, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionColumn.setPrefWidth(300);

        dataTable.getColumns().addAll(idColumn, categoryColumn, valueColumn, timestampColumn, descriptionColumn);

        tablePane.getChildren().add(dataTable);
        return tablePane;
    }

    /**
     * Creates the status bar.
     */
    private HBox createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setPadding(new Insets(5));
        statusBar.setStyle("-fx-background-color: #e0e0e0;");

        statusLabel = new Label("Ready");
        progressBar = new ProgressBar();
        progressBar.setVisible(false);
        progressBar.setPrefWidth(200);

        statusBar.getChildren().addAll(statusLabel, progressBar);
        return statusBar;
    }

    /**
     * Handles the collect data button action.
     */
    private void handleCollectData() {
        updateStatus("Collecting data...", true);
        
        // Run collection in background thread to avoid blocking UI
        new Thread(() -> {
            try {
                List<String> categories = Arrays.asList("Sales", "Marketing", "Operations", "Support");
                List<DataModel> collectedData = dataService.collectDataParallel(categories, 10);
                
                // Update UI on JavaFX Application Thread
                Platform.runLater(() -> {
                    tableData.addAll(collectedData);
                    updateCharts(collectedData);
                    updateStatus("Collected " + collectedData.size() + " records", false);
                    
                    // Save to database asynchronously
                    Future<Integer> saveFuture = dataService.saveDataAsync(collectedData);
                    // Optionally wait for save to complete
                    new Thread(() -> {
                        try {
                            int saved = saveFuture.get();
                            Platform.runLater(() -> 
                                updateStatus("Collected " + collectedData.size() + " records, saved " + saved + " to database", false));
                        } catch (Exception e) {
                            logger.error("Error saving data", e);
                        }
                    }).start();
                });
                
            } catch (Exception e) {
                logger.error("Error collecting data", e);
                Platform.runLater(() -> {
                    updateStatus("Error collecting data", false);
                    showErrorDialog("Collection Error", "Failed to collect data: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Handles the process data button action.
     */
    private void handleProcessData() {
        if (tableData.isEmpty()) {
            showInfoDialog("No Data", "Please collect or load data first.");
            return;
        }

        updateStatus("Processing data...", true);
        
        new Thread(() -> {
            try {
                List<DataModel> dataList = new ArrayList<>(tableData);
                Map<String, Object> statistics = dataService.processData(dataList);
                
                Platform.runLater(() -> {
                    updateStatus("Processing complete", false);
                    showStatisticsDialog(statistics);
                });
                
            } catch (Exception e) {
                logger.error("Error processing data", e);
                Platform.runLater(() -> {
                    updateStatus("Error processing data", false);
                    showErrorDialog("Processing Error", "Failed to process data: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Handles the load from database button action.
     */
    private void handleLoadFromDatabase() {
        updateStatus("Loading data from database...", true);
        
        new Thread(() -> {
            try {
                List<DataModel> loadedData = dataService.loadDataFromDatabase();
                
                Platform.runLater(() -> {
                    tableData.clear();
                    tableData.addAll(loadedData);
                    updateCharts(loadedData);
                    updateStatus("Loaded " + loadedData.size() + " records from database", false);
                });
                
            } catch (Exception e) {
                logger.error("Error loading data from database", e);
                Platform.runLater(() -> {
                    updateStatus("Error loading data", false);
                    showErrorDialog("Load Error", "Failed to load data from database: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Handles the clear data button action.
     */
    private void handleClearData() {
        tableData.clear();
        barChart.getData().clear();
        pieChart.getData().clear();
        updateStatus("Data cleared", false);
    }

    /**
     * Updates the charts with new data.
     */
    private void updateCharts(List<DataModel> dataList) {
        if (dataList.isEmpty()) return;

        // Update Bar Chart
        Map<String, Double> categoryAverages = new HashMap<>();
        Map<String, Integer> categoryCounts = new HashMap<>();

        for (DataModel data : dataList) {
            String category = data.getCategory();
            categoryAverages.put(category, 
                categoryAverages.getOrDefault(category, 0.0) + data.getValue());
            categoryCounts.put(category, 
                categoryCounts.getOrDefault(category, 0) + 1);
        }

        // Calculate averages
        for (String category : categoryAverages.keySet()) {
            double avg = categoryAverages.get(category) / categoryCounts.get(category);
            categoryAverages.put(category, avg);
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Average Value");
        for (Map.Entry<String, Double> entry : categoryAverages.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        barChart.getData().clear();
        barChart.getData().add(series);

        // Update Pie Chart
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            pieData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        pieChart.setData(pieData);
    }

    /**
     * Updates the status label and progress bar.
     */
    private void updateStatus(String message, boolean showProgress) {
        statusLabel.setText(message);
        progressBar.setVisible(showProgress);
        if (showProgress) {
            progressBar.setProgress(-1); // Indeterminate progress
        } else {
            progressBar.setProgress(0);
        }
    }

    /**
     * Shows an error dialog.
     */
    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows an info dialog.
     */
    private void showInfoDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows a statistics dialog with processing results.
     */
    private void showStatisticsDialog(Map<String, Object> statistics) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Processing Statistics");
        alert.setHeaderText("Data Processing Results");
        
        StringBuilder content = new StringBuilder();
        content.append("Total Records: ").append(statistics.get("totalRecords")).append("\n");
        content.append("Sum: ").append(String.format("%.2f", statistics.get("sum"))).append("\n");
        content.append("Average: ").append(String.format("%.2f", statistics.get("average"))).append("\n");
        content.append("Maximum: ").append(String.format("%.2f", statistics.get("max"))).append("\n");
        content.append("Minimum: ").append(String.format("%.2f", statistics.get("min"))).append("\n");
        
        if (statistics.containsKey("categoryAverages")) {
            content.append("\nCategory Averages:\n");
            @SuppressWarnings("unchecked")
            Map<String, Double> categoryAverages = (Map<String, Double>) statistics.get("categoryAverages");
            for (Map.Entry<String, Double> entry : categoryAverages.entrySet()) {
                content.append("  ").append(entry.getKey()).append(": ")
                       .append(String.format("%.2f", entry.getValue())).append("\n");
            }
        }
        
        alert.setContentText(content.toString());
        alert.showAndWait();
    }
}

