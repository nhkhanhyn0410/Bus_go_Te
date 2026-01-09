# Entity Design - Bus_Go Backend (Java/Spring Boot)

## Tổng quan

Document này mô tả chi tiết thiết kế các JPA Entities được chuyển đổi từ MongoDB schemas sang MySQL/PostgreSQL với Spring Data JPA.

---

## Cấu trúc Package

```
com.busgo.entity/
├── base/
│   ├── BaseEntity.java              # Base class với id, createdAt, updatedAt
│   └── AuditableEntity.java         # Extends BaseEntity + createdBy, updatedBy
│
├── user/
│   ├── User.java                    # User entity
│   ├── UserRole.java                # Enum: CUSTOMER, DRIVER, OPERATOR, ADMIN
│   ├── UserStatus.java              # Enum: PENDING, ACTIVE, SUSPENDED, BANNED
│   ├── Gender.java                  # Enum: MALE, FEMALE, OTHER
│   └── MembershipTier.java          # Enum: BRONZE, SILVER, GOLD, PLATINUM
│
├── business/
│   ├── BusOperator.java             # Nhà xe
│   ├── Bus.java                     # Xe khách
│   ├── BusType.java                 # Enum: SEAT, SLEEPER, LIMOUSINE, VIP
│   ├── Route.java                   # Tuyến đường
│   ├── Trip.java                    # Chuyến đi
│   ├── TripStatus.java              # Enum: SCHEDULED, DEPARTED, ARRIVED, CANCELLED
│   └── Employee.java                # Nhân viên nhà xe
│
├── booking/
│   ├── Booking.java                 # Đơn đặt vé
│   ├── BookingStatus.java           # Enum: PENDING, CONFIRMED, CANCELLED
│   ├── Ticket.java                  # Vé điện tử
│   ├── TicketStatus.java            # Enum: ACTIVE, USED, CANCELLED
│   └── BookingHistory.java          # Lịch sử thay đổi booking
│
├── payment/
│   ├── Payment.java                 # Giao dịch thanh toán
│   ├── PaymentMethod.java           # Enum: VNPAY, MOMO, ZALOPAY, WALLET
│   ├── PaymentStatus.java           # Enum: PENDING, SUCCESS, FAILED
│   ├── Wallet.java                  # Ví điện tử
│   ├── WalletTransaction.java       # Giao dịch ví
│   ├── Voucher.java                 # Mã giảm giá
│   └── VoucherUsage.java            # Lịch sử sử dụng voucher
│
├── notification/
│   ├── Notification.java            # Thông báo
│   ├── NotificationType.java        # Enum: BOOKING_CREATED, PAYMENT_SUCCESS...
│   ├── NotificationTemplate.java    # Template thông báo
│   ├── DeviceToken.java             # FCM device token
│   └── Review.java                  # Đánh giá
│
└── system/
    ├── SystemConfig.java            # Cấu hình hệ thống
    ├── AuditLog.java                # Nhật ký hoạt động
    ├── Blog.java                    # Bài viết
    ├── Banner.java                  # Banner quảng cáo
    ├── FAQ.java                     # Câu hỏi thường gặp
    └── Complaint.java               # Khiếu nại
```

---

## 1. Base Entities

### 1.1 BaseEntity

**File**: `com.busgo.entity.base.BaseEntity`

