# 05 - Đặt vé & Vé điện tử

## Tổng quan

```
┌─────────┐
│ Booking │
└────┬────┘
     │
     ├────────────────┐
     ▼                ▼
┌────────┐    ┌────────────────┐
│ Ticket │    │ BookingHistory │
└────────┘    └────────────────┘
```

---

## 1. Collection: Booking

### Mô tả
Đơn đặt vé của khách hàng.

### Schema

```javascript
const bookingSchema = new Schema({
  // === MÃ ĐẶT VÉ ===
  bookingCode: {
    type: String,
    required: true,
    unique: true,
    uppercase: true
    // Format: BG-XXXXXX (6 ký tự random)
  },

  // === LIÊN KẾT ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  trip: {
    type: Schema.Types.ObjectId,
    ref: 'Trip',
    required: true
  },
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    required: true
  },

  // === THÔNG TIN LIÊN HỆ ===
  contactInfo: {
    name: {
      type: String,
      required: true,
      trim: true
    },
    phone: {
      type: String,
      required: true
    },
    email: {
      type: String,
      lowercase: true
    }
  },

  // === DANH SÁCH GHẾ ĐẶT ===
  seats: [{
    seatCode: {
      type: String,
      required: true
    },
    floor: Number,
    position: String,       // window, aisle, middle
    // Thông tin hành khách
    passenger: {
      name: {
        type: String,
        required: true
      },
      phone: String,
      idNumber: String,     // CCCD/CMND
      idType: {
        type: String,
        enum: ['cccd', 'cmnd', 'passport'],
        default: 'cccd'
      }
    },
    // Giá vé
    originalPrice: Number,
    priceModifier: {        // Hệ số giá (VIP, couple...)
      type: Number,
      default: 1
    },
    finalPrice: Number
  }],

  // === ĐIỂM ĐÓN/TRẢ ===
  pickupPoint: {
    stopId: Schema.Types.ObjectId,
    name: String,
    address: String,
    time: Date,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    },
    notes: String           // Ghi chú đón khách
  },
  dropoffPoint: {
    stopId: Schema.Types.ObjectId,
    name: String,
    address: String,
    time: Date,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    },
    notes: String
  },

  // === THANH TOÁN ===
  pricing: {
    subtotal: {             // Tổng giá vé
      type: Number,
      required: true
    },
    discount: {             // Giảm giá
      type: Number,
      default: 0
    },
    discountDetails: {
      voucher: {
        type: Schema.Types.ObjectId,
        ref: 'Voucher'
      },
      voucherCode: String,
      voucherDiscount: Number,
      loyaltyPointsUsed: Number,
      loyaltyDiscount: Number,
      promotionDiscount: Number
    },
    serviceFee: {           // Phí dịch vụ
      type: Number,
      default: 0
    },
    totalAmount: {          // Tổng thanh toán
      type: Number,
      required: true
    }
  },

  // === PHƯƠNG THỨC THANH TOÁN ===
  paymentMethod: {
    type: String,
    enum: ['vnpay', 'momo', 'zalopay', 'wallet', 'bank_transfer', 'cash'],
    required: true
  },
  paymentStatus: {
    type: String,
    enum: ['pending', 'processing', 'paid', 'failed', 'refunded', 'partial_refund'],
    default: 'pending'
  },
  paidAt: Date,
  paidAmount: Number,

  // === TRẠNG THÁI ĐẶT VÉ ===
  status: {
    type: String,
    enum: [
      'pending',            // Chờ thanh toán
      'confirmed',          // Đã xác nhận
      'completed',          // Hoàn thành (sau khi trip kết thúc)
      'cancelled',          // Đã hủy
      'no_show',            // Khách không đến
      'expired'             // Hết hạn thanh toán
    ],
    default: 'pending'
  },

  // === THỜI HẠN ===
  expiresAt: {              // Hạn thanh toán
    type: Date,
    required: true
  },

  // === HỦY VÉ ===
  cancellation: {
    cancelledAt: Date,
    cancelledBy: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    },
    reason: String,
    refundAmount: Number,
    refundStatus: {
      type: String,
      enum: ['pending', 'processing', 'completed', 'failed']
    },
    refundedAt: Date,
    cancellationFee: Number,
    cancellationFeePercent: Number
  },

  // === NGUỒN ĐẶT VÉ ===
  source: {
    type: String,
    enum: ['web', 'mobile_app', 'pos', 'agent', 'api'],
    default: 'web'
  },
  sourceDetails: {
    deviceType: String,     // ios, android, desktop
    browser: String,
    appVersion: String,
    ipAddress: String,
    agentId: Schema.Types.ObjectId
  },

  // === GHI CHÚ ===
  customerNotes: String,    // Ghi chú của khách
  internalNotes: String,    // Ghi chú nội bộ

  // === ĐÁNH GIÁ ===
  isReviewed: {
    type: Boolean,
    default: false
  },
  reviewId: {
    type: Schema.Types.ObjectId,
    ref: 'Review'
  },

  // === LOYALTY ===
  loyaltyPointsEarned: {
    type: Number,
    default: 0
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ bookingCode: 1 }                          // unique
{ user: 1, createdAt: -1 }
{ trip: 1, status: 1 }
{ operator: 1, status: 1, createdAt: -1 }
{ status: 1, createdAt: -1 }
{ paymentStatus: 1 }
{ expiresAt: 1 }                            // TTL cho auto-expire
{ 'contactInfo.phone': 1 }
{ 'seats.seatCode': 1 }

// Text search
{ bookingCode: 'text', 'contactInfo.name': 'text', 'contactInfo.phone': 'text' }
```

