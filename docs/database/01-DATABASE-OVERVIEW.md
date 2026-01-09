# 01 - Tổng quan Cơ sở dữ liệu Bus_Go

## 1. Thông tin chung

| Thuộc tính | Giá trị |
|------------|---------|
| Database | MongoDB 7.x |
| ODM | Mongoose |
| Encoding | UTF-8 |
| Timezone | UTC (chuyển đổi ở application) |

## 2. Quy ước đặt tên

| Loại | Quy tắc | Ví dụ |
|------|---------|-------|
| Collection | PascalCase, số ít | `User`, `BusOperator` |
| Field | camelCase | `firstName`, `createdAt` |
| Index | field_direction | `email_1`, `createdAt_-1` |
| Enum values | snake_case | `pending`, `in_progress` |

## 3. Danh sách Collections (30 collections)

### Nhóm 1: Người dùng & Phân quyền (5)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 1 | User | Thông tin người dùng | 02-USER-ROLE-PERMISSION.md |
| 2 | Role | Vai trò trong hệ thống | 02-USER-ROLE-PERMISSION.md |
| 3 | UserRole | Liên kết User-Role | 02-USER-ROLE-PERMISSION.md |
| 4 | Permission | Quyền hạn chi tiết | 02-USER-ROLE-PERMISSION.md |
| 5 | UserSession | Phiên đăng nhập | 02-USER-ROLE-PERMISSION.md |

### Nhóm 2: Nhà xe & Phương tiện (4)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 6 | BusOperator | Nhà xe/Doanh nghiệp | 03-BUS-OPERATOR.md |
| 7 | Employee | Nhân viên nhà xe | 03-BUS-OPERATOR.md |
| 8 | Bus | Xe khách | 03-BUS-OPERATOR.md |
| 9 | BusLayout | Mẫu sơ đồ ghế | 03-BUS-OPERATOR.md |

### Nhóm 3: Tuyến đường & Chuyến đi (3)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 10 | Route | Tuyến đường | 04-ROUTE-TRIP.md |
| 11 | Trip | Chuyến đi | 04-ROUTE-TRIP.md |
| 12 | TripSeat | Trạng thái ghế theo chuyến | 04-ROUTE-TRIP.md |

### Nhóm 4: Đặt vé (3)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 13 | Booking | Đơn đặt vé | 05-BOOKING-TICKET.md |
| 14 | Ticket | Vé điện tử | 05-BOOKING-TICKET.md |
| 15 | BookingHistory | Lịch sử thay đổi booking | 05-BOOKING-TICKET.md |

### Nhóm 5: Thanh toán & Ví (5)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 16 | Payment | Giao dịch thanh toán | 06-PAYMENT-WALLET.md |
| 17 | Wallet | Ví điện tử | 06-PAYMENT-WALLET.md |
| 18 | WalletTransaction | Lịch sử giao dịch ví | 06-PAYMENT-WALLET.md |
| 19 | Voucher | Mã giảm giá | 06-PAYMENT-WALLET.md |
| 20 | VoucherUsage | Lịch sử sử dụng voucher | 06-PAYMENT-WALLET.md |

### Nhóm 6: Thông báo & Đánh giá (4)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 21 | Notification | Thông báo | 07-NOTIFICATION-REVIEW.md |
| 22 | NotificationTemplate | Mẫu thông báo | 07-NOTIFICATION-REVIEW.md |
| 23 | Review | Đánh giá | 07-NOTIFICATION-REVIEW.md |
| 24 | DeviceToken | Token thiết bị (FCM) | 07-NOTIFICATION-REVIEW.md |

### Nhóm 7: Hệ thống & Nội dung (6)
| # | Collection | Mô tả | File |
|---|------------|-------|------|
| 25 | SystemConfig | Cấu hình hệ thống | 08-SYSTEM-CONFIG.md |
| 26 | AuditLog | Nhật ký hoạt động | 08-SYSTEM-CONFIG.md |
| 27 | Blog | Bài viết | 08-SYSTEM-CONFIG.md |
| 28 | Banner | Quảng cáo | 08-SYSTEM-CONFIG.md |
| 29 | FAQ | Câu hỏi thường gặp | 08-SYSTEM-CONFIG.md |
| 30 | Complaint | Khiếu nại | 08-SYSTEM-CONFIG.md |

