# 🚀 Local Development Setup Guide

## Quick Start for Windows

This guide will help you run the chat system on your local Windows machine in **under 10 minutes**.

---

## 📋 Prerequisites

### Required Software
1. **Java 17** - [Download](https://www.oracle.com/java/technologies/downloads/#java17)
2. **MongoDB** - [Download](https://www.mongodb.com/try/download/community)
3. **Redis** (Optional for basic testing) - [Download](https://github.com/tporadowski/redis/releases)
4. **Maven** (Usually comes with IDE) - [Download](https://maven.apache.org/download.cgi)

---

## ⚡ Step-by-Step Setup

### Step 1: Install MongoDB

#### Option A: Using Installer
1. Download MongoDB Community Server from [MongoDB Download Center](https://www.mongodb.com/try/download/community)
2. Run installer (choose "Complete" installation)
3. Install as a Windows Service (check the box during installation)
4. MongoDB will start automatically

#### Option B: Manual Installation
1. Extract MongoDB to `C:\mongodb`
2. Create data directory: `mkdir C:\data\db`
3. Start MongoDB:
   ```cmd
   cd C:\mongodb\bin
   mongod --dbpath C:\data\db
   ```

**Verify MongoDB is Running:**
```cmd
mongosh
# Should connect successfully
```

---

### Step 2: Install Redis (Optional for local)

Redis is optional for basic local testing. Skip if you want to start quickly.

#### Using Pre-built Windows Version
1. Download from [Redis Windows](https://github.com/tporadowski/redis/releases)
2. Extract to `C:\redis`
3. Start Redis:
   ```cmd
   cd C:\redis
   redis-server.exe
   ```

**Note**: If you skip Redis, comment out Redis-related code in `application.properties`

---

### Step 3: Configure Application

Open `src/main/resources/application.properties` and update:

```properties
# MongoDB - Local
spring.data.mongodb.uri=mongodb://localhost:27017/chat_db

# Redis - Comment out if not installed
# spring.data.redis.host=localhost
# spring.data.redis.port=6379

# JWT - Use default for local
jwt.secret=my-local-secret-key-must-be-at-least-256-bits-long-for-hs256
jwt.expiration=86400000

# Clerk - Use test values for local (or skip authentication)
clerk.secret.key=test_key
clerk.publishable.key=test_key

# AWS S3 - Use local mock (files saved to temp directory)
aws.s3.access-key=local_test
aws.s3.secret-key=local_test
aws.s3.region=us-east-1
aws.s3.bucket-name=local-test-bucket

# Server Ports
server.port=8080
socketio.port=9092
```

---

### Step 4: Disable Security (Optional for Local Testing)

To skip authentication during local testing, update `SecurityConfig.java`:

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .authorizeHttpRequests(auth -> auth
            .anyRequest().permitAll()  // ← Changed: Allow all requests
        );
    
    return http.build();
}
```

---

### Step 5: Build the Project

Open Command Prompt in project directory:

```cmd
cd C:\Users\USER\Desktop\chat

# Clean and build
mvnw clean install -DskipTests
```

**If you get Maven errors:**
```cmd
# Download dependencies
mvnw dependency:resolve

# Try building again
mvnw clean package -DskipTests
```

---

### Step 6: Run the Application

```cmd
mvnw spring-boot:run
```

**Expected Output:**
```
...
2026-06-04 10:30:45.123  INFO --- [main] c.e.chat.ChatApplication: Started ChatApplication in 8.5 seconds
2026-06-04 10:30:45.456  INFO --- [main] c.e.chat.config.SocketIOConfig: Socket.IO server configured on 0.0.0.0:9092
2026-06-04 10:30:46.789  INFO --- [main] c.e.chat.socket.SocketIOEventHandler: Socket.IO server started successfully
```

✅ **Application is running!**

---

## 🧪 Test the Application

### 1. Health Check
```cmd
curl http://localhost:8080/health
```

Expected response:
```json
{
  "status": "UP",
  "timestamp": "2026-06-04T10:30:00"
}
```

---

### 2. Create a Test Connection

Using **PowerShell** or **Postman**:

```powershell
# Create test property first (simulate via MongoDB directly)
# Then create connection

Invoke-RestMethod -Uri "http://localhost:8080/api/connections" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"userId":"user123","propertyId":"prop456"}'
```

---

### 3. Test Socket.IO Connection

Create a simple HTML test file: `test-socket.html`

```html
<!DOCTYPE html>
<html>
<head>
    <title>Socket.IO Test</title>
    <script src="https://cdn.socket.io/4.5.4/socket.io.min.js"></script>
</head>
<body>
    <h1>Socket.IO Test</h1>
    <div id="status">Connecting...</div>
    <div id="messages"></div>

    <script>
        const socket = io('http://localhost:9092', {
            query: {
                token: 'test-token',
                userId: 'user123'
            }
        });

        socket.on('connect', () => {
            document.getElementById('status').textContent = 'Connected!';
            console.log('Connected to Socket.IO');
        });

        socket.on('disconnect', () => {
            document.getElementById('status').textContent = 'Disconnected';
        });

        socket.on('error', (error) => {
            console.error('Socket error:', error);
        });
    </script>
</body>
</html>
```

Open `test-socket.html` in browser to test WebSocket connection.

---

## 🗄️ Setup Test Data in MongoDB

### Using MongoDB Compass (GUI)

1. Download [MongoDB Compass](https://www.mongodb.com/try/download/compass)
2. Connect to `mongodb://localhost:27017`
3. Create database: `chat_db`
4. Insert test documents:

**Create Test User:**
```json
{
  "_id": "user123",
  "clerkId": "clerk_user123",
  "email": "testuser@example.com",
  "name": "Test User",
  "phoneNumber": "+1234567890",
  "isActive": true,
  "createdAt": {"$date": "2026-06-04T10:00:00Z"}
}
```

**Create Test Client:**
```json
{
  "_id": "client456",
  "clerkId": "clerk_client456",
  "email": "testclient@example.com",
  "name": "Test Client",
  "businessName": "Test Hotel",
  "phoneNumber": "+0987654321",
  "isActive": true,
  "createdAt": {"$date": "2026-06-04T10:00:00Z"}
}
```

**Create Test Property:**
```json
{
  "_id": "prop456",
  "clientId": "client456",
  "name": "Test Hotel",
  "address": "123 Test St",
  "city": "Test City",
  "country": "USA",
  "images": ["image1.jpg"],
  "isActive": true,
  "createdAt": {"$date": "2026-06-04T10:00:00Z"}
}
```

---

### Using MongoDB Shell (mongosh)

```bash
# Connect to MongoDB
mongosh

# Switch to chat_db
use chat_db

# Insert test user
db.users.insertOne({
  _id: "user123",
  clerkId: "clerk_user123",
  email: "testuser@example.com",
  name: "Test User",
  phoneNumber: "+1234567890",
  isActive: true,
  createdAt: new Date()
})

# Insert test client
db.clients.insertOne({
  _id: "client456",
  clerkId: "clerk_client456",
  email: "testclient@example.com",
  name: "Test Client",
  businessName: "Test Hotel",
  phoneNumber: "+0987654321",
  isActive: true,
  createdAt: new Date()
})

# Insert test property
db.properties.insertOne({
  _id: "prop456",
  clientId: "client456",
  name: "Test Hotel",
  address: "123 Test St",
  city: "Test City",
  country: "USA",
  images: ["image1.jpg"],
  isActive: true,
  createdAt: new Date()
})

# Verify data
db.users.find()
db.clients.find()
db.properties.find()
```

---

## 📱 Test API Endpoints

### Using PowerShell (Windows)

```powershell
# 1. Create Connection
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/connections" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"userId":"user123","propertyId":"prop456"}'

$connectionId = $response.id
Write-Host "Connection ID: $connectionId"

# 2. Approve Connection
Invoke-RestMethod -Uri "http://localhost:8080/api/connections/$connectionId/approve" `
  -Method PUT

# 3. Get Chat Rooms
Invoke-RestMethod -Uri "http://localhost:8080/api/chats/user/user123"

# 4. Send Message (get chatId from previous response)
Invoke-RestMethod -Uri "http://localhost:8080/api/messages" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{
    "chatId":"YOUR_CHAT_ID",
    "senderId":"user123",
    "senderType":"USER",
    "messageType":"TEXT",
    "content":"Hello, I want to book a room!"
  }'
```

---

### Using Postman

1. **Import Collection**: Create requests for each endpoint
2. **Set Base URL**: `http://localhost:8080`
3. **Test Endpoints**:

**POST** `http://localhost:8080/api/connections`
```json
{
  "userId": "user123",
  "propertyId": "prop456"
}
```

**GET** `http://localhost:8080/api/chats/user/user123`

**POST** `http://localhost:8080/api/messages`
```json
{
  "chatId": "chat001",
  "senderId": "user123",
  "senderType": "USER",
  "messageType": "TEXT",
  "content": "Hello!"
}
```

---

## 🔧 Troubleshooting

### Problem: Port 8080 already in use

**Solution 1**: Change port in `application.properties`
```properties
server.port=8081
```

**Solution 2**: Kill process using port 8080
```cmd
# Find process
netstat -ano | findstr :8080

# Kill process (replace PID with actual number)
taskkill /PID <PID> /F
```

---

### Problem: MongoDB connection refused

**Check if MongoDB is running:**
```cmd
# Check service
sc query MongoDB

# Start service if stopped
net start MongoDB
```

**Or start manually:**
```cmd
cd C:\mongodb\bin
mongod --dbpath C:\data\db
```

---

### Problem: Build fails with dependency errors

**Clear Maven cache and rebuild:**
```cmd
mvnw clean
rmdir /s /q %USERPROFILE%\.m2\repository\com\example
mvnw clean install -DskipTests
```

---

### Problem: Socket.IO won't start

**Check if port 9092 is available:**
```cmd
netstat -ano | findstr :9092
```

**Change Socket.IO port if needed:**
```properties
socketio.port=9093
```

---

## 🎯 Quick Testing Workflow

### Complete Flow Test

1. **Start Services**
   ```cmd
   # Terminal 1: MongoDB
   mongod --dbpath C:\data\db
   
   # Terminal 2: Application
   cd C:\Users\USER\Desktop\chat
   mvnw spring-boot:run
   ```

2. **Insert Test Data** (MongoDB Shell)
   ```bash
   mongosh
   use chat_db
   # Insert users, clients, properties (see above)
   ```

3. **Test Connection Flow**
   ```powershell
   # Create connection
   Invoke-RestMethod -Uri "http://localhost:8080/api/connections" `
     -Method POST -ContentType "application/json" `
     -Body '{"userId":"user123","propertyId":"prop456"}'
   ```

4. **Test Real-time Chat** (Open `test-socket.html` in browser)

---

## 📊 View Logs

### Application Logs
Check console output where you ran `mvnw spring-boot:run`

### MongoDB Logs
```cmd
# Default location
C:\Program Files\MongoDB\Server\6.0\log\mongod.log
```

### Enable Debug Logging
Add to `application.properties`:
```properties
logging.level.com.example.chat=DEBUG
```

---

## 🚫 Skip Features for Local Testing

### Disable Redis
Comment out in `application.properties`:
```properties
# spring.data.redis.host=localhost
# spring.data.redis.port=6379
# spring.cache.type=redis
```

And comment Redis usage in `SocketService.java`

### Disable File Upload (S3)
Just use local file paths or skip image testing initially

### Disable Authentication
Change `SecurityConfig.java` to:
```java
.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
```

---

## ✅ Verification Checklist

- [ ] MongoDB running on port 27017
- [ ] Application starts without errors
- [ ] REST API responds at http://localhost:8080/health
- [ ] Socket.IO server starts on port 9092
- [ ] Can create connection via API
- [ ] Can approve connection via API
- [ ] Chat room created automatically
- [ ] Can send message via API
- [ ] Socket.IO test page connects successfully

---

## 🎓 Next Steps

Once local testing is working:

1. ✅ Test all REST endpoints with Postman
2. ✅ Test Socket.IO events with test HTML page
3. ✅ Verify MongoDB data is being created correctly
4. ✅ Test message flow (send, receive, status updates)
5. ✅ Test connection approval workflow

---

## 📞 Need Help?

### Common Commands

```cmd
# Check if services are running
netstat -ano | findstr :8080    # Spring Boot
netstat -ano | findstr :9092    # Socket.IO
netstat -ano | findstr :27017   # MongoDB
netstat -ano | findstr :6379    # Redis

# View MongoDB data
mongosh
use chat_db
db.connections.find().pretty()
db.chat_rooms.find().pretty()
db.messages.find().pretty()

# Restart application
# Ctrl+C to stop, then:
mvnw spring-boot:run
```

---

**You're all set! Your chat system is ready for local development.** 🎉
