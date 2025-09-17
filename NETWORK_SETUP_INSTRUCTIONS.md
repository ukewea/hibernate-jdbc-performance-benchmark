# Network Setup for Remote Database Access

## 🌐 Overview

This guide explains how to set up the Oracle database on one machine (192.168.2.4) and run the benchmark application on a remote machine to simulate real-world network latency conditions.

## 🏠 Database Server Setup (192.168.2.4)

### 1. Configure Docker for External Access

The `docker-compose.yml` has been updated to bind to all network interfaces:

```yaml
ports:
  - "0.0.0.0:1521:1521"  # Oracle Database
  - "0.0.0.0:5500:5500"  # Oracle Enterprise Manager
```

### 2. Start Oracle Database

```bash
# On database server (192.168.2.4)
docker-compose up -d

# Wait for database to initialize (2-3 minutes)
docker logs -f oracle-xe

# Look for: "DATABASE IS READY TO USE!"
```

### 3. Verify External Access

```bash
# Test from database server
docker exec oracle-xe sqlplus system/OraclePassword123@XE

# Test external connectivity (from another machine)
telnet 192.168.2.4 1521
```

### 4. Configure Firewall (if needed)

```bash
# Ubuntu/Debian
sudo ufw allow 1521/tcp
sudo ufw allow from 192.168.0.0/16 to any port 1521

# CentOS/RHEL
sudo firewall-cmd --add-port=1521/tcp --permanent
sudo firewall-cmd --reload

# Or disable firewall temporarily for testing
sudo ufw disable  # Ubuntu
sudo systemctl stop firewalld  # CentOS
```

## 🖥️ Remote Application Setup

### 1. Prerequisites on Remote Machine

```bash
# Install Java 21
sudo apt update && sudo apt install openjdk-21-jdk maven

# Verify installation
java -version
mvn -version
```

### 2. Clone Repository (Remote Machine)

```bash
# Clone without database components
git clone <your-repo-url>
cd hibernate-jdbc-performance-benchmark

# Remove docker-compose.yml (not needed on app server)
rm docker-compose.yml
```

### 3. Configure Database Connection

The `application-remote.yml` is already configured for IP `192.168.2.4`:

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@192.168.2.4:1521:XE
    username: SYSTEM
    password: OraclePassword123
```

**If your database IP is different, update the file:**

```bash
# Update IP address in application-remote.yml
sed -i 's/192.168.2.4/YOUR_DATABASE_IP/g' src/main/resources/application-remote.yml
```

### 4. Test Database Connectivity

```bash
# Test network connectivity
ping 192.168.2.4
telnet 192.168.2.4 1521

# Test with Java (if tnsping available)
tnsping 192.168.2.4:1521
```

### 5. Run Remote Benchmark

```bash
# Build application
mvn clean compile

# Run with remote profile
mvn spring-boot:run -Dspring-boot.run.profiles=remote

# Alternative: Build JAR and run
mvn clean package -DskipTests
java -Dspring.profiles.active=remote -jar target/benchmark-application-*.jar
```

## 📊 Network Testing Scenarios

### Scenario 1: Same Subnet (Low Latency)
- **Database**: 192.168.2.4
- **Application**: 192.168.2.5
- **Expected Latency**: 1-2ms
- **Use Case**: LAN performance baseline

### Scenario 2: Different Subnets (Medium Latency)
- **Database**: 192.168.1.4
- **Application**: 192.168.2.5
- **Expected Latency**: 5-10ms
- **Use Case**: Cross-network performance

### Scenario 3: Cloud/WAN (High Latency)
- **Database**: On-premises (192.168.2.4)
- **Application**: Cloud instance
- **Expected Latency**: 50-100ms
- **Use Case**: Real-world WAN simulation

## 🔧 Troubleshooting

### 1. Connection Refused

```bash
# Check if Oracle is running
docker ps | grep oracle

# Check port binding
netstat -tuln | grep 1521

# Test from database server
docker exec oracle-xe sqlplus system/OraclePassword123@XE
```

### 2. Firewall Issues

```bash
# Check firewall status
sudo ufw status  # Ubuntu
sudo firewall-cmd --list-all  # CentOS

