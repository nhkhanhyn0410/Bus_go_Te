# 06 - Thanh toán, Ví & Voucher

## Tổng quan

```
┌─────────┐       ┌────────┐       ┌─────────────────────┐
│ Payment │       │ Wallet │──────▶│ WalletTransaction   │
└─────────┘       └────────┘       └─────────────────────┘

┌─────────┐       ┌──────────────┐
│ Voucher │──────▶│ VoucherUsage │
└─────────┘       └──────────────┘
```

---

## 1. Collection: Payment

### Mô tả
Giao dịch thanh toán cho booking.

### Schema

```javascript
const paymentSchema = new Schema({
  // === MÃ GIAO DỊCH ===
  transactionId: {
    type: String,
    required: true,
    unique: true
    // Format: PAY-XXXXXXXXXX (10 ký tự)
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

  // === PHƯƠNG THỨC THANH TOÁN ===
  method: {
    type: String,
    enum: ['vnpay', 'momo', 'zalopay', 'wallet', 'bank_transfer', 'cash'],
    required: true
  },

  // === SỐ TIỀN ===
  amount: {
    type: Number,
    required: true,
    min: 0
  },
  currency: {
    type: String,
    default: 'VND'
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: [
      'pending',          // Chờ xử lý
      'processing',       // Đang xử lý
      'success',          // Thành công
      'failed',           // Thất bại
      'cancelled',        // Đã hủy
      'expired',          // Hết hạn
      'refunded',         // Đã hoàn tiền
      'partial_refund'    // Hoàn tiền một phần
    ],
    default: 'pending'
  },

  // === THÔNG TIN CỔNG THANH TOÁN ===
  gateway: {
    name: String,                 // vnpay, momo, zalopay
    transactionId: String,        // Mã giao dịch từ cổng
    transactionNo: String,        // Số giao dịch
    bankCode: String,             // Mã ngân hàng
    bankTransNo: String,          // Số giao dịch ngân hàng
    cardType: String,             // ATM, CREDIT, QRCODE
    payDate: Date,
    responseCode: String,
    responseMessage: String,
    secureHash: String,
    rawResponse: Schema.Types.Mixed
  },

  // === THÔNG TIN VÍ (nếu thanh toán bằng ví) ===
  walletInfo: {
    walletId: Schema.Types.ObjectId,
    balanceBefore: Number,
    balanceAfter: Number
  },

  // === URL ===
  paymentUrl: String,             // URL redirect đến cổng
  returnUrl: String,              // URL callback sau thanh toán
  ipnUrl: String,                 // URL nhận IPN

  // === HOÀN TIỀN ===
  refund: {
    isRefunded: { type: Boolean, default: false },
    refundedAmount: { type: Number, default: 0 },
    refundedAt: Date,
    refundTransactionId: String,
    refundReason: String,
    refundStatus: {
      type: String,
      enum: ['pending', 'processing', 'success', 'failed']
    }
  },

  // === METADATA ===
  metadata: {
    ipAddress: String,
    userAgent: String,
    deviceType: String,
    orderInfo: String,            // Thông tin đơn hàng
    orderDescription: String
  },

  // === THỜI GIAN ===
  expiresAt: Date,                // Hạn thanh toán
  paidAt: Date,                   // Thời gian thanh toán thành công
  failedAt: Date,
  failedReason: String
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ transactionId: 1 }                          // unique
{ booking: 1 }
{ user: 1, createdAt: -1 }
{ method: 1, status: 1 }
{ status: 1, createdAt: -1 }
{ 'gateway.transactionId': 1 }
{ expiresAt: 1 }
{ paidAt: -1 }
```

### Enum Values

**method:**
| Value | Mô tả |
|-------|-------|
| `vnpay` | Cổng VNPay |
| `momo` | Ví MoMo |
| `zalopay` | ZaloPay |
| `wallet` | Ví BusGo |
| `bank_transfer` | Chuyển khoản |
| `cash` | Tiền mặt (tại quầy) |

