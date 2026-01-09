# Phase 1 - Phân tích Cấu trúc Dự án

**Ngày tạo:** 2024-01-09
**Phiên bản:** 1.0.0
**Trạng thái:** ✅ Hoàn thành

---

## 📋 Tổng quan Phase 1

Phase 1 tập trung vào việc thiết lập nền móng cho toàn bộ dự án Bus_Go, bao gồm:
- Cấu trúc Backend (Spring Boot)
- Cấu hình Database & Services (Docker)
- Setup cơ bản cho Android App
- Tài liệu hướng dẫn

---

## 🏗️ Cấu trúc Monorepo

### Kiến trúc tổng thể

```
Bus_go_Te/                                    # Root Monorepo
│
├── backend/                                  # Backend API (Spring Boot)
├── android-app/                              # Customer Android App
├── android-driver-app/                       # Driver App (Phase 8)
├── web-dashboard/                            # Web Dashboard (Phase 9)
├── docs/                                     # Documentation
├── docker-compose.yml                        # Infrastructure services
├── .gitignore                                # Git ignore rules
├── README.md                                 # Quick start guide
└── CLAUDE.md                                 # Detailed project documentation
```

### Ưu điểm của cấu trúc Monorepo

1. **Quản lý tập trung**
   - Tất cả code trong 1 repository
   - Version control đồng bộ
   - Dễ dàng theo dõi thay đổi giữa các module

2. **Chia sẻ code**
   - DTOs có thể share giữa Backend và Android
   - Constants và Error codes tái sử dụng
   - Consistency về data structure

3. **CI/CD đơn giản**
   - 1 pipeline build tất cả
   - Automated testing cross-platform
   - Deploy đồng bộ

4. **Development thuận tiện**
   - API changes được sync ngay
   - Test end-to-end dễ dàng
   - Debugging cross-platform

---

## 🔧 Backend Structure

### Package Organization

Backend sử dụng **Package by Feature** kết hợp với **Layer Architecture**:

```
backend/src/main/java/com/busgo/
│
├── BusGoApplication.java              # Entry point
│
├── config/                             # Configuration classes
│   ├── SecurityConfig.java            # Spring Security + JWT
│   ├── WebConfig.java                 # CORS, Interceptors
│   ├── RedisConfig.java               # Cache configuration
│   ├── WebSocketConfig.java           # WebSocket for real-time
│   ├── OpenApiConfig.java             # Swagger/OpenAPI
│   └── AsyncConfig.java               # Async task execution
│
├── entity/                             # JPA Entities (Domain Models)
│   ├── User.java
│   ├── BusOperator.java
│   ├── Bus.java
│   ├── Route.java
│   ├── Trip.java
│   ├── Booking.java
│   ├── Payment.java
│   └── Ticket.java
│
├── repository/                         # Data Access Layer (Spring Data JPA)
│   ├── UserRepository.java
│   ├── TripRepository.java
│   ├── BookingRepository.java
│   └── ...
│
├── dto/                                # Data Transfer Objects
│   ├── request/                        # Request DTOs
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   └── BookingRequest.java
│   └── response/                       # Response DTOs
│       ├── UserResponse.java
│       ├── TripResponse.java
│       └── ApiResponse.java           # Generic wrapper
│
├── service/                            # Business Logic Interfaces
│   ├── AuthService.java
│   ├── UserService.java
│   ├── TripService.java
│   ├── BookingService.java
│   └── PaymentService.java
│
├── serviceimpl/                        # Business Logic Implementation
│   ├── AuthServiceImpl.java
│   ├── UserServiceImpl.java
│   └── ...
│
├── controller/                         # REST API Controllers
│   ├── AuthController.java            # /api/v1/auth/**
│   ├── UserController.java            # /api/v1/users/**
│   ├── TripController.java            # /api/v1/trips/**
│   ├── BookingController.java         # /api/v1/bookings/**
│   └── PaymentController.java         # /api/v1/payments/**
│
├── security/                           # Security Components
│   ├── JwtTokenProvider.java          # Generate & validate JWT
│   ├── JwtAuthenticationFilter.java   # JWT filter
│   ├── UserDetailsServiceImpl.java    # Load user for authentication
│   └── UserPrincipal.java             # Custom UserDetails
│
├── exception/                          # Exception Handling
│   ├── GlobalExceptionHandler.java    # @ControllerAdvice
│   ├── BusinessException.java         # Custom business exception
│   ├── ResourceNotFoundException.java
│   ├── ValidationException.java
│   └── ErrorCode.java                 # Error codes enum
│
├── validation/                         # Custom Validators
│   ├── PhoneValidator.java
│   ├── BookingValidator.java
│   └── ...
│
├── util/                               # Utility Classes
│   ├── DateUtils.java
│   ├── StringUtils.java
│   ├── QRCodeGenerator.java
│   └── SeatMapGenerator.java
│
├── websocket/                          # WebSocket Handlers
│   ├── TripTrackingHandler.java       # Real-time location
│   └── NotificationHandler.java       # Push notifications
│
├── scheduler/                          # Scheduled Jobs
│   ├── BookingExpirationScheduler.java
│   ├── TripReminderScheduler.java
│   └── SeatReleaseScheduler.java
│
└── integration/                        # External Services
    ├── payment/
    │   ├── VNPayService.java
    │   ├── MoMoService.java
    │   └── ZaloPayService.java
    ├── sms/
    │   └── TwilioService.java
    ├── email/
    │   └── SendGridService.java
    └── firebase/
        └── FirebaseMessagingService.java
```

