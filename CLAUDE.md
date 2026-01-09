# CLAUDE.md - Dự án Bus_Go (Java Backend + Android App - Monorepo)

## Tổng quan dự án

**Bus_Go** (VeXeNhanh) là nền tảng đặt vé xe khách trực tuyến toàn diện. Hiện đang trong giai đoạn lập kế hoạch kiến trúc với thiết kế hệ thống và cơ sở dữ liệu đã hoàn thành.

**Cấu trúc dự án**: Monorepo - Backend và Android App trong cùng 1 repository

## Công nghệ sử dụng

### Backend (Java)
- **Framework:** Spring Boot 3.2.x
- **Java Version:** Java 17 LTS
- **Build Tool:** Maven 3.9.x
- **Cơ sở dữ liệu:** MySQL 8.0 / PostgreSQL 15.x
- **ORM:** Spring Data JPA (Hibernate)
- **Cache/Session:** Redis 7.x (Spring Data Redis)
- **Message Queue:** RabbitMQ 3.x / Kafka 3.x
- **Security:** Spring Security 6.x + JWT
- **API Documentation:** SpringDoc OpenAPI 3.x (Swagger)
- **Real-time:** WebSocket (Spring WebSocket + STOMP)

### Mobile (Android)
- **Language:** Java 11+
- **Min SDK:** Android 8.0 (API 26)
- **Target SDK:** Android 14 (API 34)
- **Architecture:** MVVM (Model-View-ViewModel)
- **DI:** Dagger 2 / Hilt
- **Network:** Retrofit 2.x + OkHttp
- **Async:** RxJava 3.x
- **Local DB:** Room Database
- **Image Loading:** Glide 4.x
- **Navigation:** Navigation Component
- **UI:** Material Design 3

### Dịch vụ bên thứ ba
- Firebase Auth (OAuth), FCM (Push Notifications)
- Thanh toán: VNPay, MoMo, ZaloPay
- SMS: Twilio/ESMS, Email: SendGrid/AWS SES
- Bản đồ: Google Maps Android API
- CDN: Cloudinary / AWS S3

---

## Cấu trúc Monorepo (Backend + Android trong 1 project)

