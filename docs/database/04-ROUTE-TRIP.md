# 04 - Tuyến đường & Chuyến đi

## Tổng quan

```
┌───────┐      ┌──────┐      ┌──────────┐
│ Route │─────▶│ Trip │─────▶│ TripSeat │
└───────┘ 1:N  └──────┘ 1:N  └──────────┘
                  │
                  ├── Bus
                  └── Employee (Driver)
```

---

## 1. Collection: Route

### Mô tả
Định nghĩa tuyến đường cố định giữa 2 điểm.

### Schema

```javascript
const routeSchema = new Schema({
  // === LIÊN KẾT ===
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    required: true
  },

  // === THÔNG TIN CƠ BẢN ===
  name: {
    type: String,
    required: true,
    trim: true
  },
  slug: {
    type: String,
    unique: true,
    lowercase: true
  },
  code: {
    type: String,
    uppercase: true
  },
  description: String,

  // === ĐIỂM ĐI ===
  departure: {
    province: { type: String, required: true },
    provinceCode: String,
    district: String,
    districtCode: String,
    station: String,              // Tên bến xe
    address: String,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]       // [lng, lat]
    }
  },

  // === ĐIỂM ĐẾN ===
  arrival: {
    province: { type: String, required: true },
    provinceCode: String,
    district: String,
    districtCode: String,
    station: String,
    address: String,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    }
  },

  // === THÔNG TIN TUYẾN ===
  distance: {
    type: Number,                 // km
    required: true
  },
  estimatedDuration: {
    type: Number,                 // phút
    required: true
  },

  // === ĐIỂM DỪNG ===
  stops: [{
    name: { type: String, required: true },
    address: String,
    province: String,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    },
    stopOrder: Number,            // Thứ tự dừng
    distanceFromStart: Number,    // km từ điểm đi
    estimatedArrival: Number,     // phút từ điểm đi
    isPickup: { type: Boolean, default: true },
    isDropoff: { type: Boolean, default: true }
  }],

  // === GIÁ VÉ ===
  basePrice: {
    type: Number,
    required: true,
    min: 0
  },
  pricePerKm: Number,             // Giá theo km (tùy chọn)

  // === CHÍNH SÁCH ===
  policies: {
    allowPartialRoute: { type: Boolean, default: false },
    minAdvanceBookingHours: Number,
    maxAdvanceBookingDays: Number,
    cancellationPolicy: String
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['active', 'inactive', 'suspended'],
    default: 'active'
  },

  // === THỐNG KÊ ===
  stats: {
    totalTrips: { type: Number, default: 0 },
    totalBookings: { type: Number, default: 0 },
    averageRating: { type: Number, default: 0 }
  },

  // === SEO ===
  seo: {
    title: String,
    description: String,
    keywords: [String]
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ slug: 1 }                                    // unique
{ operator: 1 }
{ status: 1 }
{ 'departure.province': 1, 'arrival.province': 1 }
{ 'departure.provinceCode': 1, 'arrival.provinceCode': 1 }
{ 'departure.location': '2dsphere' }
{ 'arrival.location': '2dsphere' }
{ operator: 1, status: 1 }

// Text search
{ name: 'text', 'departure.province': 'text', 'arrival.province': 'text' }
```

---

## 2. Collection: Trip

### Mô tả
Chuyến đi cụ thể vào một ngày/giờ nhất định.

### Schema

