# Remote Deployment Guide for Hibernate vs JdbcTemplate Benchmark

## Repository Naming Suggestion

**Recommended Repository Name**: `hibernate-jdbc-performance-benchmark`

**Alternative Names**:
- `spring-boot-database-performance-analyzer`
- `oracle-batch-processing-benchmark`
- `jpa-vs-jdbc-scalability-test`

## 🚀 Quick Remote Deployment

### Prerequisites on Remote Machine

1. **Java 21+**
   ```bash
   # Check Java version
   java -version

   # Install OpenJDK 21 if needed (Ubuntu/Debian)
   sudo apt update
   sudo apt install openjdk-21-jdk

   # Or Amazon Linux/RHEL
   sudo yum install java-21-openjdk-devel
   ```

2. **Maven 3.6+**
   ```bash
   # Check Maven version
   mvn -version

   # Install Maven (Ubuntu/Debian)
   sudo apt install maven

   # Or Amazon Linux/RHEL
   sudo yum install maven
   ```

3. **Docker (for Oracle Database)**
   ```bash
   # Install Docker
   curl -fsSL https://get.docker.com -o get-docker.sh
   sudo sh get-docker.sh
   sudo usermod -aG docker $USER

   # Install Docker Compose
   sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
   sudo chmod +x /usr/local/bin/docker-compose

   # Logout and login to apply docker group changes
   ```

### Step 1: Clone and Setup Repository

```bash
# Clone the repository
git clone <your-repo-url>
cd hibernate-jdbc-performance-benchmark

# Verify repository contents
ls -la
```

### Step 2: Start Oracle Database

```bash
# Start Oracle Database container
docker-compose up -d

# Wait for database to be ready (takes 2-3 minutes)
docker logs oracle-db-21c -f

# Look for: "DATABASE IS READY TO USE!"
```

### Step 3: Configure for Remote Environment

**Update `application-remote.yml` for remote database access:**

```bash
# Update the database IP address in application-remote.yml
# Change 192.168.2.4 to your database server IP
cat > src/main/resources/application-remote.yml << 'EOF'
spring:
  datasource:
    url: jdbc:oracle:thin:@192.168.2.4:1521:XE
    username: SYSTEM
    password: OraclePassword123
    driver-class-name: oracle.jdbc.OracleDriver
    hikari:
      maximum-pool-size: 10
      connection-timeout: 60000
      leak-detection-threshold: 120000
      data-source-properties:
        oracle.net.tcp_nodelay: true
        oracle.jdbc.defaultBatchValue: 5000
        oracle.net.CONNECT_TIMEOUT: 60000
        oracle.jdbc.ReadTimeout: 120000

  jpa:
    hibernate:
      ddl-auto: create-drop
    properties:
      hibernate:
        dialect: org.hibernate.dialect.OracleDialect
        jdbc:
          batch_size: 5000
          fetch_size: 5000
        order_inserts: true
        order_updates: true
        format_sql: false
    show-sql: false

logging:
  level:
    com.example.benchmark: INFO
    org.hibernate.SQL: WARN
    org.springframework.jdbc: WARN
EOF
```

### Step 4: Build and Run Benchmark

```bash
# Build the application
mvn clean compile

# Run with remote-optimized configuration
mvn spring-boot:run -Dspring-boot.run.profiles=remote

# Alternative: Build JAR and run
mvn clean package -DskipTests
java -Xmx2048m -Dspring.profiles.active=remote -jar target/benchmark-application-1.0-SNAPSHOT.jar
```

## 🌐 Network Latency Simulation

### Option 1: Use Different Cloud Regions

**AWS Example:**
- **Database**: EC2 in `us-east-1` (Virginia)
- **Application**: EC2 in `us-west-2` (Oregon)
- **Expected latency**: ~60-80ms

**Azure Example:**
- **Database**: VM in `East US`
- **Application**: VM in `West Europe`
- **Expected latency**: ~100-150ms

### Option 2: Use Network Latency Simulation Tools

**On Linux (using tc - traffic control):**

```bash
# Add 10ms latency to localhost (simulate remote database)
sudo tc qdisc add dev lo root netem delay 10ms

# Add 50ms latency for more extreme testing
sudo tc qdisc change dev lo root netem delay 50ms

# Remove latency simulation
sudo tc qdisc del dev lo root netem

# Monitor latency
ping -c 5 localhost
```

**Using Docker networks with latency:**

```bash
# Create network with latency simulation
docker network create --driver bridge \
  --opt com.docker.network.bridge.enable_icc=true \
  slow_network

# Run Oracle with network latency simulation
docker run -d --name oracle-slow \
  --network slow_network \
  -p 1521:1521 \
  -e ORACLE_PASSWORD=Oracle123 \
  gvenzl/oracle-xe:21-slim

# Use pumba to add network delay
docker run -d --name pumba \
  -v /var/run/docker.sock:/var/run/docker.sock \
  gaiaadm/pumba netem delay --duration 24h 50ms oracle-slow
```

### Option 3: Cloud Database Services

**Use actual remote database:**

```yaml
# Update application-remote.yml for cloud database
spring:
  datasource:
    url: jdbc:oracle:thin:@//your-cloud-db-host:1521/XEPDB1
    username: your_username
    password: your_password
```

**Popular cloud options:**
- **Oracle Cloud**: Always Free Autonomous Database
- **AWS RDS**: Oracle Express Edition
- **Azure SQL**: Oracle compatibility mode

## 📊 Monitoring Network Impact

### Add Network Timing to Benchmark

**Create NetworkAwareBenchmark:**

