# WalletWatch - Personal Finance Management Application

A Java Swing application for managing personal finances with PostgreSQL database integration.

## Features

- User authentication and registration
- Income and expense tracking
- Monthly financial summaries with charts
- Category-based expense analysis
- Data persistence with PostgreSQL

## Prerequisites

- Java 11 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher

## Database Setup

1. **Install PostgreSQL** (if not already installed)
   - Download from: https://www.postgresql.org/download/
   - Follow installation instructions for your operating system

2. **Create Database**
   ```sql
   -- Connect to PostgreSQL as superuser
   psql -U postgres
   
   -- Create database
   CREATE DATABASE walletwatch;
   
   -- Exit psql
   \q
   ```

3. **Configure Database Connection**
   - Edit `database.properties` file:
   ```properties
   db.url=jdbc:postgresql://localhost:5432/walletwatch
   db.username=postgres
   db.password=your_postgres_password
   ```

## Building and Running

### Using Maven

1. **Compile the project:**
   ```bash
   mvn compile
   ```

2. **Run the application:**
   ```bash
   mvn exec:java
   ```

### Using Command Line

1. **Download PostgreSQL JDBC Driver:**
   - Download `postgresql-42.7.1.jar` from Maven Central
   - Place it in the project root directory

2. **Compile:**
   ```bash
   javac -cp "src/main/java;postgresql-42.7.1.jar" -d out src/main/java/com/walletwatch/*.java src/main/java/com/walletwatch/*/*.java
   ```

3. **Run:**
   ```bash
   java -cp "out;postgresql-42.7.1.jar" com.walletwatch.Main
   ```

## Application Usage

1. **First Run:**
   - The application will automatically create database tables
   - A demo user is created: `demo@wallet.watch` / `demo123`

2. **Login/Register:**
   - Use the demo credentials or create a new account
   - All data is stored in the PostgreSQL database

3. **Features:**
   - Add income and expense transactions
   - View monthly summaries with charts
   - Filter data by month
   - Export functionality (coming soon)

## Database Schema

- **users**: User accounts and authentication
- **expenses**: Expense transactions with categories
- **incomes**: Income transactions with sources

## Configuration

The application uses a `database.properties` file for database configuration:

```properties
db.url=jdbc:postgresql://localhost:5432/walletwatch
db.username=postgres
db.password=password
```

## Troubleshooting

1. **Database Connection Issues:**
   - Ensure PostgreSQL is running
   - Check database credentials in `database.properties`
   - Verify database exists: `psql -U postgres -c "\l"`

2. **JDBC Driver Issues:**
   - Ensure PostgreSQL JDBC driver is in classpath
   - Use Maven to automatically manage dependencies

3. **Compilation Issues:**
   - Ensure Java 11+ is installed
   - Check all source files are present

## Development

The application follows a layered architecture:

- **Model**: Data entities (User, Expense, Income)
- **DAO**: Data access objects for database operations
- **Controller**: Business logic and navigation
- **View**: Swing UI components

## License

This project is for educational purposes.

