# 07 - Thông báo & Đánh giá

## Tổng quan

```
┌──────────────┐       ┌──────────────────────┐
│ Notification │◀──────│ NotificationTemplate │
└──────────────┘       └──────────────────────┘
       ▲
       │
┌─────────────┐
│ DeviceToken │
└─────────────┘

┌────────┐
│ Review │
└────────┘
```

---

## 1. Collection: Notification

### Mô tả
Thông báo gửi đến người dùng.

### Schema

```javascript
const notificationSchema = new Schema({
  // === NGƯỜI NHẬN ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === LOẠI THÔNG BÁO ===
  type: {
    type: String,
    enum: [
      // Booking
      'booking_created',
      'booking_confirmed',
      'booking_cancelled',
      'booking_expired',
      'booking_reminder',         // Nhắc nhở trước chuyến

      // Payment
      'payment_success',
      'payment_failed',
      'payment_refund',

      // Trip
      'trip_departure_soon',      // Sắp khởi hành
      'trip_departed',            // Đã khởi hành
      'trip_arrived',             // Đã đến nơi
      'trip_delay',               // Chuyến bị trễ
      'trip_cancelled',           // Chuyến bị hủy
      'trip_location_update',     // Cập nhật vị trí

      // Wallet
      'wallet_topup',
      'wallet_withdraw',
      'wallet_transfer',

      // Review
      'review_request',           // Yêu cầu đánh giá
      'review_reply',             // Nhà xe phản hồi

      // Promotion
      'promotion_new',            // Khuyến mãi mới
      'voucher_received',         // Nhận voucher
      'voucher_expiring',         // Voucher sắp hết hạn

      // Loyalty
      'loyalty_points_earned',
      'loyalty_tier_upgraded',

      // System
      'system_announcement',      // Thông báo hệ thống
      'system_maintenance',       // Bảo trì

      // Support
      'complaint_replied',
      'complaint_resolved'
    ],
    required: true
  },

  // === NỘI DUNG ===
  title: {
    type: String,
    required: true,
    maxlength: 200
  },
  body: {
    type: String,
    required: true,
    maxlength: 1000
  },
  shortBody: {
    type: String,
    maxlength: 100
  },
  image: String,

  // === DỮ LIỆU ĐÍNH KÈM ===
  data: {
    // ID liên quan để điều hướng
    bookingId: Schema.Types.ObjectId,
    tripId: Schema.Types.ObjectId,
    ticketId: Schema.Types.ObjectId,
    paymentId: Schema.Types.ObjectId,
    reviewId: Schema.Types.ObjectId,
    voucherId: Schema.Types.ObjectId,
    complaintId: Schema.Types.ObjectId,

    // Dữ liệu bổ sung
    bookingCode: String,
    tripDepartureTime: Date,
    amount: Number,
    voucherCode: String,

    // Điều hướng
    screen: String,           // Màn hình đích (mobile)
    url: String,              // URL đích (web)
    deepLink: String          // Deep link
  },

  // === KÊNH GỬI ===
  channels: {
    inApp: {
      type: Boolean,
      default: true
    },
    push: {
      type: Boolean,
      default: true
    },
    email: {
      type: Boolean,
      default: false
    },
    sms: {
      type: Boolean,
      default: false
    }
  },

  // === TRẠNG THÁI GỬI ===
  deliveryStatus: {
    inApp: {
      sent: { type: Boolean, default: true },
      sentAt: Date
    },
    push: {
      sent: { type: Boolean, default: false },
      sentAt: Date,
      success: Boolean,
      error: String,
      fcmMessageId: String
    },
    email: {
      sent: { type: Boolean, default: false },
      sentAt: Date,
      success: Boolean,
      error: String,
      messageId: String
    },
    sms: {
      sent: { type: Boolean, default: false },
      sentAt: Date,
      success: Boolean,
      error: String,
      messageId: String
    }
  },

  // === TRẠNG THÁI ĐỌC ===
  isRead: {
    type: Boolean,
    default: false
  },
  readAt: Date,

  // === ĐỘ ƯU TIÊN ===
  priority: {
    type: String,
    enum: ['low', 'normal', 'high', 'urgent'],
    default: 'normal'
  },

  // === THỜI GIAN ===
  scheduledAt: Date,          // Thời gian hẹn gửi
  expiresAt: Date,            // Hết hạn hiển thị

  // === METADATA ===
  template: {
    type: Schema.Types.ObjectId,
    ref: 'NotificationTemplate'
  },
  sender: {
    type: {
      type: String,
      enum: ['system', 'operator', 'admin'],
      default: 'system'
    },
    id: Schema.Types.ObjectId,
    name: String
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ user: 1, createdAt: -1 }
{ user: 1, isRead: 1, createdAt: -1 }
{ type: 1 }
{ isRead: 1 }
{ scheduledAt: 1 }
{ expiresAt: 1 }                          // TTL index
{ 'data.bookingId': 1 }
{ 'data.tripId': 1 }
{ createdAt: -1 }
```