**status:**
| Value | Mô tả |
|-------|-------|
| `pending` | Chờ thanh toán |
| `processing` | Đang xử lý |
| `success` | Thành công |
| `failed` | Thất bại |
| `cancelled` | Đã hủy |
| `expired` | Hết hạn |
| `refunded` | Đã hoàn tiền toàn bộ |
| `partial_refund` | Hoàn tiền một phần |

---

## 2. Collection: Wallet

### Mô tả
Ví điện tử của người dùng.

### Schema

```javascript
const walletSchema = new Schema({
  // === CHỦ SỞ HỮU ===
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true,
    unique: true
  },

  // === SỐ DƯ ===
  balance: {
    type: Number,
    default: 0,
    min: 0
  },

  // === SỐ DƯ TẠM GIỮ ===
  // (tiền đang chờ xử lý, chưa thể sử dụng)
  pendingBalance: {
    type: Number,
    default: 0,
    min: 0
  },

  // === TỔNG NẠP/CHI ===
  totalDeposit: {
    type: Number,
    default: 0
  },
  totalWithdraw: {
    type: Number,
    default: 0
  },
  totalSpent: {
    type: Number,
    default: 0
  },
  totalRefund: {
    type: Number,
    default: 0
  },

  // === TIỀN THƯỞNG/HOÀN TIỀN ===
  bonusBalance: {
    type: Number,
    default: 0,
    min: 0
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['active', 'suspended', 'locked'],
    default: 'active'
  },
  suspendedReason: String,
  suspendedAt: Date,

  // === BẢO MẬT ===
  pin: {
    type: String,
    select: false           // Không trả về mặc định
  },
  isPinSet: {
    type: Boolean,
    default: false
  },
  pinAttempts: {
    type: Number,
    default: 0
  },
  pinLockedUntil: Date,

  // === GIỚI HẠN ===
  limits: {
    dailyWithdraw: {
      type: Number,
      default: 50000000     // 50 triệu/ngày
    },
    dailyTransfer: {
      type: Number,
      default: 20000000     // 20 triệu/ngày
    },
    singleTransaction: {
      type: Number,
      default: 10000000     // 10 triệu/giao dịch
    }
  },

  // === THỐNG KÊ HÀNG NGÀY ===
  dailyStats: {
    date: Date,
    totalDeposit: { type: Number, default: 0 },
    totalWithdraw: { type: Number, default: 0 },
    totalSpent: { type: Number, default: 0 }
  },

  // === LIÊN KẾT NGÂN HÀNG ===
  linkedBanks: [{
    bankCode: String,
    bankName: String,
    accountNumber: String,
    accountHolder: String,
    isDefault: { type: Boolean, default: false },
    isVerified: { type: Boolean, default: false },
    verifiedAt: Date,
    addedAt: { type: Date, default: Date.now }
  }],

  // === METADATA ===
  lastTransactionAt: Date
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ user: 1 }                       // unique
{ status: 1 }
{ balance: -1 }
{ lastTransactionAt: -1 }
```

### Enum Values

**status:**
| Value | Mô tả |
|-------|-------|
| `active` | Hoạt động bình thường |
| `suspended` | Tạm ngưng (cần xác minh) |
| `locked` | Khóa (vi phạm) |

---

## 3. Collection: WalletTransaction

### Mô tả
Lịch sử giao dịch ví.

### Schema

