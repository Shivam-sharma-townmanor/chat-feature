# Deployment Guide

## Prerequisites

### System Requirements
- **Java**: 17 or higher
- **Maven**: 3.8 or higher
- **MongoDB**: 6.0 or higher
- **Redis**: 7.0 or higher
- **RAM**: 4GB minimum (8GB recommended)
- **CPU**: 2 cores minimum (4 cores recommended)

### External Services
- **AWS Account** with S3 access
- **Clerk Account** for authentication
- **Domain Name** (for production)
- **SSL Certificate** (for HTTPS)

---

## Development Environment Setup

### 1. Install Dependencies

#### Install MongoDB
```bash
# Windows (using Chocolatey)
choco install mongodb

# Start MongoDB
mongod --dbpath C:\data\db
```

#### Install Redis
```bash
# Windows (using Chocolatey)
choco install redis-64

# Start Redis
redis-server
```

### 2. Configure Environment Variables

Create `.env` file in project root:
```bash
# Database
MONGODB_URI=mongodb://localhost:27017/chat_db

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT
JWT_SECRET=your-super-secret-jwt-key-change-this-in-production-minimum-256-bits
JWT_EXPIRATION=86400000

# Clerk
CLERK_SECRET_KEY=sk_test_your_clerk_secret_key
CLERK_PUBLISHABLE_KEY=pk_test_your_clerk_publishable_key

# AWS S3
AWS_ACCESS_KEY=AKIA...
AWS_SECRET_KEY=your-secret-key
AWS_REGION=us-east-1
AWS_BUCKET_NAME=chat-app-dev

# Server
SERVER_PORT=8080
SOCKETIO_PORT=9092
```

### 3. Update application.properties

```properties
# Use environment variables
spring.data.mongodb.uri=${MONGODB_URI}
spring.data.redis.host=${REDIS_HOST}
spring.data.redis.port=${REDIS_PORT}
jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION}
clerk.secret.key=${CLERK_SECRET_KEY}
clerk.publishable.key=${CLERK_PUBLISHABLE_KEY}
aws.s3.access-key=${AWS_ACCESS_KEY}
aws.s3.secret-key=${AWS_SECRET_KEY}
aws.s3.region=${AWS_REGION}
aws.s3.bucket-name=${AWS_BUCKET_NAME}
server.port=${SERVER_PORT}
socketio.port=${SOCKETIO_PORT}
```

### 4. Build Project

```bash
mvn clean install -DskipTests
```

### 5. Run Application

```bash
mvn spring-boot:run
```

Verify:
- REST API: http://localhost:8080
- Socket.IO: ws://localhost:9092

---

## Production Deployment

### Option 1: Traditional Server (EC2, VPS)

#### 1. Prepare Server

```bash
# Update system
sudo apt update && sudo apt upgrade -y

# Install Java 17
sudo apt install openjdk-17-jdk -y

# Verify installation
java -version
```

#### 2. Install MongoDB

```bash
# Import MongoDB public key
wget -qO - https://www.mongodb.org/static/pgp/server-6.0.asc | sudo apt-key add -

# Create list file
echo "deb [ arch=amd64,arm64 ] https://repo.mongodb.org/apt/ubuntu focal/mongodb-org/6.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-6.0.list

# Install MongoDB
sudo apt update
sudo apt install -y mongodb-org

# Start MongoDB
sudo systemctl start mongod
sudo systemctl enable mongod
```

#### 3. Install Redis

```bash
sudo apt install redis-server -y
sudo systemctl start redis
sudo systemctl enable redis
```

#### 4. Deploy Application

```bash
# Create application directory
sudo mkdir -p /opt/chat-app
cd /opt/chat-app

# Copy JAR file
scp target/chat-0.0.1-SNAPSHOT.jar user@server:/opt/chat-app/

# Create systemd service
sudo nano /etc/systemd/system/chat-app.service
```

#### 5. Create Systemd Service File

```ini
[Unit]
Description=Chat Application
After=network.target

[Service]
Type=simple
User=chat
WorkingDirectory=/opt/chat-app
ExecStart=/usr/bin/java -jar /opt/chat-app/chat-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=chat-app

Environment="MONGODB_URI=mongodb://localhost:27017/chat_db"
Environment="REDIS_HOST=localhost"
Environment="REDIS_PORT=6379"
Environment="JWT_SECRET=your-production-secret"
Environment="CLERK_SECRET_KEY=sk_live_..."
Environment="AWS_ACCESS_KEY=AKIA..."
Environment="AWS_SECRET_KEY=..."
Environment="AWS_REGION=us-east-1"
Environment="AWS_BUCKET_NAME=chat-app-prod"

[Install]
WantedBy=multi-user.target
```