### Enum Values

**type - Nhóm Booking:**
| Value | Mô tả |
|-------|-------|
| `booking_created` | Đặt vé thành công |
| `booking_confirmed` | Xác nhận đặt vé |
| `booking_cancelled` | Hủy đặt vé |
| `booking_expired` | Đặt vé hết hạn |
| `booking_reminder` | Nhắc nhở chuyến đi |

**type - Nhóm Payment:**
| Value | Mô tả |
|-------|-------|
| `payment_success` | Thanh toán thành công |
| `payment_failed` | Thanh toán thất bại |
| `payment_refund` | Hoàn tiền |

**type - Nhóm Trip:**
| Value | Mô tả |
|-------|-------|
| `trip_departure_soon` | Sắp khởi hành (2h trước) |
| `trip_departed` | Xe đã khởi hành |
| `trip_arrived` | Đã đến nơi |
| `trip_delay` | Chuyến bị trễ |
| `trip_cancelled` | Chuyến bị hủy |

**priority:**
| Value | Mô tả |
|-------|-------|
| `low` | Thấp |
| `normal` | Bình thường |
| `high` | Cao |
| `urgent` | Khẩn cấp |

---

## 2. Collection: NotificationTemplate

### Mô tả
Mẫu thông báo có thể tái sử dụng.

### Schema

```javascript
const notificationTemplateSchema = new Schema({
  // === THÔNG TIN CƠ BẢN ===
  code: {
    type: String,
    required: true,
    unique: true,
    uppercase: true
    // Ví dụ: BOOKING_CONFIRMED, TRIP_REMINDER_2H
  },
  name: {
    type: String,
    required: true
  },
  description: String,

  // === LOẠI THÔNG BÁO ===
  type: {
    type: String,
    required: true
  },

  // === NỘI DUNG TEMPLATE ===
  // Hỗ trợ variables: {{userName}}, {{bookingCode}}, {{tripTime}}...
  title: {
    vi: { type: String, required: true },
    en: String
  },
  body: {
    vi: { type: String, required: true },
    en: String
  },
  shortBody: {
    vi: String,
    en: String
  },

  // === CÁC BIẾN ===
  variables: [{
    name: String,             // userName
    description: String,      // Tên người dùng
    required: { type: Boolean, default: false },
    defaultValue: String
  }],

  // === CẤU HÌNH KÊNH ===
  defaultChannels: {
    inApp: { type: Boolean, default: true },
    push: { type: Boolean, default: true },
    email: { type: Boolean, default: false },
    sms: { type: Boolean, default: false }
  },

  // === EMAIL TEMPLATE ===
  emailTemplate: {
    subject: {
      vi: String,
      en: String
    },
    htmlBody: String,         // HTML template
    textBody: String          // Plain text
  },

  // === SMS TEMPLATE ===
  smsTemplate: {
    body: {
      vi: String,
      en: String
    }
  },

  // === CẤU HÌNH ===
  priority: {
    type: String,
    enum: ['low', 'normal', 'high', 'urgent'],
    default: 'normal'
  },
  autoSend: {
    type: Boolean,
    default: true
  },

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  },

  // === NGƯỜI TẠO ===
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
{ code: 1 }                   // unique
{ type: 1 }
{ isActive: 1 }
```