```javascript
const walletTransactionSchema = new Schema({
  // === MÃ GIAO DỊCH ===
  transactionId: {
    type: String,
    required: true,
    unique: true
    // Format: WTX-XXXXXXXXXXXX (12 ký tự)
  },

  // === LIÊN KẾT ===
  wallet: {
    type: Schema.Types.ObjectId,
    ref: 'Wallet',
    required: true
  },
  user: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },

  // === LOẠI GIAO DỊCH ===
  type: {
    type: String,
    enum: [
      'deposit',            // Nạp tiền
      'withdraw',           // Rút tiền
      'payment',            // Thanh toán booking
      'refund',             // Hoàn tiền
      'transfer_in',        // Nhận chuyển khoản
      'transfer_out',       // Chuyển đi
      'bonus',              // Tiền thưởng
      'cashback',           // Hoàn tiền
      'commission',         // Hoa hồng
      'adjustment'          // Điều chỉnh (admin)
    ],
    required: true
  },

  // === SỐ TIỀN ===
  amount: {
    type: Number,
    required: true
  },
  balanceBefore: {
    type: Number,
    required: true
  },
  balanceAfter: {
    type: Number,
    required: true
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['pending', 'processing', 'success', 'failed', 'cancelled'],
    default: 'pending'
  },

  // === THÔNG TIN LIÊN QUAN ===
  reference: {
    type: {
      type: String,
      enum: ['booking', 'payment', 'topup', 'withdraw', 'transfer', 'promotion']
    },
    id: Schema.Types.ObjectId,
    code: String              // bookingCode, paymentId...
  },

  // === NẠP TIỀN ===
  deposit: {
    method: {
      type: String,
      enum: ['vnpay', 'momo', 'zalopay', 'bank_transfer']
    },
    gatewayTransactionId: String,
    bankCode: String,
    bankTransNo: String
  },

  // === RÚT TIỀN ===
  withdraw: {
    bankCode: String,
    bankName: String,
    accountNumber: String,
    accountHolder: String,
    processedAt: Date,
    processedBy: Schema.Types.ObjectId
  },

  // === CHUYỂN KHOẢN ===
  transfer: {
    fromWallet: Schema.Types.ObjectId,
    toWallet: Schema.Types.ObjectId,
    toUser: Schema.Types.ObjectId,
    toUserPhone: String,
    note: String
  },

  // === MÔ TẢ ===
  description: String,
  internalNote: String,       // Ghi chú nội bộ

  // === METADATA ===
  metadata: {
    ipAddress: String,
    userAgent: String,
    source: String            // web, app, api
  },

  // === NGƯỜI XỬ LÝ (nếu có) ===
  processedBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },
  processedAt: Date
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ transactionId: 1 }                    // unique
{ wallet: 1, createdAt: -1 }
{ user: 1, createdAt: -1 }
{ type: 1, status: 1 }
{ status: 1 }
{ 'reference.type': 1, 'reference.id': 1 }
{ createdAt: -1 }
```

### Enum Values

**type:**
| Value | Mô tả | Dấu |
|-------|-------|-----|
| `deposit` | Nạp tiền | + |
| `withdraw` | Rút tiền | - |
| `payment` | Thanh toán | - |
| `refund` | Hoàn tiền | + |
| `transfer_in` | Nhận chuyển khoản | + |
| `transfer_out` | Chuyển đi | - |
| `bonus` | Tiền thưởng | + |
| `cashback` | Hoàn tiền mua hàng | + |
| `commission` | Hoa hồng | + |
| `adjustment` | Điều chỉnh | +/- |

---

## 4. Collection: Voucher

### Mô tả
Mã giảm giá.

### Schema