### Enum Values

**status:**
| Value | Mô tả |
|-------|-------|
| `pending` | Chờ thanh toán |
| `confirmed` | Đã xác nhận (đã thanh toán) |
| `completed` | Hoàn thành chuyến |
| `cancelled` | Đã hủy |
| `no_show` | Khách không đến |
| `expired` | Hết hạn thanh toán |

**paymentStatus:**
| Value | Mô tả |
|-------|-------|
| `pending` | Chờ thanh toán |
| `processing` | Đang xử lý |
| `paid` | Đã thanh toán |
| `failed` | Thất bại |
| `refunded` | Đã hoàn tiền |
| `partial_refund` | Hoàn tiền một phần |

**paymentMethod:**
| Value | Mô tả |
|-------|-------|
| `vnpay` | VNPay |
| `momo` | Ví MoMo |
| `zalopay` | ZaloPay |
| `wallet` | Ví BusGo |
| `bank_transfer` | Chuyển khoản |
| `cash` | Tiền mặt |

---

## 2. Collection: Ticket

### Mô tả
Vé điện tử được tạo từ booking, mỗi ghế một vé.

### Schema

```javascript
const ticketSchema = new Schema({
  // === MÃ VÉ ===
  ticketCode: {
    type: String,
    required: true,
    unique: true,
    uppercase: true
    // Format: TK-XXXXXXXXXXXX (12 ký tự)
  },

  // === LIÊN KẾT ===
  booking: {
    type: Schema.Types.ObjectId,
    ref: 'Booking',
    required: true
  },
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  trip: {
    type: Schema.Types.ObjectId,
    ref: 'Trip',
    required: true
  },
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    required: true
  },

  // === THÔNG TIN CHUYẾN ===
  tripInfo: {
    departureTime: Date,
    arrivalTime: Date,
    routeName: String,
    busLicensePlate: String,
    busType: String
  },

  // === THÔNG TIN GHẾ ===
  seat: {
    code: {
      type: String,
      required: true
    },
    floor: Number,
    position: String,
    type: String            // normal, vip, couple
  },

  // === THÔNG TIN HÀNH KHÁCH ===
  passenger: {
    name: {
      type: String,
      required: true
    },
    phone: String,
    idNumber: String,
    idType: String
  },

  // === ĐIỂM ĐÓN/TRẢ ===
  pickupPoint: {
    name: String,
    address: String,
    time: Date
  },
  dropoffPoint: {
    name: String,
    address: String,
    time: Date
  },

  // === GIÁ VÉ ===
  price: {
    type: Number,
    required: true
  },

  // === QR CODE ===
  qrCode: {
    data: String,           // Dữ liệu mã hóa trong QR
    imageUrl: String        // URL hình QR
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: [
      'active',             // Vé còn hiệu lực
      'used',               // Đã sử dụng
      'cancelled',          // Đã hủy
      'expired',            // Hết hạn
      'transferred'         // Đã chuyển nhượng
    ],
    default: 'active'
  },

  // === CHECK-IN ===
  checkIn: {
    checkedInAt: Date,
    checkedInBy: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    },
    method: {
      type: String,
      enum: ['qr_scan', 'manual', 'auto']
    },
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    }
  },

  // === CHUYỂN NHƯỢNG VÉ ===
  transfer: {
    transferredAt: Date,
    transferredTo: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    },
    originalOwner: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    },
    reason: String
  },

  // === METADATA ===
  issuedAt: {
    type: Date,
    default: Date.now
  },
  validFrom: Date,
  validUntil: Date
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ ticketCode: 1 }                   // unique
{ booking: 1 }
{ user: 1, status: 1 }
{ trip: 1, status: 1 }
{ operator: 1 }
{ status: 1 }
{ 'seat.code': 1, trip: 1 }
{ 'qrCode.data': 1 }
{ 'passenger.idNumber': 1 }
```

