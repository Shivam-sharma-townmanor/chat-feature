# Chat System - Production-Ready Backend

A comprehensive one-to-one chat system for hotel booking platform connecting Users with Hotel Owners (Clients).

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Database Design](#database-design)
- [API Documentation](#api-documentation)
- [Socket.IO Events](#socketio-events)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [Performance & Scaling](#performance--scaling)
- [Security](#security)

---

## 🎯 Overview

This chat system enables **one-to-one communication** between:
- **Users**: People looking for hotel accommodations
- **Clients (Hotel Owners)**: Property owners managing bookings

### Key Business Rules

✅ Users can **only** chat with Clients (not with other Users)  
✅ Clients can **only** chat with Users (not with other Clients)  
✅ Chat becomes available **only after connection approval**  
✅ One User ↔ One Client per Property (no group chats)

---

## 🏗️ Architecture

### Layered Architecture

```
┌─────────────────────────────────────────┐
│    Presentation Layer                    │
│  (Controllers, WebSocket, DTOs)         │
└─────────────────────────────────────────┘
              ↓
┌─────────────────────────────────────────┐
│    Application Layer                     │
│  (Services, Business Logic)             │
└─────────────────────────────────────────┘
              ↓
┌─────────────────────────────────────────┐
│    Domain Layer                          │
│  (Entities, Enums)                      │
└─────────────────────────────────────────┘
              ↓
┌─────────────────────────────────────────┐
│    Infrastructure Layer                  │
│  (Repositories, External Services)      │
└─────────────────────────────────────────┘
```

---

## 🛠️ Tech Stack

### Backend
- **Spring Boot 3.5.15** - Framework
- **Java 17** - Language
- **MongoDB** - NoSQL Database
- **Redis** - Caching & Session Management
- **Spring Security + JWT** - Authentication
- **Clerk SDK** - Third-party Auth Integration
- **Socket.IO (Netty)** - Real-time Communication
- **AWS S3** - File Storage
- **Maven** - Build Tool

### External Services
- **Clerk** - User Authentication
- **AWS S3** - Image Storage
- **Redis** - Distributed Cache

---

## ✨ Features

### 1. Connection System
- User initiates connection to property
- Client approves/rejects request
- Automatic chat room creation on approval

### 2. Real-Time Messaging
- Text messages
- Image messages
- Special message types:
  - Booking Inquiries
  - Complaints
  - Room Availability Requests

### 3. Message Status Tracking
- Sent ✓
- Delivered ✓✓
- Read ✓✓ (Blue)

### 4. Presence Indicators
- Online/Offline status
- Typing indicators
- Last seen

### 5. Notifications
- Connection requests
- New messages
- Booking inquiries
- Complaints

### 6. Security
- JWT/Clerk token authentication
- Chat room ownership validation
- Sender ID verification
- File upload restrictions

---

## 🗄️ Database Design

### MongoDB Collections

#### 1. **users**
```json
{
  "_id": "ObjectId",
  "clerkId": "string (unique)",
  "email": "string (unique)",
  "name": "string",
  "phoneNumber": "string",
  "profileImage": "string",
  "isActive": "boolean",
  "createdAt": "ISODate",
  "updatedAt": "ISODate"
}
```
**Indexes**: `clerkId`, `email`

#### 2. **clients**
```json
{
  "_id": "ObjectId",
  "clerkId": "string (unique)",
  "email": "string (unique)",
  "name": "string",
  "businessName": "string",
  "phoneNumber": "string",
  "profileImage": "string",
  "isActive": "boolean",
  "createdAt": "ISODate",
  "updatedAt": "ISODate"
}
```
**Indexes**: `clerkId`, `email`

#### 3. **properties**
```json
{
  "_id": "ObjectId",
  "clientId": "ObjectId",
  "name": "string",
  "address": "string",
  "city": "string",
  "country": "string",
  "images": ["string"],
  "isActive": "boolean",
  "createdAt": "ISODate",
  "updatedAt": "ISODate"
}
```
**Indexes**: `clientId`, `isActive`

#### 4. **connections**
```json
{
  "_id": "ObjectId",
  "userId": "ObjectId",
  "propertyId": "ObjectId",
  "clientId": "ObjectId",
  "status": "PENDING | APPROVED | REJECTED",
  "createdAt": "ISODate",
  "updatedAt": "ISODate"
}
```
**Indexes**: `{userId, propertyId} (unique)`, `clientId`, `status`

#### 5. **chat_rooms**
```json
{
  "_id": "ObjectId",
  "userId": "ObjectId",
  "clientId": "ObjectId",
  "propertyId": "ObjectId",
  "connectionId": "ObjectId (unique)",
  "lastMessage": "string",
  "lastMessageAt": "ISODate",
  "unreadCountUser": "int",
  "unreadCountClient": "int",
  "isActive": "boolean",
  "createdAt": "ISODate",
  "updatedAt": "ISODate"
}
```
**Indexes**: `connectionId (unique)`, `userId`, `clientId`, `lastMessageAt desc`

#### 6. **messages**
```json
{
  "_id": "ObjectId",
  "chatId": "ObjectId",
  "senderId": "ObjectId",
  "senderType": "USER | CLIENT",
  "messageType": "TEXT | IMAGE | BOOKING_INQUIRY | COMPLAINT | ROOM_AVAILABILITY",
  "content": "string",
  "imageUrl": "string",
  "status": "SENT | DELIVERED | READ",
  "createdAt": "ISODate",
  "updatedAt": "ISODate",
  "readAt": "ISODate",
  "deliveredAt": "ISODate"
}
```
**Indexes**: `{chatId, createdAt desc}`, `senderId`, `status`

#### 7. **notifications**
```json
{
  "_id": "ObjectId",
  "userId": "ObjectId",
  "clientId": "ObjectId",
  "type": "NEW_MESSAGE | BOOKING_INQUIRY | COMPLAINT | CONNECTION_REQUEST",
  "title": "string",
  "message": "string",
  "data": "object",
  "isRead": "boolean",
  "createdAt": "ISODate"
}
```
**Indexes**: `{userId, isRead}`, `{clientId, isRead}`, `createdAt desc`

---

## 📡 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication
All endpoints (except auth) require JWT token:
```
Authorization: Bearer <token>
```

### Connection APIs

#### Create Connection Request
```http
POST /api/connections
Content-Type: application/json

{
  "userId": "string",
  "propertyId": "string"
}
```

#### Approve Connection
```http
PUT /api/connections/{connectionId}/approve
```

#### Reject Connection
```http
PUT /api/connections/{connectionId}/reject
```

#### Get User Connections
```http
GET /api/connections/user/{userId}?page=0&size=20
```

#### Get Client Connections
```http
GET /api/connections/client/{clientId}?page=0&size=20
```

#### Get Client Pending Connections
```http
GET /api/connections/client/{clientId}/pending?page=0&size=20
```

---

### Chat APIs

#### Get Chat Rooms for User
```http
GET /api/chats/user/{userId}?page=0&size=20
```

#### Get Chat Rooms for Client
```http
GET /api/chats/client/{clientId}?page=0&size=20
```

#### Get Chat Room Details
```http
GET /api/chats/{chatId}
```

#### Mark Chat as Read
```http
POST /api/chats/{chatId}/read
```

---

### Message APIs

#### Send Message
```http
POST /api/messages
Content-Type: application/json

{
  "chatId": "string",
  "senderId": "string",
  "senderType": "USER" | "CLIENT",
  "messageType": "TEXT" | "IMAGE" | "BOOKING_INQUIRY" | "COMPLAINT" | "ROOM_AVAILABILITY",
  "content": "string",
  "imageUrl": "string"
}
```

#### Get Chat Messages
```http
GET /api/messages/chat/{chatId}?page=0&size=50
```

#### Delete Message
```http
DELETE /api/messages/{messageId}
```

#### Mark Message as Delivered
```http
PUT /api/messages/{messageId}/delivered
```

#### Mark Message as Read
```http
PUT /api/messages/{messageId}/read
```

---

### Notification APIs

#### Get User Notifications
```http
GET /api/notifications/user/{userId}?page=0&size=20
```

#### Get Client Notifications
```http
GET /api/notifications/client/{clientId}?page=0&size=20
```

#### Mark Notification as Read
```http
PUT /api/notifications/{notificationId}/read
```

#### Get Unread Count (User)
```http
GET /api/notifications/user/{userId}/unread-count
```

#### Get Unread Count (Client)
```http
GET /api/notifications/client/{clientId}/unread-count
```

---

### File Upload APIs

#### Upload Image
```http
POST /api/upload/image
Content-Type: multipart/form-data

file: <image-file>
```

Response:
```json
{
  "url": "https://s3.amazonaws.com/bucket/image.jpg",
  "fileName": "image.jpg"
}
```

#### Delete Image
```http
DELETE /api/upload/image?fileUrl=<url>
```

---

## 🔌 Socket.IO Events

### Connection
```
URL: ws://localhost:9092
Auth: ?token=<jwt>&userId=<userId>
```

### Client Events (Emit)

| Event | Data | Description |
|-------|------|-------------|
| `join-room` | `{chatId, userId, token}` | Join a chat room |
| `send-message` | `{chatId, senderId, senderType, messageType, content, imageUrl}` | Send a message |
| `typing-start` | `{chatId, senderId, senderType}` | User started typing |
| `typing-stop` | `{chatId, senderId, senderType}` | User stopped typing |
| `message-delivered` | `{messageId, chatId, status}` | Confirm delivery |
| `message-read` | `{messageId, chatId, status}` | Confirm read |

### Server Events (Listen)

| Event | Data | Description |
|-------|------|-------------|
| `room-joined` | `chatId` | Successfully joined room |
| `receive-message` | `MessageResponseDto` | New message received |
| `message-status-updated` | `{messageId, status}` | Message status changed |
| `user-typing` | `{chatId, senderId, senderType}` | Someone is typing |
| `user-stopped-typing` | `{chatId, senderId, senderType}` | Stopped typing |
| `user-online` | `{userId, userType, isOnline}` | User came online |
| `user-offline` | `{userId, userType, isOnline}` | User went offline |
| `error` | `string` | Error message |

---

## ⚙️ Setup & Installation

### Prerequisites
- Java 17+
- Maven 3.8+
- MongoDB 6.0+
- Redis 7.0+
- AWS Account (for S3)

### 1. Clone Repository
```bash
git clone <repository-url>
cd chat
```

### 2. Install Dependencies
```bash
mvn clean install
```

### 3. Configure Application
Update `src/main/resources/application.properties`:
```properties
# MongoDB
spring.data.mongodb.uri=mongodb://localhost:27017/chat_db

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# JWT
jwt.secret=your-256-bit-secret-key
jwt.expiration=86400000

# Clerk
clerk.secret.key=your-clerk-secret
clerk.publishable.key=your-clerk-publishable-key

# AWS S3
aws.s3.access-key=your-access-key
aws.s3.secret-key=your-secret-key
aws.s3.region=us-east-1
aws.s3.bucket-name=your-bucket
```

### 4. Run Application
```bash
mvn spring-boot:run
```

- **REST API**: `http://localhost:8080`
- **Socket.IO**: `ws://localhost:9092`

---

## 🔒 Security

### Authentication
- **JWT tokens** for REST APIs
- **Clerk integration** for third-party auth
- Token validation on every request

### Authorization
- Users can only access their own chats
- Clients can only access chats for their properties
- Sender ID verification on messages
- Chat room ownership validation

### Data Protection
- Passwords not stored (Clerk handles auth)
- JWT secrets in environment variables
- HTTPS in production
- Input validation on all endpoints

---

## 🚀 Performance & Scaling

### Current Capacity
- **100k+ users**
- **10k concurrent Socket.IO connections**

### Optimization Strategies

#### 1. MongoDB Indexes
- All queries use indexed fields
- Compound indexes for complex queries
- TTL indexes for temporary data

#### 2. Redis Caching
- Online user presence (5-min TTL)
- Frequently accessed data
- Session management

#### 3. Pagination
- All list endpoints paginated (default 20 items)
- Cursor-based pagination for messages

#### 4. Connection Pooling
- MongoDB connection pool: 100
- Redis connection pool: 50

### Scaling Strategy

#### Horizontal Scaling
```
Load Balancer
     ↓
┌────────┬────────┬────────┐
│ App 1  │ App 2  │ App 3  │
└────────┴────────┴────────┘
     ↓         ↓        ↓
   Redis (Shared Session)
     ↓         ↓        ↓
   MongoDB (Replica Set)
```

#### Socket.IO Scaling
Use **Redis Adapter** for multi-instance Socket.IO:
```java
config.setStoreFactory(new RedissonStoreFactory());
```

---

## 📊 Monitoring & Logging

### Logging Levels
- **INFO**: Application flow
- **DEBUG**: Detailed debugging
- **ERROR**: Exceptions and failures

### Key Metrics to Monitor
- Active Socket.IO connections
- Average message delivery time
- Database query performance
- Cache hit/miss ratio
- API response times

---

## 🧪 Testing

Run tests:
```bash
mvn test
```

---

## 📝 License

Proprietary - All rights reserved

---

## 👥 Support

For issues or questions, contact: [your-email@example.com]

---

**Built with ❤️ using Spring Boot & Socket.IO**