### Lý do sử dụng Package by Feature

**Ưu điểm:**
- ✅ High cohesion: Related code gần nhau
- ✅ Easy to locate: Tìm feature dễ dàng
- ✅ Scalability: Dễ mở rộng khi thêm feature mới
- ✅ Team work: Team khác nhau làm feature khác nhau

**So với Package by Layer:**
- Package by Layer: controller/, service/, repository/ (tất cả module)
- Package by Feature: auth/, booking/, payment/ (mỗi package có controller, service, repository riêng)

Dự án này dùng **hybrid approach**: Layer ở root level, Feature trong từng layer khi cần.

---

## 📊 Data Flow Architecture

### Request Flow

```
Client Request
    ↓
[Controller Layer]
    ↓ Validate & Convert DTO
[Service Layer]
    ↓ Business Logic
[Repository Layer]
    ↓ JPA Query
[Database]
    ↑
[Repository Layer]
    ↑ Entity
[Service Layer]
    ↑ Map to DTO
[Controller Layer]
    ↑ JSON Response
Client Response
```

### Layer Responsibilities

1. **Controller Layer**
   - Nhận HTTP requests
   - Validate input (basic validation)
   - Convert DTO ↔ Request/Response
   - Gọi Service layer
   - Trả về HTTP response

2. **Service Layer**
   - Business logic
   - Transaction management
   - Complex validation
   - Gọi Repository layer
   - Orchestrate multiple repositories
   - Map Entity ↔ DTO

3. **Repository Layer**
   - Database operations (CRUD)
   - Custom queries
   - JPA/Hibernate operations

4. **Entity Layer**
   - Domain models
   - JPA annotations
   - Relationships

---

## 🗄️ Database Strategy

### Migration Strategy: Flyway

**Lý do chọn Flyway:**
- ✅ Version control cho database schema
- ✅ Automatic migration trên deployment
- ✅ Rollback support
- ✅ Team collaboration dễ dàng

**Migration files location:**
```
backend/src/main/resources/db/migration/
├── V1__create_users_table.sql
├── V2__create_trips_table.sql
├── V3__create_bookings_table.sql
└── ...
```

**Naming convention:**
- `V{version}__{description}.sql`
- Version: số tăng dần (1, 2, 3...)
- Description: snake_case

### JPA Strategy

**Configuration:**
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate    # KHÔNG auto generate schema
    show-sql: true          # Log SQL queries
```

**Hibernate DDL Auto modes:**
- `none`: Không làm gì
- `validate`: Validate schema, throw error nếu sai ✅ (Production)
- `update`: Auto update schema (Development only)
- `create`: Drop và create mới (Testing only)
- `create-drop`: Create khi start, drop khi stop (Testing only)

**Dự án này dùng `validate`** vì:
- Schema được quản lý bởi Flyway
- An toàn hơn, không tự động thay đổi database
- Production-ready

---

## 🔐 Security Architecture

### JWT Authentication Flow

```
1. Client → POST /api/v1/auth/login (username, password)
2. Server validates credentials
3. Server generates:
   - Access Token (15 minutes)
   - Refresh Token (7 days)