```
Bus_go_app_java/                           # Root project
├── backend/                               # Backend module (Spring Boot)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── busgo/
│   │   │   │           ├── BusGoApplication.java          # Main class
│   │   │   │           │
│   │   │   │           ├── config/                        # Configuration
│   │   │   │           │   ├── SecurityConfig.java
│   │   │   │           │   ├── WebConfig.java
│   │   │   │           │   ├── RedisConfig.java
│   │   │   │           │   ├── WebSocketConfig.java
│   │   │   │           │   ├── OpenApiConfig.java         # Swagger config
│   │   │   │           │   └── AsyncConfig.java
│   │   │   │           │
│   │   │   │           ├── entity/                        # JPA Entities
│   │   │   │           │   ├── User.java
│   │   │   │           │   ├── BusOperator.java
│   │   │   │           │   ├── Bus.java
│   │   │   │           │   ├── Route.java
│   │   │   │           │   ├── Trip.java
│   │   │   │           │   ├── Booking.java
│   │   │   │           │   ├── Payment.java
│   │   │   │           │   ├── Ticket.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── repository/                    # Spring Data JPA Repositories
│   │   │   │           │   ├── UserRepository.java
│   │   │   │           │   ├── TripRepository.java
│   │   │   │           │   ├── BookingRepository.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── dto/                           # Data Transfer Objects
│   │   │   │           │   ├── request/
│   │   │   │           │   │   ├── LoginRequest.java
│   │   │   │           │   │   ├── RegisterRequest.java
│   │   │   │           │   │   ├── BookingRequest.java
│   │   │   │           │   │   └── ...
│   │   │   │           │   └── response/
│   │   │   │           │       ├── UserResponse.java
│   │   │   │           │       ├── TripResponse.java
│   │   │   │           │       ├── BookingResponse.java
│   │   │   │           │       └── ApiResponse.java       # Generic wrapper
│   │   │   │           │
│   │   │   │           ├── service/                       # Business Logic Layer
│   │   │   │           │   ├── AuthService.java
│   │   │   │           │   ├── UserService.java
│   │   │   │           │   ├── TripService.java
│   │   │   │           │   ├── BookingService.java
│   │   │   │           │   ├── PaymentService.java
│   │   │   │           │   ├── NotificationService.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── serviceimpl/                   # Service Implementations
│   │   │   │           │   ├── AuthServiceImpl.java
│   │   │   │           │   ├── UserServiceImpl.java
│   │   │   │           │   ├── TripServiceImpl.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── controller/                    # REST Controllers
│   │   │   │           │   ├── AuthController.java
│   │   │   │           │   ├── UserController.java
│   │   │   │           │   ├── TripController.java
│   │   │   │           │   ├── BookingController.java
│   │   │   │           │   ├── PaymentController.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── security/                      # Security Components
│   │   │   │           │   ├── JwtTokenProvider.java
│   │   │   │           │   ├── JwtAuthenticationFilter.java
│   │   │   │           │   ├── UserDetailsServiceImpl.java
│   │   │   │           │   └── UserPrincipal.java
│   │   │   │           │
│   │   │   │           ├── validation/                    # Custom Validators
│   │   │   │           │   ├── PhoneValidator.java
│   │   │   │           │   ├── BookingValidator.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── exception/                     # Exception Handling
│   │   │   │           │   ├── GlobalExceptionHandler.java
│   │   │   │           │   ├── BusinessException.java
│   │   │   │           │   ├── ResourceNotFoundException.java
│   │   │   │           │   ├── ValidationException.java
│   │   │   │           │   └── ErrorCode.java             # Error codes enum
│   │   │   │           │
│   │   │   │           ├── util/                          # Utility Classes
│   │   │   │           │   ├── DateUtils.java
│   │   │   │           │   ├── StringUtils.java
│   │   │   │           │   ├── QRCodeGenerator.java
│   │   │   │           │   ├── SeatMapGenerator.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── websocket/                     # WebSocket Handlers
│   │   │   │           │   ├── TripTrackingHandler.java
│   │   │   │           │   ├── NotificationHandler.java
│   │   │   │           │   └── ...
│   │   │   │           │
│   │   │   │           ├── scheduler/                     # Scheduled Jobs
│   │   │   │           │   ├── BookingExpirationScheduler.java
│   │   │   │           │   ├── TripReminderScheduler.java
│   │   │   │           │   └── SeatReleaseScheduler.java
│   │   │   │           │
│   │   │   │           └── integration/                   # External Service Integration
│   │   │   │               ├── payment/
│   │   │   │               │   ├── VNPayService.java
│   │   │   │               │   ├── MoMoService.java
│   │   │   │               │   └── ZaloPayService.java
│   │   │   │               ├── sms/
│   │   │   │               │   └── TwilioService.java
│   │   │   │               ├── email/
│   │   │   │               │   └── SendGridService.java
│   │   │   │               └── firebase/
│   │   │   │                   └── FirebaseMessagingService.java
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── application.yml                        # Main config
│   │   │       ├── application-dev.yml                    # Dev profile
│   │   │       ├── application-prod.yml                   # Production profile
│   │   │       ├── application-test.yml                   # Test profile
│   │   │       ├── db/
│   │   │       │   └── migration/                         # Flyway/Liquibase migrations
│   │   │       │       ├── V1__create_users_table.sql
│   │   │       │       ├── V2__create_trips_table.sql
│   │   │       │       └── ...
│   │   │       ├── static/
│   │   │       └── templates/
│   │   │
│   │   └── test/
│   │       └── java/
│   │           └── com/
│   │               └── busgo/
│   │                   ├── service/
│   │                   │   ├── AuthServiceTest.java
│   │                   │   └── ...
│   │                   ├── controller/
│   │                   │   ├── AuthControllerTest.java
│   │                   │   └── ...
│   │                   └── integration/
│   │                       └── BookingFlowIntegrationTest.java
│   │
│   ├── pom.xml                                            # Backend Maven config
│   ├── Dockerfile                                         # Backend Docker
│   └── README.md
│
├── android-app/                                           # Android App module
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   │   └── com/
│   │   │   │   │       └── busgo/
│   │   │   │   │           ├── BusGoApplication.java      # Application class
│   │   │   │   │           │
│   │   │   │   │           ├── ui/                        # Activity / Fragment
│   │   │   │   │           │   ├── auth/
│   │   │   │   │           │   │   ├── LoginActivity.java
│   │   │   │   │           │   │   ├── RegisterActivity.java
│   │   │   │   │           │   │   └── OTPActivity.java
│   │   │   │   │           │   ├── main/
│   │   │   │   │           │   │   ├── MainActivity.java
│   │   │   │   │           │   │   └── MainFragment.java
│   │   │   │   │           │   ├── home/
│   │   │   │   │           │   │   └── HomeFragment.java
│   │   │   │   │           │   ├── search/
│   │   │   │   │           │   │   ├── SearchResultActivity.java
│   │   │   │   │           │   │   └── FilterBottomSheet.java
│   │   │   │   │           │   ├── trip/
│   │   │   │   │           │   │   ├── TripDetailActivity.java
│   │   │   │   │           │   │   └── SeatSelectionActivity.java
│   │   │   │   │           │   ├── booking/
│   │   │   │   │           │   │   ├── BookingActivity.java
│   │   │   │   │           │   │   ├── PassengerInfoActivity.java
│   │   │   │   │           │   │   └── BookingSummaryActivity.java
│   │   │   │   │           │   ├── payment/
│   │   │   │   │           │   │   ├── PaymentActivity.java
│   │   │   │   │           │   │   └── PaymentResultActivity.java
│   │   │   │   │           │   ├── ticket/
│   │   │   │   │           │   │   ├── MyTicketsFragment.java
│   │   │   │   │           │   │   ├── TicketDetailActivity.java
│   │   │   │   │           │   │   └── QRCodeDialogFragment.java
│   │   │   │   │           │   ├── tracking/
│   │   │   │   │           │   │   └── TripTrackingActivity.java
│   │   │   │   │           │   ├── profile/
│   │   │   │   │           │   │   ├── ProfileFragment.java
│   │   │   │   │           │   │   └── EditProfileActivity.java
│   │   │   │   │           │   ├── wallet/
│   │   │   │   │           │   │   ├── WalletActivity.java
│   │   │   │   │           │   │   └── TopUpActivity.java
│   │   │   │   │           │   └── notification/
│   │   │   │   │           │       └── NotificationsFragment.java
│   │   │   │   │           │
│   │   │   │   │           ├── viewmodel/                 # ViewModels
│   │   │   │   │           │   ├── AuthViewModel.java
│   │   │   │   │           │   ├── TripViewModel.java
│   │   │   │   │           │   ├── BookingViewModel.java
│   │   │   │   │           │   ├── PaymentViewModel.java
│   │   │   │   │           │   ├── TicketViewModel.java
│   │   │   │   │           │   └── ...
│   │   │   │   │           │
│   │   │   │   │           ├── model/                     # Data Models (DTOs)
│   │   │   │   │           │   ├── User.java
│   │   │   │   │           │   ├── Trip.java
│   │   │   │   │           │   ├── Booking.java
│   │   │   │   │           │   ├── Ticket.java
│   │   │   │   │           │   ├── ApiResponse.java
│   │   │   │   │           │   └── ...
│   │   │   │   │           │
│   │   │   │   │           ├── network/                   # Network Layer
│   │   │   │   │           │   ├── ApiService.java        # Retrofit interface
│   │   │   │   │           │   ├── ApiClient.java         # Retrofit builder
│   │   │   │   │           │   ├── AuthInterceptor.java   # JWT interceptor
│   │   │   │   │           │   └── NetworkHelper.java
│   │   │   │   │           │
│   │   │   │   │           ├── repository/                # Data Repository Layer
│   │   │   │   │           │   ├── AuthRepository.java
│   │   │   │   │           │   ├── TripRepository.java
│   │   │   │   │           │   ├── BookingRepository.java
│   │   │   │   │           │   └── ...
│   │   │   │   │           │
│   │   │   │   │           ├── database/                  # Room Database
│   │   │   │   │           │   ├── AppDatabase.java
│   │   │   │   │           │   ├── dao/
│   │   │   │   │           │   │   ├── UserDao.java
│   │   │   │   │           │   │   ├── TicketDao.java
│   │   │   │   │           │   │   └── ...
│   │   │   │   │           │   └── entity/
│   │   │   │   │           │       ├── UserEntity.java
│   │   │   │   │           │       ├── TicketEntity.java
│   │   │   │   │           │       └── ...
│   │   │   │   │           │
│   │   │   │   │           ├── adapter/                   # RecyclerView Adapters
│   │   │   │   │           │   ├── TripAdapter.java
│   │   │   │   │           │   ├── TicketAdapter.java
│   │   │   │   │           │   ├── SeatAdapter.java
│   │   │   │   │           │   └── ...
│   │   │   │   │           │
│   │   │   │   │           ├── util/                      # Utility Classes
│   │   │   │   │           │   ├── DateUtils.java
│   │   │   │   │           │   ├── CurrencyUtils.java
│   │   │   │   │           │   ├── ValidationUtils.java
│   │   │   │   │           │   ├── PermissionUtils.java
│   │   │   │   │           │   └── Constants.java
│   │   │   │   │           │
│   │   │   │   │           ├── widget/                    # Custom Views
│   │   │   │   │           │   ├── SeatMapView.java
│   │   │   │   │           │   ├── CustomSearchView.java
│   │   │   │   │           │   └── ...
│   │   │   │   │           │
│   │   │   │   │           ├── service/                   # Background Services
│   │   │   │   │           │   ├── LocationTrackingService.java
│   │   │   │   │           │   └── FCMService.java        # Firebase Messaging
│   │   │   │   │           │
│   │   │   │   │           └── di/                        # Dependency Injection (Hilt)
│   │   │   │   │               ├── AppModule.java
│   │   │   │   │               ├── NetworkModule.java
│   │   │   │   │               └── DatabaseModule.java
│   │   │   │   │
│   │   │   │   ├── res/
│   │   │   │   │   ├── layout/                            # XML layouts
│   │   │   │   │   ├── drawable/                          # Images, icons
│   │   │   │   │   ├── values/
│   │   │   │   │   │   ├── strings.xml
│   │   │   │   │   │   ├── colors.xml
│   │   │   │   │   │   ├── styles.xml
│   │   │   │   │   │   └── dimens.xml
│   │   │   │   │   ├── navigation/                        # Navigation graphs
│   │   │   │   │   └── menu/                              # Menu resources
│   │   │   │   │
│   │   │   │   └── AndroidManifest.xml
│   │   │   │
│   │   │   └── test/
│   │   │       └── java/
│   │   │
│   │   ├── build.gradle                                   # App-level Gradle
│   │   └── proguard-rules.pro
│   │
│   ├── build.gradle                                       # Project-level Gradle
│   ├── settings.gradle
│   └── gradle.properties
│
├── shared/                                                # Shared DTOs (Optional)
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── busgo/
│                       └── dto/                            # DTOs dùng chung
│                           ├── UserDto.java
│                           ├── TripDto.java
│                           ├── BookingDto.java
│                           └── ...
│
├── docker-compose.yml                                     # Docker services (MySQL, Redis, RabbitMQ)
├── .gitignore                                             # Git ignore cho cả backend và android
├── README.md                                              # Root README
└── CLAUDE.md                                              # File này
```