```javascript
const tripSchema = new Schema({
  // === LIÊN KẾT ===
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    required: true
  },
  route: {
    type: Schema.Types.ObjectId,
    ref: 'Route',
    required: true
  },
  bus: {
    type: Schema.Types.ObjectId,
    ref: 'Bus',
    required: true
  },

  // === NHÂN VIÊN ===
  driver: {
    type: Schema.Types.ObjectId,
    ref: 'Employee'
  },
  assistant: {
    type: Schema.Types.ObjectId,
    ref: 'Employee'
  },

  // === MÃ CHUYẾN ===
  tripCode: {
    type: String,
    unique: true,
    uppercase: true
  },

  // === THỜI GIAN ===
  departureTime: {
    type: Date,
    required: true
  },
  arrivalTime: {
    type: Date,
    required: true
  },
  actualDepartureTime: Date,
  actualArrivalTime: Date,

  // === GIÁ VÉ ===
  price: {
    type: Number,
    required: true
  },
  originalPrice: Number,           // Giá gốc (nếu có giảm)
  priceNote: String,               // Ghi chú giá

  // === GHẾ ===
  totalSeats: {
    type: Number,
    required: true
  },
  availableSeats: {
    type: Number,
    required: true
  },
  bookedSeats: {
    type: Number,
    default: 0
  },
  heldSeats: {
    type: Number,
    default: 0
  },

  // === ĐIỂM ĐÓN/TRẢ ===
  pickupPoints: [{
    name: String,
    address: String,
    time: Date,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    },
    isActive: { type: Boolean, default: true }
  }],
  dropoffPoints: [{
    name: String,
    address: String,
    time: Date,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]
    },
    isActive: { type: Boolean, default: true }
  }],

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: [
      'scheduled',      // Đã lên lịch
      'boarding',       // Đang lên xe
      'departed',       // Đã khởi hành
      'in_transit',     // Đang di chuyển
      'arrived',        // Đã đến
      'completed',      // Hoàn thành
      'cancelled',      // Đã hủy
      'delayed'         // Bị delay
    ],
    default: 'scheduled'
  },
  statusHistory: [{
    status: String,
    changedAt: { type: Date, default: Date.now },
    changedBy: { type: Schema.Types.ObjectId, ref: 'User' },
    reason: String
  }],

  // === VỊ TRÍ THEO DÕI ===
  currentLocation: {
    type: { type: String, default: 'Point' },
    coordinates: [Number]
  },
  lastLocationUpdate: Date,
  locationHistory: [{
    coordinates: [Number],
    timestamp: Date,
    speed: Number
  }],

  // === DELAY ===
  delay: {
    isDelayed: { type: Boolean, default: false },
    delayMinutes: Number,
    delayReason: String,
    notifiedAt: Date
  },

  // === THỐNG KÊ ===
  stats: {
    totalBookings: { type: Number, default: 0 },
    totalRevenue: { type: Number, default: 0 },
    totalPassengers: { type: Number, default: 0 }
  },

  // === CÀI ĐẶT ===
  settings: {
    allowBooking: { type: Boolean, default: true },
    bookingDeadline: Date,         // Hạn chót đặt vé
    minSeatsToDepart: Number       // Số ghế tối thiểu để chạy
  },

  // === GHI CHÚ ===
  notes: String,
  internalNotes: String,
  cancellationReason: String
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ tripCode: 1 }                              // unique
{ operator: 1 }
{ route: 1 }
{ bus: 1 }
{ driver: 1 }
{ status: 1 }
{ departureTime: 1 }
{ arrivalTime: 1 }

// Compound indexes cho search
{ route: 1, departureTime: 1, status: 1 }
{ operator: 1, departureTime: 1, status: 1 }
{ departureTime: 1, status: 1, availableSeats: 1 }

// Geospatial
{ currentLocation: '2dsphere' }
{ 'pickupPoints.location': '2dsphere' }
{ 'dropoffPoints.location': '2dsphere' }
```

### Enum Values

**status:**
| Value | Mô tả | Cho phép đặt vé |
|-------|-------|-----------------|
| `scheduled` | Đã lên lịch | ✓ |
| `boarding` | Đang lên xe | ✓ |
| `departed` | Đã khởi hành | ✗ |
| `in_transit` | Đang di chuyển | ✗ |
| `arrived` | Đã đến | ✗ |
| `completed` | Hoàn thành | ✗ |
| `cancelled` | Đã hủy | ✗ |
| `delayed` | Bị delay | ✓ |

---

## 3. Collection: TripSeat

### Mô tả
Trạng thái chi tiết từng ghế của mỗi chuyến.

### Schema

```javascript
const tripSeatSchema = new Schema({
  // === LIÊN KẾT ===
  trip: {
    type: Schema.Types.ObjectId,
    ref: 'Trip',
    required: true
  },

  // === THÔNG TIN GHẾ ===
  seatCode: {
    type: String,
    required: true
  },
  floor: {
    type: Number,
    default: 1
  },
  row: Number,
  column: Number,
  seatType: {
    type: String,
    enum: ['normal', 'vip', 'couple', 'disabled'],
    default: 'normal'
  },
  position: {
    type: String,
    enum: ['window', 'aisle', 'middle'],
    default: 'aisle'
  },

  // === GIÁ ===
  price: {
    type: Number,
    required: true
  },
  priceModifier: {
    type: Number,
    default: 1
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['available', 'held', 'booked', 'unavailable', 'checked_in'],
    default: 'available'
  },

  // === GIỮ GHẾ ===
  hold: {
    heldBy: { type: Schema.Types.ObjectId, ref: 'User' },
    heldAt: Date,
    expiresAt: Date,
    sessionId: String
  },

  // === ĐẶT GHẾ ===
  booking: {
    bookingId: { type: Schema.Types.ObjectId, ref: 'Booking' },
    bookedBy: { type: Schema.Types.ObjectId, ref: 'User' },
    bookedAt: Date,
    passengerName: String,
    passengerPhone: String
  },

  // === CHECK-IN ===
  checkIn: {
    checkedInAt: Date,
    checkedInBy: { type: Schema.Types.ObjectId, ref: 'User' }
  }
}, {
  timestamps: true
});

// Unique: mỗi trip chỉ có 1 ghế với seatCode
tripSeatSchema.index({ trip: 1, seatCode: 1 }, { unique: true });
```

### Indexes

```javascript
{ trip: 1 }
{ trip: 1, seatCode: 1 }       // unique compound
{ trip: 1, status: 1 }
{ 'hold.expiresAt': 1 }        // TTL cho việc release hold
{ 'booking.bookingId': 1 }
```