### Ví dụ Templates

```javascript
// Template: Xác nhận đặt vé
{
  code: 'BOOKING_CONFIRMED',
  name: 'Xác nhận đặt vé thành công',
  type: 'booking_confirmed',
  title: {
    vi: 'Đặt vé thành công! 🎉',
    en: 'Booking Confirmed! 🎉'
  },
  body: {
    vi: 'Xin chào {{userName}}, bạn đã đặt vé thành công cho chuyến {{routeName}} vào lúc {{departureTime}}. Mã đặt vé: {{bookingCode}}',
    en: 'Hi {{userName}}, your booking for {{routeName}} at {{departureTime}} is confirmed. Booking code: {{bookingCode}}'
  },
  variables: [
    { name: 'userName', description: 'Tên khách hàng', required: true },
    { name: 'routeName', description: 'Tên tuyến', required: true },
    { name: 'departureTime', description: 'Thời gian khởi hành', required: true },
    { name: 'bookingCode', description: 'Mã đặt vé', required: true }
  ],
  defaultChannels: {
    inApp: true,
    push: true,
    email: true,
    sms: true
  },
  emailTemplate: {
    subject: { vi: 'Xác nhận đặt vé #{{bookingCode}}' },
    htmlBody: '...'
  }
}

// Template: Nhắc nhở trước 2 giờ
{
  code: 'TRIP_REMINDER_2H',
  name: 'Nhắc nhở chuyến đi (2h trước)',
  type: 'booking_reminder',
  title: {
    vi: 'Chuyến đi sắp khởi hành! ⏰',
    en: 'Your trip starts soon! ⏰'
  },
  body: {
    vi: 'Chuyến xe {{routeName}} của bạn sẽ khởi hành lúc {{departureTime}}. Điểm đón: {{pickupPoint}}. Vui lòng có mặt trước 15 phút.',
    en: 'Your bus to {{routeName}} departs at {{departureTime}}. Pickup: {{pickupPoint}}. Please arrive 15 minutes early.'
  }
}
```

---

## 3. Collection: DeviceToken

### Mô tả
Token thiết bị cho push notification (FCM).

### Schema

```javascript
const deviceTokenSchema = new Schema({
  // === NGƯỜI DÙNG ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === TOKEN ===
  token: {
    type: String,
    required: true
  },

  // === THÔNG TIN THIẾT BỊ ===
  device: {
    platform: {
      type: String,
      enum: ['ios', 'android', 'web'],
      required: true
    },
    model: String,            // iPhone 14, Samsung Galaxy S23
    osVersion: String,        // iOS 17.0, Android 14
    appVersion: String,       // 1.2.0
    deviceId: String,         // Unique device identifier
    deviceName: String        // Tên thiết bị
  },

  // === TRẠNG THÁI ===
  isActive: {
    type: Boolean,
    default: true
  },

  // === THỐNG KÊ ===
  stats: {
    totalPushSent: { type: Number, default: 0 },
    totalPushFailed: { type: Number, default: 0 },
    lastPushAt: Date,
    lastPushSuccess: Boolean
  },

  // === METADATA ===
  registeredAt: {
    type: Date,
    default: Date.now
  },
  lastActiveAt: Date,
  invalidatedAt: Date,
  invalidReason: String
}, {
  timestamps: true
});

// Unique: mỗi token chỉ thuộc 1 user
deviceTokenSchema.index({ token: 1 }, { unique: true });
```

### Indexes