---

## Ưu điểm của cấu trúc Monorepo

### Advantages

1. **Quản lý dễ dàng hơn**
   - Chỉ 1 repository duy nhất
   - Git history đồng bộ giữa backend và frontend
   - Dễ dàng track changes liên quan đến cả 2 phía

2. **Chia sẻ code**
   - DTOs có thể share giữa backend và android (trong thư mục `shared/`)
   - Constants, enums, error codes có thể tái sử dụng

3. **Development thuận tiện**
   - Mở 1 project trong IDE có thể code cả backend và android
   - Dễ dàng test end-to-end
   - API contract changes được sync ngay

4. **CI/CD đơn giản**
   - Chỉ cần setup 1 pipeline duy nhất
   - Build cả backend và android trong 1 workflow

5. **Versioning thống nhất**
   - Backend và Android app có cùng version
   - Dễ quản lý releases

### Lưu ý

- Project size sẽ lớn hơn
- Clone time lâu hơn
- IDE có thể lag nếu máy yếu
- Cần cấu hình Git ignore cẩn thận

---

## Cấu hình Backend

### backend/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
    </parent>

    <groupId>com.busgo</groupId>
    <artifactId>busgo-backend</artifactId>
    <version>1.0.0</version>
    <name>BusGo Backend</name>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-websocket</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-mail</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-amqp</artifactId>
        </dependency>

        <!-- Database -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Firebase Admin SDK -->
        <dependency>
            <groupId>com.google.firebase</groupId>
            <artifactId>firebase-admin</artifactId>
            <version>9.2.0</version>
        </dependency>

        <!-- OpenAPI (Swagger) -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.3.0</version>
        </dependency>

        <!-- MapStruct (DTO Mapping) -->
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
            <version>1.5.5.Final</version>
        </dependency>

        <!-- Commons Libraries -->
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
        </dependency>

        <!-- QR Code Generator -->
        <dependency>
            <groupId>com.google.zxing</groupId>
            <artifactId>core</artifactId>
            <version>3.5.2</version>
        </dependency>
        <dependency>
            <groupId>com.google.zxing</groupId>
            <artifactId>javase</artifactId>
            <version>3.5.2</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### backend/src/main/resources/application.yml

