# Hibernate vs JdbcTemplate Performance Benchmark

A Spring Boot application designed to benchmark the performance differences between Hibernate (JPA) and JdbcTemplate for data copying operations using Oracle Database.

## Overview

This project compares the performance of two popular Java database access approaches:
- **Hibernate/JPA**: Object-Relational Mapping (ORM) approach
- **JdbcTemplate**: Raw SQL approach

The benchmark involves copying 10,000 records between two tables using both batch and individual insert operations.

## Project Structure

```
src/
├── main/
│   ├── java/com/example/benchmark/
│   │   ├── entity/
│   │   │   ├── SourceData.java         # Source table entity
│   │   │   └── TargetData.java         # Target table entity
│   │   ├── repository/
│   │   │   ├── SourceDataRepository.java   # JPA repository for source data
│   │   │   └── TargetDataRepository.java   # JPA repository for target data
│   │   ├── service/
│   │   │   ├── HibernateDataService.java       # Hibernate-based operations
│   │   │   ├── JdbcDataService.java            # JdbcTemplate-based operations
│   │   │   ├── BenchmarkService.java           # Performance testing coordinator
│   │   │   └── DataInitializationService.java  # Test data generator
│   │   └── BenchmarkApplication.java   # Main application class
│   └── resources/
│       ├── application.yml             # Database and JPA configuration
│       └── data.sql                   # Database sequences
├── docker-compose.yml                 # Oracle Database container setup
└── pom.xml                           # Maven dependencies
```

## Database Schema

### Source Data Table
- `id` (Primary Key, Auto-increment)
- `name` (VARCHAR2(100))
- `email` (VARCHAR2(150))
- `department` (VARCHAR2(50))
- `salary` (NUMBER)
- `created_date` (TIMESTAMP)
- `status` (VARCHAR2(20))
- `description` (VARCHAR2(500))

### Target Data Table
- `id` (Primary Key, Auto-increment)
- `source_id` (NUMBER) - Reference to source record
- `name` (VARCHAR2(100))
- `email` (VARCHAR2(150))
- `department` (VARCHAR2(50))
- `salary` (NUMBER)
- `created_date` (TIMESTAMP)
- `status` (VARCHAR2(20))
- `description` (VARCHAR2(500))
- `copied_date` (TIMESTAMP) - When the record was copied

## Prerequisites

1. **Docker** - For running Oracle Database
2. **Java 17+** - For Spring Boot application
3. **Maven 3.6+** - For building the project

## Setup Instructions

### 1. Start Oracle Database

```bash
# Start Oracle Database container
docker-compose up -d

# Monitor container startup (first run takes several minutes)
docker logs -f oracle-xe
```

**Connection Details:**
- **URL**: `jdbc:oracle:thin:@//localhost:1521/XEPDB1`
- **Username**: `system`
- **Password**: `OraclePassword123`
- **Database**: `XEPDB1` (Pluggable Database)

### 2. Build and Run Application

```bash
# Build the project
mvn clean compile

# Run the benchmark
mvn spring-boot:run
```

## Benchmark Operations

The application performs four distinct tests:

### 1. Hibernate Batch Operations
- Reads all 10,000 records using JPA repository
- Copies data using `saveAll()` batch operation
- Measures read time and batch write time

### 2. Hibernate One-by-One Operations
- Reads all 10,000 records using JPA repository
- Copies data using individual `save()` calls
- Measures read time and individual write time

### 3. JdbcTemplate Batch Operations
- Reads all records using `queryForList()`
- Copies data using `batchUpdate()` with PreparedStatement
- Measures read time and batch write time

### 4. JdbcTemplate One-by-One Operations
- Reads all records using `queryForList()`
- Copies data using individual `update()` calls
- Measures read time and individual write time

## Expected Performance Characteristics

**Typically, you should observe:**

1. **JdbcTemplate Batch** - Fastest overall performance
2. **Hibernate Batch** - Good performance with ORM convenience
3. **JdbcTemplate Individual** - Slower than batch but faster than Hibernate individual
4. **Hibernate Individual** - Slowest due to ORM overhead and individual transactions

## Sample Output

```
=== Data Copy Benchmark: Hibernate vs JdbcTemplate ===

--- Hibernate Approach ---
Testing Hibernate batch operations:
  Read 10000 records in: 145 ms
  Batch write time: 1250 ms
  Total records copied: 10000
  Total time: 1395 ms

Testing Hibernate one-by-one operations:
  Read 10000 records in: 142 ms
  One-by-one write time: 8540 ms
  Total records copied: 10000
  Total time: 8682 ms

--- JdbcTemplate Approach ---
Testing JdbcTemplate batch operations:
  Read 10000 records in: 95 ms
  Batch write time: 450 ms
  Total records copied: 10000
  Total time: 545 ms

Testing JdbcTemplate one-by-one operations:
  Read 10000 records in: 92 ms
  One-by-one write time: 3200 ms
  Total records copied: 10000
  Total time: 3292 ms

=== Benchmark Complete ===
```

## Configuration Options

### Database Configuration (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/XEPDB1
    username: system
    password: OraclePassword123

  jpa:
    hibernate:
      ddl-auto: create-drop
    properties:
      hibernate:
        jdbc:
          batch_size: 50  # Hibernate batch size
```

### Performance Tuning Parameters

- **Hibernate Batch Size**: Configured in `application.yml` (default: 50)
- **JdbcTemplate Batch Size**: Uses full dataset for batch operations
- **Connection Pool**: Default HikariCP settings

## Test Data Generation

The application automatically generates 10,000 test records with:
- Random employee names and emails
- 8 different departments
- Salary ranges from $30,000 to $150,000
- Random creation dates within the last 2 years
- 4 different status values
- Randomized descriptions

## Key Learning Points

1. **Batch vs Individual Operations**: Batch operations are significantly faster
2. **ORM Overhead**: Hibernate has overhead but provides convenience and features
3. **Raw SQL Performance**: JdbcTemplate offers maximum performance for simple operations
4. **Memory Usage**: Consider memory implications when loading large datasets
5. **Transaction Management**: Both approaches benefit from proper transaction boundaries

## Troubleshooting

### Oracle Database Connection Issues
```bash
# Check if container is running
docker ps

# Check container logs
docker logs oracle-xe

# Test connection
sqlplus system/OraclePassword123@//localhost:1521/XEPDB1
```

### Application Issues
- Ensure Oracle database is fully started before running the application
- Check connection parameters in `application.yml`
- Verify Java 17+ is being used

## Further Enhancements

Potential improvements for more comprehensive benchmarking:
- Add connection pool size variations
- Test different batch sizes
- Include read-only query performance tests
- Add memory usage monitoring
- Test with different data sizes (1K, 50K, 100K records)
- Include complex join operations
- Add concurrent access testing