4. Client stores tokens
5. Client sends: Authorization: Bearer {access_token}
6. Server validates JWT
7. Server returns protected resource
```

### JWT Configuration

**Access Token:**
- Expiration: 15 minutes (900000 ms)
- Use: Truy cập protected endpoints
- Chứa: userId, username, roles

**Refresh Token:**
- Expiration: 7 days (604800000 ms)
- Use: Lấy access token mới khi hết hạn
- Stored: Database hoặc Redis

### Security Components (sẽ implement Phase 2)

1. **JwtTokenProvider**
   - Generate token
   - Validate token
   - Extract claims

2. **JwtAuthenticationFilter**
   - Intercept requests
   - Extract token from header
   - Validate & set authentication

3. **UserDetailsServiceImpl**
   - Load user từ database
   - Implement Spring Security UserDetailsService

---

## 🐳 Docker Infrastructure

### Services Overview

| Service | Image | Port | Purpose |
|---------|-------|------|---------|
| MySQL | mysql:8.0 | 3306 | Primary database |
| Redis | redis:7-alpine | 6379 | Cache & sessions |
| RabbitMQ | rabbitmq:3-management-alpine | 5672, 15672 | Message queue |

### MySQL Configuration

**Environment:**
- `MYSQL_ROOT_PASSWORD`: root123
- `MYSQL_DATABASE`: bus_go
- `MYSQL_USER`: busgo_user
- `MYSQL_PASSWORD`: busgo_pass

**Volume:** `mysql_data:/var/lib/mysql`

**Health check:**
```yaml
healthcheck:
  test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
  interval: 10s
  timeout: 5s
  retries: 5
```

### Redis Configuration

**Use cases:**
- Session storage
- Cache frequently accessed data (trips, routes)
- Seat hold timeout tracking
- Rate limiting

**Volume:** `redis_data:/data`

**Persistence:** AOF (Append Only File) enabled

### RabbitMQ Configuration

**Use cases:**
- Async email sending
- SMS notifications
- Payment processing
- Event-driven architecture

**Management UI:** http://localhost:15672
- Username: guest
- Password: guest

**Volume:** `rabbitmq_data:/var/lib/rabbitmq`

---

## 📱 Android App Structure (Hiện có)

### Current Android Structure

```
android-app/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   ├── build.gradle        # App-level Gradle
│   └── proguard-rules.pro
│
├── build.gradle            # Project-level Gradle
├── settings.gradle
└── gradle.properties
```

### Cần bổ sung trong Phase 1 (tiếp theo)

1. **Base Classes**
   - BaseActivity
   - BaseFragment
   - BaseViewModel

2. **Dependency Injection (Hilt)**
   - AppModule
   - NetworkModule
   - DatabaseModule

3. **Network Layer**
   - ApiService (Retrofit)
   - ApiClient
   - AuthInterceptor

4. **Database (Room)**
   - AppDatabase
   - DAOs
   - Entities

---

## 🔄 Development Workflow

### Local Development

**1. Start Infrastructure:**
```bash
docker-compose up -d
```

**2. Run Backend:**
```bash
cd backend
mvn spring-boot:run
```

**3. Run Android App:**
- Open Android Studio
- Sync Gradle
- Run on emulator

### Environment Profiles

| Profile | Use Case | Database | Logging |
|---------|----------|----------|---------|
| `dev` | Local development | localhost:3306 | DEBUG |
| `test` | Unit/Integration tests | test database | DEBUG |
| `prod` | Production | AWS RDS/Cloud | WARN |

**Activate profile:**
```bash
# Via Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Via IDE
-Dspring.profiles.active=dev

# Via Environment Variable
export SPRING_PROFILES_ACTIVE=prod
```

---

## 📝 Configuration Files Analysis

### 1. pom.xml

**Key Dependencies:**

```xml
<!-- Core Spring Boot -->
- spring-boot-starter-web          → REST API
- spring-boot-starter-data-jpa     → Database ORM
- spring-boot-starter-security     → Authentication
- spring-boot-starter-validation   → Input validation

<!-- Infrastructure -->
- spring-boot-starter-data-redis   → Caching
- spring-boot-starter-websocket    → Real-time
- spring-boot-starter-amqp         → RabbitMQ
- spring-boot-starter-mail         → Email

<!-- Database -->
- mysql-connector-j                → MySQL driver
- flyway-core                      → Database migration

<!-- Security -->
- jjwt-api, jjwt-impl, jjwt-jackson → JWT

<!-- Utilities -->
- lombok                           → Reduce boilerplate
- mapstruct                        → DTO mapping
- zxing                           → QR code generation

