# 08 - Cấu hình hệ thống & Nội dung

## Tổng quan

```
┌──────────────┐     ┌──────────┐     ┌──────┐
│ SystemConfig │     │ AuditLog │     │ Blog │
└──────────────┘     └──────────┘     └──────┘

┌────────┐     ┌─────┐     ┌───────────┐
│ Banner │     │ FAQ │     │ Complaint │
└────────┘     └─────┘     └───────────┘
```

---

## 1. Collection: SystemConfig

### Mô tả
Cấu hình hệ thống có thể thay đổi runtime.

### Schema

```javascript
const systemConfigSchema = new Schema({
  // === KEY ===
  key: {
    type: String,
    required: true,
    unique: true,
    uppercase: true
    // Format: GROUP_SETTING_NAME
    // Ví dụ: BOOKING_HOLD_TIMEOUT_MINUTES, PAYMENT_VNPAY_ENABLED
  },

  // === GIÁ TRỊ ===
  value: {
    type: Schema.Types.Mixed,
    required: true
  },

  // === LOẠI DỮ LIỆU ===
  valueType: {
    type: String,
    enum: ['string', 'number', 'boolean', 'json', 'array'],
    required: true
  },

  // === MÔ TẢ ===
  name: {
    type: String,
    required: true
  },
  description: String,
  group: {
    type: String,
    enum: [
      'general',          // Cấu hình chung
      'booking',          // Đặt vé
      'payment',          // Thanh toán
      'notification',     // Thông báo
      'security',         // Bảo mật
      'loyalty',          // Loyalty
      'seo',              // SEO
      'email',            // Email
      'sms',              // SMS
      'social',           // Mạng xã hội
      'api',              // API
      'maintenance'       // Bảo trì
    ],
    default: 'general'
  },

  // === VALIDATION ===
  validation: {
    min: Number,
    max: Number,
    pattern: String,
    options: [Schema.Types.Mixed],  // Các giá trị cho phép
    required: { type: Boolean, default: true }
  },

  // === GIÁ TRỊ MẶC ĐỊNH ===
  defaultValue: Schema.Types.Mixed,

  // === MÔI TRƯỜNG ===
  environment: {
    type: String,
    enum: ['all', 'development', 'staging', 'production'],
    default: 'all'
  },

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  },
  isSystem: {
    type: Boolean,
    default: false        // Cấu hình hệ thống, không thể xóa
  },
  isSecret: {
    type: Boolean,
    default: false        // Ẩn giá trị (API keys, secrets)
  },

  // === NGƯỜI CHỈNH SỬA ===
  updatedBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },

  // === LỊCH SỬ ===
  history: [{
    value: Schema.Types.Mixed,
    updatedAt: Date,
    updatedBy: Schema.Types.ObjectId,
    reason: String
  }]
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ key: 1 }                // unique
{ group: 1 }
{ isActive: 1 }
{ environment: 1 }
```

### Các cấu hình mặc định