### Enum Values

**status:**
| Value | Mô tả |
|-------|-------|
| `active` | Vé còn hiệu lực |
| `used` | Đã check-in/sử dụng |
| `cancelled` | Đã hủy |
| `expired` | Hết hạn (chuyến đã qua) |
| `transferred` | Đã chuyển nhượng |

---

## 3. Collection: BookingHistory

### Mô tả
Lịch sử thay đổi trạng thái và cập nhật của booking.

### Schema

```javascript
const bookingHistorySchema = new Schema({
  // === LIÊN KẾT ===
  booking: {
    type: Schema.Types.ObjectId,
    ref: 'Booking',
    required: true
  },

  // === HÀNH ĐỘNG ===
  action: {
    type: String,
    enum: [
      'created',              // Tạo booking
      'payment_initiated',    // Bắt đầu thanh toán
      'payment_success',      // Thanh toán thành công
      'payment_failed',       // Thanh toán thất bại
      'confirmed',            // Xác nhận booking
      'seats_changed',        // Đổi ghế
      'pickup_changed',       // Đổi điểm đón
      'dropoff_changed',      // Đổi điểm trả
      'passenger_updated',    // Cập nhật hành khách
      'cancellation_requested', // Yêu cầu hủy
      'cancelled',            // Đã hủy
      'refund_initiated',     // Bắt đầu hoàn tiền
      'refund_completed',     // Hoàn tiền xong
      'checked_in',           // Check-in
      'completed',            // Hoàn thành
      'no_show',              // Không đến
      'expired',              // Hết hạn
      'note_added',           // Thêm ghi chú
      'voucher_applied',      // Áp dụng voucher
      'voucher_removed'       // Bỏ voucher
    ],
    required: true
  },

  // === CHI TIẾT THAY ĐỔI ===
  changes: {
    field: String,            // Field thay đổi
    oldValue: Schema.Types.Mixed,
    newValue: Schema.Types.Mixed,
    description: String
  },

  // === NGƯỜI THỰC HIỆN ===
  performedBy: {
    user: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    },
    role: String,             // customer, operator, admin, system
    name: String
  },

  // === METADATA ===
  metadata: {
    ipAddress: String,
    userAgent: String,
    source: String,           // web, app, api, system
    reason: String,
    paymentTransactionId: String,
    refundTransactionId: String
  },

  // === GHI CHÚ ===
  notes: String
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ booking: 1, createdAt: -1 }
{ action: 1 }
{ 'performedBy.user': 1 }
{ createdAt: -1 }
```

### Enum Values

**action:**
| Value | Mô tả |
|-------|-------|
| `created` | Tạo đơn đặt vé |
| `payment_initiated` | Bắt đầu thanh toán |
| `payment_success` | Thanh toán thành công |
| `payment_failed` | Thanh toán thất bại |
| `confirmed` | Xác nhận đơn |
| `seats_changed` | Thay đổi ghế |
| `pickup_changed` | Đổi điểm đón |
| `dropoff_changed` | Đổi điểm trả |
| `passenger_updated` | Cập nhật thông tin hành khách |
| `cancellation_requested` | Yêu cầu hủy vé |
| `cancelled` | Đã hủy |
| `refund_initiated` | Bắt đầu hoàn tiền |
| `refund_completed` | Hoàn tiền hoàn tất |
| `checked_in` | Đã check-in |
| `completed` | Hoàn thành chuyến đi |
| `no_show` | Khách không đến |
| `expired` | Hết hạn thanh toán |

---

## 4. Booking Flow

### 4.1 Luồng đặt vé