```javascript
const voucherSchema = new Schema({
  // === MÃ VOUCHER ===
  code: {
    type: String,
    required: true,
    unique: true,
    uppercase: true,
    trim: true
  },

  // === THÔNG TIN CƠ BẢN ===
  name: {
    type: String,
    required: true
  },
  description: String,
  image: String,

  // === LOẠI GIẢM GIÁ ===
  discountType: {
    type: String,
    enum: ['percentage', 'fixed_amount'],
    required: true
  },
  discountValue: {
    type: Number,
    required: true,
    min: 0
  },
  maxDiscount: {              // Giảm tối đa (cho percentage)
    type: Number,
    default: null
  },
  minOrderValue: {            // Đơn tối thiểu
    type: Number,
    default: 0
  },

  // === PHẠM VI ÁP DỤNG ===
  scope: {
    type: {
      type: String,
      enum: ['all', 'operator', 'route', 'user'],
      default: 'all'
    },
    // Áp dụng cho operator cụ thể
    operators: [{
      type: Schema.Types.ObjectId,
      ref: 'BusOperator'
    }],
    // Áp dụng cho tuyến cụ thể
    routes: [{
      type: Schema.Types.ObjectId,
      ref: 'Route'
    }],
    // Áp dụng cho user cụ thể (voucher riêng)
    users: [{
      type: Schema.Types.ObjectId,
      ref: 'User'
    }],
    // Áp dụng cho loại xe
    busTypes: [{
      type: String,
      enum: ['seat', 'sleeper', 'limousine', 'vip']
    }],
    // Tỉnh/thành phố
    provinces: [String]
  },

  // === THỜI GIAN HIỆU LỰC ===
  startDate: {
    type: Date,
    required: true
  },
  endDate: {
    type: Date,
    required: true
  },

  // === GIỚI HẠN SỬ DỤNG ===
  usageLimit: {
    total: {                  // Tổng số lần dùng
      type: Number,
      default: null           // null = không giới hạn
    },
    perUser: {                // Số lần/user
      type: Number,
      default: 1
    }
  },
  usedCount: {
    type: Number,
    default: 0
  },

  // === ĐIỀU KIỆN ===
  conditions: {
    isFirstBooking: {         // Chỉ booking đầu tiên
      type: Boolean,
      default: false
    },
    membershipTiers: [{       // Chỉ cho hạng thành viên
      type: String,
      enum: ['bronze', 'silver', 'gold', 'platinum']
    }],
    paymentMethods: [{        // Chỉ cho phương thức
      type: String,
      enum: ['vnpay', 'momo', 'zalopay', 'wallet']
    }],
    minSeats: Number,         // Số ghế tối thiểu
    bookingDays: [{           // Chỉ áp dụng ngày trong tuần
      type: Number,           // 0 = CN, 1 = T2...
      min: 0,
      max: 6
    }],
    departureTimeRange: {     // Khung giờ khởi hành
      from: String,           // "06:00"
      to: String              // "12:00"
    }
  },

  // === NGƯỜI TẠO ===
  createdBy: {
    type: Schema.Types.ObjectId,
    ref: 'User'
  },

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['draft', 'active', 'paused', 'expired', 'depleted'],
    default: 'draft'
  },
  isPublic: {
    type: Boolean,
    default: true
  },

  // === THỐNG KÊ ===
  stats: {
    totalDiscountGiven: { type: Number, default: 0 },
    totalBookings: { type: Number, default: 0 }
  }
}, {
  timestamps: true
});
```

### Indexes

```javascript
{ code: 1 }                               // unique
{ status: 1, startDate: 1, endDate: 1 }
{ 'scope.type': 1 }
{ 'scope.operators': 1 }
{ 'scope.users': 1 }
{ startDate: 1, endDate: 1 }
{ createdAt: -1 }
{ isPublic: 1, status: 1 }

// Text search
{ code: 'text', name: 'text', description: 'text' }
```

### Enum Values

**discountType:**
| Value | Mô tả | Ví dụ |
|-------|-------|-------|
| `percentage` | Giảm theo % | Giảm 20% |
| `fixed_amount` | Giảm số tiền cố định | Giảm 50.000đ |

**status:**
| Value | Mô tả |
|-------|-------|
| `draft` | Nháp |
| `active` | Đang hoạt động |
| `paused` | Tạm dừng |
| `expired` | Hết hạn |
| `depleted` | Đã dùng hết |

---

## 5. Collection: VoucherUsage

### Mô tả
Lịch sử sử dụng voucher.

### Schema