```javascript
const defaultConfigs = [
  // === BOOKING ===
  {
    key: 'BOOKING_HOLD_TIMEOUT_MINUTES',
    value: 15,
    valueType: 'number',
    name: 'Thời gian giữ ghế (phút)',
    description: 'Thời gian tối đa giữ ghế trước khi thanh toán',
    group: 'booking',
    validation: { min: 5, max: 60 }
  },
  {
    key: 'BOOKING_MIN_ADVANCE_HOURS',
    value: 1,
    valueType: 'number',
    name: 'Thời gian đặt trước tối thiểu (giờ)',
    group: 'booking',
    validation: { min: 0, max: 24 }
  },
  {
    key: 'BOOKING_MAX_ADVANCE_DAYS',
    value: 30,
    valueType: 'number',
    name: 'Thời gian đặt trước tối đa (ngày)',
    group: 'booking',
    validation: { min: 7, max: 90 }
  },
  {
    key: 'BOOKING_MAX_SEATS_PER_ORDER',
    value: 5,
    valueType: 'number',
    name: 'Số ghế tối đa mỗi đơn',
    group: 'booking',
    validation: { min: 1, max: 10 }
  },

  // === PAYMENT ===
  {
    key: 'PAYMENT_VNPAY_ENABLED',
    value: true,
    valueType: 'boolean',
    name: 'Bật VNPay',
    group: 'payment'
  },
  {
    key: 'PAYMENT_MOMO_ENABLED',
    value: true,
    valueType: 'boolean',
    name: 'Bật MoMo',
    group: 'payment'
  },
  {
    key: 'PAYMENT_ZALOPAY_ENABLED',
    value: true,
    valueType: 'boolean',
    name: 'Bật ZaloPay',
    group: 'payment'
  },
  {
    key: 'PAYMENT_WALLET_ENABLED',
    value: true,
    valueType: 'boolean',
    name: 'Bật thanh toán ví',
    group: 'payment'
  },
  {
    key: 'PAYMENT_TIMEOUT_MINUTES',
    value: 15,
    valueType: 'number',
    name: 'Thời gian timeout thanh toán (phút)',
    group: 'payment',
    validation: { min: 5, max: 30 }
  },

  // === CANCELLATION ===
  {
    key: 'CANCELLATION_DEADLINE_HOURS',
    value: 6,
    valueType: 'number',
    name: 'Hạn hủy vé trước khởi hành (giờ)',
    group: 'booking',
    validation: { min: 0, max: 48 }
  },
  {
    key: 'CANCELLATION_FEE_POLICY',
    value: {
      before24h: 0,
      before12h: 20,
      before6h: 50,
      lessThan6h: 100
    },
    valueType: 'json',
    name: 'Chính sách phí hủy (%)',
    group: 'booking'
  },

  // === LOYALTY ===
  {
    key: 'LOYALTY_POINTS_PER_1000VND',
    value: 1,
    valueType: 'number',
    name: 'Điểm thưởng mỗi 1000đ',
    group: 'loyalty'
  },
  {
    key: 'LOYALTY_TIER_THRESHOLDS',
    value: {
      bronze: 0,
      silver: 1000,
      gold: 5000,
      platinum: 20000
    },
    valueType: 'json',
    name: 'Ngưỡng điểm các hạng',
    group: 'loyalty'
  },

  // === NOTIFICATION ===
  {
    key: 'NOTIFICATION_TRIP_REMINDER_HOURS',
    value: [24, 2],
    valueType: 'array',
    name: 'Thời điểm nhắc chuyến (giờ trước)',
    group: 'notification'
  },
  {
    key: 'NOTIFICATION_EMAIL_ENABLED',
    value: true,
    valueType: 'boolean',
    name: 'Bật gửi email',
    group: 'notification'
  },
  {
    key: 'NOTIFICATION_SMS_ENABLED',
    value: true,
    valueType: 'boolean',
    name: 'Bật gửi SMS',
    group: 'notification'
  },

  // === SECURITY ===
  {
    key: 'SECURITY_MAX_LOGIN_ATTEMPTS',
    value: 5,
    valueType: 'number',
    name: 'Số lần đăng nhập sai tối đa',
    group: 'security'
  },
  {
    key: 'SECURITY_LOCKOUT_DURATION_MINUTES',
    value: 30,
    valueType: 'number',
    name: 'Thời gian khóa tài khoản (phút)',
    group: 'security'
  },
  {
    key: 'SECURITY_SESSION_TIMEOUT_HOURS',
    value: 24,
    valueType: 'number',
    name: 'Thời gian hết hạn session (giờ)',
    group: 'security'
  },

  // === GENERAL ===
  {
    key: 'GENERAL_SITE_NAME',
    value: 'BusGo',
    valueType: 'string',
    name: 'Tên website',
    group: 'general'
  },
  {
    key: 'GENERAL_SUPPORT_EMAIL',
    value: 'support@busgo.vn',
    valueType: 'string',
    name: 'Email hỗ trợ',
    group: 'general'
  },
  {
    key: 'GENERAL_SUPPORT_PHONE',
    value: '1900-xxxx',
    valueType: 'string',
    name: 'Hotline hỗ trợ',
    group: 'general'
  },

  // === MAINTENANCE ===
  {
    key: 'MAINTENANCE_MODE',
    value: false,
    valueType: 'boolean',
    name: 'Chế độ bảo trì',
    group: 'maintenance'
  },
  {
    key: 'MAINTENANCE_MESSAGE',
    value: 'Hệ thống đang bảo trì, vui lòng quay lại sau.',
    valueType: 'string',
    name: 'Thông báo bảo trì',
    group: 'maintenance'
  }
];
```

