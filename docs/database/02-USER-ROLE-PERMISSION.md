# 02 - User, Role & Permission

## Tổng quan mô hình phân quyền

Hệ thống sử dụng mô hình **RBAC (Role-Based Access Control)** với 3 bảng chính:
- **User**: Thông tin người dùng
- **Role**: Định nghĩa vai trò
- **UserRole**: Liên kết User với Role (Many-to-Many)

```
┌──────────┐       ┌────────────┐       ┌──────────┐
│   User   │──────▶│  UserRole  │◀──────│   Role   │
└──────────┘  1:N  └────────────┘  N:1  └──────────┘
                                              │
                                              ▼ 1:N
                                        ┌────────────┐
                                        │ Permission │
                                        └────────────┘
```

---

## 1. Collection: User

### Mô tả
Lưu trữ thông tin tài khoản người dùng trong hệ thống.

### Schema

```javascript
const userSchema = new Schema({
  // === THÔNG TIN ĐĂNG NHẬP ===
  email: {
    type: String,
    unique: true,
    sparse: true,
    lowercase: true,
    trim: true,
    match: /^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/
  },
  phone: {
    type: String,
    required: true,
    unique: true,
    match: /^(0|\+84)[0-9]{9}$/
  },
  password: {
    type: String,
    required: true,
    minlength: 8,
    select: false  // Không trả về mặc định
  },

  // === THÔNG TIN CÁ NHÂN ===
  firstName: {
    type: String,
    required: true,
    trim: true,
    maxlength: 50
  },
  lastName: {
    type: String,
    required: true,
    trim: true,
    maxlength: 50
  },
  avatar: {
    type: String,
    default: null
  },
  dateOfBirth: {
    type: Date,
    default: null
  },
  gender: {
    type: String,
    enum: ['male', 'female', 'other'],
    default: null
  },
  idNumber: {           // CMND/CCCD
    type: String,
    default: null
  },

  // === ĐỊA CHỈ ===
  address: {
    province: String,
    district: String,
    ward: String,
    street: String
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['pending', 'active', 'suspended', 'banned'],
    default: 'pending'
  },

  // === XÁC THỰC ===
  isEmailVerified: {
    type: Boolean,
    default: false
  },
  isPhoneVerified: {
    type: Boolean,
    default: false
  },
  emailVerifiedAt: Date,
  phoneVerifiedAt: Date,

  // === OAUTH ===
  googleId: {
    type: String,
    sparse: true
  },
  facebookId: {
    type: String,
    sparse: true
  },
  appleId: {
    type: String,
    sparse: true
  },

  // === LOYALTY ===
  loyaltyPoints: {
    type: Number,
    default: 0,
    min: 0
  },
  membershipTier: {
    type: String,
    enum: ['bronze', 'silver', 'gold', 'platinum'],
    default: 'bronze'
  },

  // === MẬT KHẨU ===
  passwordChangedAt: Date,
  passwordResetToken: String,
  passwordResetExpires: Date,

  // === METADATA ===
  lastLoginAt: Date,
  lastLoginIp: String,
  loginCount: {
    type: Number,
    default: 0
  }
}, {
  timestamps: true,
  toJSON: { virtuals: true },
  toObject: { virtuals: true }
});

// Virtual: fullName
userSchema.virtual('fullName').get(function() {
  return `${this.firstName} ${this.lastName}`;
});

// Virtual: roles (từ UserRole)
userSchema.virtual('roles', {
  ref: 'UserRole',
  localField: '_id',
  foreignField: 'user'
});
```

### Indexes

```javascript
// Unique indexes
{ email: 1 }              // unique, sparse
{ phone: 1 }              // unique

// Search indexes
{ status: 1 }
{ 'address.province': 1 }
{ createdAt: -1 }

// OAuth indexes
{ googleId: 1 }           // sparse
{ facebookId: 1 }         // sparse

// Compound indexes
{ status: 1, createdAt: -1 }
{ membershipTier: 1, loyaltyPoints: -1 }
```

### Enum Values

**status:**
| Value | Mô tả |
|-------|-------|
| `pending` | Chờ xác thực |
| `active` | Đang hoạt động |
| `suspended` | Tạm khóa |
| `banned` | Cấm vĩnh viễn |

**membershipTier:**
| Value | Điểm tối thiểu | Ưu đãi |
|-------|---------------|--------|
| `bronze` | 0 | 0% |
| `silver` | 1000 | 2% |
| `gold` | 5000 | 5% |
| `platinum` | 20000 | 10% |

---

## 2. Collection: Role

### Mô tả
Định nghĩa các vai trò trong hệ thống.

### Schema

