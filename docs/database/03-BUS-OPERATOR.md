# 03 - Nhà xe, Nhân viên & Phương tiện

## Tổng quan

```
┌─────────────┐
│ BusOperator │
└──────┬──────┘
       │
       ├────────────┬────────────┐
       ▼            ▼            ▼
┌──────────┐   ┌────────┐   ┌───────┐
│ Employee │   │  Bus   │   │ Route │
└──────────┘   └────┬───┘   └───────┘
                    │
                    ▼
              ┌───────────┐
              │ BusLayout │
              └───────────┘
```

---

## 1. Collection: BusOperator

### Mô tả
Thông tin nhà xe/doanh nghiệp vận tải.

### Schema

```javascript
const busOperatorSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  name: {
    type: String,
    required: true,
    trim: true,
    maxlength: 200
  },
  slug: {
    type: String,
    unique: true,
    lowercase: true
  },
  shortName: {
    type: String,
    maxlength: 50
  },
  description: {
    type: String,
    maxlength: 2000
  },

  // === HÌNH ẢNH ===
  logo: String,
  coverImage: String,
  images: [String],

  // === THÔNG TIN PHÁP LÝ ===
  businessLicense: {
    number: String,
    issuedDate: Date,
    issuedPlace: String,
    imageUrl: String
  },
  taxCode: String,

  // === LIÊN HỆ ===
  email: {
    type: String,
    lowercase: true
  },
  phone: String,
  hotline: String,
  website: String,

  // === ĐỊA CHỈ TRỤ SỞ ===
  headquarters: {
    province: String,
    district: String,
    ward: String,
    street: String,
    fullAddress: String,
    location: {
      type: { type: String, default: 'Point' },
      coordinates: [Number]  // [lng, lat]
    }
  },

  // === CHỦ SỞ HỮU ===
  owner: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['pending', 'approved', 'suspended', 'rejected'],
    default: 'pending'
  },
  isVerified: {
    type: Boolean,
    default: false
  },
  verifiedAt: Date,
  verifiedBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },

  // === ĐÁNH GIÁ ===
  rating: {
    average: { type: Number, default: 0, min: 0, max: 5 },
    count: { type: Number, default: 0 }
  },

  // === CÀI ĐẶT ===
  settings: {
    autoConfirmBooking: { type: Boolean, default: true },
    allowCancellation: { type: Boolean, default: true },
    cancellationDeadlineHours: { type: Number, default: 24 },
    cancellationFeePercent: { type: Number, default: 20 },
    minAdvanceBookingHours: { type: Number, default: 1 },
    maxAdvanceBookingDays: { type: Number, default: 30 }
  },

  // === TÀI CHÍNH ===
  finance: {
    commissionRate: { type: Number, default: 10 },  // % hoa hồng
    bankAccount: {
      bankName: String,
      accountNumber: String,
      accountHolder: String,
      branch: String
    }
  },

  // === THỐNG KÊ ===
  stats: {
    totalTrips: { type: Number, default: 0 },
    totalBookings: { type: Number, default: 0 },
    totalRevenue: { type: Number, default: 0 },
    completedTrips: { type: Number, default: 0 }
  },

  // === METADATA ===
  approvedAt: Date,
  rejectedAt: Date,
  rejectionReason: String,
  suspendedAt: Date,
  suspendedReason: String
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ slug: 1 }                    // unique
{ owner: 1 }
{ status: 1 }
{ 'headquarters.province': 1 }
{ 'rating.average': -1 }
{ createdAt: -1 }
{ 'headquarters.location': '2dsphere' }

// Text search
{ name: 'text', shortName: 'text', description: 'text' }
```

### Enum Values

**status:**
| Value | Mô tả |
|-------|-------|
| `pending` | Chờ duyệt |
| `approved` | Đã duyệt |
| `suspended` | Tạm ngưng |
| `rejected` | Từ chối |

---

## 2. Collection: Employee

### Mô tả
Nhân viên của nhà xe (tài xế, quản lý chuyến, nhân viên).

### Schema