---

## 2. Collection: AuditLog

### Mô tả
Nhật ký hoạt động quan trọng trong hệ thống.

### Schema

```javascript
const auditLogSchema = new Schema({
  // === HÀNH ĐỘNG ===
  action: {
    type: String,
    required: true,
    enum: [
      // Auth
      'auth.login',
      'auth.logout',
      'auth.login_failed',
      'auth.password_reset',
      'auth.password_change',

      // User
      'user.create',
      'user.update',
      'user.delete',
      'user.status_change',
      'user.role_assign',
      'user.role_revoke',

      // Operator
      'operator.create',
      'operator.update',
      'operator.approve',
      'operator.reject',
      'operator.suspend',

      // Bus & Route
      'bus.create',
      'bus.update',
      'bus.delete',
      'route.create',
      'route.update',
      'route.delete',
      'trip.create',
      'trip.update',
      'trip.cancel',

      // Booking
      'booking.create',
      'booking.confirm',
      'booking.cancel',
      'booking.refund',

      // Payment
      'payment.create',
      'payment.success',
      'payment.fail',
      'payment.refund',

      // Wallet
      'wallet.topup',
      'wallet.withdraw',
      'wallet.transfer',
      'wallet.adjustment',

      // Voucher
      'voucher.create',
      'voucher.update',
      'voucher.delete',
      'voucher.use',

      // Config
      'config.update',

      // Content
      'blog.create',
      'blog.update',
      'blog.delete',
      'banner.create',
      'banner.update',
      'banner.delete',

      // System
      'system.backup',
      'system.restore',
      'system.maintenance_start',
      'system.maintenance_end'
    ]
  },

  // === CHỦ THỂ (ai thực hiện) ===
  actor: {
    userId: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    },
    role: String,
    name: String,
    email: String,
    ipAddress: String,
    userAgent: String
  },

  // === ĐỐI TƯỢNG (thực hiện trên gì) ===
  target: {
    type: {
      type: String,
      enum: [
        'user', 'operator', 'employee',
        'bus', 'route', 'trip',
        'booking', 'ticket', 'payment',
        'wallet', 'voucher',
        'review', 'complaint',
        'blog', 'banner', 'faq',
        'config', 'system'
      ]
    },
    id: Schema.Types.ObjectId,
    name: String,
    details: Schema.Types.Mixed
  },

  // === KẾT QUẢ ===
  result: {
    type: String,
    enum: ['success', 'failure', 'partial'],
    default: 'success'
  },
  errorMessage: String,

  // === CHI TIẾT THAY ĐỔI ===
  changes: [{
    field: String,
    oldValue: Schema.Types.Mixed,
    newValue: Schema.Types.Mixed
  }],

  // === METADATA ===
  metadata: {
    requestId: String,
    sessionId: String,
    source: {
      type: String,
      enum: ['web', 'mobile', 'api', 'admin', 'system', 'cron']
    },
    reason: String,
    notes: String
  },

  // === ĐỘ NGHIÊM TRỌNG ===
  severity: {
    type: String,
    enum: ['low', 'medium', 'high', 'critical'],
    default: 'low'
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ action: 1, createdAt: -1 }
{ 'actor.userId': 1, createdAt: -1 }
{ 'target.type': 1, 'target.id': 1 }
{ result: 1 }
{ severity: 1 }
{ createdAt: -1 }

// TTL index: Tự động xóa sau 1 năm
{ createdAt: 1, expireAfterSeconds: 31536000 }
```

### Severity levels

| Level | Mô tả | Ví dụ |
|-------|-------|-------|
| `low` | Hoạt động bình thường | Đăng nhập, xem thông tin |
| `medium` | Thay đổi dữ liệu | Tạo/sửa booking, cập nhật profile |
| `high` | Thay đổi quan trọng | Đổi mật khẩu, thanh toán, hoàn tiền |
| `critical` | Hành động nhạy cảm | Thay đổi quyền, xóa dữ liệu, config hệ thống |