#### 6. Start Application

```bash
# Reload systemd
sudo systemctl daemon-reload

# Start application
sudo systemctl start chat-app

# Enable auto-start
sudo systemctl enable chat-app

# Check status
sudo systemctl status chat-app

# View logs
sudo journalctl -u chat-app -f
```

#### 7. Setup Nginx Reverse Proxy

```bash
sudo apt install nginx -y
sudo nano /etc/nginx/sites-available/chat-app
```

```nginx
# REST API
server {
    listen 80;
    server_name api.yourdomain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

# Socket.IO
server {
    listen 80;
    server_name socket.yourdomain.com;

    location / {
        proxy_pass http://localhost:9092;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/chat-app /etc/nginx/sites-enabled/

# Test configuration
sudo nginx -t

# Restart Nginx
sudo systemctl restart nginx
```

#### 8. Setup SSL with Let's Encrypt

```bash
# Install Certbot
sudo apt install certbot python3-certbot-nginx -y

# Obtain SSL certificates
sudo certbot --nginx -d api.yourdomain.com -d socket.yourdomain.com

# Auto-renewal
sudo certbot renew --dry-run
```

---

### Option 2: Docker Deployment

#### 1. Create Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy JAR file
COPY target/chat-0.0.1-SNAPSHOT.jar app.jar

# Expose ports
EXPOSE 8080 9092

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 2. Create docker-compose.yml

```yaml
version: '3.8'

services:
  mongodb:
    image: mongo:6.0
    container_name: chat-mongo
    restart: always
    ports:
      - "27017:27017"
    volumes:
      - mongodb_data:/data/db
    environment:
      MONGO_INITDB_DATABASE: chat_db

  redis:
    image: redis:7-alpine
    container_name: chat-redis
    restart: always
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

  chat-app:
    build: .
    container_name: chat-app
    restart: always
    ports:
      - "8080:8080"
      - "9092:9092"
    depends_on:
      - mongodb
      - redis
    environment:
      MONGODB_URI: mongodb://mongodb:27017/chat_db
      REDIS_HOST: redis
      REDIS_PORT: 6379
      JWT_SECRET: ${JWT_SECRET}
      CLERK_SECRET_KEY: ${CLERK_SECRET_KEY}
      CLERK_PUBLISHABLE_KEY: ${CLERK_PUBLISHABLE_KEY}
      AWS_ACCESS_KEY: ${AWS_ACCESS_KEY}
      AWS_SECRET_KEY: ${AWS_SECRET_KEY}
      AWS_REGION: ${AWS_REGION}
      AWS_BUCKET_NAME: ${AWS_BUCKET_NAME}

volumes:
  mongodb_data:
  redis_data:
```

#### 3. Build and Run

```bash
# Build image
docker-compose build

# Start services
docker-compose up -d

# View logs
docker-compose logs -f chat-app

# Stop services
docker-compose down
```

---

### Option 3: Kubernetes (AWS EKS)

#### 1. Create Kubernetes Deployment

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: chat-app
  labels:
    app: chat-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: chat-app
  template:
    metadata:
      labels:
        app: chat-app
    spec:
      containers:
      - name: chat-app
        image: your-registry/chat-app:latest
        ports:
        - containerPort: 8080
        - containerPort: 9092
        env:
        - name: MONGODB_URI
          valueFrom:
            secretKeyRef:
              name: chat-secrets
              key: mongodb-uri
        - name: REDIS_HOST
          value: "redis-service"
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: chat-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "2000m"
```

#### 2. Create Service

```yaml
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: chat-app-service
spec:
  type: LoadBalancer
  selector:
    app: chat-app
  ports:
  - name: http
    port: 80
    targetPort: 8080
  - name: websocket
    port: 9092
    targetPort: 9092
```

#### 3. Deploy to Kubernetes

```bash
# Apply configurations
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml

# Check status
kubectl get pods
kubectl get services

# View logs
kubectl logs -f deployment/chat-app
```

---

## Database Setup

### MongoDB Indexes

Run this script after first deployment:

```javascript
// Connect to MongoDB
use chat_db

