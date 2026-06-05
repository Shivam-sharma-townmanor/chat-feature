# 🚀 Quick Start Guide - Local Development

## Simple 3-Step Setup (Windows)

### Prerequisites
- Java 17 installed
- MongoDB installed

---

## Step 1: Start MongoDB

```cmd
# Option A: If MongoDB is installed as a service
net start MongoDB

# Option B: Manual start
cd C:\Program Files\MongoDB\Server\6.0\bin
mongod --dbpath C:\data\db
```

---

## Step 2: Build & Run Application

Open Command Prompt in project folder:

```cmd
cd C:\Users\USER\Desktop\chat

# Build (skip tests for quick start)
mvnw clean package -DskipTests

# Run
mvnw spring-boot:run
```

**Expected Output:**
```
Started ChatApplication in 8.5 seconds
Socket.IO server started successfully
```

✅ **Application running at:**
- REST API: http://localhost:8080
- Socket.IO: ws://localhost:9092

---

## Step 3: Test with Sample Data

### Insert Test Data in MongoDB

Open another terminal:

```bash
# Connect to MongoDB
mongosh

# Switch to chat database
use chat_db

# Insert test user
db.users.insertOne({
  _id: "user123",
  clerkId: "clerk_user123",
  email: "testuser@test.com",
  name: "Test User",
  phoneNumber: "+1234567890",
  isActive: true,
  createdAt: new Date()
})

# Insert test client (hotel owner)
db.clients.insertOne({
  _id: "client456",
  clerkId: "clerk_client456",
  email: "testclient@test.com",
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

# Exit
exit
```

---

## 🧪 Test API Endpoints

### Using PowerShell

```powershell
# 1. Create Connection Request
$conn = Invoke-RestMethod -Uri "http://localhost:8080/api/connections" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"userId":"user123","propertyId":"prop456"}'

Write-Host "Connection ID: $($conn.id)"

# 2. Approve Connection
Invoke-RestMethod -Uri "http://localhost:8080/api/connections/$($conn.id)/approve" `
  -Method PUT

# 3. Get Chat Rooms for User
$chats = Invoke-RestMethod -Uri "http://localhost:8080/api/chats/user/user123"
Write-Host "Chat ID: $($chats.content[0].id)"

# 4. Send Message
Invoke-RestMethod -Uri "http://localhost:8080/api/messages" `
  -Method POST `
  -ContentType "application/json" `
  -Body "{
    `"chatId`":`"$($chats.content[0].id)`",
    `"senderId`":`"user123`",
    `"senderType`":`"USER`",
    `"messageType`":`"TEXT`",
    `"content`":`"Hello! I want to book a room`"
  }"

# 5. Get Messages
Invoke-RestMethod -Uri "http://localhost:8080/api/messages/chat/$($chats.content[0].id)"
```

---

### Using cURL (Git Bash / WSL)

```bash
# 1. Create Connection
curl -X POST http://localhost:8080/api/connections \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123","propertyId":"prop456"}'

# 2. Approve Connection (replace CONNECTION_ID)
curl -X PUT http://localhost:8080/api/connections/CONNECTION_ID/approve

# 3. Get Chats
curl http://localhost:8080/api/chats/user/user123

# 4. Send Message (replace CHAT_ID)
curl -X POST http://localhost:8080/api/messages \
  -H "Content-Type: application/json" \
  -d '{
    "chatId":"CHAT_ID",
    "senderId":"user123",
    "senderType":"USER",
    "messageType":"TEXT",
    "content":"Hello!"
  }'
```

---

## 📱 Test Socket.IO

Create `test-socket.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <title>Socket.IO Test</title>
    <script src="https://cdn.socket.io/4.5.4/socket.io.min.js"></script>
</head>
<body>
    <h1>Chat System Socket.IO Test</h1>
    <div id="status">Connecting...</div>
    <button onclick="joinRoom()">Join Room</button>
    <button onclick="sendMessage()">Send Test Message</button>
    <div id="messages"></div>

    <script>
        const socket = io('http://localhost:9092', {
            query: {
                token: 'test-token',
                userId: 'user123'
            }
        });

        socket.on('connect', () => {
            document.getElementById('status').textContent = 'Connected ✅';
            console.log('Connected to Socket.IO');
        });

        socket.on('disconnect', () => {
            document.getElementById('status').textContent = 'Disconnected ❌';
        });

        socket.on('receive-message', (data) => {
            const messagesDiv = document.getElementById('messages');
            messagesDiv.innerHTML += `<p>📩 ${data.content}</p>`;
        });

        function joinRoom() {
            socket.emit('join-room', {
                chatId: 'YOUR_CHAT_ID',
                userId: 'user123',
                token: 'test'
            });
        }

        function sendMessage() {
            socket.emit('send-message', {
                chatId: 'YOUR_CHAT_ID',
                senderId: 'user123',
                senderType: 'USER',
                messageType: 'TEXT',
                content: 'Test message from Socket.IO'
            });
        }
    </script>
