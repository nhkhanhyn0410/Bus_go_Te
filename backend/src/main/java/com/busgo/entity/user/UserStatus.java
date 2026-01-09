package com.busgo.entity.user;

/**
 * User Status Enum
 * Status of user account
 */
public enum UserStatus {
    PENDING,        // Chờ xác thực
    ACTIVE,         // Đang hoạt động
    SUSPENDED,      // Tạm ngưng
    BANNED,         // Bị khóa vĩnh viễn
    DELETED         // Đã xóa (soft delete)
}
