# Architecture Documentation

## System Architecture Overview

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    React Native Mobile App                   │
│        (Expo, Clerk Auth, Socket.IO Client, Axios)         │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ↓
         ┌─────────────────────────────┐
         │     Load Balancer (Prod)    │
         └─────────────────────────────┘
                       │
          ┌────────────┴────────────┐
          ↓                         ↓
┌──────────────────┐      ┌──────────────────┐
│   Spring Boot    │      │   Spring Boot    │
│   App Instance   │      │   App Instance   │
│                  │      │                  │
│  - REST API      │      │  - REST API      │
│  - Socket.IO     │      │  - Socket.IO     │
│  - JWT Security  │      │  - JWT Security  │
└──────────────────┘      └──────────────────┘
          │                         │
          └────────────┬────────────┘
                       │
          ┌────────────┴────────────┐
          ↓                         ↓
   ┌─────────────┐          ┌─────────────┐
   │   MongoDB   │          │    Redis    │
   │  (Primary)  │          │   (Cache)   │
   └─────────────┘          └─────────────┘
          │
          ↓
   ┌─────────────┐
   │   MongoDB   │
   │ (Secondary) │
   └─────────────┘
                       
          │
          ↓
   ┌─────────────┐
   │   AWS S3    │
   │  (Storage)  │
   └─────────────┘
```

---

## Sequence Diagrams

### 1. Connection Request Flow

```
User          Mobile App      Backend API      MongoDB      Notification
 │                │                │              │               │
 │  Browse        │                │              │               │
 │  Property      │                │              │               │
 │────────────────>│                │              │               │
 │                │                │              │               │
 │  Request       │                │              │               │
 │  Connection    │                │              │               │
 │────────────────>│  POST          │              │               │
 │                │  /connections  │              │               │
 │                │───────────────>│              │               │
 │                │                │              │               │
 │                │                │  Validate    │               │
 │                │                │  Property    │               │
 │                │                │─────────────>│               │
 │                │                │              │               │
 │                │                │  Create      │               │
 │                │                │  Connection  │               │
 │                │                │─────────────>│               │
 │                │                │              │               │
 │                │                │  Send Notif  │               │
 │                │                │  to Client   │               │
 │                │                │──────────────────────────────>│
 │                │                │              │               │
 │                │  201 Created   │              │               │
 │                │<───────────────│              │               │
 │  Connection    │                │              │               │
 │  Requested     │                │              │               │
 │<───────────────│                │              │               │


Client        Mobile App      Backend API      MongoDB      ChatRoom      Notification
 │                │                │              │              │               │
 │  View          │                │              │              │               │
 │  Pending       │                │              │              │               │
 │  Requests      │                │              │              │               │
 │────────────────>│  GET           │              │              │               │
 │                │  /connections  │              │              │               │
 │                │  /pending      │              │              │               │
 │                │───────────────>│              │              │               │
 │                │                │  Fetch       │              │               │
 │                │                │─────────────>│              │               │
 │                │  Pending List  │              │              │               │
 │<───────────────│<───────────────│              │              │               │
 │                │                │              │              │               │
 │  Approve       │                │              │              │               │
 │────────────────>│  PUT           │              │              │               │
 │                │  /approve      │              │              │               │
 │                │───────────────>│              │              │               │
 │                │                │  Update      │              │               │
 │                │                │  Status      │              │               │
 │                │                │─────────────>│              │               │
 │                │                │              │              │               │
 │                │                │  Create      │              │               │
 │                │                │  Chat Room   │              │               │
 │                │                │──────────────────────────────>│               │
 │                │                │              │              │               │
 │                │                │  Notify      │              │               │
 │                │                │  User        │              │               │
 │                │                │──────────────────────────────────────────────>│
 │                │                │              │              │               │
 │                │  200 OK        │              │              │               │
 │<───────────────│<───────────────│              │              │               │