```javascript
const employeeSchema = new Schema({
  // === LIÊN KẾT ===
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    required: true
  },
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === THÔNG TIN NHÂN VIÊN ===
  employeeCode: {
    type: String,
    required: true
  },
  position: {
    type: String,
    enum: ['driver', 'assistant', 'trip_manager', 'staff', 'manager'],
    required: true
  },
  department: String,

  // === THÔNG TIN TÀI XẾ (nếu là driver) ===
  driverInfo: {
    licenseNumber: String,
    licenseClass: {
      type: String,
      enum: ['B1', 'B2', 'C', 'D', 'E', 'F']
    },
    licenseExpiry: Date,
    licenseImageFront: String,
    licenseImageBack: String,
    experienceYears: Number
  },

  // === LƯƠNG & HỢP ĐỒNG ===
  contract: {
    type: {
      type: String,
      enum: ['full_time', 'part_time', 'contract'],
      default: 'full_time'
    },
    startDate: Date,
    endDate: Date,
    salary: Number,
    salaryType: {
      type: String,
      enum: ['monthly', 'per_trip', 'hourly'],
      default: 'monthly'
    }
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['active', 'inactive', 'on_leave', 'terminated'],
    default: 'active'
  },

  // === ĐÁNH GIÁ (cho driver) ===
  rating: {
    average: { type: Number, default: 0 },
    count: { type: Number, default: 0 }
  },

  // === THỐNG KÊ ===
  stats: {
    totalTrips: { type: Number, default: 0 },
    completedTrips: { type: Number, default: 0 },
    cancelledTrips: { type: Number, default: 0 }
  },

  // === GHI CHÚ ===
  notes: String
}, {
  timestamps: true
});

// Unique: mỗi user chỉ là 1 nhân viên của 1 operator
employeeSchema.index({ operator: 1, user: 1 }, { unique: true });
employeeSchema.index({ operator: 1, employeeCode: 1 }, { unique: true });
```

### Indexes

```javascript
{ operator: 1 }
{ user: 1 }
{ position: 1 }
{ status: 1 }
{ operator: 1, position: 1, status: 1 }
{ 'driverInfo.licenseExpiry': 1 }
```

### Enum Values

**position:**
| Value | Mô tả |
|-------|-------|
| `driver` | Tài xế |
| `assistant` | Phụ xe |
| `trip_manager` | Quản lý chuyến |
| `staff` | Nhân viên |
| `manager` | Quản lý |

---

## 3. Collection: Bus

### Mô tả
Thông tin xe khách.

### Schema

```javascript
const busSchema = new Schema({
  // === LIÊN KẾT ===
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    required: true
  },

  // === THÔNG TIN XE ===
  licensePlate: {
    type: String,
    required: true,
    unique: true,
    uppercase: true,
    match: /^[0-9]{2}[A-Z]-[0-9]{4,5}$/
  },
  name: {
    type: String,
    trim: true
  },
  brand: String,       // Hãng xe: Hyundai, Mercedes...
  model: String,       // Model: Universe, Limousine...
  year: Number,        // Năm sản xuất
  color: String,

  // === LOẠI XE ===
  type: {
    type: String,
    enum: ['seat', 'sleeper', 'limousine', 'vip'],
    required: true
  },

  // === SỨC CHỨA ===
  totalSeats: {
    type: Number,
    required: true,
    min: 1,
    max: 60
  },
  layout: {
    type: Schema.Types.ObjectId,
    ref: 'BusLayout'
  },

  // === TIỆN NGHI ===
  amenities: [{
    type: String,
    enum: [
      'wifi', 'ac', 'tv', 'usb_charger', 'power_outlet',
      'blanket', 'pillow', 'water', 'snack', 'toilet',
      'massage_seat', 'curtain', 'reading_light'
    ]
  }],

  // === HÌNH ẢNH ===
  images: [{
    url: String,
    caption: String,
    order: Number
  }],

  // === ĐĂNG KIỂM ===
  registration: {
    registrationNumber: String,
    registrationDate: Date,
    expiryDate: Date,
    imageUrl: String
  },

  // === BẢO HIỂM ===
  insurance: {
    provider: String,
    policyNumber: String,
    expiryDate: Date
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['active', 'maintenance', 'retired', 'inspection'],
    default: 'active'
  },

  // === VỊ TRÍ HIỆN TẠI ===
  currentLocation: {
    type: { type: String, default: 'Point' },
    coordinates: [Number]
  },
  lastLocationUpdate: Date,

  // === BẢO TRÌ ===
  maintenance: {
    lastDate: Date,
    nextDate: Date,
    odometer: Number,  // Số km đã đi
    notes: String
  },

  // === GHI CHÚ ===
  notes: String
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ licensePlate: 1 }            // unique
{ operator: 1 }
{ type: 1 }
{ status: 1 }
{ operator: 1, status: 1 }
{ 'registration.expiryDate': 1 }
{ 'insurance.expiryDate': 1 }
{ currentLocation: '2dsphere' }
```

### Enum Values