```yaml
spring:
  application:
    name: busgo-backend

  profiles:
    active: dev

  datasource:
    url: jdbc:mysql://localhost:3306/bus_go?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: yourpassword
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: validate        # Use Flyway for migrations
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQL8Dialect

  redis:
    host: localhost
    port: 6379
    password:
    timeout: 2000ms

  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

# JWT Configuration
jwt:
  secret: your-256-bit-secret-key-here
  access-token-expiration: 900000        # 15 minutes
  refresh-token-expiration: 604800000    # 7 days

# Firebase Configuration
firebase:
  credentials-path: classpath:firebase-service-account.json

# Payment Gateway Configuration
vnpay:
  tmn-code: YOUR_TMN_CODE
  hash-secret: YOUR_HASH_SECRET
  url: https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
  return-url: http://localhost:8080/api/v1/payments/vnpay/callback

momo:
  partner-code: YOUR_PARTNER_CODE
  access-key: YOUR_ACCESS_KEY
  secret-key: YOUR_SECRET_KEY
  endpoint: https://test-payment.momo.vn

zalopay:
  app-id: YOUR_APP_ID
  key1: YOUR_KEY1
  key2: YOUR_KEY2
  endpoint: https://sb-openapi.zalopay.vn/v2

# Logging
logging:
  level:
    root: INFO
    com.busgo: DEBUG
  file:
    name: logs/busgo.log
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"

# Server Configuration
server:
  port: 8080
  servlet:
    context-path: /api
```