```java
@MappedSuperclass
public abstract class BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

**Sử dụng**: Tất cả entities extends từ BaseEntity để có id, createdAt, updatedAt.

### 1.2 AuditableEntity

**File**: `com.busgo.entity.base.AuditableEntity`

```java
@MappedSuperclass
public abstract class AuditableEntity extends BaseEntity {
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private Long createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    private Long updatedBy;
}
```

**Sử dụng**: Entities cần track người tạo/sửa extends từ AuditableEntity.

---

## 2. User Module

### 2.1 User Entity

**File**: `com.busgo.entity.user.User`

**Table**: `users`

**Columns**:

| Column | Type | Nullable | Unique | Index | Description |
|--------|------|----------|--------|-------|-------------|
| `id` | BIGINT | NO | YES (PK) | YES | Primary key |
| `email` | VARCHAR(100) | YES | YES | YES | Email address |
| `phone` | VARCHAR(20) | NO | YES | YES | Phone number |
| `password` | VARCHAR(255) | NO | NO | NO | Hashed password (BCrypt) |
| `first_name` | VARCHAR(50) | YES | NO | NO | First name |
| `last_name` | VARCHAR(50) | YES | NO | NO | Last name |
| `avatar` | VARCHAR(500) | YES | NO | NO | Avatar URL |
| `date_of_birth` | DATE | YES | NO | NO | Date of birth |
| `gender` | ENUM | YES | NO | NO | MALE, FEMALE, OTHER |
| `role` | ENUM | NO | NO | YES | CUSTOMER, DRIVER, OPERATOR, ADMIN |
| `status` | ENUM | NO | NO | YES | PENDING, ACTIVE, SUSPENDED, BANNED |
| `is_email_verified` | BOOLEAN | NO | NO | NO | Email verification status |
| `is_phone_verified` | BOOLEAN | NO | NO | NO | Phone verification status |
| `google_id` | VARCHAR(100) | YES | YES | YES | Google OAuth ID |
| `facebook_id` | VARCHAR(100) | YES | YES | YES | Facebook OAuth ID |
| `loyalty_points` | INT | NO | NO | NO | Loyalty points |
| `membership_tier` | ENUM | NO | NO | NO | BRONZE, SILVER, GOLD, PLATINUM |
| `failed_login_attempts` | INT | NO | NO | NO | Failed login counter |
| `locked_until` | DATETIME | YES | NO | NO | Account lock expiry |
| `last_login_at` | DATETIME | YES | NO | NO | Last login timestamp |
| `language` | VARCHAR(5) | NO | NO | NO | Preferred language (vi, en) |
| `notification_push_enabled` | BOOLEAN | NO | NO | NO | Push notification setting |
| `notification_email_enabled` | BOOLEAN | NO | NO | NO | Email notification setting |
| `notification_sms_enabled` | BOOLEAN | NO | NO | NO | SMS notification setting |
| `referral_code` | VARCHAR(20) | YES | YES | NO | User's referral code |
| `referred_by` | VARCHAR(20) | YES | NO | NO | Referrer's code |
| `deleted_at` | DATETIME | YES | NO | NO | Soft delete timestamp |
| `created_at` | DATETIME | NO | NO | NO | Created timestamp |
| `updated_at` | DATETIME | YES | NO | NO | Updated timestamp |

**Indexes**:
```sql
CREATE INDEX idx_email ON users(email);
CREATE INDEX idx_phone ON users(phone);
CREATE INDEX idx_role_status ON users(role, status);
CREATE INDEX idx_google_id ON users(google_id);
CREATE INDEX idx_facebook_id ON users(facebook_id);
```

**Relationships**:
- `User` 1-N `Booking` (user_id)
- `User` 1-N `Ticket` (user_id)
- `User` 1-1 `Wallet` (user_id)
- `User` 1-N `Review` (user_id)
- `User` 1-N `Notification` (user_id)

**Business Rules**:
1. Email và Phone phải unique
2. Password luôn được hash với BCrypt trước khi lưu
3. Default role là CUSTOMER
4. Default status là PENDING
5. Default membership_tier là BRONZE
6. Sau 5 lần đăng nhập sai → khóa tài khoản 30 phút

---

## 3. Business Module

### 3.1 BusOperator Entity

**File**: `com.busgo.entity.business.BusOperator`

**Table**: `bus_operators`

**Columns**:

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| `id` | BIGINT | NO | Primary key |
| `name` | VARCHAR(200) | NO | Tên nhà xe |
| `slug` | VARCHAR(200) | NO | URL-friendly name |
| `description` | TEXT | YES | Mô tả |
| `logo` | VARCHAR(500) | YES | Logo URL |
| `business_license` | VARCHAR(50) | YES | Giấy phép kinh doanh |
| `tax_code` | VARCHAR(20) | YES | Mã số thuế |
| `email` | VARCHAR(100) | YES | Email liên hệ |
| `phone` | VARCHAR(20) | YES | Số điện thoại |
| `hotline` | VARCHAR(20) | YES | Hotline |
| `owner_id` | BIGINT | NO | FK → users.id |
| `status` | ENUM | NO | PENDING, APPROVED, SUSPENDED, REJECTED |
| `is_verified` | BOOLEAN | NO | Đã xác minh chưa |
| `rating` | DECIMAL(3,2) | NO | Đánh giá trung bình (1.00-5.00) |
| `total_reviews` | INT | NO | Tổng số đánh giá |
| `auto_confirm_booking` | BOOLEAN | NO | Tự động xác nhận booking |
| `cancellation_deadline_hours` | INT | NO | Hạn hủy vé (giờ) |
| `commission_rate` | DECIMAL(5,2) | NO | Tỷ lệ hoa hồng (%) |
| `created_at` | DATETIME | NO | Created timestamp |
| `updated_at` | DATETIME | YES | Updated timestamp |

**Indexes**:
```sql
CREATE UNIQUE INDEX idx_slug ON bus_operators(slug);
CREATE INDEX idx_owner_id ON bus_operators(owner_id);
CREATE INDEX idx_status ON bus_operators(status);
CREATE INDEX idx_rating ON bus_operators(rating DESC);
```

**Relationships**:
- `BusOperator` N-1 `User` (owner_id)
- `BusOperator` 1-N `Bus` (operator_id)
- `BusOperator` 1-N `Route` (operator_id)
- `BusOperator` 1-N `Trip` (operator_id)
- `BusOperator` 1-N `Employee` (operator_id)

### 3.2 Bus Entity

**File**: `com.busgo.entity.business.Bus`

**Table**: `buses`

**Columns**:

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| `id` | BIGINT | NO | Primary key |
| `operator_id` | BIGINT | NO | FK → bus_operators.id |
| `license_plate` | VARCHAR(20) | NO | Biển số xe |
| `name` | VARCHAR(100) | YES | Tên xe |
| `type` | ENUM | NO | SEAT, SLEEPER, LIMOUSINE, VIP |
| `total_seats` | INT | NO | Tổng số ghế |
| `seat_layout_rows` | INT | NO | Số hàng ghế |
| `seat_layout_columns` | INT | NO | Số cột ghế |
| `seat_layout_floors` | INT | NO | Số tầng (1 hoặc 2) |
| `seat_map_json` | JSON | YES | Sơ đồ ghế chi tiết |
| `amenities` | VARCHAR(500) | YES | Tiện nghi (wifi,ac,tv,usb...) |
| `images` | TEXT | YES | URLs hình ảnh (JSON array) |
| `status` | ENUM | NO | ACTIVE, MAINTENANCE, RETIRED |
| `created_at` | DATETIME | NO | Created timestamp |
| `updated_at` | DATETIME | YES | Updated timestamp |

**Indexes**:
```sql
CREATE UNIQUE INDEX idx_license_plate ON buses(license_plate);
CREATE INDEX idx_operator_id ON buses(operator_id);
CREATE INDEX idx_type_status ON buses(type, status);
```

**Seat Map JSON Structure**:
```json
{
  "floors": [
    {
      "floor": 1,
      "rows": 10,
      "columns": 4,
      "seats": [
        {"code": "A1", "row": 1, "col": 1, "type": "normal", "position": "window"},
        {"code": "A2", "row": 1, "col": 2, "type": "normal", "position": "aisle"},
        ...
      ]
    }
  ]
}
```

### 3.3 Route Entity

**File**: `com.busgo.entity.business.Route`

**Table**: `routes`

**Columns**:

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| `id` | BIGINT | NO | Primary key |
| `operator_id` | BIGINT | NO | FK → bus_operators.id |
| `name` | VARCHAR(200) | NO | Tên tuyến (VD: Hà Nội - Sài Gòn) |
| `departure_province` | VARCHAR(100) | NO | Tỉnh đi |
| `departure_district` | VARCHAR(100) | YES | Quận/Huyện đi |
| `departure_station` | VARCHAR(200) | NO | Bến xe đi |
| `departure_address` | VARCHAR(500) | YES | Địa chỉ đi |
| `departure_latitude` | DECIMAL(10,8) | YES | Vĩ độ điểm đi |
| `departure_longitude` | DECIMAL(11,8) | YES | Kinh độ điểm đi |
| `arrival_province` | VARCHAR(100) | NO | Tỉnh đến |
| `arrival_district` | VARCHAR(100) | YES | Quận/Huyện đến |
| `arrival_station` | VARCHAR(200) | NO | Bến xe đến |
| `arrival_address` | VARCHAR(500) | YES | Địa chỉ đến |
| `arrival_latitude` | DECIMAL(10,8) | YES | Vĩ độ điểm đến |
| `arrival_longitude` | DECIMAL(11,8) | YES | Kinh độ điểm đến |
| `distance` | INT | YES | Khoảng cách (km) |
| `estimated_duration` | INT | YES | Thời gian dự kiến (phút) |
| `base_price` | DECIMAL(10,2) | NO | Giá cơ bản |
| `stops_json` | JSON | YES | Các điểm dừng |
| `status` | ENUM | NO | ACTIVE, INACTIVE |
| `created_at` | DATETIME | NO | Created timestamp |
| `updated_at` | DATETIME | YES | Updated timestamp |

**Indexes**:
```sql
CREATE INDEX idx_operator_id ON routes(operator_id);
CREATE INDEX idx_departure_arrival ON routes(departure_province, arrival_province);
CREATE INDEX idx_status ON routes(status);
```

**Stops JSON Structure**:
```json
[
  {
    "name": "Bến xe Mỹ Đình",
    "address": "Phạm Hùng, Nam Từ Liêm, Hà Nội",
    "stopOrder": 0,
    "estimatedArrival": 0,
    "latitude": 21.0285,
    "longitude": 105.7820
  },
  {
    "name": "Trạm dừng Ninh Bình",
    "address": "QL1A, Ninh Bình",
    "stopOrder": 1,
    "estimatedArrival": 120,
    "latitude": 20.2544,
    "longitude": 105.9745
  }
]
```

### 3.4 Trip Entity

**File**: `com.busgo.entity.business.Trip`

**Table**: `trips`

**Columns**:

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| `id` | BIGINT | NO | Primary key |
| `operator_id` | BIGINT | NO | FK → bus_operators.id |
| `route_id` | BIGINT | NO | FK → routes.id |
| `bus_id` | BIGINT | NO | FK → buses.id |
| `driver_id` | BIGINT | YES | FK → employees.id |
| `departure_time` | DATETIME | NO | Thời gian khởi hành |
| `arrival_time` | DATETIME | NO | Thời gian đến dự kiến |
| `actual_departure_time` | DATETIME | YES | Thời gian khởi hành thực tế |
| `actual_arrival_time` | DATETIME | YES | Thời gian đến thực tế |
| `price` | DECIMAL(10,2) | NO | Giá vé |
| `total_seats` | INT | NO | Tổng số ghế |
| `available_seats` | INT | NO | Số ghế còn trống |
| `seat_map_json` | JSON | NO | Trạng thái ghế real-time |
| `status` | ENUM | NO | SCHEDULED, BOARDING, DEPARTED, IN_TRANSIT, ARRIVED, COMPLETED, CANCELLED |
| `current_latitude` | DECIMAL(10,8) | YES | Vĩ độ hiện tại (tracking) |
| `current_longitude` | DECIMAL(11,8) | YES | Kinh độ hiện tại (tracking) |
| `last_location_update` | DATETIME | YES | Cập nhật vị trí lần cuối |
| `delay_minutes` | INT | YES | Số phút trễ |
| `cancellation_reason` | TEXT | YES | Lý do hủy |
| `created_at` | DATETIME | NO | Created timestamp |
| `updated_at` | DATETIME | YES | Updated timestamp |

**Indexes**:
```sql
CREATE INDEX idx_operator_id ON trips(operator_id);
CREATE INDEX idx_route_departure ON trips(route_id, departure_time);
CREATE INDEX idx_status_departure ON trips(status, departure_time);
CREATE INDEX idx_bus_id ON trips(bus_id);
```

**Seat Map JSON Structure**:
```json
{
  "seats": [
    {
      "seatCode": "A1",
      "floor": 1,
      "position": "window",
      "status": "booked",
      "bookingId": 123,
      "heldBy": null,
      "heldUntil": null
    },
    {
      "seatCode": "A2",
      "floor": 1,
      "position": "aisle",
      "status": "held",
      "bookingId": null,
      "heldBy": 456,
      "heldUntil": "2024-12-10T10:15:00"
    },
    {
      "seatCode": "A3",
      "floor": 1,
      "position": "window",
      "status": "available",
      "bookingId": null,
      "heldBy": null,
      "heldUntil": null
    }
  ]
}
```

**Seat Status Values**:
- `available` - Ghế trống
- `held` - Đang giữ tạm (15 phút)
- `booked` - Đã đặt
- `unavailable` - Không khả dụng (ghế hỏng...)

---

## 4. Conversion Notes (MongoDB → MySQL)

### 4.1 Data Type Conversions

| MongoDB | MySQL/PostgreSQL | Notes |
|---------|------------------|-------|
| `ObjectId` | `BIGINT` (Auto Increment) | PK sử dụng BIGINT thay vì UUID |
| `String` | `VARCHAR(n)` | Xác định length phù hợp |
| `Number` | `INT`, `BIGINT`, `DECIMAL` | Tùy theo use case |
| `Boolean` | `BOOLEAN` hoặc `TINYINT(1)` | MySQL dùng TINYINT |
| `Date` | `DATETIME` | Lưu với timezone |
| `Object` (nested) | `JSON` | MySQL 5.7+, PostgreSQL 9.4+ |
| `Array` | `JSON` hoặc separate table | Tùy theo complexity |
| `enum` | `ENUM` hoặc `VARCHAR` | Java dùng Enum class |

### 4.2 Embedded Documents → Separate Tables

**MongoDB Embedded:**
```javascript
{
  booking: {
    contactInfo: {
      name: "Nguyen Van A",
      phone: "0912345678",
      email: "a@example.com"
    }
  }
}
```

**MySQL Approach 1 - Columns:**
```sql
CREATE TABLE bookings (
  id BIGINT PRIMARY KEY,
  contact_name VARCHAR(100),
  contact_phone VARCHAR(20),
  contact_email VARCHAR(100)
);
```

**MySQL Approach 2 - JSON:**
```sql
CREATE TABLE bookings (
  id BIGINT PRIMARY KEY,
  contact_info JSON
);
```

**Recommendation**: Nếu cần search/filter → dùng columns. Nếu chỉ lưu trữ → dùng JSON.

### 4.3 Arrays → Separate Tables

**MongoDB:**
```javascript
{
  booking: {
    seats: [
      { seatCode: "A1", passengerName: "Nguyen Van A", price: 250000 },
      { seatCode: "A2", passengerName: "Tran Thi B", price: 250000 }
    ]
  }
}
```

**MySQL:**
```sql
CREATE TABLE booking_seats (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  booking_id BIGINT NOT NULL,
  seat_code VARCHAR(10) NOT NULL,
  passenger_name VARCHAR(100) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (booking_id) REFERENCES bookings(id)
);
```

---

## 5. Naming Conventions

### 5.1 Java Code

| Element | Convention | Example |
|---------|-----------|---------|
| Package | lowercase | `com.busgo.entity.user` |
| Class | PascalCase | `BusOperator`, `BookingHistory` |
| Interface | PascalCase + I (optional) | `UserRepository`, `IUserService` |
| Enum | PascalCase | `UserRole`, `BookingStatus` |
| Enum Values | UPPER_SNAKE_CASE | `CUSTOMER`, `ACTIVE`, `PENDING` |
| Fields | camelCase | `firstName`, `loyaltyPoints` |
| Methods | camelCase | `getFullName()`, `isActive()` |
| Constants | UPPER_SNAKE_CASE | `MAX_LOGIN_ATTEMPTS` |

### 5.2 Database

| Element | Convention | Example |
|---------|-----------|---------|
| Table | snake_case (plural) | `users`, `bus_operators`, `bookings` |
| Column | snake_case | `first_name`, `loyalty_points`, `created_at` |
| Index | `idx_` + columns | `idx_email`, `idx_role_status` |
| Foreign Key | `fk_` + tables | `fk_bookings_users` |
| Unique | `uk_` + columns | `uk_email`, `uk_phone` |

---

## 6. Best Practices

### 6.1 Entity Design

**DO:**
- Sử dụng `@Entity` và `@Table` annotations
- Định nghĩa indexes với `@Index`
- Sử dụng Lombok (`@Getter`, `@Setter`, `@Builder`)
- Extends BaseEntity hoặc AuditableEntity
- Sử dụng Enum cho fixed values
- Implement `Serializable`
- Add `@Transient` helper methods
- Use `@PrePersist`, `@PreUpdate` cho validation

❌ **DON'T:**
- Đặt business logic trong Entity (→ Service layer)
- Sử dụng bidirectional relationships không cần thiết
- Fetch EAGER cho collections (→ dùng LAZY)
- Tạo quá nhiều indexes (ảnh hưởng write performance)

### 6.2 Relationships

**One-to-Many:**
```java
@Entity
public class BusOperator {
    @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bus> buses;
}

@Entity
public class Bus {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id", nullable = false)
    private BusOperator operator;
}
```

**Many-to-Many:**
```java
@Entity
public class User {
    @ManyToMany
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;
}
```

---

## 7. Next Steps

1. Tạo Base Entities (BaseEntity, AuditableEntity)
2. Tạo User Entity + Enums
3. ⏳ Tạo Business Entities (BusOperator, Bus, Route, Trip)
4. ⏳ Tạo Booking & Ticket Entities
5. ⏳ Tạo Payment & Wallet Entities
6. ⏳ Tạo Notification & Review Entities
7. ⏳ Tạo System Entities (Config, AuditLog, Blog...)
8. ⏳ Tạo DTOs (Request/Response)
9. ⏳ Tạo Repositories (Spring Data JPA)
10. ⏳ Tạo Migration scripts (Flyway/Liquibase)

---

## 8. References

- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [JPA Best Practices](https://vladmihalcea.com/jpa-hibernate-best-practices/)
- [MySQL JSON Data Type](https://dev.mysql.com/doc/refman/8.0/en/json.html)
- [Lombok Documentation](https://projectlombok.org/features/)