---

## 3. Collection: Blog

### Mô tả
Bài viết, tin tức.

### Schema

```javascript
const blogSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  title: {
    type: String,
    required: true,
    trim: true,
    maxlength: 200
  },
  slug: {
    type: String,
    required: true,
    unique: true,
    lowercase: true
  },
  excerpt: {
    type: String,
    maxlength: 500
  },
  content: {
    type: String,
    required: true
  },

  // === HÌNH ẢNH ===
  featuredImage: {
    url: String,
    alt: String,
    caption: String
  },
  images: [{
    url: String,
    alt: String,
    caption: String
  }],

  // === PHÂN LOẠI ===
  category: {
    type: String,
    enum: [
      'news',             // Tin tức
      'guide',            // Hướng dẫn
      'tips',             // Mẹo hay
      'promotion',        // Khuyến mãi
      'destination',      // Điểm đến
      'company',          // Tin công ty
      'other'             // Khác
    ],
    default: 'news'
  },
  tags: [String],

  // === TÁC GIẢ ===
  author: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['draft', 'pending', 'published', 'archived'],
    default: 'draft'
  },
  publishedAt: Date,

  // === SEO ===
  seo: {
    metaTitle: {
      type: String,
      maxlength: 70
    },
    metaDescription: {
      type: String,
      maxlength: 160
    },
    metaKeywords: [String],
    canonicalUrl: String,
    ogImage: String
  },

  // === THỐNG KÊ ===
  stats: {
    views: { type: Number, default: 0 },
    likes: { type: Number, default: 0 },
    shares: { type: Number, default: 0 },
    comments: { type: Number, default: 0 }
  },

  // === CÀI ĐẶT ===
  settings: {
    allowComments: { type: Boolean, default: true },
    isFeatured: { type: Boolean, default: false },
    isPinned: { type: Boolean, default: false }
  },

  // === BÀI VIẾT LIÊN QUAN ===
  relatedPosts: [{
    type: Schema.Types.ObjectId,
    ref: 'Blog'
  }]
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ slug: 1 }                               // unique
{ status: 1, publishedAt: -1 }
{ category: 1, status: 1 }
{ author: 1 }
{ tags: 1 }
{ 'settings.isFeatured': 1 }
{ 'settings.isPinned': 1 }
{ 'stats.views': -1 }
{ createdAt: -1 }

// Text search
{ title: 'text', content: 'text', tags: 'text' }
```

---

## 4. Collection: Banner

### Mô tả
Banner quảng cáo, slider.

### Schema

```javascript
const bannerSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  title: {
    type: String,
    required: true,
    trim: true
  },
  subtitle: String,
  description: String,

  // === HÌNH ẢNH ===
  image: {
    desktop: {
      url: { type: String, required: true },
      width: Number,
      height: Number
    },
    mobile: {
      url: String,
      width: Number,
      height: Number
    },
    alt: String
  },

  // === LIÊN KẾT ===
  link: {
    url: String,
    target: {
      type: String,
      enum: ['_self', '_blank'],
      default: '_self'
    },
    type: {
      type: String,
      enum: ['external', 'route', 'operator', 'promotion', 'blog'],
      default: 'external'
    },
    referenceId: Schema.Types.ObjectId   // ID của route, operator, blog...
  },

  // === VỊ TRÍ ===
  position: {
    type: String,
    enum: [
      'home_hero',          // Slider trang chủ
      'home_middle',        // Giữa trang chủ
      'home_bottom',        // Cuối trang chủ
      'search_top',         // Đầu trang tìm kiếm
      'search_sidebar',     // Sidebar tìm kiếm
      'booking_sidebar',    // Sidebar đặt vé
      'app_popup',          // Popup trong app
      'app_splash'          // Splash screen
    ],
    required: true
  },
  order: {
    type: Number,
    default: 0
  },

  // === THỜI GIAN HIỂN THỊ ===
  startDate: {
    type: Date,
    required: true
  },
  endDate: {
    type: Date,
    required: true
  },

  // === ĐỐI TƯỢNG ===
  targeting: {
    platforms: [{
      type: String,
      enum: ['web', 'ios', 'android', 'all'],
      default: 'all'
    }],
    userTypes: [{
      type: String,
      enum: ['guest', 'customer', 'operator', 'all'],
      default: 'all'
    }],
    provinces: [String],    // Chỉ hiển thị cho tỉnh/thành phố
    membershipTiers: [{
      type: String,
      enum: ['bronze', 'silver', 'gold', 'platinum', 'all']
    }]
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['draft', 'active', 'paused', 'expired'],
    default: 'draft'
  },

  // === THỐNG KÊ ===
  stats: {
    impressions: { type: Number, default: 0 },
    clicks: { type: Number, default: 0 }
  },

  // === NGƯỜI TẠO ===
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
{ position: 1, status: 1, order: 1 }
{ status: 1, startDate: 1, endDate: 1 }
{ 'targeting.platforms': 1 }
{ createdAt: -1 }
```