```
┌─────────────────────────────────────────────────────────────────────┐
│                         BOOKING FLOW                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  1. TÌM CHUYẾN                                                      │
│     GET /api/v1/trips/search?from=HN&to=SG&date=2024-12-15         │
│                                                                      │
│  2. XEM SƠ ĐỒ GHẾ                                                   │
│     GET /api/v1/trips/:tripId/seats                                 │
│                                                                      │
│  3. GIỮ GHẾ (15 phút)                                               │
│     POST /api/v1/trips/:tripId/hold-seats                           │
│     Body: { seats: ['A01', 'A02'] }                                 │
│     Response: { holdId, expiresAt, seats }                          │
│                                                                      │
│  4. TẠO BOOKING                                                     │
│     POST /api/v1/bookings                                           │
│     Body: {                                                         │
│       tripId, holdId, seats,                                        │
│       contactInfo, passengers,                                      │
│       pickupPoint, dropoffPoint,                                    │
│       paymentMethod, voucherCode                                    │
│     }                                                               │
│     Response: { booking, paymentUrl }                               │
│                                                                      │
│  5. THANH TOÁN                                                      │
│     ├─→ Redirect đến cổng thanh toán                                │
│     └─→ Callback: POST /api/v1/payments/callback/:method            │
│                                                                      │
│  6. XÁC NHẬN & PHÁT HÀNH VÉ                                         │
│     └─→ Tạo Ticket cho mỗi ghế                                      │
│     └─→ Gửi thông báo (Email, SMS, Push)                            │
│     └─→ Gửi QR Code vé                                              │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

### 4.2 Luồng hủy vé

```
┌─────────────────────────────────────────────────────────────────────┐
│                      CANCELLATION FLOW                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  1. YÊU CẦU HỦY                                                     │
│     POST /api/v1/bookings/:id/cancel                                │
│     Body: { reason }                                                │
│                                                                      │
│  2. KIỂM TRA ĐIỀU KIỆN                                              │
│     ├─→ Còn trong thời hạn hủy?                                     │
│     ├─→ Chuyến chưa khởi hành?                                      │
│     └─→ Tính phí hủy theo chính sách                                │
│                                                                      │
│  3. XỬ LÝ HỦY                                                       │
│     ├─→ Cập nhật booking status = 'cancelled'                       │
│     ├─→ Cập nhật ticket status = 'cancelled'                        │
│     ├─→ Giải phóng ghế (TripSeat status = 'available')              │
│     └─→ Ghi BookingHistory                                          │
│                                                                      │
│  4. HOÀN TIỀN                                                       │
│     ├─→ Tính số tiền hoàn = totalAmount - cancellationFee           │
│     ├─→ Hoàn vào ví BusGo hoặc nguồn gốc                            │
│     └─→ Gửi thông báo hoàn tiền                                     │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

### 4.3 Chính sách hủy vé

```javascript
const cancellationPolicy = {
  // Hủy trước 24h: Hoàn 100%
  before24h: {
    hoursBeforeDeparture: 24,
    refundPercent: 100,
    fee: 0
  },
  // Hủy trước 12-24h: Hoàn 80%
  before12h: {
    hoursBeforeDeparture: 12,
    refundPercent: 80,
    fee: 20
  },
  // Hủy trước 6-12h: Hoàn 50%
  before6h: {
    hoursBeforeDeparture: 6,
    refundPercent: 50,
    fee: 50
  },
  // Hủy trước <6h: Không hoàn tiền
  lessThan6h: {
    hoursBeforeDeparture: 0,
    refundPercent: 0,
    fee: 100
  }
};
```

---

## 5. Queries thường dùng

### Tạo booking mới

```javascript
const createBooking = async (bookingData) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    // 1. Tạo mã booking
    const bookingCode = generateBookingCode(); // BG-XXXXXX

    // 2. Tính giá
    const pricing = calculatePricing(bookingData);

    // 3. Tạo booking
    const booking = await Booking.create([{
      bookingCode,
      user: bookingData.userId,
      trip: bookingData.tripId,
      operator: bookingData.operatorId,
      contactInfo: bookingData.contactInfo,
      seats: bookingData.seats,
      pickupPoint: bookingData.pickupPoint,
      dropoffPoint: bookingData.dropoffPoint,
      pricing,
      paymentMethod: bookingData.paymentMethod,
      expiresAt: new Date(Date.now() + 15 * 60 * 1000), // 15 phút
      source: bookingData.source
    }], { session });

    // 4. Cập nhật trạng thái ghế
    await TripSeat.updateMany(
      {
        trip: bookingData.tripId,
        seatCode: { $in: bookingData.seats.map(s => s.seatCode) }
      },
      {
        $set: {
          status: 'booked',
          booking: booking[0]._id,
          bookedAt: new Date()
        }
      },
      { session }
    );

    // 5. Ghi lịch sử
    await BookingHistory.create([{
      booking: booking[0]._id,
      action: 'created',
      performedBy: {
        user: bookingData.userId,
        role: 'customer'
      },
      metadata: {
        source: bookingData.source,
        ipAddress: bookingData.ipAddress
      }
    }], { session });

    await session.commitTransaction();
    return booking[0];

  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};
```