```

---

### 2. Real-Time Messaging Flow

```
Sender        Mobile App    Socket.IO     Backend      MongoDB      Receiver
 │                │            Server       Service       │            App
 │                │              │            │           │             │
 │  Type          │              │            │           │             │
 │  Message       │              │            │           │             │
 │────────────────>│              │            │           │             │
 │                │  Emit        │            │           │             │
 │                │  'send-      │            │           │             │
 │                │  message'    │            │           │             │
 │                │─────────────>│            │           │             │
 │                │              │            │           │             │
 │                │              │  Validate  │           │             │
 │                │              │  Sender    │           │             │
 │                │              │───────────>│           │             │
 │                │              │            │           │             │
 │                │              │            │  Save     │             │
 │                │              │            │  Message  │             │
 │                │              │            │──────────>│             │
 │                │              │            │           │             │
 │                │              │            │  Update   │             │
 │                │              │            │  Chat     │             │
 │                │              │            │  Room     │             │
 │                │              │            │──────────>│             │
 │                │              │            │           │             │
 │                │              │  Broadcast │           │             │
 │                │              │  to Room   │           │             │
 │                │              │<───────────│           │             │
 │                │              │            │           │             │
 │                │  'receive-   │            │           │             │
 │                │  message'    │            │           │             │
 │<───────────────│<─────────────│            │           │             │
 │                │              │            │           │             │
 │                │              │  'receive- │           │             │
 │                │              │  message'  │           │             │
 │                │              │────────────────────────────────────────>│
 │                │              │            │           │             │
 │                │              │<────'message-delivered'────────────────│
 │                │              │            │           │             │
 │                │              │  Update    │           │             │
 │                │              │  Status    │           │             │
 │                │              │───────────>│──────────>│             │
 │                │              │            │           │             │
 │  Display       │              │            │           │             │
 │  Delivered ✓✓  │              │            │           │             │
 │<───────────────│              │            │           │             │
```

---

### 3. File Upload Flow

```
User         Mobile App     Backend API     S3 Service      MongoDB
 │               │               │               │             │
 │  Select      │               │               │             │
 │  Image       │               │               │             │
 │──────────────>│               │               │             │
 │               │               │               │             │
 │               │  POST         │               │             │
 │               │  /upload      │               │             │
 │               │  /image       │               │             │
 │               │──────────────>│               │             │
 │               │               │               │             │
 │               │               │  Validate     │             │
 │               │               │  File Type    │             │
 │               │               │  & Size       │             │
 │               │               │               │             │
 │               │               │  Generate     │             │
 │               │               │  Unique Name  │             │
 │               │               │               │             │
 │               │               │  Upload       │             │
 │               │               │──────────────>│             │
 │               │               │               │             │
 │               │               │  Public URL   │             │
 │               │               │<──────────────│             │
 │               │               │               │             │
 │               │  {url}        │               │             │
 │               │<──────────────│               │             │
 │               │               │               │             │
 │  Send         │               │               │             │
 │  Image        │               │               │             │
 │  Message      │               │               │             │
 │──────────────>│  POST         │               │             │
 │               │  /messages    │               │             │
 │               │  {imageUrl}   │               │             │
 │               │──────────────>│               │             │
 │               │               │  Save         │             │
 │               │               │  Message      │             │
 │               │               │──────────────────────────────>│
 │               │               │               │             │
 │               │  201 Created  │               │             │
 │               │<──────────────│               │             │
 │  Image Sent   │               │               │             │
 │<──────────────│               │               │             │
```

---

## Component Architecture

### 1. Domain Layer
```
domain/
├── entity/
│   ├── User.java
│   ├── Client.java
│   ├── Property.java
│   ├── Connection.java
│   ├── ChatRoom.java
│   ├── Message.java
│   └── Notification.java
└── enums/
    ├── ConnectionStatus.java
    ├── MessageType.java
    ├── MessageStatus.java
    ├── SenderType.java
    └── NotificationType.java
```

**Responsibility**: Core business entities and value objects

---

### 2. Repository Layer
```
repository/
├── UserRepository.java
├── ClientRepository.java
├── PropertyRepository.java
├── ConnectionRepository.java
├── ChatRoomRepository.java
├── MessageRepository.java
└── NotificationRepository.java
```

**Responsibility**: Data access and persistence

---

### 3. Service Layer
```
service/
├── ConnectionService.java      # Connection management
├── ChatRoomService.java         # Chat room operations
├── MessageService.java          # Message handling
├── NotificationService.java     # Push notifications
├── SocketService.java           # Socket.IO operations
└── FileUploadService.java       # S3 file uploads
```

**Responsibility**: Business logic and orchestration

---

### 4. Controller Layer
```
controller/
├── ConnectionController.java
├── ChatController.java
├── MessageController.java
├── NotificationController.java
└── FileUploadController.java
```

**Responsibility**: HTTP request handling and routing

---

### 5. Socket.IO Layer
```
socket/
└── SocketIOEventHandler.java
```

**Responsibility**: Real-time event handling

---

### 6. Configuration Layer
```
config/
├── SecurityConfig.java          # Spring Security
├── SocketIOConfig.java          # Socket.IO server
├── MongoConfig.java             # MongoDB setup
├── RedisConfig.java             # Redis caching
└── WebConfig.java               # CORS & Web MVC
```

**Responsibility**: Application configuration

---

## Data Flow

### REST API Request Flow
```
HTTP Request
    ↓