### Virtual

```javascript
// CTR (Click-through rate)
bannerSchema.virtual('ctr').get(function() {
  if (this.stats.impressions === 0) return 0;
  return ((this.stats.clicks / this.stats.impressions) * 100).toFixed(2);
});

// Đang hoạt động
bannerSchema.virtual('isRunning').get(function() {
  const now = new Date();
  return this.status === 'active' &&
         now >= this.startDate &&
         now <= this.endDate;
});
```

---

## 5. Collection: FAQ

### Mô tả
Câu hỏi thường gặp.

### Schema

```javascript
const faqSchema = new Schema({
  // === NỘI DUNG ===
  question: {
    type: String,
    required: true,
    trim: true,
    maxlength: 500
  },
  answer: {
    type: String,
    required: true,
    maxlength: 5000
  },

  // === PHÂN LOẠI ===
  category: {
    type: String,
    enum: [
      'booking',          // Đặt vé
      'payment',          // Thanh toán
      'cancellation',     // Hủy vé
      'trip',             // Chuyến đi
      'account',          // Tài khoản
      'wallet',           // Ví điện tử
      'loyalty',          // Tích điểm
      'operator',         // Nhà xe
      'other'             // Khác
    ],
    required: true
  },

  // === THỨ TỰ ===
  order: {
    type: Number,
    default: 0
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['draft', 'published', 'archived'],
    default: 'published'
  },

  // === THỐNG KÊ ===
  stats: {
    views: { type: Number, default: 0 },
    helpfulYes: { type: Number, default: 0 },
    helpfulNo: { type: Number, default: 0 }
  },

  // === METADATA ===
  createdBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },
  updatedBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ category: 1, status: 1, order: 1 }
{ status: 1 }
{ createdAt: -1 }

// Text search
{ question: 'text', answer: 'text' }
```

---

## 6. Collection: Complaint

### Mô tả
Khiếu nại, phản hồi của khách hàng.

### Schema