```javascript
const voucherUsageSchema = new Schema({
  // === LIÊN KẾT ===
  voucher: {
    type: Schema.Types.ObjectId,
    ref: 'Voucher',
    required: true
  },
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

  // === THÔNG TIN VOUCHER TẠI THỜI ĐIỂM SỬ DỤNG ===
  voucherCode: String,
  voucherName: String,
  discountType: String,
  discountValue: Number,

  // === GIÁ TRỊ GIẢM ===
  orderValue: Number,         // Giá trị đơn hàng
  discountAmount: Number,     // Số tiền được giảm

  // === TRẠNG THÁI ===
  status: {
    type: String,
    enum: ['applied', 'used', 'cancelled', 'refunded'],
    default: 'applied'
  },

  // === METADATA ===
  appliedAt: {
    type: Date,
    default: Date.now
  },
  usedAt: Date,               // Khi booking confirmed
  cancelledAt: Date,
  refundedAt: Date
}, {
  timestamps: true
});

// Unique: mỗi voucher chỉ dùng 1 lần cho 1 booking
voucherUsageSchema.index({ voucher: 1, booking: 1 }, { unique: true });
```

### Indexes

```javascript
{ voucher: 1, createdAt: -1 }
{ user: 1, createdAt: -1 }
{ booking: 1 }
{ status: 1 }
{ voucher: 1, user: 1 }       // Kiểm tra số lần dùng của user
```

---

## 6. Queries thường dùng

### Tạo thanh toán VNPay

```javascript
const createVNPayPayment = async (bookingId, userId) => {
  const booking = await Booking.findById(bookingId);

  // 1. Tạo transaction
  const transactionId = generateTransactionId(); // PAY-XXXXXXXXXX

  // 2. Tạo payment record
  const payment = await Payment.create({
    transactionId,
    booking: bookingId,
    user: userId,
    method: 'vnpay',
    amount: booking.pricing.totalAmount,
    status: 'pending',
    expiresAt: new Date(Date.now() + 15 * 60 * 1000), // 15 phút
    metadata: {
      orderInfo: `Thanh toan ve xe - ${booking.bookingCode}`,
      orderDescription: `Booking ${booking.bookingCode}`
    }
  });

  // 3. Tạo URL thanh toán VNPay
  const vnpParams = {
    vnp_Version: '2.1.0',
    vnp_Command: 'pay',
    vnp_TmnCode: process.env.VNPAY_TMN_CODE,
    vnp_Amount: booking.pricing.totalAmount * 100, // VNPay tính theo đồng
    vnp_CreateDate: formatVNPayDate(new Date()),
    vnp_CurrCode: 'VND',
    vnp_IpAddr: payment.metadata.ipAddress,
    vnp_Locale: 'vn',
    vnp_OrderInfo: payment.metadata.orderInfo,
    vnp_OrderType: 'billpayment',
    vnp_ReturnUrl: process.env.VNPAY_RETURN_URL,
    vnp_TxnRef: transactionId,
    vnp_ExpireDate: formatVNPayDate(payment.expiresAt)
  };

  const paymentUrl = createVNPayUrl(vnpParams);

  // 4. Cập nhật payment URL
  payment.paymentUrl = paymentUrl;
  await payment.save();

  return { payment, paymentUrl };
};
```

### Xử lý callback VNPay

```javascript
const handleVNPayCallback = async (vnpParams) => {
  // 1. Verify secure hash
  const isValidHash = verifyVNPayHash(vnpParams);
  if (!isValidHash) {
    throw new Error('Invalid signature');
  }

  // 2. Tìm payment
  const payment = await Payment.findOne({
    transactionId: vnpParams.vnp_TxnRef
  });

  if (!payment) {
    throw new Error('Payment not found');
  }

  // 3. Kiểm tra response code
  const responseCode = vnpParams.vnp_ResponseCode;

  if (responseCode === '00') {
    // Thanh toán thành công
    payment.status = 'success';
    payment.paidAt = new Date();
    payment.gateway = {
      name: 'vnpay',
      transactionId: vnpParams.vnp_TransactionNo,
      bankCode: vnpParams.vnp_BankCode,
      bankTransNo: vnpParams.vnp_BankTranNo,
      cardType: vnpParams.vnp_CardType,
      payDate: parseVNPayDate(vnpParams.vnp_PayDate),
      responseCode,
      responseMessage: 'Giao dịch thành công',
      secureHash: vnpParams.vnp_SecureHash,
      rawResponse: vnpParams
    };
    await payment.save();

    // Xác nhận booking và phát hành vé
    await confirmBookingAndIssueTickets(payment.booking, {
      transactionId: payment.transactionId,
      amount: payment.amount
    });

  } else {
    // Thanh toán thất bại
    payment.status = 'failed';
    payment.failedAt = new Date();
    payment.failedReason = getVNPayErrorMessage(responseCode);
    payment.gateway = {
      name: 'vnpay',
      responseCode,
      responseMessage: getVNPayErrorMessage(responseCode),
      rawResponse: vnpParams
    };
    await payment.save();
  }

  return payment;
};
```