```javascript
{ user: 1, isActive: 1 }
{ token: 1 }                              // unique
{ 'device.platform': 1 }
{ isActive: 1, lastActiveAt: -1 }
{ invalidatedAt: 1 }                      // TTL để cleanup
```

---

## 4. Collection: Review

### Mô tả
Đánh giá của khách hàng sau chuyến đi.

### Schema

```javascript
const reviewSchema = new Schema({
  // === LIÊN KẾT ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  booking: {
    type: Schema.Types.ObjectId,
    ref: 'Booking',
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

  // === ĐÁNH GIÁ TỔNG THỂ ===
  rating: {
    type: Number,
    required: true,
    min: 1,
    max: 5
  },

  // === ĐÁNH GIÁ CHI TIẾT ===
  detailedRatings: {
    punctuality: {            // Đúng giờ
      type: Number,
      min: 1,
      max: 5
    },
    comfort: {                // Tiện nghi
      type: Number,
      min: 1,
      max: 5
    },
    cleanliness: {            // Sạch sẽ
      type: Number,
      min: 1,
      max: 5
    },
    service: {                // Phục vụ
      type: Number,
      min: 1,
      max: 5
    },
    driver: {                 // Tài xế
      type: Number,
      min: 1,
      max: 5
    },
    value: {                  // Giá trị
      type: Number,
      min: 1,
      max: 5
    }
  },

  // === NỘI DUNG ===
  title: {
    type: String,
    maxlength: 200
  },
  comment: {
    type: String,
    maxlength: 2000
  },

  // === HÌNH ẢNH ===
  images: [{
    url: String,
    caption: String,
    uploadedAt: { type: Date, default: Date.now }
  }],

  // === TAGS ===
  tags: [{
    type: String,
    enum: [
      'on_time', 'late', 'very_late',
      'clean', 'dirty',
      'friendly_staff', 'rude_staff',
      'comfortable', 'uncomfortable',
      'good_driver', 'bad_driver',
      'good_value', 'overpriced',
      'recommend', 'not_recommend'
    ]
  }],

  // === THÔNG TIN CHUYẾN ===
  tripInfo: {
    routeName: String,
    departureTime: Date,
    busType: String,
    seatNumbers: [String]
  },

  // === PHẢN HỒI TỪ NHÀ XE ===
  reply: {
    content: {
      type: String,
      maxlength: 1000
    },
    repliedAt: Date,
    repliedBy: {
      type: Schema.Types.ObjectId,
      ref: 'User'
    }
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['pending', 'approved', 'rejected', 'hidden'],
    default: 'approved'
  },
  rejectionReason: String,

  // === XÁC MINH ===
  isVerifiedPurchase: {
    type: Boolean,
    default: true             // Đã xác minh có booking thật
  },

  // === TƯƠNG TÁC ===
  helpfulCount: {
    type: Number,
    default: 0
  },
  reportCount: {
    type: Number,
    default: 0
  },
  reports: [{
    user: Schema.Types.ObjectId,
    reason: String,
    reportedAt: Date
  }],

  // === HIỂN THỊ ===
  isPublic: {
    type: Boolean,
    default: true
  },
  isFeatured: {               // Đánh giá nổi bật
    type: Boolean,
    default: false
  },

  // === CHỈNH SỬA ===
  editedAt: Date,
  editHistory: [{
    rating: Number,
    comment: String,
    editedAt: Date
  }]
}, {
  timestamps: true
});

// Unique: mỗi user chỉ đánh giá 1 lần cho 1 booking
reviewSchema.index({ user: 1, booking: 1 }, { unique: true });
```

### Indexes

```javascript
{ user: 1, createdAt: -1 }
{ booking: 1 }                            // unique với user
{ trip: 1 }
{ operator: 1, status: 1, createdAt: -1 }
{ operator: 1, rating: -1 }
{ rating: 1 }
{ status: 1, isPublic: 1 }
{ isFeatured: 1, createdAt: -1 }
{ tags: 1 }
{ createdAt: -1 }

// Text search
{ title: 'text', comment: 'text' }
```