```javascript
const complaintSchema = new Schema({
  // === MÃ KHIẾU NẠI ===
  complaintCode: {
    type: String,
    required: true,
    unique: true
    // Format: KN-XXXXXX
  },

  // === NGƯỜI KHIẾU NẠI ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === LIÊN QUAN ===
  reference: {
    type: {
      type: String,
      enum: ['booking', 'trip', 'operator', 'payment', 'driver', 'other']
    },
    id: Schema.Types.ObjectId,
    code: String            // bookingCode, tripId...
  },
  operator: {
    type: Schema.Types.ObjectId,
    ref: 'BusOperator'
  },

  // === NỘI DUNG ===
  category: {
    type: String,
    enum: [
      'service_quality',    // Chất lượng dịch vụ
      'driver_behavior',    // Hành vi tài xế
      'delay',              // Trễ chuyến
      'cancellation',       // Hủy chuyến
      'vehicle_condition',  // Tình trạng xe
      'payment_issue',      // Vấn đề thanh toán
      'refund',             // Hoàn tiền
      'lost_item',          // Mất đồ
      'safety',             // An toàn
      'other'               // Khác
    ],
    required: true
  },
  subject: {
    type: String,
    required: true,
    maxlength: 200
  },
  description: {
    type: String,
    required: true,
    maxlength: 5000
  },

  // === BẰNG CHỨNG ===
  attachments: [{
    type: {
      type: String,
      enum: ['image', 'video', 'document']
    },
    url: String,
    name: String,
    uploadedAt: Date
  }],

  // === ĐỘ ƯU TIÊN ===
  priority: {
    type: String,
    enum: ['low', 'medium', 'high', 'urgent'],
    default: 'medium'
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: [
      'pending',            // Chờ xử lý
      'in_progress',        // Đang xử lý
      'waiting_response',   // Chờ phản hồi
      'resolved',           // Đã giải quyết
      'closed',             // Đã đóng
      'rejected'            // Từ chối
    ],
    default: 'pending'
  },

  // === XỬ LÝ ===
  assignedTo: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },
  assignedAt: Date,

  // === TRAO ĐỔI ===
  conversations: [{
    sender: {
      userId: Schema.Types.ObjectId,
      role: {
        type: String,
        enum: ['customer', 'support', 'operator', 'admin']
      },
      name: String
    },
    message: String,
    attachments: [{
      type: String,
      url: String
    }],
    isInternal: {           // Ghi chú nội bộ
      type: Boolean,
      default: false
    },
    createdAt: {
      type: Date,
      default: Date.now
    }
  }],

  // === KẾT QUẢ ===
  resolution: {
    type: {
      type: String,
      enum: ['refund', 'compensation', 'apology', 'explanation', 'other']
    },
    description: String,
    amount: Number,           // Số tiền bồi thường (nếu có)
    resolvedAt: Date,
    resolvedBy: Schema.Types.ObjectId
  },

  // === ĐÁNH GIÁ ===
  feedback: {
    rating: {
      type: Number,
      min: 1,
      max: 5
    },
    comment: String,
    submittedAt: Date
  },

  // === SLA ===
  sla: {
    responseDeadline: Date,     // Hạn phản hồi đầu tiên
    resolutionDeadline: Date,   // Hạn giải quyết
    isResponseOverdue: { type: Boolean, default: false },
    isResolutionOverdue: { type: Boolean, default: false }
  },

  // === METADATA ===
  source: {
    type: String,
    enum: ['web', 'app', 'email', 'phone', 'social'],
    default: 'web'
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ complaintCode: 1 }                        // unique
{ user: 1, createdAt: -1 }
{ operator: 1, status: 1 }
{ status: 1, priority: 1 }
{ assignedTo: 1, status: 1 }
{ category: 1 }
{ 'sla.responseDeadline': 1 }
{ 'sla.resolutionDeadline': 1 }
{ createdAt: -1 }

// Text search
{ subject: 'text', description: 'text' }
```

### SLA Rules

```javascript
const slaRules = {
  low: {
    responseHours: 48,      // Phản hồi trong 48h
    resolutionDays: 7       // Giải quyết trong 7 ngày
  },
  medium: {
    responseHours: 24,
    resolutionDays: 5
  },
  high: {
    responseHours: 8,
    resolutionDays: 3
  },
  urgent: {
    responseHours: 2,
    resolutionDays: 1
  }
};
```

---

## 7. Queries thường dùng

### Lấy cấu hình

```javascript
const getConfig = async (key) => {
  const config = await SystemConfig.findOne({
    key: key.toUpperCase(),
    isActive: true
  });
  return config?.value ?? null;
};

const getConfigsByGroup = async (group) => {
  const configs = await SystemConfig.find({
    group,
    isActive: true
  });

  return configs.reduce((acc, config) => {
    acc[config.key] = config.value;
    return acc;
  }, {});
};

// Cache configs in Redis
const getCachedConfig = async (key) => {
  const cacheKey = `config:${key}`;
  let value = await redis.get(cacheKey);

  if (value === null) {
    const config = await getConfig(key);
    if (config !== null) {
      await redis.set(cacheKey, JSON.stringify(config), 'EX', 3600);
      value = config;
    }
  } else {
    value = JSON.parse(value);
  }

  return value;
};
```