### Thanh toán bằng ví

```javascript
const payWithWallet = async (bookingId, userId, pin) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    // 1. Lấy thông tin
    const booking = await Booking.findById(bookingId);
    const wallet = await Wallet.findOne({ user: userId }).select('+pin');

    // 2. Kiểm tra PIN
    const isPinValid = await bcrypt.compare(pin, wallet.pin);
    if (!isPinValid) {
      wallet.pinAttempts += 1;
      if (wallet.pinAttempts >= 5) {
        wallet.pinLockedUntil = new Date(Date.now() + 30 * 60 * 1000);
      }
      await wallet.save({ session });
      throw new Error('PIN không chính xác');
    }

    // 3. Kiểm tra số dư
    if (wallet.balance < booking.pricing.totalAmount) {
      throw new Error('Số dư không đủ');
    }

    // 4. Trừ tiền ví
    const balanceBefore = wallet.balance;
    wallet.balance -= booking.pricing.totalAmount;
    wallet.totalSpent += booking.pricing.totalAmount;
    wallet.lastTransactionAt = new Date();
    wallet.pinAttempts = 0;
    await wallet.save({ session });

    // 5. Tạo payment record
    const transactionId = generateTransactionId();
    const payment = await Payment.create([{
      transactionId,
      booking: bookingId,
      user: userId,
      method: 'wallet',
      amount: booking.pricing.totalAmount,
      status: 'success',
      paidAt: new Date(),
      walletInfo: {
        walletId: wallet._id,
        balanceBefore,
        balanceAfter: wallet.balance
      }
    }], { session });

    // 6. Ghi lịch sử giao dịch ví
    await WalletTransaction.create([{
      transactionId: generateWalletTransactionId(),
      wallet: wallet._id,
      user: userId,
      type: 'payment',
      amount: -booking.pricing.totalAmount,
      balanceBefore,
      balanceAfter: wallet.balance,
      status: 'success',
      reference: {
        type: 'booking',
        id: bookingId,
        code: booking.bookingCode
      },
      description: `Thanh toán đặt vé ${booking.bookingCode}`
    }], { session });

    // 7. Xác nhận booking và phát hành vé
    await confirmBookingAndIssueTickets(bookingId, {
      transactionId,
      amount: booking.pricing.totalAmount
    });

    await session.commitTransaction();
    return payment[0];

  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};
```

### Nạp tiền ví

```javascript
const topUpWallet = async (userId, amount, paymentData) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    const wallet = await Wallet.findOne({ user: userId });
    const balanceBefore = wallet.balance;

    // 1. Cộng tiền vào ví
    wallet.balance += amount;
    wallet.totalDeposit += amount;
    wallet.lastTransactionAt = new Date();

    // Cập nhật daily stats
    const today = new Date().toDateString();
    if (wallet.dailyStats?.date?.toDateString() !== today) {
      wallet.dailyStats = { date: new Date(), totalDeposit: 0, totalWithdraw: 0, totalSpent: 0 };
    }
    wallet.dailyStats.totalDeposit += amount;

    await wallet.save({ session });

    // 2. Ghi lịch sử
    const transaction = await WalletTransaction.create([{
      transactionId: generateWalletTransactionId(),
      wallet: wallet._id,
      user: userId,
      type: 'deposit',
      amount: amount,
      balanceBefore,
      balanceAfter: wallet.balance,
      status: 'success',
      deposit: {
        method: paymentData.method,
        gatewayTransactionId: paymentData.gatewayTransactionId,
        bankCode: paymentData.bankCode,
        bankTransNo: paymentData.bankTransNo
      },
      description: `Nạp tiền qua ${paymentData.method.toUpperCase()}`
    }], { session });

    await session.commitTransaction();
    return { wallet, transaction: transaction[0] };

  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};
```

