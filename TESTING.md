# Testing Documentation

## Overview

This document provides comprehensive testing guidelines for the chat system, including unit tests, integration tests, and end-to-end tests.

---

## Test Structure

```
src/test/java/com/example/chat/
├── controller/              # Controller layer tests
│   ├── MessageControllerTest.java
│   ├── ConnectionControllerTest.java
│   └── ChatControllerTest.java
├── service/                 # Service layer tests
│   ├── MessageServiceTest.java
│   ├── ConnectionServiceTest.java
│   ├── ChatRoomServiceTest.java
│   └── NotificationServiceTest.java
├── repository/              # Repository tests
│   ├── MessageRepositoryTest.java
│   └── ConnectionRepositoryTest.java
├── socket/                  # Socket.IO tests
│   └── SocketIOEventHandlerTest.java
└── integration/            # Integration tests
    └── ConnectionFlowIntegrationTest.java
```

---

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=MessageServiceTest
```

### Run with Coverage
```bash
mvn clean test jacoco:report
```

View coverage report: `target/site/jacoco/index.html`

---

## Test Categories

### 1. Unit Tests

**Purpose**: Test individual components in isolation

**Characteristics**:
- Mock all dependencies
- Fast execution
- No external services

**Example**:
```java
@ExtendWith(MockitoExtension.class)
class MessageServiceTest {
    @Mock
    private MessageRepository messageRepository;
    
    @InjectMocks
    private MessageService messageService;
    
    @Test
    void sendMessage_Success() {
        // Test logic
    }
}
```

### 2. Integration Tests

**Purpose**: Test component interactions

**Characteristics**:
- Use real Spring context
- Use embedded databases
- Test complete flows

**Example**:
```java
@SpringBootTest
class ConnectionFlowIntegrationTest {
    @Autowired
    private ConnectionService connectionService;
    
    @Test
    void completeConnectionFlow_Success() {
        // Test complete flow
    }
}
```

### 3. Repository Tests

**Purpose**: Test MongoDB queries

**Characteristics**:
- Use @DataMongoTest
- Test custom queries
- Verify indexes

**Example**:
```java
@DataMongoTest
class MessageRepositoryTest {
    @Autowired
    private MessageRepository messageRepository;
}
```

---

## Test Scenarios

### Connection Flow Tests

#### Scenario 1: Successful Connection Request
```
Given: User wants to connect to property
When: POST /api/connections
Then: Connection created with PENDING status
  And: Notification sent to client
```

#### Scenario 2: Duplicate Connection Request
```
Given: Connection already exists
When: POST /api/connections
Then: 409 Conflict error
  And: No new connection created
```

#### Scenario 3: Connection Approval
```
Given: Pending connection exists
When: PUT /api/connections/{id}/approve
Then: Connection status = APPROVED
  And: Chat room created
  And: Notification sent to user
```

### Message Flow Tests

#### Scenario 1: Send Text Message
```
Given: User has access to chat room
When: POST /api/messages with TEXT type
Then: Message saved with SENT status
  And: Chat room updated
  And: Notification sent
```

#### Scenario 2: Unauthorized Message Send
```
Given: User does NOT have access
When: POST /api/messages
Then: 403 Forbidden error
  And: No message saved
```

#### Scenario 3: Mark Message as Read
```
Given: Message exists with DELIVERED status
When: PUT /api/messages/{id}/read
Then: Message status = READ
  And: Unread count reset
```

### Socket.IO Tests

#### Scenario 1: Join Room
```
Given: Valid token and chat access
When: Emit 'join-room' event
Then: Client joins room
  And: Confirmation sent
```

#### Scenario 2: Real-time Message
```
Given: Two users in same room
When: User A sends message via socket
Then: User B receives message instantly
  And: Message saved to database
```

---

## Test Data Builders

### MessageBuilder
```java
public class MessageTestBuilder {
    public static Message buildTextMessage() {
        return Message.builder()
                .chatId("chat123")
                .senderId("user456")
                .senderType(SenderType.USER)
                .messageType(MessageType.TEXT)
                .content("Test message")
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    public static Message buildImageMessage() {
        return Message.builder()
                .chatId("chat123")
                .senderId("user456")
                .senderType(SenderType.USER)
                .messageType(MessageType.IMAGE)
                .imageUrl("https://s3.amazonaws.com/test.jpg")
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
```

---

## Mocking Strategies

### Mock External Services

```java
@MockBean
private FileUploadService fileUploadService;

when(fileUploadService.uploadFile(any(MultipartFile.class)))
        .thenReturn("https://s3.amazonaws.com/uploaded.jpg");
```

### Mock Security Context

```java
@WithMockUser(username = "user456", roles = {"USER"})
@Test
void securedEndpoint_Success() {
    // Test with authenticated user
}
```

---

## Performance Tests

### Load Testing with JMeter

Create JMeter test plan:
```xml
<TestPlan>
  <ThreadGroup>
    <name>Chat Load Test</name>
    <numThreads>1000</numThreads>
    <rampUp>60</rampUp>
  </ThreadGroup>
</TestPlan>
```

### Expected Performance
- **REST API**: < 200ms response time
- **Socket.IO**: < 50ms message delivery
- **Database**: < 100ms query time

---

## Test Coverage Goals

### Minimum Coverage
- **Line Coverage**: 80%
- **Branch Coverage**: 70%
- **Method Coverage**: 90%

### Critical Paths (100% Coverage)
- Connection approval flow
- Message sending
- Authorization checks
- Payment processing (if applicable)

---

## Testing Best Practices

### 1. Follow AAA Pattern
```java
@Test
void testMethod() {
    // Arrange: Setup test data
    
    // Act: Execute the method
    
    // Assert: Verify results
}
```

### 2. Use Descriptive Test Names
```java
// ✅ Good
@Test
void sendMessage_WithUnauthorizedUser_ThrowsException()

// ❌ Bad
@Test
void test1()
```

### 3. Test Edge Cases
- Null values
- Empty strings
- Invalid IDs
- Unauthorized access
- Concurrent operations

### 4. Avoid Test Interdependence
Each test should be independent and repeatable.

### 5. Clean Up After Tests
```java
@AfterEach
void tearDown() {
    repository.deleteAll();
}
```

---

## Continuous Integration

### GitHub Actions Workflow

```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Run tests
        run: mvn clean test
```

---

## Manual Testing Checklist

### Connection Flow
- [ ] User can request connection
- [ ] Client receives notification
- [ ] Client can approve connection
- [ ] Chat room created after approval
- [ ] User receives approval notification

### Messaging
- [ ] User can send text message
- [ ] Client receives real-time message
- [ ] Message status updates (sent → delivered → read)
- [ ] Image upload and display
- [ ] Typing indicators work

### Notifications
- [ ] Push notifications received
- [ ] Unread count accurate
- [ ] Mark as read works

---

**Last Updated**: 2026-06-04