### Xác nhận thanh toán và phát hành vé

```javascript
const confirmBookingAndIssueTickets = async (bookingId, paymentData) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    // 1. Cập nhật booking
    const booking = await Booking.findByIdAndUpdate(
      bookingId,
      {
        $set: {
          status: 'confirmed',
          paymentStatus: 'paid',
          paidAt: new Date(),
          paidAmount: paymentData.amount
        }
      },
      { new: true, session }
    ).populate('trip');

    // 2. Tạo vé cho từng ghế
    const tickets = await Promise.all(
      booking.seats.map(async (seat) => {
        const ticketCode = generateTicketCode(); // TK-XXXXXXXXXXXX
        const qrData = generateQRData(ticketCode, booking);

        return Ticket.create([{
          ticketCode,
          booking: booking._id,
          user: booking.user,
          trip: booking.trip._id,
          operator: booking.operator,
          tripInfo: {
            departureTime: booking.trip.departureTime,
            arrivalTime: booking.trip.arrivalTime,
            routeName: booking.trip.routeName,
            busLicensePlate: booking.trip.bus.licensePlate,
            busType: booking.trip.bus.type
          },
          seat: {
            code: seat.seatCode,
            floor: seat.floor,
            position: seat.position
          },
          passenger: seat.passenger,
          pickupPoint: booking.pickupPoint,
          dropoffPoint: booking.dropoffPoint,
          price: seat.finalPrice,
          qrCode: {
            data: qrData,
            imageUrl: await generateQRImage(qrData)
          },
          validFrom: booking.trip.departureTime,
          validUntil: booking.trip.arrivalTime
        }], { session });
      })
    );

    // 3. Ghi lịch sử
    await BookingHistory.create([{
      booking: booking._id,
      action: 'payment_success',
      performedBy: { role: 'system' },
      metadata: {
        paymentTransactionId: paymentData.transactionId
      }
    }], { session });

    await session.commitTransaction();
    return { booking, tickets: tickets.flat() };

  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};
```

### Lấy danh sách booking của user

```javascript
const getUserBookings = async (userId, filters = {}) => {
  const query = { user: userId };

  if (filters.status) {
    query.status = filters.status;
  }

  if (filters.fromDate && filters.toDate) {
    query.createdAt = {
      $gte: new Date(filters.fromDate),
      $lte: new Date(filters.toDate)
    };
  }

  return await Booking.find(query)
    .populate('trip', 'departureTime arrivalTime route')
    .populate('operator', 'name logo')
    .sort({ createdAt: -1 })
    .skip(filters.skip || 0)
    .limit(filters.limit || 10);
};
```

### Tra cứu booking theo mã

```javascript
const getBookingByCode = async (bookingCode) => {
  return await Booking.findOne({
    bookingCode: bookingCode.toUpperCase()
  })
    .populate('trip')
    .populate('operator', 'name logo phone hotline')
    .populate({
      path: 'tickets',
      model: 'Ticket'
    });
};
```

### Hủy booking