---

## Cấu hình Android App

### android-app/build.gradle (Project Level)

```gradle
// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.2.0'
        classpath 'com.google.gms:google-services:4.4.0'
        classpath 'com.google.dagger:hilt-android-gradle-plugin:2.50'
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

task clean(type: Delete) {
    delete rootProject.buildDir
}
```

### android-app/app/build.gradle (App Level)

```gradle
plugins {
    id 'com.android.application'
    id 'com.google.gms.google-services'
    id 'com.google.dagger.hilt.android'
}

android {
    namespace 'com.busgo'
    compileSdk 34

    defaultConfig {
        applicationId "com.busgo"
        minSdk 26
        targetSdk 34
        versionCode 1
        versionName "1.0.0"

        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"

        // API Base URL - Point to backend trong cùng project
        buildConfigField "String", "BASE_URL", "\"http://192.168.1.100:8080/api/\""
    }

    buildTypes {
        release {
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
            buildConfigField "String", "BASE_URL", "\"https://api.busgo.vn/api/\""
        }
        debug {
            buildConfigField "String", "BASE_URL", "\"http://10.0.2.2:8080/api/\""  // Android Emulator localhost
        }
    }

    buildFeatures {
        viewBinding true
        dataBinding true
        buildConfig true
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    // AndroidX Core
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.core:core:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.cardview:cardview:1.0.0'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'

    // Material Design
    implementation 'com.google.android.material:material:1.11.0'

    // Navigation Component
    implementation 'androidx.navigation:navigation-fragment:2.7.6'
    implementation 'androidx.navigation:navigation-ui:2.7.6'

    // Lifecycle Components
    implementation 'androidx.lifecycle:lifecycle-viewmodel:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-livedata:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-runtime:2.7.0'

    // Room Database
    implementation 'androidx.room:room-runtime:2.6.1'
    annotationProcessor 'androidx.room:room-compiler:2.6.1'

    // Retrofit + OkHttp
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'

    // RxJava
    implementation 'io.reactivex.rxjava3:rxjava:3.1.8'
    implementation 'io.reactivex.rxjava3:rxandroid:3.0.2'
    implementation 'com.squareup.retrofit2:adapter-rxjava3:2.9.0'

    // Dagger Hilt (Dependency Injection)
    implementation 'com.google.dagger:hilt-android:2.50'
    annotationProcessor 'com.google.dagger:hilt-compiler:2.50'

    // Glide (Image Loading)
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'

    // Firebase
    implementation platform('com.google.firebase:firebase-bom:32.7.0')
    implementation 'com.google.firebase:firebase-messaging'
    implementation 'com.google.firebase:firebase-analytics'
    implementation 'com.google.firebase:firebase-auth'

    // Google Maps
    implementation 'com.google.android.gms:play-services-maps:18.2.0'
    implementation 'com.google.android.gms:play-services-location:21.1.0'

    // QR Code
    implementation 'com.journeyapps:zxing-android-embedded:4.3.0'

    // Biometric Authentication
    implementation 'androidx.biometric:biometric:1.1.0'

    // Gson
    implementation 'com.google.code.gson:gson:2.10.1'

    // Testing
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
}
```