```java
@Service
public class NetworkAwareBenchmark {

    public void runNetworkLatencyTest() {
        // Measure connection establishment time
        long connectStart = System.currentTimeMillis();
        dataSource.getConnection().close();
        long connectTime = System.currentTimeMillis() - connectStart;

        System.out.println("Database connection time: " + connectTime + "ms");

        // Run regular benchmark with network timing
        runBenchmarkWithNetworkMetrics();
    }

    private void runBenchmarkWithNetworkMetrics() {
        System.out.println("=== NETWORK-AWARE BENCHMARK ===");
        System.out.println("Measuring database latency impact...");

        // Small batch test (more network roundtrips)
        testWithBatchSize(500, "Network-Heavy");

        // Large batch test (fewer network roundtrips)
        testWithBatchSize(10000, "Network-Optimized");
    }
}
```

### Monitor During Execution

```bash
# Monitor network latency to database
ping -c 100 your-database-host

# Monitor application performance
top -p $(pgrep java)

# Monitor database connections
docker exec oracle-db-21c sqlplus -s system/Oracle123@XE << 'EOF'
SELECT count(*) as active_connections
FROM v$session
WHERE status = 'ACTIVE';
EOF
```

## 🎯 Expected Results with Network Latency

### Baseline (Local) vs Network Latency Impact

| Scenario | Local (1ms) | 10ms Latency | 50ms Latency | Network Impact |
|----------|-------------|--------------|--------------|----------------|
| **Hibernate 1K batch** | 2.2s | 3-5s | 8-15s | 2-7x slower |
| **Hibernate 5K batch** | 2.3s | 2.5-3s | 4-6s | 1.5-3x slower |
| **JdbcTemplate 2K batch** | 1.1s | 1.5-2s | 3-5s | 1.5-4x slower |
| **JdbcTemplate 10K batch** | 1.1s | 1.2-1.5s | 2-3s | 1.2-2.5x slower |

### Key Insights You'll Discover

1. **Small batches suffer more** from network latency (more roundtrips)
2. **Large batches are more network-resilient** (fewer roundtrips)
3. **JdbcTemplate maintains advantage** even with network latency
4. **Optimal batch size increases** with network latency

## 🛠️ Troubleshooting Remote Deployment

### Common Issues and Solutions

**1. Oracle Database Connection Issues:**
```bash
# Check if Oracle is running
docker ps | grep oracle

# Check Oracle logs
docker logs oracle-db-21c

# Test connection manually
docker exec -it oracle-db-21c sqlplus system/Oracle123@XE
```

**2. Java Memory Issues:**
```bash
# Increase JVM memory for large datasets
export JAVA_OPTS="-Xmx4096m -Xms2048m"

# Or set in application
java -Xmx4096m -jar benchmark-application.jar
```

**3. Network Timeout Issues:**
```yaml
# Increase timeouts in application-remote.yml
spring:
  datasource:
    hikari:
      connection-timeout: 120000
      validation-timeout: 30000
```

**4. Firewall/Security Groups:**
```bash
# Ensure port 1521 is open
sudo ufw allow 1521

# For cloud: Configure security groups to allow:
# - Port 1521 (Oracle)
# - Port 22 (SSH)
# - Port 8080 (Spring Boot - if needed)
```

## 📈 Automating Remote Tests

### Create Test Automation Script

```bash
# Create run-remote-benchmark.sh
cat > run-remote-benchmark.sh << 'EOF'
#!/bin/bash

echo "=== Starting Remote Network Latency Benchmark ==="

# Start Oracle Database
echo "Starting Oracle Database..."
docker-compose up -d
sleep 60  # Wait for database startup

# Check database is ready
echo "Checking database connection..."
timeout 30 bash -c 'until docker exec oracle-db-21c sqlplus -s system/Oracle123@XE <<< "SELECT 1 FROM DUAL;" > /dev/null 2>&1; do sleep 2; done'

if [ $? -eq 0 ]; then
    echo "✅ Database is ready"
else
    echo "❌ Database failed to start"
    exit 1
fi

# Run benchmark with timestamp
echo "Starting benchmark at $(date)"
mvn spring-boot:run -Dspring-boot.run.profiles=remote 2>&1 | tee "benchmark-results-$(date +%Y%m%d-%H%M%S).log"

echo "✅ Benchmark completed at $(date)"
EOF

chmod +x run-remote-benchmark.sh
```

### Run Automated Test

```bash
# Execute automated benchmark
./run-remote-benchmark.sh

# Results will be saved in timestamped log file
ls -la benchmark-results-*.log
```

## 🎯 Repository Setup Commands

```bash
# If creating new repository
git remote add origin https://github.com/yourusername/hibernate-jdbc-performance-benchmark.git
git branch -M main
git push -u origin main

# Create README for repository
cat > README.md << 'EOF'
# Hibernate vs JdbcTemplate Performance Benchmark

Comprehensive performance analysis comparing Hibernate and JdbcTemplate batch processing
across multiple dataset sizes with Oracle Database 21c.

## Quick Start

1. Start Oracle Database: `docker-compose up -d`
2. Build application: `mvn clean compile`
3. Run benchmark: `mvn spring-boot:run`

## Results

- **JdbcTemplate**: 20-23x faster than Hibernate
- **Optimal batch size**: 2,000 records (47,619 rec/sec)
- **Network impact**: Large batches more resilient to latency

See [COMPREHENSIVE_SCALABILITY_BENCHMARK_RESULTS.md](COMPREHENSIVE_SCALABILITY_BENCHMARK_RESULTS.md) for detailed analysis.
EOF
```

This setup will allow you to accurately simulate the network conditions in your company environment and measure the real impact of network latency on database batch operations!