### Cập nhật cấu hình

```javascript
const updateConfig = async (key, value, userId, reason) => {
  const config = await SystemConfig.findOne({ key: key.toUpperCase() });

  if (!config) {
    throw new Error('Config not found');
  }

  // Validate value
  if (config.validation) {
    if (config.validation.min !== undefined && value < config.validation.min) {
      throw new Error(`Value must be >= ${config.validation.min}`);
    }
    if (config.validation.max !== undefined && value > config.validation.max) {
      throw new Error(`Value must be <= ${config.validation.max}`);
    }
    if (config.validation.options && !config.validation.options.includes(value)) {
      throw new Error(`Value must be one of: ${config.validation.options.join(', ')}`);
    }
  }

  // Save history
  config.history.push({
    value: config.value,
    updatedAt: new Date(),
    updatedBy: userId,
    reason
  });

  // Update value
  config.value = value;
  config.updatedBy = userId;
  await config.save();

  // Clear cache
  await redis.del(`config:${key}`);

  // Audit log
  await createAuditLog({
    action: 'config.update',
    actorId: userId,
    target: { type: 'config', id: config._id, name: config.name },
    changes: [{ field: 'value', oldValue: config.history.slice(-1)[0].value, newValue: value }],
    metadata: { reason },
    severity: 'high'
  });

  return config;
};
```

### Ghi Audit Log

```javascript
const createAuditLog = async (data) => {
  return await AuditLog.create({
    action: data.action,
    actor: {
      userId: data.actorId,
      role: data.actorRole,
      name: data.actorName,
      email: data.actorEmail,
      ipAddress: data.ipAddress,
      userAgent: data.userAgent
    },
    target: data.target,
    result: data.result || 'success',
    errorMessage: data.errorMessage,
    changes: data.changes,
    metadata: data.metadata,
    severity: data.severity || 'low'
  });
};
```

### Lấy danh sách FAQ

```javascript
const getFAQs = async (category = null) => {
  const query = { status: 'published' };

  if (category) {
    query.category = category;
  }

  return await FAQ.find(query)
    .sort({ order: 1, createdAt: -1 });
};

const searchFAQs = async (searchTerm) => {
  return await FAQ.find({
    status: 'published',
    $text: { $search: searchTerm }
  })
    .sort({ score: { $meta: 'textScore' } })
    .limit(10);
};
```

### Lấy banner theo vị trí

```javascript
const getBanners = async (position, platform = 'web') => {
  const now = new Date();

  return await Banner.find({
    position,
    status: 'active',
    startDate: { $lte: now },
    endDate: { $gte: now },
    $or: [
      { 'targeting.platforms': 'all' },
      { 'targeting.platforms': platform }
    ]
  })
    .sort({ order: 1 })
    .lean();
};

// Track banner impression
const trackBannerImpression = async (bannerId) => {
  await Banner.findByIdAndUpdate(bannerId, {
    $inc: { 'stats.impressions': 1 }
  });
};

// Track banner click
const trackBannerClick = async (bannerId) => {
  await Banner.findByIdAndUpdate(bannerId, {
    $inc: { 'stats.clicks': 1 }
  });
};
```

### Tạo khiếu nại

```javascript
const createComplaint = async (userId, complaintData) => {
  // 1. Tạo mã khiếu nại
  const complaintCode = await generateComplaintCode(); // KN-XXXXXX

  // 2. Tính SLA deadline
  const slaRule = slaRules[complaintData.priority || 'medium'];
  const now = new Date();

  const sla = {
    responseDeadline: new Date(now.getTime() + slaRule.responseHours * 60 * 60 * 1000),
    resolutionDeadline: new Date(now.getTime() + slaRule.resolutionDays * 24 * 60 * 60 * 1000)
  };

  // 3. Tạo complaint
  const complaint = await Complaint.create({
    complaintCode,
    user: userId,
    reference: complaintData.reference,
    operator: complaintData.operatorId,
    category: complaintData.category,
    subject: complaintData.subject,
    description: complaintData.description,
    attachments: complaintData.attachments,
    priority: complaintData.priority,
    sla,
    source: complaintData.source
  });

  // 4. Gửi thông báo cho admin/support
  await notifySupportTeam(complaint);

  // 5. Gửi email xác nhận cho khách
  await sendComplaintConfirmationEmail(userId, complaint);

  return complaint;
};
```