**type:**
| Value | Mô tả | Số ghế thường |
|-------|-------|---------------|
| `seat` | Ghế ngồi | 29-45 |
| `sleeper` | Giường nằm | 22-44 |
| `limousine` | Limousine | 20-34 |
| `vip` | VIP | 9-18 |

**status:**
| Value | Mô tả |
|-------|-------|
| `active` | Đang hoạt động |
| `maintenance` | Đang bảo trì |
| `retired` | Ngừng hoạt động |
| `inspection` | Đang đăng kiểm |

---

## 4. Collection: BusLayout

### Mô tả
Mẫu sơ đồ ghế xe, có thể tái sử dụng cho nhiều xe.

### Schema

```javascript
const busLayoutSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  name: {
    type: String,
    required: true,
    trim: true
  },
  code: {
    type: String,
    unique: true,
    uppercase: true
  },
  description: String,

  // === LOẠI XE ÁP DỤNG ===
  busType: {
    type: String,
    enum: ['seat', 'sleeper', 'limousine', 'vip'],
    required: true
  },

  // === CẤU TRÚC ===
  floors: {
    type: Number,
    default: 1,
    min: 1,
    max: 2
  },
  totalSeats: {
    type: Number,
    required: true
  },

  // === SƠ ĐỒ TỪNG TẦNG ===
  layout: [{
    floor: {
      type: Number,
      required: true
    },
    rows: {
      type: Number,
      required: true
    },
    columns: {
      type: Number,
      required: true
    },
    // Ma trận ghế: null = không có ghế, string = mã ghế
    matrix: [[{
      type: String,
      default: null
    }]],
    // Thông tin chi tiết từng ghế
    seats: [{
      code: String,          // A1, B2, G1...
      row: Number,
      column: Number,
      type: {
        type: String,
        enum: ['normal', 'vip', 'couple', 'disabled'],
        default: 'normal'
      },
      position: {
        type: String,
        enum: ['window', 'aisle', 'middle'],
        default: 'aisle'
      },
      priceModifier: {       // Hệ số giá (1 = giá gốc)
        type: Number,
        default: 1
      }
    }]
  }],

  // === HÌNH ẢNH MINH HỌA ===
  previewImage: String,

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  },
  isDefault: {
    type: Boolean,
    default: false
  },

  // === METADATA ===
  createdBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ code: 1 }              // unique
{ busType: 1 }
{ isActive: 1 }
{ busType: 1, isDefault: 1 }
```

### Ví dụ Layout xe giường nằm 2 tầng (40 giường)

```javascript
{
  name: "Giường nằm 40 chỗ",
  code: "SLEEPER_40",
  busType: "sleeper",
  floors: 2,
  totalSeats: 40,
  layout: [
    {
      floor: 1,
      rows: 10,
      columns: 3,
      matrix: [
        ["A01", null, "A02"],
        ["A03", null, "A04"],
        ["A05", null, "A06"],
        ["A07", null, "A08"],
        ["A09", null, "A10"],
        ["A11", null, "A12"],
        ["A13", null, "A14"],
        ["A15", null, "A16"],
        ["A17", null, "A18"],
        ["A19", null, "A20"]
      ],
      seats: [
        { code: "A01", row: 0, column: 0, position: "window", priceModifier: 1 },
        { code: "A02", row: 0, column: 2, position: "window", priceModifier: 1 },
        // ...
      ]
    },
    {
      floor: 2,
      rows: 10,
      columns: 3,
      matrix: [
        ["B01", null, "B02"],
        // ... tương tự tầng 1
      ]
    }
  ]
}
```

---

## 5. Queries thường dùng

### Lấy danh sách xe đang hoạt động của nhà xe

```javascript
const getActiveBuses = async (operatorId) => {
  return await Bus.find({
    operator: operatorId,
    status: 'active'
  })
  .populate('layout')
  .sort({ createdAt: -1 });
};
```

### Lấy danh sách tài xế sẵn sàng

```javascript
const getAvailableDrivers = async (operatorId) => {
  return await Employee.find({
    operator: operatorId,
    position: 'driver',
    status: 'active'
  })
  .populate('user', 'firstName lastName phone avatar');
};
```

### Kiểm tra xe hết hạn đăng kiểm

```javascript
const getExpiringRegistrations = async (days = 30) => {
  const targetDate = new Date();
  targetDate.setDate(targetDate.getDate() + days);

  return await Bus.find({
    status: 'active',
    'registration.expiryDate': {
      $lte: targetDate,
      $gte: new Date()
    }
  })
  .populate('operator', 'name email phone');
};
```