### Enum Values

**status:**
| Value | Mô tả |
|-------|-------|
| `pending` | Chờ duyệt |
| `approved` | Đã duyệt |
| `rejected` | Từ chối |
| `hidden` | Ẩn |

**tags:**
| Value | Mô tả |
|-------|-------|
| `on_time` | Đúng giờ |
| `late` | Trễ |
| `very_late` | Rất trễ |
| `clean` | Sạch sẽ |
| `dirty` | Bẩn |
| `friendly_staff` | Nhân viên thân thiện |
| `rude_staff` | Nhân viên thô lỗ |
| `comfortable` | Thoải mái |
| `uncomfortable` | Không thoải mái |
| `good_driver` | Tài xế tốt |
| `bad_driver` | Tài xế kém |
| `good_value` | Đáng giá |
| `overpriced` | Đắt |
| `recommend` | Khuyên dùng |
| `not_recommend` | Không khuyên dùng |

---

## 5. Queries thường dùng

### Gửi thông báo

```javascript
const sendNotification = async (userId, type, data, options = {}) => {
  // 1. Lấy template
  const template = await NotificationTemplate.findOne({
    type,
    isActive: true
  });

  // 2. Render nội dung từ template
  const title = renderTemplate(template.title.vi, data);
  const body = renderTemplate(template.body.vi, data);

  // 3. Lấy cài đặt thông báo của user
  const user = await User.findById(userId).select('notificationSettings');
  const channels = {
    inApp: template.defaultChannels.inApp,
    push: template.defaultChannels.push && user.notificationSettings?.push !== false,
    email: template.defaultChannels.email && user.notificationSettings?.email !== false,
    sms: template.defaultChannels.sms && user.notificationSettings?.sms !== false
  };

  // 4. Tạo notification
  const notification = await Notification.create({
    user: userId,
    type,
    title,
    body,
    shortBody: template.shortBody?.vi ? renderTemplate(template.shortBody.vi, data) : body.substring(0, 100),
    data: {
      ...data,
      screen: options.screen,
      url: options.url,
      deepLink: options.deepLink
    },
    channels,
    priority: template.priority,
    template: template._id,
    deliveryStatus: {
      inApp: { sent: true, sentAt: new Date() }
    }
  });

  // 5. Gửi qua các kênh
  const deliveryPromises = [];

  if (channels.push) {
    deliveryPromises.push(sendPushNotification(userId, notification));
  }

  if (channels.email) {
    deliveryPromises.push(sendEmailNotification(userId, notification, template.emailTemplate));
  }

  if (channels.sms) {
    deliveryPromises.push(sendSMSNotification(userId, notification, template.smsTemplate));
  }

  await Promise.allSettled(deliveryPromises);

  return notification;
};

// Helper: Render template với variables
const renderTemplate = (template, data) => {
  return template.replace(/\{\{(\w+)\}\}/g, (match, key) => data[key] || match);
};
```

### Gửi Push Notification (FCM)