```javascript
const roleSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  name: {
    type: String,
    required: true,
    unique: true,
    trim: true,
    maxlength: 50
  },
  code: {
    type: String,
    required: true,
    unique: true,
    uppercase: true,
    match: /^[A-Z_]+$/
  },
  description: {
    type: String,
    maxlength: 255
  },

  // === PHÂN CẤP ===
  level: {
    type: Number,
    required: true,
    min: 1,
    max: 100
  },

  // === QUYỀN HẠN ===
  permissions: [{
    type: Schema.Types.ObjectId,
    ref: 'Permission'
  }],

  // === TRẠNG THÁI ===
  isSystem: {
    type: Boolean,
    default: false  // Role hệ thống không thể xóa
  },
  isActive: {
    type: Boolean,
    default: true
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ code: 1 }               // unique
{ name: 1 }               // unique
{ level: 1 }
{ isActive: 1 }
```

### Dữ liệu mặc định (Seed)

```javascript
const defaultRoles = [
  {
    name: 'Khách hàng',
    code: 'CUSTOMER',
    description: 'Khách hàng đặt vé',
    level: 10,
    isSystem: true
  },
  {
    name: 'Tài xế',
    code: 'DRIVER',
    description: 'Tài xế vận hành xe',
    level: 20,
    isSystem: true
  },
  {
    name: 'Quản lý chuyến',
    code: 'TRIP_MANAGER',
    description: 'Quản lý và điều phối chuyến đi',
    level: 30,
    isSystem: true
  },
  {
    name: 'Nhà xe',
    code: 'OPERATOR',
    description: 'Chủ/Quản lý nhà xe',
    level: 40,
    isSystem: true
  },
  {
    name: 'Nhân viên hỗ trợ',
    code: 'SUPPORT',
    description: 'Nhân viên hỗ trợ khách hàng',
    level: 50,
    isSystem: true
  },
  {
    name: 'Quản trị viên',
    code: 'ADMIN',
    description: 'Quản trị viên hệ thống',
    level: 90,
    isSystem: true
  },
  {
    name: 'Super Admin',
    code: 'SUPER_ADMIN',
    description: 'Quản trị viên cấp cao nhất',
    level: 100,
    isSystem: true
  }
];
```

---

## 3. Collection: UserRole

### Mô tả
Bảng trung gian liên kết User với Role (Many-to-Many). Cho phép một User có nhiều Role.

### Schema

```javascript
const userRoleSchema = new Schema({
  // === LIÊN KẾT ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  role: {
    type: Schema.Types.ObjectId,
    ref: 'Role',
    required: true
  },

  // === PHẠM VI (Scope) ===
  // Nếu role là OPERATOR/DRIVER, cần chỉ định operator
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator',
    default: null
  },

  // === THỜI HẠN ===
  expiresAt: {
    type: Date,
    default: null  // null = vĩnh viễn
  },

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  },

  // === METADATA ===
  assignedBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },
  assignedAt: {
    type: Date,
    default: Date.now
  },
  notes: String
}, {
  timestamps: true
});

// Compound unique index - mỗi user chỉ có 1 role trong 1 operator
userRoleSchema.index(
  { user: 1, role: 1, operator: 1 },
  { unique: true }
);
```

### Indexes

```javascript
{ user: 1 }
{ role: 1 }
{ operator: 1 }
{ user: 1, role: 1, operator: 1 }  // unique compound
{ isActive: 1, expiresAt: 1 }
```

### Ví dụ dữ liệu

```javascript
// User là khách hàng
{
  user: ObjectId("user_1"),
  role: ObjectId("role_customer"),
  operator: null,
  isActive: true
}

// User là tài xế của nhà xe A
{
  user: ObjectId("user_2"),
  role: ObjectId("role_driver"),
  operator: ObjectId("operator_A"),
  isActive: true
}

// User vừa là khách hàng, vừa là chủ nhà xe
{
  user: ObjectId("user_3"),
  role: ObjectId("role_customer"),
  operator: null,
  isActive: true
}
{
  user: ObjectId("user_3"),
  role: ObjectId("role_operator"),
  operator: ObjectId("operator_B"),
  isActive: true
}
```

---

## 4. Collection: Permission

### Mô tả
Định nghĩa các quyền hạn chi tiết trong hệ thống.

### Schema

```javascript
const permissionSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  name: {
    type: String,
    required: true,
    trim: true
  },
  code: {
    type: String,
    required: true,
    unique: true,
    uppercase: true
  },
  description: String,

  // === PHÂN LOẠI ===
  module: {
    type: String,
    required: true,
    enum: [
      'user', 'role', 'operator', 'bus',
      'route', 'trip', 'booking', 'payment',
      'wallet', 'review', 'notification',
      'content', 'system'
    ]
  },
  action: {
    type: String,
    required: true,
    enum: ['create', 'read', 'update', 'delete', 'manage']
  },

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ code: 1 }         // unique
{ module: 1 }
{ action: 1 }
{ module: 1, action: 1 }
```

### Dữ liệu mặc định