### Enum Values

**status:**
| Value | Mô tả | Màu hiển thị |
|-------|-------|--------------|
| `available` | Còn trống | Xanh lá |
| `held` | Đang giữ | Vàng |
| `booked` | Đã đặt | Đỏ |
| `unavailable` | Không khả dụng | Xám |
| `checked_in` | Đã check-in | Xanh dương |

---

## 4. Tạo TripSeats khi tạo Trip

```javascript
const createTripWithSeats = async (tripData) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    // 1. Tạo Trip
    const trip = await Trip.create([tripData], { session });

    // 2. Lấy layout xe
    const bus = await Bus.findById(tripData.bus).populate('layout');
    const layout = bus.layout;

    // 3. Tạo seats
    const seats = [];
    for (const floorLayout of layout.layout) {
      for (const seat of floorLayout.seats) {
        seats.push({
          trip: trip[0]._id,
          seatCode: seat.code,
          floor: floorLayout.floor,
          row: seat.row,
          column: seat.column,
          seatType: seat.type,
          position: seat.position,
          price: tripData.price * seat.priceModifier,
          priceModifier: seat.priceModifier,
          status: 'available'
        });
      }
    }

    await TripSeat.insertMany(seats, { session });

    await session.commitTransaction();
    return trip[0];
  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};
```

---

## 5. Queries thường dùng

### Tìm chuyến theo tuyến và ngày

```javascript
const searchTrips = async ({
  departureProvince,
  arrivalProvince,
  date,
  passengers = 1
}) => {
  const startOfDay = new Date(date);
  startOfDay.setHours(0, 0, 0, 0);

  const endOfDay = new Date(date);
  endOfDay.setHours(23, 59, 59, 999);

  // Tìm routes phù hợp
  const routes = await Route.find({
    'departure.province': departureProvince,
    'arrival.province': arrivalProvince,
    status: 'active'
  });

  const routeIds = routes.map(r => r._id);

  // Tìm trips
  return await Trip.find({
    route: { $in: routeIds },
    departureTime: { $gte: startOfDay, $lte: endOfDay },
    status: { $in: ['scheduled', 'boarding', 'delayed'] },
    availableSeats: { $gte: passengers }
  })
  .populate('route', 'name departure arrival distance estimatedDuration')
  .populate('bus', 'name type amenities images')
  .populate('operator', 'name logo rating')
  .sort({ departureTime: 1 });
};
```

### Lấy sơ đồ ghế của chuyến

```javascript
const getTripSeatMap = async (tripId) => {
  const seats = await TripSeat.find({ trip: tripId })
    .select('seatCode floor row column seatType position price status')
    .sort({ floor: 1, row: 1, column: 1 });

  // Group theo tầng
  const seatMap = {};
  for (const seat of seats) {
    if (!seatMap[seat.floor]) {
      seatMap[seat.floor] = [];
    }
    seatMap[seat.floor].push(seat);
  }

  return seatMap;
};
```

### Giữ ghế (Hold)

```javascript
const holdSeats = async (tripId, seatCodes, userId, sessionId) => {
  const expiresAt = new Date(Date.now() + 15 * 60 * 1000); // 15 phút

  const result = await TripSeat.updateMany(
    {
      trip: tripId,
      seatCode: { $in: seatCodes },
      status: 'available'
    },
    {
      $set: {
        status: 'held',
        'hold.heldBy': userId,
        'hold.heldAt': new Date(),
        'hold.expiresAt': expiresAt,
        'hold.sessionId': sessionId
      }
    }
  );

  // Cập nhật số ghế trong Trip
  await Trip.findByIdAndUpdate(tripId, {
    $inc: {
      availableSeats: -result.modifiedCount,
      heldSeats: result.modifiedCount
    }
  });

  return {
    success: result.modifiedCount === seatCodes.length,
    heldCount: result.modifiedCount,
    expiresAt
  };
};
```

### Release ghế hết hạn hold

```javascript
// Chạy định kỳ mỗi phút
const releaseExpiredHolds = async () => {
  const expiredSeats = await TripSeat.find({
    status: 'held',
    'hold.expiresAt': { $lt: new Date() }
  });

  // Group theo trip
  const tripUpdates = {};
  for (const seat of expiredSeats) {
    if (!tripUpdates[seat.trip]) {
      tripUpdates[seat.trip] = 0;
    }
    tripUpdates[seat.trip]++;
  }

  // Release seats
  await TripSeat.updateMany(
    {
      status: 'held',
      'hold.expiresAt': { $lt: new Date() }
    },
    {
      $set: { status: 'available' },
      $unset: { hold: 1 }
    }
  );

  // Cập nhật Trip counts
  for (const [tripId, count] of Object.entries(tripUpdates)) {
    await Trip.findByIdAndUpdate(tripId, {
      $inc: {
        availableSeats: count,
        heldSeats: -count
      }
    });
  }
};
```