```javascript
const sendPushNotification = async (userId, notification) => {
  try {
    // 1. Lấy tất cả device tokens của user
    const deviceTokens = await DeviceToken.find({
      user: userId,
      isActive: true
    });

    if (!deviceTokens.length) {
      return { success: false, error: 'No active device tokens' };
    }

    // 2. Tạo FCM message
    const message = {
      notification: {
        title: notification.title,
        body: notification.body,
        imageUrl: notification.image
      },
      data: {
        type: notification.type,
        notificationId: notification._id.toString(),
        ...Object.fromEntries(
          Object.entries(notification.data || {})
            .filter(([k, v]) => v !== undefined)
            .map(([k, v]) => [k, String(v)])
        )
      },
      android: {
        priority: notification.priority === 'urgent' ? 'high' : 'normal',
        notification: {
          channelId: getChannelId(notification.type),
          clickAction: 'FLUTTER_NOTIFICATION_CLICK'
        }
      },
      apns: {
        payload: {
          aps: {
            badge: await getUnreadCount(userId),
            sound: notification.priority === 'urgent' ? 'urgent.wav' : 'default'
          }
        }
      }
    };

    // 3. Gửi đến từng device
    const results = await Promise.allSettled(
      deviceTokens.map(async (device) => {
        try {
          const response = await admin.messaging().send({
            ...message,
            token: device.token
          });

          // Cập nhật stats
          device.stats.totalPushSent += 1;
          device.stats.lastPushAt = new Date();
          device.stats.lastPushSuccess = true;
          await device.save();

          return { success: true, messageId: response };

        } catch (error) {
          // Token không hợp lệ
          if (error.code === 'messaging/invalid-registration-token' ||
              error.code === 'messaging/registration-token-not-registered') {
            device.isActive = false;
            device.invalidatedAt = new Date();
            device.invalidReason = error.code;
          }
          device.stats.totalPushFailed += 1;
          device.stats.lastPushAt = new Date();
          device.stats.lastPushSuccess = false;
          await device.save();

          return { success: false, error: error.message };
        }
      })
    );

    // 4. Cập nhật delivery status
    const successCount = results.filter(r => r.status === 'fulfilled' && r.value.success).length;
    notification.deliveryStatus.push = {
      sent: true,
      sentAt: new Date(),
      success: successCount > 0,
      error: successCount === 0 ? 'All devices failed' : null
    };
    await notification.save();

    return { success: successCount > 0, sentCount: successCount };

  } catch (error) {
    notification.deliveryStatus.push = {
      sent: false,
      error: error.message
    };
    await notification.save();
    throw error;
  }
};
```

### Lấy danh sách thông báo

```javascript
const getNotifications = async (userId, filters = {}) => {
  const query = { user: userId };

  if (filters.isRead !== undefined) {
    query.isRead = filters.isRead;
  }

  if (filters.type) {
    query.type = filters.type;
  }

  // Không lấy thông báo đã hết hạn
  query.$or = [
    { expiresAt: { $exists: false } },
    { expiresAt: null },
    { expiresAt: { $gt: new Date() } }
  ];

  const notifications = await Notification.find(query)
    .sort({ createdAt: -1 })
    .skip(filters.skip || 0)
    .limit(filters.limit || 20);

  const total = await Notification.countDocuments(query);
  const unreadCount = await Notification.countDocuments({
    user: userId,
    isRead: false,
    ...query.$or
  });

  return {
    notifications,
    unreadCount,
    pagination: {
      total,
      page: Math.floor((filters.skip || 0) / (filters.limit || 20)) + 1,
      limit: filters.limit || 20
    }
  };
};
```

### Đánh dấu đã đọc

```javascript
const markAsRead = async (notificationId, userId) => {
  return await Notification.findOneAndUpdate(
    { _id: notificationId, user: userId },
    {
      $set: {
        isRead: true,
        readAt: new Date()
      }
    },
    { new: true }
  );
};

const markAllAsRead = async (userId) => {
  return await Notification.updateMany(
    { user: userId, isRead: false },
    {
      $set: {
        isRead: true,
        readAt: new Date()
      }
    }
  );
};
```

### Tạo đánh giá

