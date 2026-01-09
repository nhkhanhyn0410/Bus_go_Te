# BusGo - Bus Ticket Booking Platform

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Android](https://img.shields.io/badge/Android-API%2026+-green.svg)](https://developer.android.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-7.x-red.svg)](https://redis.io/)

Nền tảng đặt vé xe khách trực tuyến toàn diện với Backend API, Customer App, Driver App và Web Dashboard.

---

## 📋 Mục lục

- [Tổng quan](#-tổng-quan)
- [Cấu trúc dự án](#-cấu-trúc-dự-án)
- [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
- [Yêu cầu hệ thống](#-yêu-cầu-hệ-thống)
- [Cài đặt](#-cài-đặt)
- [Chạy dự án](#-chạy-dự-án)
- [API Documentation](#-api-documentation)
- [Lộ trình phát triển](#-lộ-trình-phát-triển)
- [Contributing](#-contributing)

---

## 🎯 Tổng quan

**BusGo** là nền tảng đặt vé xe khách trực tuyến bao gồm:

- ✅ **Backend API** - Spring Boot REST API
- 📱 **Customer Android App** - Ứng dụng đặt vé cho khách hàng
- 🚗 **Driver Android App** - Ứng dụng cho tài xế
- 💻 **Web Dashboard** - Quản lý cho nhà xe và admin

### Tính năng chính

#### Khách hàng (Customer)
- 🔐 Đăng ký/Đăng nhập (Email, SĐT, Google, Facebook)
- 🔍 Tìm kiếm chuyến xe theo tuyến, ngày giờ
- 🪑 Chọn ghế/giường trực quan
- 💳 Thanh toán (VNPay, MoMo, ZaloPay)
- 🎫 Quản lý vé với QR Code
- 📍 Theo dõi xe realtime trên bản đồ
- 🎁 Khuyến mãi & Điểm thưởng

#### Tài xế (Driver)
- ✅ Check-in hành khách (QR Scanner)
- 📍 GPS tracking realtime
- 🗺️ Dẫn đường cho chuyến đi
- 💰 Theo dõi thu nhập

#### Nhà xe (Operator)
- 🚌 Quản lý xe, tài xế, tuyến đường
- 📅 Tạo và quản lý chuyến xe
- 📊 Báo cáo doanh thu

---

## 📁 Cấu trúc dự án

```
Bus_go_Te/                          # Root Monorepo
│
├── backend/                        # Spring Boot Backend API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/busgo/
│   │   │   │   ├── BusGoApplication.java
│   │   │   │   ├── config/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   ├── controller/
│   │   │   │   ├── security/
│   │   │   │   └── ...
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       ├── application-prod.yml
│   │   │       └── db/migration/
│   │   └── test/
│   └── pom.xml
│
├── android-app/                    # Customer Android App
│   ├── app/
│   │   ├── src/main/java/com/busgo/
│   │   │   ├── ui/
│   │   │   ├── viewmodel/
│   │   │   ├── network/
│   │   │   └── ...
│   │   └── build.gradle
│   └── build.gradle
│
├── android-driver-app/             # Driver Android App (Phase 8)
├── web-dashboard/                  # Web Dashboard (Phase 9)
├── docker-compose.yml              # Docker services
├── .gitignore
├── README.md
└── CLAUDE.md                       # Tài liệu dự án chi tiết
```

---

## 🛠️ Công nghệ sử dụng

### Backend
- **Framework:** Spring Boot 3.2.x
- **Java:** 17 LTS
- **Database:** MySQL 8.0
- **Cache:** Redis 7.x
- **Message Queue:** RabbitMQ 3.x
- **Security:** Spring Security + JWT
- **API Docs:** SpringDoc OpenAPI (Swagger)
- **Real-time:** WebSocket

### Android
- **Language:** Java 11+
- **Min SDK:** Android 8.0 (API 26)
- **Target SDK:** Android 14 (API 34)
- **Architecture:** MVVM
- **DI:** Hilt
- **Network:** Retrofit + OkHttp
- **Async:** RxJava 3
- **Database:** Room

### Third-party Services
- Firebase (Auth, FCM)
- VNPay, MoMo, ZaloPay (Payment)
- Google Maps (Tracking)
- Twilio (SMS), SendGrid (Email)

---

## 💻 Yêu cầu hệ thống

### Backend Development
- **Java JDK 17** hoặc mới hơn
- **Maven 3.9+**
- **Docker & Docker Compose** (cho MySQL, Redis, RabbitMQ)
- **IDE:** IntelliJ IDEA / Eclipse / VS Code

### Android Development
- **Android Studio** Hedgehog (2023.1.1) hoặc mới hơn
- **Android SDK** API 26-34
- **Java JDK 11+**

### Database Services
- **MySQL 8.0** (hoặc sử dụng Docker)
- **Redis 7.x** (hoặc sử dụng Docker)
- **RabbitMQ 3.x** (hoặc sử dụng Docker)

---

## 🚀 Cài đặt

### 1. Clone Repository

```bash
git clone https://github.com/your-username/Bus_go_Te.git
cd Bus_go_Te
```

### 2. Setup Database Services với Docker

```bash
# Start MySQL, Redis, RabbitMQ
docker-compose up -d

# Verify services are running
docker-compose ps

# View logs
docker-compose logs -f
```

**Services URLs:**
- MySQL: `localhost:3306`
- Redis: `localhost:6379`
- RabbitMQ Management: `http://localhost:15672` (guest/guest)

### 3. Setup Backend

```bash
cd backend

# Build project
mvn clean install

# Run application (dev profile)
mvn spring-boot:run

# Or run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Backend sẽ chạy tại:** `http://localhost:8080/api`

### 4. Setup Android App

```bash
# Open Android Studio
# File -> Open -> chọn thư mục Bus_go_Te/android-app

# Sync Gradle
# Build -> Make Project

# Cấu hình Backend URL trong build.gradle
# buildConfigField "String", "BASE_URL", "\"http://YOUR_IP:8080/api/\""

# Run on emulator or device
```

---

## 🎮 Chạy dự án

### Development Workflow

#### Terminal 1: Start Docker Services
```bash
docker-compose up
```

#### Terminal 2: Run Backend
```bash
cd backend
mvn spring-boot:run
```

#### Android Studio: Run Android App
1. Mở `Bus_go_Te/android-app` trong Android Studio
2. Cấu hình BASE_URL trong `build.gradle`
3. Run app trên emulator hoặc thiết bị

### Dừng Services

```bash
# Stop backend: Ctrl+C

# Stop Docker services
docker-compose down

# Stop và xóa volumes
docker-compose down -v
```

---

## 📚 API Documentation

Sau khi chạy backend, truy cập Swagger UI:

**Swagger UI:** `http://localhost:8080/api/swagger-ui.html`

**API Docs JSON:** `http://localhost:8080/api/v3/api-docs`

### Main API Endpoints

```
Auth:
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh-token
POST   /api/v1/auth/logout

Trips:
GET    /api/v1/trips/search
GET    /api/v1/trips/{id}
GET    /api/v1/trips/{id}/available-seats

Bookings:
POST   /api/v1/bookings
GET    /api/v1/bookings/{id}
PUT    /api/v1/bookings/{id}/cancel

Payments:
POST   /api/v1/payments/vnpay/create
POST   /api/v1/payments/momo/create
POST   /api/v1/payments/zalopay/create
```

---

## 🗺️ Lộ trình phát triển

### ✅ Phase 1: Foundation & Setup (HOÀN THÀNH)
- [x] Backend structure
- [x] Docker configuration
- [x] Base configuration files
- [x] Android app structure

### 🔨 Phase 2: Authentication (ĐANG LÀM)
- [ ] User entity & repository
- [ ] JWT authentication
- [ ] Login/Register APIs
- [ ] Android auth screens

### 📅 Phase 3-7: Customer App MVP (16-20 tuần)
- Trip Search & Booking
- Payment Integration
- Real-time Tracking
- Promotions & Loyalty

### 📅 Phase 8: Driver App (2-3 tuần)

### 📅 Phase 9: Web Dashboard (3-4 tuần)

### 📅 Phase 10: Testing & Launch (2-3 tuần)

**Chi tiết đầy đủ:** Xem file [CLAUDE.md](./CLAUDE.md)

---

## 🔧 Configuration

### Backend Configuration

**Database:** `backend/src/main/resources/application-dev.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bus_go
    username: root
    password: root123
```

**JWT Secret:** `backend/src/main/resources/application.yml`
```yaml
jwt:
  secret: YOUR_SECRET_KEY
  access-token-expiration: 900000
```

### Android Configuration

**API Base URL:** `android-app/app/build.gradle`
```gradle
buildConfigField "String", "BASE_URL", "\"http://192.168.1.100:8080/api/\""
```

---

## 🧪 Testing

### Backend Tests
```bash
cd backend

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Run with coverage
mvn clean test jacoco:report
```

### Android Tests
```bash
cd android-app

# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest
```

---

## 📦 Build for Production

### Backend
```bash
cd backend

# Package as JAR
mvn clean package

# Build Docker image
docker build -t busgo-backend:1.0.0 .
```

### Android
```bash
cd android-app

# Build release APK
./gradlew assembleRelease

# Build Android App Bundle (AAB)
./gradlew bundleRelease
```

---

## 🤝 Contributing

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License.

---

## 👥 Team

- **BusGo Development Team**
- Email: support@busgo.vn
- Website: https://busgo.vn

---

## 📞 Support

- 📧 Email: support@busgo.vn
- 📱 Hotline: 1900-xxxx
- 📖 Documentation: [CLAUDE.md](./CLAUDE.md)

---

**Made with ❤️ by BusGo Team**