### Kiểm tra và áp dụng voucher

```javascript
const validateAndApplyVoucher = async (voucherCode, userId, bookingData) => {
  const voucher = await Voucher.findOne({
    code: voucherCode.toUpperCase(),
    status: 'active'
  });

  if (!voucher) {
    throw new Error('Mã giảm giá không tồn tại hoặc đã hết hạn');
  }

  const now = new Date();

  // 1. Kiểm tra thời gian
  if (now < voucher.startDate || now > voucher.endDate) {
    throw new Error('Mã giảm giá không trong thời gian hiệu lực');
  }

  // 2. Kiểm tra số lần sử dụng tổng
  if (voucher.usageLimit.total && voucher.usedCount >= voucher.usageLimit.total) {
    throw new Error('Mã giảm giá đã hết lượt sử dụng');
  }

  // 3. Kiểm tra số lần sử dụng của user
  if (voucher.usageLimit.perUser) {
    const userUsageCount = await VoucherUsage.countDocuments({
      voucher: voucher._id,
      user: userId,
      status: { $in: ['applied', 'used'] }
    });
    if (userUsageCount >= voucher.usageLimit.perUser) {
      throw new Error('Bạn đã sử dụng hết số lần cho mã này');
    }
  }

  // 4. Kiểm tra giá trị đơn tối thiểu
  if (voucher.minOrderValue && bookingData.subtotal < voucher.minOrderValue) {
    throw new Error(`Đơn hàng tối thiểu ${voucher.minOrderValue.toLocaleString()}đ để sử dụng mã này`);
  }

  // 5. Kiểm tra scope
  if (voucher.scope.type === 'operator' && voucher.scope.operators.length) {
    if (!voucher.scope.operators.includes(bookingData.operatorId)) {
      throw new Error('Mã giảm giá không áp dụng cho nhà xe này');
    }
  }

  if (voucher.scope.type === 'user' && voucher.scope.users.length) {
    if (!voucher.scope.users.includes(userId)) {
      throw new Error('Mã giảm giá không dành cho bạn');
    }
  }

  // 6. Kiểm tra điều kiện khác
  if (voucher.conditions.isFirstBooking) {
    const hasBooking = await Booking.exists({
      user: userId,
      status: { $in: ['confirmed', 'completed'] }
    });
    if (hasBooking) {
      throw new Error('Mã giảm giá chỉ dành cho đặt vé đầu tiên');
    }
  }

  // 7. Tính số tiền giảm
  let discountAmount;
  if (voucher.discountType === 'percentage') {
    discountAmount = bookingData.subtotal * (voucher.discountValue / 100);
    if (voucher.maxDiscount && discountAmount > voucher.maxDiscount) {
      discountAmount = voucher.maxDiscount;
    }
  } else {
    discountAmount = voucher.discountValue;
  }

  // Không giảm quá giá trị đơn hàng
  if (discountAmount > bookingData.subtotal) {
    discountAmount = bookingData.subtotal;
  }

  return {
    voucher,
    discountAmount,
    finalAmount: bookingData.subtotal - discountAmount
  };
};
```

### Hoàn tiền