# Test connectivity
nc -zv 192.168.2.4 1521  # From remote machine
```

### 3. Oracle Listener Issues

```bash
# Check Oracle listener status
docker exec oracle-xe lsnrctl status

# Restart if needed
docker restart oracle-xe
```

### 4. Network Latency Verification

```bash
# Measure actual latency
ping -c 10 192.168.2.4

# Advanced network testing
mtr 192.168.2.4  # Install with: apt install mtr-tiny
```

## 📈 Expected Performance Changes

### Local vs Remote Performance Impact

| Batch Size | Local (1ms) | Remote 10ms | Remote 50ms | Impact |
|------------|-------------|-------------|-------------|---------|
| **Hibernate 500** | 4.8s | 6-8s | 12-20s | 1.5-4x |
| **Hibernate 1000** | 4.6s | 5-7s | 8-15s | 1.2-3x |
| **Hibernate 5000** | 4.7s | 5-6s | 6-10s | 1.1-2x |
| **JdbcTemplate 500** | 0.23s | 0.5-1s | 2-4s | 2-17x |
| **JdbcTemplate 2000** | 0.21s | 0.3-0.5s | 1-2s | 1.5-10x |
| **JdbcTemplate 5000** | 0.22s | 0.25-0.4s | 0.5-1s | 1.2-5x |

### Key Insights You'll Discover

1. **Small batches suffer more** from network latency
2. **Large batches are more network-resilient**
3. **JdbcTemplate maintains advantage** even with latency
4. **Network optimization becomes critical** for WAN

## 🚀 Automated Remote Testing

### Create Remote Test Script

```bash
# On remote machine, create test-remote-performance.sh
cat > test-remote-performance.sh << 'EOF'
#!/bin/bash

DB_HOST="192.168.2.4"

echo "=== Remote Database Performance Test ==="
echo "Database Server: $DB_HOST"

# Test network connectivity
echo "Testing network connectivity..."
ping -c 3 $DB_HOST

echo "Testing database port..."
timeout 5 bash -c "</dev/tcp/$DB_HOST/1521" && echo "Port 1521 accessible" || echo "Port 1521 blocked"

# Update configuration if needed
if [ "$1" != "" ]; then
    echo "Updating database IP to: $1"
    sed -i "s/192\.168\.2\.4/$1/g" src/main/resources/application-remote.yml
fi

# Run benchmark
echo "Starting remote benchmark..."
mvn spring-boot:run -Dspring-boot.run.profiles=remote 2>&1 | tee "remote-benchmark-$(date +%Y%m%d-%H%M%S).log"

echo "Benchmark completed. Results saved to remote-benchmark-*.log"
EOF

chmod +x test-remote-performance.sh
```

### Run Automated Test

```bash
# Test with default IP (192.168.2.4)
./test-remote-performance.sh

# Test with different IP
./test-remote-performance.sh 10.0.1.100
```

## 🔒 Security Considerations

### 1. Network Security

```bash
# Restrict Oracle access to specific networks
sudo ufw allow from 192.168.0.0/16 to any port 1521

# Or specific IP ranges
sudo ufw allow from 192.168.2.0/24 to any port 1521
```

### 2. Database Security

```yaml
# Consider using stronger passwords in production
spring:
  datasource:
    username: benchmark_user  # Create dedicated user
    password: SecurePassword123
```

### 3. SSL/TLS (Optional)

```yaml
# For production environments
spring:
  datasource:
    url: jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS=(PROTOCOL=tcps)(HOST=192.168.2.4)(PORT=2484))(CONNECT_DATA=(SERVICE_NAME=XE)))
```

## 📊 Performance Monitoring

### Database Server Monitoring

```bash
# Monitor Oracle container
docker stats oracle-xe

# Monitor database connections
docker exec oracle-xe sqlplus -s system/OraclePassword123@XE << 'EOF'
SELECT count(*) as connections FROM v$session WHERE status = 'ACTIVE';
SELECT username, count(*) FROM v$session GROUP BY username;
EOF
```

### Remote Application Monitoring

```bash
# Monitor Java application
top -p $(pgrep java)

# Monitor network usage
iftop  # Install with: apt install iftop
```

This setup will give you a realistic simulation of your company's environment where the database and application are separated by network distance!