### Trả lời khiếu nại

```javascript
const replyToComplaint = async (complaintId, userId, userRole, message, attachments, isInternal) => {
  const complaint = await Complaint.findById(complaintId);

  if (!complaint) {
    throw new Error('Complaint not found');
  }

  // Thêm message vào conversation
  complaint.conversations.push({
    sender: {
      userId,
      role: userRole,
      name: await getUserName(userId)
    },
    message,
    attachments,
    isInternal
  });

  // Cập nhật trạng thái
  if (userRole === 'customer') {
    if (complaint.status === 'waiting_response') {
      complaint.status = 'in_progress';
    }
  } else {
    // Support/Admin trả lời
    if (complaint.status === 'pending') {
      complaint.status = 'in_progress';
    }

    // Kiểm tra SLA response
    if (!complaint.sla.isResponseOverdue && new Date() <= complaint.sla.responseDeadline) {
      // Đáp ứng SLA
    }
  }

  await complaint.save();

  // Gửi thông báo cho đối phương
  if (!isInternal) {
    if (userRole === 'customer') {
      await notifySupportTeam(complaint, 'new_reply');
    } else {
      await sendNotification(complaint.user, 'complaint_replied', {
        complaintCode: complaint.complaintCode,
        screen: 'ComplaintDetail',
        complaintId: complaint._id
      });
    }
  }

  return complaint;
};
```

### Đóng khiếu nại

```javascript
const resolveComplaint = async (complaintId, resolution, adminId) => {
  const complaint = await Complaint.findById(complaintId);

  complaint.status = 'resolved';
  complaint.resolution = {
    type: resolution.type,
    description: resolution.description,
    amount: resolution.amount,
    resolvedAt: new Date(),
    resolvedBy: adminId
  };
  await complaint.save();

  // Gửi thông báo cho khách
  await sendNotification(complaint.user, 'complaint_resolved', {
    complaintCode: complaint.complaintCode,
    resolutionType: resolution.type,
    screen: 'ComplaintDetail',
    complaintId: complaint._id
  });

  // Xử lý bồi thường nếu có
  if (resolution.type === 'refund' && resolution.amount > 0) {
    await processRefundToWallet(complaint.user, resolution.amount, `Bồi thường KN ${complaint.complaintCode}`);
  }

  // Audit log
  await createAuditLog({
    action: 'complaint.resolve',
    actorId: adminId,
    target: { type: 'complaint', id: complaint._id, name: complaint.complaintCode },
    severity: 'medium'
  });

  return complaint;
};
```

---

## 8. Background Jobs

### Cập nhật banner hết hạn

```javascript
const updateExpiredBanners = async () => {
  const now = new Date();

  await Banner.updateMany(
    {
      status: 'active',
      endDate: { $lt: now }
    },
    { $set: { status: 'expired' } }
  );
};
```

### Kiểm tra SLA violations

```javascript
const checkSLAViolations = async () => {
  const now = new Date();

  // Response overdue
  await Complaint.updateMany(
    {
      status: 'pending',
      'sla.responseDeadline': { $lt: now },
      'sla.isResponseOverdue': false
    },
    {
      $set: { 'sla.isResponseOverdue': true }
    }
  );

  // Resolution overdue
  await Complaint.updateMany(
    {
      status: { $in: ['pending', 'in_progress', 'waiting_response'] },
      'sla.resolutionDeadline': { $lt: now },
      'sla.isResolutionOverdue': false
    },
    {
      $set: { 'sla.isResolutionOverdue': true }
    }
  );

  // Notify về các complaint overdue
  const overdueComplaints = await Complaint.find({
    $or: [
      { 'sla.isResponseOverdue': true },
      { 'sla.isResolutionOverdue': true }
    ],
    status: { $nin: ['resolved', 'closed', 'rejected'] }
  });

  for (const complaint of overdueComplaints) {
    await notifySupportTeam(complaint, 'sla_violation');
  }
};
```
