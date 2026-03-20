# 🏆 Real-Time Leaderboard System

A scalable, event-driven microservices architecture for managing real-time leaderboards with live WebSocket updates. Built with Spring Boot, Kafka, Redis, and PostgreSQL.

<div align="center">
  <img src="static/leaderboard-demo.gif" alt="Live Leaderboard Demo" width="800"/>
  <p><em>Real-time leaderboard updates with WebSocket</em></p>
</div>

## 📋 Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Key Features](#key-features)
- [System Design](#system-design)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Live Dashboard](#live-dashboard)
- [Interview Talking Points](#interview-talking-points)

## 🎯 Overview

This project demonstrates a production-ready microservices architecture for handling high-throughput score submissions and maintaining real-time leaderboards. The system is designed to handle thousands of concurrent users with sub-second latency for leaderboard updates.

**Use Case**: Gaming platforms, competitive coding platforms, or any application requiring real-time ranking systems.

## 🏗️ Architecture

The system follows a **microservices architecture** with event-driven communication:

```
┌─────────────────┐      ┌──────────────┐      ┌─────────────────────┐
│  Score Service  │─────▶│    Kafka     │─────▶│ Leaderboard Service │
│  (Port 8080)    │      │ (score-topic)│      │    (Port 8081)      │
└─────────────────┘      └──────────────┘      └─────────────────────┘
        │                                                  │
        ▼                                                  ▼
┌─────────────────┐                              ┌─────────────────────┐
│   PostgreSQL    │                              │       Redis         │
│  (Persistence)  │                              │  (Sorted Sets)      │
└─────────────────┘                              └─────────────────────┘
                                                          │
                                                          ▼
                                                  ┌─────────────────────┐
                                                  │   WebSocket/STOMP   │
                                                  │   (Live Updates)    │
                                                  └─────────────────────┘
                                                          │
                                                          ▼
                                                  ┌─────────────────────┐
                                                  │   Web Dashboard     │
                                                  │   (top_k.html)      │
                                                  └─────────────────────┘
```

### Service Responsibilities

#### 1. **Score Service** (Port 8080)
- Accepts score submissions via REST API
- Persists scores to PostgreSQL for audit trail
- Publishes score events to Kafka for async processing
- **Pattern**: Command Query Responsibility Segregation (CQRS)

#### 2. **Leaderboard Service** (Port 8081)
- Consumes score events from Kafka
- Maintains real-time rankings using Redis Sorted Sets
- Provides REST API for querying top-K users and individual ranks
- Broadcasts leaderboard updates via WebSocket (STOMP protocol)
- **Pattern**: Event Sourcing + Materialized View

## 🛠️ Tech Stack

| Component | Technology | Purpose |
|-----------|-----------|---------|
| **Backend** | Spring Boot 3.5.10 | Microservices framework |
| **Language** | Java 17 | Application development |
| **Message Broker** | Apache Kafka | Event streaming & decoupling |
| **Cache/Ranking** | Redis 7 | Sorted Sets for O(log N) ranking |
| **Database** | PostgreSQL 15 | Persistent score storage |
| **Real-time** | WebSocket + STOMP | Live leaderboard updates |
| **Containerization** | Docker + Docker Compose | Service orchestration |
| **Build Tool** | Maven | Dependency management |

## ✨ Key Features

### 1. **High Performance**
- **Redis Sorted Sets**: O(log N) time complexity for score updates and rank queries
- **Kafka**: Asynchronous processing decouples write and read paths
- **WebSocket**: Bi-directional communication for instant updates

### 2. **Scalability**
- Stateless microservices (horizontally scalable)
- Kafka partitioning (3 partitions) for parallel processing
- Redis as a distributed cache

### 3. **Real-Time Updates**
- Live leaderboard dashboard with WebSocket
- Visual rank change highlighting
- Top 3 users with gold/silver/bronze styling

### 4. **Reliability**
- Event-driven architecture ensures eventual consistency
- PostgreSQL persistence for data durability
- Docker health checks for service availability

### 5. **Developer Experience**
- Docker Compose for one-command deployment
- Simulation script for load testing
- Clean separation of concerns

## 🔧 System Design

### Data Flow

1. **Score Submission**:
   ```
   Client → POST /score → Score Service → PostgreSQL (persist)
                                        → Kafka (publish event)
   ```

2. **Leaderboard Update**:
   ```
   Kafka → Leaderboard Service → Redis ZINCRBY (update score)
                                → Application Event (publish)
                                → WebSocket (broadcast to clients)
   ```

3. **Query Leaderboard**:
   ```
   Client → GET /leaderboard/top?limit=10 → Redis ZREVRANGE → Response
   ```

### Redis Data Structure

```
Key: "leaderboard"
Type: Sorted Set (ZSET)
Structure: {userId: totalScore}

Commands Used:
- ZINCRBY: Increment user score
- ZREVRANGE: Get top K users
- ZREVRANK: Get user rank
- ZSCORE: Get user score
```

### Kafka Configuration

- **Topic**: `score-topic`
- **Partitions**: 3 (for parallel processing)
- **Consumer Group**: `leaderboard-group`
- **Serialization**: JSON

## 🚀 Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17 (for local development)
- Maven (for building)

### Quick Start (Docker)

1. **Build the services**:
   ```bash
   cd score-service
   mvn clean package -DskipTests
   cd ../leaderboard-service
   mvn clean package -DskipTests
   cd ..
   ```

2. **Build Docker images**:
   ```bash
   docker build -t score-service:1.0 ./score-service
   docker build -t leaderboard-service:1.0 ./leaderboard-service
   ```

3. **Start all services**:
   ```bash
   docker-compose up -d
   ```

4. **Verify services are running**:
   ```bash
   docker-compose ps
   ```

### Service Endpoints

| Service | URL | Description |
|---------|-----|-------------|
| Score Service | http://localhost:8080 | Score submission API |
| Leaderboard Service | http://localhost:8081 | Leaderboard query API |
| Live Dashboard | http://localhost:8081/top_k.html | Real-time leaderboard UI |
| PostgreSQL | localhost:5432 | Database |
| Redis | localhost:6379 | Cache |
| Kafka | localhost:9092 | Message broker |

## 📚 API Documentation

### Score Service API

#### Submit Score
```http
POST /score
Content-Type: application/json

{
  "userId": "user123",
  "score": 100
}
```

**Response**:
```json
{
  "id": 1,
  "userId": "user123",
  "score": 100,
  "createdAt": "2024-01-15T10:30:00Z"
}
```

### Leaderboard Service API

#### Get Top K Users
```http
GET /leaderboard/top?limit=10
```

**Response**:
```json
[
  {
    "userId": "user123",
    "score": 1500.0,
    "rank": 0
  },
  {
    "userId": "user456",
    "score": 1200.0,
    "rank": 1
  }
]
```

#### Get User Rank
```http
GET /leaderboard/rank/{userId}
```

**Response**:
```json
{
  "userId": "user123",
  "rank": 1
}
```

## 🎮 Live Dashboard

Access the real-time leaderboard at: **http://localhost:8081/top_k.html**

### Features:
- **Real-time updates** via WebSocket (STOMP over SockJS)
- **Visual highlighting** when ranks change
- **Top 3 styling**: Gold 🥇, Silver 🥈, Bronze 🥉
- **Smooth animations** for rank transitions

### WebSocket Connection:
```javascript
const socket = new SockJS('/ws-leaderboard');
const stompClient = Stomp.over(socket);

stompClient.subscribe('/topic/leaderboard', function(message) {
  const leaderboard = JSON.parse(message.body);
  // Update UI
});
```

## 🧪 Testing & Simulation

### Load Testing Script

Run the simulation script to generate random score submissions:

```bash
chmod +x scripts/simulate.sh
./scripts/simulate.sh
```

This script:
- Submits scores for 10 different users
- Random scores between 1-50 points
- 1 second interval between submissions
- Runs indefinitely (Ctrl+C to stop)

### Manual Testing

**Submit a score**:
```bash
curl -X POST http://localhost:8080/score \
  -H "Content-Type: application/json" \
  -d '{"userId":"Alice","score":150}'
```

**Get top 10**:
```bash
curl http://localhost:8081/leaderboard/top?limit=10
```

**Get user rank**:
```bash
curl http://localhost:8081/leaderboard/rank/Alice
```

## 🎯 Interview Talking Points

### 1. **Why Microservices?**
- **Separation of Concerns**: Score submission (write-heavy) vs leaderboard queries (read-heavy)
- **Independent Scaling**: Can scale leaderboard service independently during peak query times
- **Technology Flexibility**: Different databases optimized for different use cases

### 2. **Why Kafka?**
- **Decoupling**: Score service doesn't wait for leaderboard updates
- **Reliability**: Messages are persisted; no data loss if leaderboard service is down
- **Scalability**: Multiple consumers can process events in parallel
- **Event Sourcing**: Complete audit trail of all score changes

### 3. **Why Redis Sorted Sets?**
- **Performance**: O(log N) for insertions and rank queries
- **Atomic Operations**: ZINCRBY ensures thread-safe score updates
- **Built-in Ranking**: ZREVRANK provides instant rank calculation
- **Memory Efficiency**: In-memory data structure for sub-millisecond latency

### 4. **Why PostgreSQL for Scores?**
- **Durability**: ACID compliance for critical score data
- **Audit Trail**: Complete history of all score submissions
- **Analytics**: Can run complex queries for historical analysis
- **Backup & Recovery**: Standard relational database benefits

### 5. **Trade-offs & Design Decisions**

| Decision | Pros | Cons | Mitigation |
|----------|------|------|------------|
| **Eventual Consistency** | Better performance, scalability | Leaderboard may lag slightly | Acceptable for gaming use case |
| **Redis as Primary Store** | Ultra-fast reads | Data loss risk if Redis crashes | PostgreSQL as source of truth |
| **WebSocket for Updates** | Real-time experience | Connection overhead | Only for active dashboard users |
| **Single Kafka Broker** | Simple setup | Single point of failure | Use cluster in production |

### 6. **Scalability Considerations**

**Current Capacity**:
- Redis: Millions of users in sorted set
- Kafka: 3 partitions = 3x parallel processing
- Stateless services: Horizontal scaling ready

**Production Improvements**:
1. **Redis Cluster**: Sharding for billions of users
2. **Kafka Cluster**: 3+ brokers with replication
3. **Load Balancer**: Distribute traffic across service instances
4. **Caching**: Add CDN for static dashboard
5. **Database Sharding**: Partition scores by time/region

### 7. **Monitoring & Observability** (Future Enhancements)

- **Metrics**: Prometheus + Grafana for service health
- **Tracing**: Distributed tracing with Zipkin/Jaeger
- **Logging**: Centralized logging with ELK stack
- **Alerting**: PagerDuty for critical failures

### 8. **Security Considerations** (Production Checklist)

- [ ] API authentication (JWT/OAuth2)
- [ ] Rate limiting to prevent abuse
- [ ] Input validation (already implemented with `@Valid`)
- [ ] HTTPS/TLS for all communications
- [ ] Kafka ACLs for topic access control
- [ ] Redis password authentication
- [ ] Database connection encryption

## 🏆 Performance Characteristics

| Operation | Time Complexity | Expected Latency |
|-----------|----------------|------------------|
| Submit Score | O(1) | < 50ms |
| Update Leaderboard | O(log N) | < 10ms |
| Get Top K | O(K log K) | < 5ms |
| Get User Rank | O(log N) | < 5ms |
| WebSocket Broadcast | O(C) | < 100ms |

*N = number of users, K = limit, C = connected clients*

## 📁 Project Structure

```
leaderboard-system/
├── score-service/              # Score submission microservice
│   ├── src/main/java/
│   │   └── com/leaderboard/scoreservice/
│   │       ├── controller/     # REST endpoints
│   │       ├── service/        # Business logic
│   │       ├── repository/     # JPA repositories
│   │       ├── entity/         # Database entities
│   │       ├── messaging/      # Kafka producers
│   │       └── config/         # Kafka configuration
│   └── Dockerfile
│
├── leaderboard-service/        # Leaderboard query microservice
│   ├── src/main/java/
│   │   └── com/leaderboard/leaderboardservice/
│   │       ├── controller/     # REST endpoints
│   │       ├── service/        # Business logic (Redis ops)
│   │       ├── messaging/      # Kafka consumers
│   │       ├── config/         # Redis, WebSocket config
│   │       └── event/          # Domain events
│   ├── src/main/resources/
│   │   └── static/
│   │       └── top_k.html      # Live dashboard
│   └── Dockerfile
│
├── scripts/
│   └── simulate.sh             # Load testing script
│
├── docker-compose.yml          # Multi-container orchestration
└── README.md
```

## 🔄 Data Consistency Model

This system implements **Eventual Consistency**:

1. **Write Path**: Score → PostgreSQL (immediate) → Kafka (async) → Redis (eventual)
2. **Read Path**: Redis (current state)
3. **Recovery**: Can rebuild Redis from PostgreSQL if needed

**Consistency Guarantees**:
- ✅ All scores are persisted in PostgreSQL
- ✅ Kafka ensures at-least-once delivery
- ✅ Redis reflects all processed events
- ⚠️ Small lag (< 1 second) between submission and leaderboard update

## 🛠️ Troubleshooting

### Services won't start
```bash
# Check logs
docker-compose logs -f [service-name]

# Restart specific service
docker-compose restart [service-name]
```

### Kafka connection issues
```bash
# Verify Kafka is ready
docker exec -it leaderboard-kafka kafka-topics --list --bootstrap-server localhost:9092
```

### Redis connection issues
```bash
# Test Redis
docker exec -it leaderboard-redis redis-cli ping
```

### Database issues
```bash
# Connect to PostgreSQL
docker exec -it leaderboard-postgres psql -U postgres -d leaderboard
```

## 🚀 Future Enhancements

- [ ] **Authentication & Authorization**: Secure APIs with JWT
- [ ] **Rate Limiting**: Prevent spam submissions
- [ ] **Leaderboard Variants**: Daily/Weekly/Monthly leaderboards
- [ ] **User Profiles**: Extended user information
- [ ] **Achievements System**: Badges and milestones
- [ ] **Historical Analytics**: Score trends over time
- [ ] **Multi-Region Support**: Geographic distribution
- [ ] **Mobile App**: Native iOS/Android clients
- [ ] **Admin Dashboard**: System monitoring and management
- [ ] **A/B Testing**: Feature flags and experimentation

## 📝 License

This project is open source and available for educational purposes.

## 👤 Author

**Shreyasa Joshi**

---

**⭐ If you found this project helpful, please consider giving it a star!**


