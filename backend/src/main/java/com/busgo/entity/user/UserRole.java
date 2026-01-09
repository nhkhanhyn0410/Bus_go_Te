package com.busgo.entity.user;

/**
 * User Role Enum
 * Roles in the system
 */
public enum UserRole {
    CUSTOMER,       // Khách hàng đặt vé
    DRIVER,         // Tài xế
    TRIP_MANAGER,   // Quản lý chuyến (Operator staff)
    OPERATOR,       // Chủ nhà xe
    ADMIN,          // Admin hệ thống
    SUPER_ADMIN     // Super Admin
}