```javascript
const createReview = async (userId, bookingId, reviewData) => {
  // 1. Kiểm tra booking
  const booking = await Booking.findOne({
    _id: bookingId,
    user: userId,
    status: 'completed'
  }).populate('trip');

  if (!booking) {
    throw new Error('Không tìm thấy booking hoặc chưa hoàn thành chuyến');
  }

  // 2. Kiểm tra đã đánh giá chưa
  const existingReview = await Review.findOne({
    user: userId,
    booking: bookingId
  });

  if (existingReview) {
    throw new Error('Bạn đã đánh giá chuyến này rồi');
  }

  // 3. Tạo review
  const review = await Review.create({
    user: userId,
    booking: bookingId,
    trip: booking.trip._id,
    operator: booking.operator,
    rating: reviewData.rating,
    detailedRatings: reviewData.detailedRatings,
    title: reviewData.title,
    comment: reviewData.comment,
    images: reviewData.images,
    tags: reviewData.tags,
    tripInfo: {
      routeName: booking.trip.routeName,
      departureTime: booking.trip.departureTime,
      busType: booking.trip.bus?.type,
      seatNumbers: booking.seats.map(s => s.seatCode)
    },
    isVerifiedPurchase: true
  });

  // 4. Cập nhật rating của nhà xe
  await updateOperatorRating(booking.operator);

  // 5. Cập nhật booking
  booking.isReviewed = true;
  booking.reviewId = review._id;
  await booking.save();

  // 6. Thưởng điểm loyalty
  await awardLoyaltyPoints(userId, 'review', 10);

  return review;
};
```

### Cập nhật rating nhà xe

```javascript
const updateOperatorRating = async (operatorId) => {
  const stats = await Review.aggregate([
    {
      $match: {
        operator: operatorId,
        status: 'approved'
      }
    },
    {
      $group: {
        _id: null,
        averageRating: { $avg: '$rating' },
        totalReviews: { $sum: 1 },
        // Thống kê chi tiết
        avgPunctuality: { $avg: '$detailedRatings.punctuality' },
        avgComfort: { $avg: '$detailedRatings.comfort' },
        avgCleanliness: { $avg: '$detailedRatings.cleanliness' },
        avgService: { $avg: '$detailedRatings.service' },
        avgDriver: { $avg: '$detailedRatings.driver' },
        avgValue: { $avg: '$detailedRatings.value' },
        // Phân bố rating
        rating5: { $sum: { $cond: [{ $eq: ['$rating', 5] }, 1, 0] } },
        rating4: { $sum: { $cond: [{ $eq: ['$rating', 4] }, 1, 0] } },
        rating3: { $sum: { $cond: [{ $eq: ['$rating', 3] }, 1, 0] } },
        rating2: { $sum: { $cond: [{ $eq: ['$rating', 2] }, 1, 0] } },
        rating1: { $sum: { $cond: [{ $eq: ['$rating', 1] }, 1, 0] } }
      }
    }
  ]);

  if (stats.length > 0) {
    await BusOperator.findByIdAndUpdate(operatorId, {
      $set: {
        'rating.average': Math.round(stats[0].averageRating * 10) / 10,
        'rating.count': stats[0].totalReviews
      }
    });
  }
};
```

### Lấy đánh giá của nhà xe

```javascript
const getOperatorReviews = async (operatorId, filters = {}) => {
  const query = {
    operator: operatorId,
    status: 'approved',
    isPublic: true
  };

  if (filters.rating) {
    query.rating = filters.rating;
  }

  if (filters.hasImages) {
    query['images.0'] = { $exists: true };
  }

  const sortOptions = {
    newest: { createdAt: -1 },
    oldest: { createdAt: 1 },
    highest: { rating: -1, createdAt: -1 },
    lowest: { rating: 1, createdAt: -1 },
    helpful: { helpfulCount: -1, createdAt: -1 }
  };

  const reviews = await Review.find(query)
    .populate('user', 'firstName lastName avatar')
    .sort(sortOptions[filters.sort] || sortOptions.newest)
    .skip(filters.skip || 0)
    .limit(filters.limit || 10);

  const total = await Review.countDocuments(query);

  // Thống kê
  const stats = await Review.aggregate([
    { $match: query },
    {
      $group: {
        _id: null,
        avgRating: { $avg: '$rating' },
        total: { $sum: 1 },
        rating5: { $sum: { $cond: [{ $eq: ['$rating', 5] }, 1, 0] } },
        rating4: { $sum: { $cond: [{ $eq: ['$rating', 4] }, 1, 0] } },
        rating3: { $sum: { $cond: [{ $eq: ['$rating', 3] }, 1, 0] } },
        rating2: { $sum: { $cond: [{ $eq: ['$rating', 2] }, 1, 0] } },
        rating1: { $sum: { $cond: [{ $eq: ['$rating', 1] }, 1, 0] } }
      }
    }
  ]);

  return {
    reviews,
    stats: stats[0] || null,
    pagination: {
      total,
      page: Math.floor((filters.skip || 0) / (filters.limit || 10)) + 1,
      limit: filters.limit || 10
    }
  };
};
```