```javascript
const defaultPermissions = [
  // User permissions
  { code: 'USER_CREATE', module: 'user', action: 'create', name: 'Tạo người dùng' },
  { code: 'USER_READ', module: 'user', action: 'read', name: 'Xem người dùng' },
  { code: 'USER_UPDATE', module: 'user', action: 'update', name: 'Cập nhật người dùng' },
  { code: 'USER_DELETE', module: 'user', action: 'delete', name: 'Xóa người dùng' },

  // Booking permissions
  { code: 'BOOKING_CREATE', module: 'booking', action: 'create', name: 'Tạo đặt vé' },
  { code: 'BOOKING_READ', module: 'booking', action: 'read', name: 'Xem đặt vé' },
  { code: 'BOOKING_UPDATE', module: 'booking', action: 'update', name: 'Cập nhật đặt vé' },
  { code: 'BOOKING_DELETE', module: 'booking', action: 'delete', name: 'Hủy đặt vé' },

  // Trip permissions
  { code: 'TRIP_CREATE', module: 'trip', action: 'create', name: 'Tạo chuyến' },
  { code: 'TRIP_READ', module: 'trip', action: 'read', name: 'Xem chuyến' },
  { code: 'TRIP_UPDATE', module: 'trip', action: 'update', name: 'Cập nhật chuyến' },
  { code: 'TRIP_DELETE', module: 'trip', action: 'delete', name: 'Xóa chuyến' },

  // ... thêm các permissions khác
];
```

---

## 5. Collection: UserSession

### Mô tả
Quản lý phiên đăng nhập và refresh token.

### Schema

```javascript
const userSessionSchema = new Schema({
  // === LIÊN KẾT ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === TOKEN ===
  refreshToken: {
    type: String,
    required: true,
    unique: true
  },
  refreshTokenHash: {
    type: String,
    required: true
  },

  // === THIẾT BỊ ===
  deviceInfo: {
    deviceId: String,
    deviceType: {
      type: String,
      enum: ['web', 'ios', 'android', 'unknown'],
      default: 'unknown'
    },
    deviceName: String,
    browser: String,
    os: String,
    appVersion: String
  },

  // === VỊ TRÍ ===
  ipAddress: String,
  location: {
    country: String,
    city: String
  },

  // === THỜI GIAN ===
  expiresAt: {
    type: Date,
    required: true
  },
  lastActivityAt: {
    type: Date,
    default: Date.now
  },

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  },
  revokedAt: Date,
  revokedReason: String
}, {
  timestamps: true
});

// TTL index - tự động xóa session hết hạn
userSessionSchema.index({ expiresAt: 1 }, { expireAfterSeconds: 0 });
```

### Indexes

```javascript
{ user: 1 }
{ refreshToken: 1 }        // unique
{ refreshTokenHash: 1 }
{ expiresAt: 1 }           // TTL
{ user: 1, isActive: 1 }
{ 'deviceInfo.deviceId': 1 }
```

---

## 6. Ma trận quyền theo Role

| Permission | CUSTOMER | DRIVER | TRIP_MANAGER | OPERATOR | SUPPORT | ADMIN |
|------------|:--------:|:------:|:------------:|:--------:|:-------:|:-----:|
| USER_READ (own) | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| USER_UPDATE (own) | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| USER_READ (all) | | | | | ✓ | ✓ |
| USER_MANAGE | | | | | | ✓ |
| BOOKING_CREATE | ✓ | | | | | ✓ |
| BOOKING_READ (own) | ✓ | | | | | |
| BOOKING_READ (operator) | | | ✓ | ✓ | ✓ | ✓ |
| TRIP_READ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| TRIP_CREATE | | | | ✓ | | ✓ |
| TRIP_UPDATE | | ✓ | ✓ | ✓ | | ✓ |
| TRIP_UPDATE_LOCATION | | ✓ | | | | |
| OPERATOR_MANAGE | | | | ✓ | | ✓ |
| SYSTEM_CONFIG | | | | | | ✓ |

---

## 7. Queries thường dùng

### Lấy tất cả roles của user

```javascript
const getUserRoles = async (userId) => {
  return await UserRole.find({
    user: userId,
    isActive: true,
    $or: [
      { expiresAt: null },
      { expiresAt: { $gt: new Date() } }
    ]
  })
  .populate('role')
  .populate('operator', 'name slug');
};
```

### Kiểm tra user có permission

```javascript
const hasPermission = async (userId, permissionCode) => {
  const userRoles = await UserRole.find({
    user: userId,
    isActive: true
  }).populate({
    path: 'role',
    populate: { path: 'permissions' }
  });

  for (const ur of userRoles) {
    const hasIt = ur.role.permissions.some(p => p.code === permissionCode);
    if (hasIt) return true;
  }
  return false;
};
```

### Lấy danh sách users theo role

```javascript
const getUsersByRole = async (roleCode) => {
  const role = await Role.findOne({ code: roleCode });
  const userRoles = await UserRole.find({
    role: role._id,
    isActive: true
  }).populate('user');

  return userRoles.map(ur => ur.user);
};
```