SecurityFilter (JWT Validation)
    ↓
Controller (Route Mapping)
    ↓
Service (Business Logic)
    ↓
Repository (Data Access)
    ↓
MongoDB
    ↓
Response DTO
    ↓
JSON Response
```

### Socket.IO Event Flow
```
WebSocket Connection
    ↓
Authentication (Token Validation)
    ↓
Event Handler
    ↓
Service Layer
    ↓
Repository Layer
    ↓
MongoDB
    ↓
Broadcast to Room
    ↓
Connected Clients
```

---

## Security Architecture

### Authentication Flow
```
Client
  │
  └─> Clerk Login
         │
         └─> Clerk JWT Token
                │
                └─> Backend Validates Token
                       │
                       ├─> Valid: Grant Access
                       │
                       └─> Invalid: 401 Unauthorized
```

### Authorization Layers

1. **Network Level**: CORS, HTTPS
2. **Application Level**: JWT validation
3. **Resource Level**: Ownership validation
4. **Data Level**: Encrypted sensitive fields

---

## Caching Strategy

### Redis Cache Structure

```
# Online Users
chat:online:users:{userId} → "online" (TTL: 5 min)
chat:online:clients:{clientId} → "online" (TTL: 5 min)

# Frequently Accessed Data (Future Enhancement)
chat:room:{chatId} → ChatRoom object (TTL: 10 min)
chat:user:{userId} → User object (TTL: 15 min)
```

---

## Database Indexing Strategy

### Critical Indexes

1. **connections**
   - `{userId: 1, propertyId: 1}` - Unique, prevent duplicates
   - `{clientId: 1, status: 1}` - Client pending requests

2. **chat_rooms**
   - `{connectionId: 1}` - Unique, one room per connection
   - `{userId: 1, lastMessageAt: -1}` - User's active chats
   - `{clientId: 1, lastMessageAt: -1}` - Client's active chats

3. **messages**
   - `{chatId: 1, createdAt: -1}` - Message pagination
   - `{senderId: 1}` - User's sent messages

4. **notifications**
   - `{userId: 1, isRead: 1}` - User's unread notifications
   - `{clientId: 1, isRead: 1}` - Client's unread notifications
   - `{createdAt: -1}` - Recent notifications

---

## Error Handling Strategy

### Exception Hierarchy
```
RuntimeException
    ├── ResourceNotFoundException (404)
    ├── UnauthorizedAccessException (403)
    ├── DuplicateResourceException (409)
    └── InvalidOperationException (400)
```

### Global Exception Handler
- Catches all exceptions
- Returns standardized error format
- Logs errors for monitoring
- Sanitizes sensitive information

---

## Deployment Architecture (Production)

```
┌─────────────────────────────────────────────┐
│            AWS Cloud / Azure                 │
│                                              │
│  ┌─────────────────────────────────────┐   │
│  │     Application Load Balancer        │   │
│  └──────────────┬──────────────────────┘   │
│                 │                            │
│     ┌───────────┴───────────┐               │
│     ↓                       ↓               │
│  ┌─────────┐           ┌─────────┐         │
│  │ EC2 / K8s│           │ EC2 / K8s│         │
│  │ Pod 1   │           │ Pod 2   │         │
│  └─────────┘           └─────────┘         │
│                                              │
│  ┌──────────────────────────────────────┐  │
│  │   MongoDB Atlas (Managed)            │  │
│  │   - Replica Set                       │  │
│  │   - Auto Backup                       │  │
│  └──────────────────────────────────────┘  │
│                                              │
│  ┌──────────────────────────────────────┐  │
│  │   Redis ElastiCache (Managed)        │  │
│  └──────────────────────────────────────┘  │
│                                              │
│  ┌──────────────────────────────────────┐  │
│  │   S3 (File Storage)                  │  │
│  └──────────────────────────────────────┘  │
└─────────────────────────────────────────────┘
```

---

## Scalability Considerations

### Horizontal Scaling
- **Stateless Application**: No session stored in memory
- **Redis for Sessions**: Shared state across instances
- **Socket.IO Redis Adapter**: Multi-instance WebSocket support

### Vertical Scaling
- Increase JVM heap size
- Optimize connection pools
- Tune garbage collection

### Database Scaling
- MongoDB sharding by chatId
- Read replicas for queries
- Connection pooling

---

**Last Updated**: 2026-06-04