// Users indexes
db.users.createIndex({ "clerkId": 1 }, { unique: true })
db.users.createIndex({ "email": 1 }, { unique: true })

// Clients indexes
db.clients.createIndex({ "clerkId": 1 }, { unique: true })
db.clients.createIndex({ "email": 1 }, { unique: true })

// Properties indexes
db.properties.createIndex({ "clientId": 1 })
db.properties.createIndex({ "isActive": 1 })

// Connections indexes
db.connections.createIndex({ "userId": 1, "propertyId": 1 }, { unique: true })
db.connections.createIndex({ "clientId": 1 })
db.connections.createIndex({ "status": 1 })
db.connections.createIndex({ "clientId": 1, "status": 1 })

// Chat rooms indexes
db.chat_rooms.createIndex({ "connectionId": 1 }, { unique: true })
db.chat_rooms.createIndex({ "userId": 1 })
db.chat_rooms.createIndex({ "clientId": 1 })
db.chat_rooms.createIndex({ "lastMessageAt": -1 })

// Messages indexes
db.messages.createIndex({ "chatId": 1, "createdAt": -1 })
db.messages.createIndex({ "senderId": 1 })
db.messages.createIndex({ "status": 1 })

// Notifications indexes
db.notifications.createIndex({ "userId": 1, "isRead": 1 })
db.notifications.createIndex({ "clientId": 1, "isRead": 1 })
db.notifications.createIndex({ "createdAt": -1 })
```

---

## Monitoring & Health Checks

### Health Check Endpoints

Add health check controller:

```java
@RestController
@RequestMapping("/health")
public class HealthController {
    
    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(status);
    }
}
```

### Monitoring Setup

```bash
# Install Prometheus
docker run -d -p 9090:9090 prom/prometheus

# Install Grafana
docker run -d -p 3000:3000 grafana/grafana
```

---

## Backup Strategy

### MongoDB Backup

```bash
# Daily backup script
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/backup/mongodb"
mongodump --uri="mongodb://localhost:27017/chat_db" --out="${BACKUP_DIR}/${DATE}"

# Compress
tar -czf "${BACKUP_DIR}/${DATE}.tar.gz" "${BACKUP_DIR}/${DATE}"
rm -rf "${BACKUP_DIR}/${DATE}"

# Delete backups older than 7 days
find "${BACKUP_DIR}" -type f -mtime +7 -delete
```

### Automated Backup (Cron)

```bash
# Edit crontab
crontab -e

# Add daily backup at 2 AM
0 2 * * * /opt/scripts/backup-mongodb.sh
```

---

## Performance Tuning

### JVM Optimization

```bash
# Production JVM flags
java -Xms2G -Xmx4G \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -XX:+HeapDumpOnOutOfMemoryError \
     -XX:HeapDumpPath=/var/log/chat-app \
     -jar chat-0.0.1-SNAPSHOT.jar
```

### MongoDB Tuning

```javascript
// Increase connection pool
mongodb.net.maxPoolSize=100
mongodb.net.minPoolSize=10

// Enable compression
mongodb.net.compressors=snappy,zlib
```

### Redis Tuning

```bash
# /etc/redis/redis.conf
maxmemory 2gb
maxmemory-policy allkeys-lru
tcp-backlog 511
timeout 0
```

---

## Troubleshooting

### Application won't start

```bash
# Check logs
sudo journalctl -u chat-app -n 100

# Check if ports are in use
sudo netstat -tulpn | grep 8080
sudo netstat -tulpn | grep 9092
```

### Database connection issues

```bash
# Test MongoDB connection
mongosh --eval "db.adminCommand('ping')"

# Check MongoDB status
sudo systemctl status mongod
```

### Socket.IO not connecting

```bash
# Check firewall
sudo ufw status
sudo ufw allow 9092/tcp

# Test Socket.IO port
telnet localhost 9092
```

---

## Rollback Procedure

```bash
# Stop current version
sudo systemctl stop chat-app

# Restore previous JAR
sudo cp /opt/chat-app/backups/chat-0.0.1-SNAPSHOT-previous.jar /opt/chat-app/chat-0.0.1-SNAPSHOT.jar

# Start application
sudo systemctl start chat-app

# Verify
sudo systemctl status chat-app
```

---

**Last Updated**: 2026-06-04