```javascript
const cancelBooking = async (bookingId, userId, reason) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    const booking = await Booking.findById(bookingId).populate('trip');

    // 1. Kiểm tra điều kiện hủy
    const hoursBeforeDeparture =
      (booking.trip.departureTime - Date.now()) / (1000 * 60 * 60);

    if (hoursBeforeDeparture < 0) {
      throw new Error('Chuyến đã khởi hành, không thể hủy');
    }

    // 2. Tính phí hủy
    const cancellationFeePercent = calculateCancellationFee(hoursBeforeDeparture);
    const cancellationFee = booking.pricing.totalAmount * (cancellationFeePercent / 100);
    const refundAmount = booking.pricing.totalAmount - cancellationFee;

    // 3. Cập nhật booking
    booking.status = 'cancelled';
    booking.cancellation = {
      cancelledAt: new Date(),
      cancelledBy: userId,
      reason,
      refundAmount,
      cancellationFee,
      cancellationFeePercent,
      refundStatus: refundAmount > 0 ? 'pending' : 'completed'
    };
    await booking.save({ session });

    // 4. Hủy tất cả vé
    await Ticket.updateMany(
      { booking: bookingId },
      { $set: { status: 'cancelled' } },
      { session }
    );

    // 5. Giải phóng ghế
    await TripSeat.updateMany(
      { booking: bookingId },
      {
        $set: {
          status: 'available',
          booking: null,
          bookedAt: null
        }
      },
      { session }
    );

    // 6. Cập nhật số ghế trống
    await Trip.findByIdAndUpdate(
      booking.trip._id,
      { $inc: { availableSeats: booking.seats.length } },
      { session }
    );

    // 7. Ghi lịch sử
    await BookingHistory.create([{
      booking: bookingId,
      action: 'cancelled',
      performedBy: {
        user: userId,
        role: 'customer'
      },
      changes: {
        field: 'status',
        oldValue: 'confirmed',
        newValue: 'cancelled'
      },
      metadata: { reason },
      notes: `Hoàn tiền: ${refundAmount.toLocaleString()}đ, Phí hủy: ${cancellationFee.toLocaleString()}đ`
    }], { session });

    await session.commitTransaction();
    return booking;

  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};
```

### Kiểm tra booking hết hạn

```javascript
const expireOldBookings = async () => {
  const expiredBookings = await Booking.find({
    status: 'pending',
    expiresAt: { $lt: new Date() }
  });

  for (const booking of expiredBookings) {
    const session = await mongoose.startSession();
    session.startTransaction();

    try {
      // 1. Cập nhật booking
      booking.status = 'expired';
      await booking.save({ session });

      // 2. Giải phóng ghế
      await TripSeat.updateMany(
        { booking: booking._id },
        {
          $set: {
            status: 'available',
            booking: null
          }
        },
        { session }
      );

      // 3. Cập nhật số ghế
      await Trip.findByIdAndUpdate(
        booking.trip,
        { $inc: { availableSeats: booking.seats.length } },
        { session }
      );

      // 4. Ghi lịch sử
      await BookingHistory.create([{
        booking: booking._id,
        action: 'expired',
        performedBy: { role: 'system' }
      }], { session });

      await session.commitTransaction();
    } catch (error) {
      await session.abortTransaction();
      console.error(`Error expiring booking ${booking._id}:`, error);
    } finally {
      session.endSession();
    }
  }

  return expiredBookings.length;
};
```

### Check-in vé bằng QR Code

```javascript
const checkInTicket = async (qrData, checkedInBy) => {
  const ticket = await Ticket.findOne({
    'qrCode.data': qrData,
    status: 'active'
  }).populate('trip');

  if (!ticket) {
    throw new Error('Vé không hợp lệ hoặc đã được sử dụng');
  }

  // Kiểm tra thời gian check-in
  const now = new Date();
  const departureTime = ticket.trip.departureTime;
  const hoursBeforeDeparture = (departureTime - now) / (1000 * 60 * 60);

  if (hoursBeforeDeparture > 2) {
    throw new Error('Chưa đến giờ check-in (trước 2 tiếng khởi hành)');
  }

  if (now > ticket.trip.arrivalTime) {
    throw new Error('Chuyến đã kết thúc');
  }

  // Cập nhật trạng thái
  ticket.status = 'used';
  ticket.checkIn = {
    checkedInAt: now,
    checkedInBy,
    method: 'qr_scan'
  };
  await ticket.save();

  return ticket;
};
```

---

## 6. Virtual Fields

### Booking Virtual

```javascript
// Số lượng ghế
bookingSchema.virtual('seatCount').get(function() {
  return this.seats?.length || 0;
});

// Trạng thái hiển thị
bookingSchema.virtual('statusDisplay').get(function() {
  const statusMap = {
    pending: 'Chờ thanh toán',
    confirmed: 'Đã xác nhận',
    completed: 'Hoàn thành',
    cancelled: 'Đã hủy',
    no_show: 'Không đến',
    expired: 'Hết hạn'
  };
  return statusMap[this.status];
});

// Danh sách mã ghế
bookingSchema.virtual('seatCodes').get(function() {
  return this.seats?.map(s => s.seatCode).join(', ') || '';
});

// Populate tickets
bookingSchema.virtual('tickets', {
  ref: 'Ticket',
  localField: '_id',
  foreignField: 'booking'
});
```