```javascript
const processRefund = async (paymentId, refundAmount, reason, adminId) => {
  const session = await mongoose.startSession();
  session.startTransaction();

  try {
    const payment = await Payment.findById(paymentId).populate('booking');

    if (payment.status !== 'success') {
      throw new Error('Không thể hoàn tiền cho giao dịch này');
    }

    if (refundAmount > payment.amount - (payment.refund?.refundedAmount || 0)) {
      throw new Error('Số tiền hoàn vượt quá số tiền đã thanh toán');
    }

    // 1. Xử lý hoàn tiền theo phương thức
    let refundResult;
    if (payment.method === 'wallet') {
      // Hoàn vào ví
      refundResult = await refundToWallet(
        payment.user,
        refundAmount,
        payment.booking.bookingCode,
        session
      );
    } else {
      // Hoàn vào ví BusGo (các phương thức khác)
      refundResult = await refundToWallet(
        payment.user,
        refundAmount,
        payment.booking.bookingCode,
        session
      );
      // Hoặc gọi API hoàn tiền của cổng thanh toán
    }

    // 2. Cập nhật payment
    const totalRefunded = (payment.refund?.refundedAmount || 0) + refundAmount;
    payment.refund = {
      isRefunded: true,
      refundedAmount: totalRefunded,
      refundedAt: new Date(),
      refundTransactionId: refundResult.transactionId,
      refundReason: reason,
      refundStatus: 'success'
    };
    payment.status = totalRefunded >= payment.amount ? 'refunded' : 'partial_refund';
    await payment.save({ session });

    // 3. Ghi lịch sử booking
    await BookingHistory.create([{
      booking: payment.booking._id,
      action: 'refund_completed',
      performedBy: {
        user: adminId,
        role: 'admin'
      },
      metadata: {
        refundAmount,
        refundTransactionId: refundResult.transactionId,
        reason
      }
    }], { session });

    await session.commitTransaction();
    return payment;

  } catch (error) {
    await session.abortTransaction();
    throw error;
  } finally {
    session.endSession();
  }
};

// Helper function
const refundToWallet = async (userId, amount, bookingCode, session) => {
  const wallet = await Wallet.findOne({ user: userId });
  const balanceBefore = wallet.balance;

  wallet.balance += amount;
  wallet.totalRefund += amount;
  wallet.lastTransactionAt = new Date();
  await wallet.save({ session });

  const transactionId = generateWalletTransactionId();
  await WalletTransaction.create([{
    transactionId,
    wallet: wallet._id,
    user: userId,
    type: 'refund',
    amount,
    balanceBefore,
    balanceAfter: wallet.balance,
    status: 'success',
    reference: {
      type: 'booking',
      code: bookingCode
    },
    description: `Hoàn tiền đặt vé ${bookingCode}`
  }], { session });

  return { transactionId };
};
```

### Lấy lịch sử giao dịch ví

```javascript
const getWalletTransactions = async (userId, filters = {}) => {
  const wallet = await Wallet.findOne({ user: userId });

  const query = { wallet: wallet._id };

  if (filters.type) {
    query.type = filters.type;
  }

  if (filters.status) {
    query.status = filters.status;
  }

  if (filters.fromDate && filters.toDate) {
    query.createdAt = {
      $gte: new Date(filters.fromDate),
      $lte: new Date(filters.toDate)
    };
  }

  const transactions = await WalletTransaction.find(query)
    .sort({ createdAt: -1 })
    .skip(filters.skip || 0)
    .limit(filters.limit || 20);

  const total = await WalletTransaction.countDocuments(query);

  return {
    transactions,
    pagination: {
      total,
      page: Math.floor((filters.skip || 0) / (filters.limit || 20)) + 1,
      limit: filters.limit || 20,
      totalPages: Math.ceil(total / (filters.limit || 20))
    }
  };
};
```

### Kiểm tra voucher hết hạn

```javascript
const updateExpiredVouchers = async () => {
  const now = new Date();

  // Voucher hết hạn thời gian
  await Voucher.updateMany(
    {
      status: 'active',
      endDate: { $lt: now }
    },
    { $set: { status: 'expired' } }
  );

  // Voucher hết lượt sử dụng
  await Voucher.updateMany(
    {
      status: 'active',
      'usageLimit.total': { $ne: null },
      $expr: { $gte: ['$usedCount', '$usageLimit.total'] }
    },
    { $set: { status: 'depleted' } }
  );
};
```