<!-- Documentation -->
- springdoc-openapi               → Swagger UI

<!-- External Services -->
- firebase-admin                   → Firebase integration
```

**Build Plugins:**
- spring-boot-maven-plugin: Package as executable JAR
- maven-compiler-plugin: Java 17 compilation with annotation processing

### 2. application.yml

**Main Configuration:**

```yaml
# Application
spring.application.name: busgo-backend
server.port: 8080
server.servlet.context-path: /api

# JPA
spring.jpa.hibernate.ddl-auto: validate
spring.jpa.show-sql: true

# Flyway
spring.flyway.enabled: true
spring.flyway.baseline-on-migrate: true

# JWT
jwt.secret: (256-bit secret key)
jwt.access-token-expiration: 900000    # 15 min
jwt.refresh-token-expiration: 604800000 # 7 days

# Application Settings
app.seat-hold-timeout: 900000          # 15 min
app.otp.expiration: 300000             # 5 min
app.otp.length: 6

# Swagger
springdoc.swagger-ui.path: /swagger-ui.html
springdoc.api-docs.path: /v3/api-docs
```

### 3. application-dev.yml

**Development-specific:**

```yaml
# Local Database
datasource.url: jdbc:mysql://localhost:3306/bus_go
datasource.username: root
datasource.password: root123

# Local Redis
redis.host: localhost
redis.port: 6379

# Payment Gateways (Sandbox)
payment.vnpay.url: https://sandbox.vnpayment.vn
payment.momo.endpoint: https://test-payment.momo.vn

# Debugging
logging.level.com.busgo: DEBUG
logging.level.org.hibernate.SQL: DEBUG
```

### 4. application-prod.yml

**Production-specific:**

```yaml
# Environment Variables
datasource.url: ${DATABASE_URL}
datasource.username: ${DATABASE_USERNAME}
datasource.password: ${DATABASE_PASSWORD}

# Production Redis
redis.host: ${REDIS_HOST}
redis.password: ${REDIS_PASSWORD}

# Production Payment Gateways
payment.vnpay.url: https://vnpayment.vn
payment.momo.endpoint: https://payment.momo.vn

# Security
server.error.include-message: never
server.error.include-stacktrace: never

# Logging
logging.level.root: WARN
logging.level.com.busgo: INFO
```

### 5. docker-compose.yml

**Infrastructure as Code:**

**Volumes:**
- Persistent data storage
- Survive container restarts

**Networks:**
- Isolated network for services
- Service discovery by name

**Health Checks:**
- Ensure services are ready before dependent services start
- Auto-restart on failure

---

## 🎯 Next Steps (Phase 2)

### Immediate Tasks

1. **Base Entities & Utilities**
   - [ ] BaseEntity (id, createdAt, updatedAt)
   - [ ] Auditable interface
   - [ ] DateUtils, StringUtils
   - [ ] Constants class

2. **Exception Handling**
   - [ ] GlobalExceptionHandler (@ControllerAdvice)
   - [ ] Custom exceptions
   - [ ] ErrorCode enum
   - [ ] ApiResponse wrapper

3. **Security Configuration**
   - [ ] SecurityConfig
   - [ ] JwtTokenProvider
   - [ ] JwtAuthenticationFilter
   - [ ] UserDetailsServiceImpl

4. **Sample API & Testing**
   - [ ] HealthCheckController
   - [ ] Test database connection
   - [ ] Sample CRUD endpoints
   - [ ] Integration test

### Dependencies Between Tasks

```
Base Entities
    ↓
Exception Handling
    ↓
Security Configuration
    ↓
Sample API & Testing
```

---

## 📊 Success Metrics Phase 1

✅ **Completed:**
- [x] Backend structure created
- [x] pom.xml configured with all dependencies
- [x] Application profiles (dev, prod, test)
- [x] Docker infrastructure setup
- [x] .gitignore configured
- [x] README.md created
- [x] Documentation started

🎯 **Criteria:**
- Backend structure follows best practices ✅
- All configuration files are valid ✅
- Docker services can start successfully ⏳ (need to test)
- Documentation is clear and comprehensive ✅

---

## 📚 References

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Flyway Migration](https://flywaydb.org/documentation/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8725)
- [Docker Compose](https://docs.docker.com/compose/)

---

**Người tạo:** Claude (BusGo AI Assistant)
**Ngày:** 2024-01-09
**Version:** 1.0.0