### Phản hồi đánh giá (Nhà xe)

```javascript
const replyToReview = async (reviewId, operatorUserId, content) => {
  const review = await Review.findById(reviewId);

  // Kiểm tra quyền (user phải là nhân viên của nhà xe)
  const employee = await Employee.findOne({
    user: operatorUserId,
    operator: review.operator,
    status: 'active'
  });

  if (!employee) {
    throw new Error('Bạn không có quyền phản hồi đánh giá này');
  }

  review.reply = {
    content,
    repliedAt: new Date(),
    repliedBy: operatorUserId
  };
  await review.save();

  // Gửi thông báo cho khách hàng
  await sendNotification(review.user, 'review_reply', {
    reviewId: review._id,
    operatorName: employee.operator.name,
    replyContent: content.substring(0, 100)
  });

  return review;
};
```

### Gửi yêu cầu đánh giá sau chuyến

```javascript
const sendReviewRequests = async () => {
  // Tìm các booking đã hoàn thành và chưa đánh giá
  // Sau 2 giờ kể từ khi chuyến đến
  const twoHoursAgo = new Date(Date.now() - 2 * 60 * 60 * 1000);

  const bookings = await Booking.find({
    status: 'completed',
    isReviewed: false,
    'trip.arrivalTime': { $lt: twoHoursAgo }
  })
    .populate('trip', 'routeName arrivalTime')
    .populate('user', 'firstName')
    .limit(100);

  for (const booking of bookings) {
    // Kiểm tra đã gửi yêu cầu chưa
    const existingNotification = await Notification.findOne({
      user: booking.user._id,
      type: 'review_request',
      'data.bookingId': booking._id
    });

    if (!existingNotification) {
      await sendNotification(booking.user._id, 'review_request', {
        userName: booking.user.firstName,
        bookingId: booking._id,
        bookingCode: booking.bookingCode,
        routeName: booking.trip.routeName,
        screen: 'CreateReview',
        deepLink: `busgo://review/${booking._id}`
      });
    }
  }
};
```

---

## 6. Virtual Fields

### Review Virtual

```javascript
// Số sao trung bình chi tiết
reviewSchema.virtual('detailedAverage').get(function() {
  const ratings = this.detailedRatings;
  if (!ratings) return null;

  const values = Object.values(ratings).filter(v => v != null);
  if (values.length === 0) return null;

  return values.reduce((a, b) => a + b, 0) / values.length;
});

// Có hình ảnh không
reviewSchema.virtual('hasImages').get(function() {
  return this.images && this.images.length > 0;
});

// Đã được phản hồi chưa
reviewSchema.virtual('hasReply').get(function() {
  return !!this.reply?.content;
});
```

### Notification Virtual

```javascript
// Thời gian hiển thị
notificationSchema.virtual('timeAgo').get(function() {
  const seconds = Math.floor((Date.now() - this.createdAt) / 1000);

  if (seconds < 60) return 'Vừa xong';
  if (seconds < 3600) return `${Math.floor(seconds / 60)} phút trước`;
  if (seconds < 86400) return `${Math.floor(seconds / 3600)} giờ trước`;
  if (seconds < 604800) return `${Math.floor(seconds / 86400)} ngày trước`;

  return this.createdAt.toLocaleDateString('vi-VN');
});
```