---

## Root .gitignore

```gitignore
# Backend (Maven)
backend/target/
backend/.mvn/
backend/mvnw
backend/mvnw.cmd
backend/logs/

# Android
android-app/.gradle/
android-app/.idea/
android-app/build/
android-app/app/build/
android-app/local.properties
android-app/*.iml
android-app/.DS_Store
android-app/captures/
android-app/.externalNativeBuild/
android-app/.cxx/

# Shared
.env
.env.local
*.log

# OS
.DS_Store
Thumbs.db

# IDE
.idea/
.vscode/
*.swp
*.swo
*~
```

---

## Docker Compose (Root Level)

### docker-compose.yml

```yaml
version: '3.8'

services:
  # MySQL Database
  mysql:
    image: mysql:8.0
    container_name: busgo-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: bus_go
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    networks:
      - busgo-network

  # Redis Cache
  redis:
    image: redis:7-alpine
    container_name: busgo-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - busgo-network

  # RabbitMQ Message Queue
  rabbitmq:
    image: rabbitmq:3-management-alpine
    container_name: busgo-rabbitmq
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    ports:
      - "5672:5672"    # AMQP port
      - "15672:15672"  # Management UI
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq
    networks:
      - busgo-network

  # Backend (Spring Boot)
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: busgo-backend
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/bus_go?useSSL=false&serverTimezone=UTC
      - SPRING_DATASOURCE_USERNAME=root
      - SPRING_DATASOURCE_PASSWORD=root123
      - SPRING_REDIS_HOST=redis
      - SPRING_RABBITMQ_HOST=rabbitmq
    depends_on:
      - mysql
      - redis
      - rabbitmq
    networks:
      - busgo-network

volumes:
  mysql_data:
  redis_data:
  rabbitmq_data:

networks:
  busgo-network:
    driver: bridge
```