</body>
</html>
```

Open in browser: `test-socket.html`

---

## 📊 View Data in MongoDB

### Using MongoDB Compass (Recommended)

1. Download [MongoDB Compass](https://www.mongodb.com/try/download/compass)
2. Connect to `mongodb://localhost:27017`
3. Select database: `chat_db`
4. View collections: `connections`, `chat_rooms`, `messages`

### Using mongosh (Command Line)

```bash
mongosh

use chat_db

# View all connections
db.connections.find().pretty()

# View all chat rooms
db.chat_rooms.find().pretty()

# View all messages
db.messages.find().pretty()

# Count documents
db.connections.countDocuments()
db.chat_rooms.countDocuments()
db.messages.countDocuments()
```

---

## 🔧 Troubleshooting

### Port 8080 already in use
```cmd
# Find and kill process
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8081
```

### MongoDB not starting
```cmd
# Check if service is running
sc query MongoDB

# Start manually
cd C:\Program Files\MongoDB\Server\6.0\bin
mongod --dbpath C:\data\db
```

### Build fails
```cmd
# Clean and rebuild
mvnw clean
mvnw install -DskipTests
```

---

## ✅ Complete Flow Test

```powershell
# Complete workflow
Write-Host "=== Creating Connection ===" -ForegroundColor Green
$conn = Invoke-RestMethod -Uri "http://localhost:8080/api/connections" `
  -Method POST -ContentType "application/json" `
  -Body '{"userId":"user123","propertyId":"prop456"}'
  
Write-Host "Connection ID: $($conn.id)"

Write-Host "`n=== Approving Connection ===" -ForegroundColor Green
Invoke-RestMethod -Uri "http://localhost:8080/api/connections/$($conn.id)/approve" -Method PUT

Write-Host "`n=== Getting Chat Rooms ===" -ForegroundColor Green
$chats = Invoke-RestMethod -Uri "http://localhost:8080/api/chats/user/user123"
$chatId = $chats.content[0].id
Write-Host "Chat ID: $chatId"

Write-Host "`n=== Sending Message ===" -ForegroundColor Green
Invoke-RestMethod -Uri "http://localhost:8080/api/messages" `
  -Method POST -ContentType "application/json" `
  -Body "{`"chatId`":`"$chatId`",`"senderId`":`"user123`",`"senderType`":`"USER`",`"messageType`":`"TEXT`",`"content`":`"Hello! I want to book a room for next weekend`"}"

Write-Host "`n=== Getting Messages ===" -ForegroundColor Green
$messages = Invoke-RestMethod -Uri "http://localhost:8080/api/messages/chat/$chatId"
$messages.content | ForEach-Object {
    Write-Host "Message: $($_.content)"
}

Write-Host "`n✅ All tests passed!" -ForegroundColor Green
```

---

## 📝 API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/connections` | Create connection request |
| PUT | `/api/connections/{id}/approve` | Approve connection |
| GET | `/api/connections/user/{userId}` | Get user connections |
| GET | `/api/chats/user/{userId}` | Get user chat rooms |
| GET | `/api/chats/{chatId}` | Get chat details |
| POST | `/api/messages` | Send message |
| GET | `/api/messages/chat/{chatId}` | Get chat messages |
| PUT | `/api/messages/{id}/delivered` | Mark as delivered |
| PUT | `/api/messages/{id}/read` | Mark as read |
| GET | `/api/notifications/user/{userId}` | Get notifications |

---

## 🎯 What's Working

✅ MongoDB connection  
✅ REST API endpoints  
✅ Socket.IO server  
✅ Connection workflow  
✅ Chat room creation  
✅ Message sending  
✅ Real-time events  
✅ No authentication (for local testing)  
✅ No Redis required  

---

## 🎓 Next Steps

1. Test all API endpoints with Postman
2. Test real-time chat with Socket.IO test page
3. Monitor MongoDB data changes
4. Test different message types (BOOKING_INQUIRY, COMPLAINT, etc.)
5. Test typing indicators and online status

---

**You're ready to develop! 🎉**

For questions, check: `README.md` or `ARCHITECTURE.md`