## 4. Sơ đồ quan hệ tổng quan

```
┌─────────────────────────────────────────────────────────────────────┐
│                         USERS & PERMISSIONS                          │
│  ┌──────┐    ┌──────────┐    ┌──────┐    ┌────────────┐            │
│  │ User │───▶│ UserRole │◀───│ Role │───▶│ Permission │            │
│  └──────┘    └──────────┘    └──────┘    └────────────┘            │
│      │                                                               │
│      ▼                                                               │
│  ┌─────────────┐                                                    │
│  │ UserSession │                                                    │
│  └─────────────┘                                                    │
└─────────────────────────────────────────────────────────────────────┘
        │
        ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         BUS OPERATORS                                │
│  ┌─────────────┐    ┌──────────┐    ┌─────┐    ┌───────────┐       │
│  │ BusOperator │───▶│ Employee │    │ Bus │───▶│ BusLayout │       │
│  └─────────────┘    └──────────┘    └─────┘    └───────────┘       │
│         │                              │                            │
│         ▼                              ▼                            │
│     ┌───────┐                    ┌──────────┐                       │
│     │ Route │───────────────────▶│   Trip   │                       │
│     └───────┘                    └──────────┘                       │
│                                       │                             │
│                                       ▼                             │
│                                 ┌──────────┐                        │
│                                 │ TripSeat │                        │
│                                 └──────────┘                        │
└─────────────────────────────────────────────────────────────────────┘
        │
        ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         BOOKINGS & PAYMENTS                          │
│  ┌─────────┐    ┌────────┐    ┌─────────┐                          │
│  │ Booking │───▶│ Ticket │    │ Payment │                          │
│  └─────────┘    └────────┘    └─────────┘                          │
│       │                             │                               │
│       ▼                             ▼                               │
│  ┌────────────────┐           ┌────────┐    ┌───────────────────┐  │
│  │ BookingHistory │           │ Wallet │───▶│ WalletTransaction │  │
│  └────────────────┘           └────────┘    └───────────────────┘  │
│                                                                     │
│  ┌─────────┐    ┌──────────────┐                                   │
│  │ Voucher │───▶│ VoucherUsage │                                   │
│  └─────────┘    └──────────────┘                                   │
└─────────────────────────────────────────────────────────────────────┘
```

## 5. Fields chung cho tất cả collections

```javascript
// Timestamps - tự động thêm bởi Mongoose
{
  createdAt: { type: Date, default: Date.now },
  updatedAt: { type: Date, default: Date.now }
}

// Soft delete (nếu cần)
{
  isDeleted: { type: Boolean, default: false },
  deletedAt: Date,
  deletedBy: { type: ObjectId, ref: 'User' }
}
```

## 6. Chiến lược Index

### Index cơ bản
- Tất cả `_id` được index tự động
- Các field `unique` được index tự động
- Field `status` thường được index

### Compound Index
- Các query thường xuyên kết hợp nhiều điều kiện
- Ví dụ: `{ operator: 1, status: 1, createdAt: -1 }`

### Text Index
- Cho tìm kiếm full-text
- Ví dụ: Tên nhà xe, tên tuyến đường

### Geospatial Index
- Cho tìm kiếm theo vị trí
- Sử dụng `2dsphere` cho coordinates

## 7. Danh sách file tài liệu

| File | Nội dung |
|------|----------|
| `01-DATABASE-OVERVIEW.md` | Tổng quan (file này) |
| `02-USER-ROLE-PERMISSION.md` | User, Role, Permission |
| `03-BUS-OPERATOR.md` | BusOperator, Employee, Bus |
| `04-ROUTE-TRIP.md` | Route, Trip, TripSeat |
| `05-BOOKING-TICKET.md` | Booking, Ticket |
| `06-PAYMENT-WALLET.md` | Payment, Wallet, Voucher |
| `07-NOTIFICATION-REVIEW.md` | Notification, Review |
| `08-SYSTEM-CONFIG.md` | SystemConfig, AuditLog, CMS |