---

## Workflow Development

### 1. Setup Project

```bash
# Clone repository
git clone https://github.com/your-username/Bus_go_app_java.git
cd Bus_go_app_java

# Start database services
docker-compose up -d mysql redis rabbitmq

# Start backend
cd backend
mvn spring-boot:run

# Open Android app in Android Studio
# File -> Open -> Bus_go_app_java/android-app
```

### 2. Development Workflow

**Backend Development:**
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Android Development:**
```bash
cd android-app
./gradlew assembleDebug
./gradlew installDebug
```

**Both together:**
- Terminal 1: Run backend
- Android Studio: Open android-app và run

### 3. Testing

**Backend Tests:**
```bash
cd backend
mvn test
```

**Android Tests:**
```bash
cd android-app
./gradlew test
./gradlew connectedAndroidTest
```

### 4. Build for Production

**Backend:**
```bash
cd backend
mvn clean package
docker build -t busgo-backend:1.0.0 .
```

**Android:**
```bash
cd android-app
./gradlew bundleRelease
```

---

## Lộ trình xây dựng hệ thống

### Phase 1: Khởi tạo Monorepo

**Tasks:**
- [ ] Tạo cấu trúc thư mục root
- [ ] Setup backend module (Spring Boot)
- [ ] Setup android-app module
- [ ] Cấu hình docker-compose.yml
- [ ] Tạo .gitignore cho root
- [ ] Tạo README.md tổng quan
- [ ] Test cả 2 modules build thành công

### Phase 2-7: Follow roadmap như trước

Các phase còn lại giống như đã định nghĩa, chỉ khác là:
- Backend code trong `backend/`
- Android code trong `android-app/`
- Shared DTOs (nếu cần) trong `shared/`

---

## Các lệnh thường dùng

### Root Level

```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View logs
docker-compose logs -f backend

# Clean everything
docker-compose down -v
rm -rf backend/target
rm -rf android-app/.gradle
```

### Backend

```bash
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
mvn test

# Package
mvn clean package
```

### Android

```bash
cd android-app

# Build debug
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Run tests
./gradlew test

# Clean
./gradlew clean
```

---

## Kết luận

Cấu trúc Monorepo này cho phép bạn:

**Quản lý dễ dàng**: Cả backend và Android trong 1 repository
**Sync API**: Thay đổi API được reflect ngay lập tức
**Share code**: DTOs và constants có thể dùng chung
**CI/CD đơn giản**: 1 pipeline build cả 2
**Versioning thống nhất**: Backend và Android cùng version

Hãy bắt đầu với Phase 1 để setup cấu trúc project này! 🚀
