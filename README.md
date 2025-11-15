# Data Processing Application

A Java application that demonstrates collecting, processing, and displaying data automatically using modern Java technologies.

## Features

- **Object-Oriented Programming (OOP)**: Well-structured classes with encapsulation, inheritance concepts
- **Java Collections**: Extensive use of Lists, Maps, and Stream API for data management
- **Multithreading**: Parallel data collection using ExecutorService and Future
- **Exception Handling**: Comprehensive error handling throughout the application
- **JDBC & MySQL**: Database integration for persistent data storage
- **JavaFX UI**: Modern graphical interface with charts and tables
- **Logging**: Structured logging using SLF4J and Logback

## Technologies Used

- Java 17
- JavaFX 20
- MySQL 8.0
- Maven
- SLF4J & Logback
- JDBC

## Prerequisites

- Java Development Kit (JDK) 17 or higher
- Maven 3.6 or higher
- MySQL Server 8.0 or higher
- Git (for version control)

## Setup Instructions

### 1. Database Setup

1. Install and start MySQL Server
2. Create a database:
   ```sql
   CREATE DATABASE dataprocessing;
   ```
3. Update database credentials in `DatabaseConnection.java`:
   ```java
   private static final String DB_URL = "jdbc:mysql://localhost:3306/dataprocessing";
   private static final String DB_USER = "your_username";
   private static final String DB_PASSWORD = "your_password";
   ```

### 2. Build the Project

```bash
# Navigate to project directory
cd path/to/project

# Build the project
mvn clean compile

# Package the application
mvn package
```

### 3. Run the Application

#### Option 1: Using Maven
```bash
mvn javafx:run
```

#### Option 2: Using Java directly
```bash
java --module-path "path/to/javafx/lib" --add-modules javafx.controls,javafx.fxml,javafx.charts -cp target/classes com.example.dataprocessing.Main
```

## Project Structure

```
JAVA/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── example/
│       │           └── dataprocessing/
│       │               ├── Main.java                 # Application entry point
│       │               ├── model/
│       │               │   └── DataModel.java        # Data model class
│       │               ├── service/
│       │               │   ├── DataCollector.java    # Data collection service
│       │               │   ├── DataProcessor.java    # Data processing service
│       │               │   └── DataService.java      # Main service coordinator
│       │               ├── database/
│       │               │   ├── DatabaseConnection.java  # Database connection manager
│       │               │   └── DataDAO.java          # Data Access Object
│       │               └── ui/
│       │                   └── MainApplication.java  # JavaFX UI application
│       └── resources/
│           ├── application.properties
│           └── logback.xml
├── pom.xml                                           # Maven configuration
├── .gitignore
└── README.md
```

## Usage

1. **Collect Data**: Click "Collect Data" to gather sample data from multiple categories in parallel
2. **Process Data**: Click "Process Data" to analyze collected data and view statistics
3. **Load from Database**: Click "Load from Database" to retrieve previously saved data
4. **View Charts**: Switch to the "Charts" tab to see visual representations
5. **View Table**: Switch to the "Data Table" tab to see detailed data entries

## Key Concepts Demonstrated

### Object-Oriented Programming
- Classes and objects
- Encapsulation with getters/setters
- Constructor overloading
- Single Responsibility Principle

### Java Collections
- `ArrayList` for dynamic lists
- `HashMap` for key-value pairs
- `Stream API` for functional operations
- `Collectors` for grouping and aggregation

### Multithreading
- `ExecutorService` for thread pool management
- `Callable` and `Future` for asynchronous operations
- Parallel data collection
- Thread-safe operations

### Exception Handling
- Try-catch blocks
- Custom exception messages
- Resource cleanup with try-with-resources
- Graceful error handling

### JDBC & Database
- Connection management
- Prepared statements
- Batch operations
- Result set processing
- Transaction management

### JavaFX
- Scene and Stage management
- UI components (Buttons, Tables, Charts)
- Observable collections
- Event handling
- Background thread operations

## Code Quality

- Comprehensive comments and JavaDoc
- Organized package structure
- Consistent naming conventions
- Error logging
- Resource cleanup

## Version Control

This project uses Git for version control. Key practices:
- Meaningful commit messages
- Organized project structure
- `.gitignore` for excluding build artifacts

## Future Enhancements

- Add data export functionality (CSV, JSON)
- Implement data filtering and search
- Add more chart types
- Support for multiple database types
- Configuration file for database settings
- Unit tests

## License

This project is for educational purposes.

## Author

Created as a demonstration of Java programming skills and best practices.

