package com.busgo.entity.user;

import com.busgo.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * User Entity
 * Represents all users in the system (customers, drivers, operators, admins)
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_phone", columnList = "phone"),
        @Index(name = "idx_role_status", columnList = "role, status"),
        @Index(name = "idx_google_id", columnList = "google_id"),
        @Index(name = "idx_facebook_id", columnList = "facebook_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    // === BASIC INFO ===

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "phone", nullable = false, unique = true, length = 20)
    private String phone;

    @Column(name = "password", nullable = false)
    private String password; // Hashed password (BCrypt)

    // === PROFILE ===

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(name = "avatar", length = 500)
    private String avatar; // URL to avatar image

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    // === ROLE & STATUS ===

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.PENDING;

    // === VERIFICATION ===

    @Column(name = "is_email_verified")
    @Builder.Default
    private Boolean isEmailVerified = false;

    @Column(name = "is_phone_verified")
    @Builder.Default
    private Boolean isPhoneVerified = false;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name = "phone_verified_at")
    private LocalDateTime phoneVerifiedAt;

    // === OAUTH ===

    @Column(name = "google_id", unique = true, length = 100)
    private String googleId;

    @Column(name = "facebook_id", unique = true, length = 100)
    private String facebookId;

    @Column(name = "apple_id", unique = true, length = 100)
    private String appleId;

    // === LOYALTY ===

    @Column(name = "loyalty_points")
    @Builder.Default
    private Integer loyaltyPoints = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "membership_tier", length = 20)
    @Builder.Default
    private MembershipTier membershipTier = MembershipTier.BRONZE;

    // === SECURITY ===

    @Column(name = "failed_login_attempts")
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    // === PASSWORD RESET ===

    @Column(name = "reset_token", length = 100)
    private String resetToken;

    @Column(name = "reset_token_expires_at")
    private LocalDateTime resetTokenExpiresAt;

    // === PREFERENCES ===

    @Column(name = "language", length = 5)
    @Builder.Default
    private String language = "vi"; // vi, en

    @Column(name = "timezone", length = 50)
    @Builder.Default
    private String timezone = "Asia/Ho_Chi_Minh";

    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "VND";

    // === NOTIFICATION SETTINGS ===

    @Column(name = "notification_push_enabled")
    @Builder.Default
    private Boolean notificationPushEnabled = true;

    @Column(name = "notification_email_enabled")
    @Builder.Default
    private Boolean notificationEmailEnabled = true;

    @Column(name = "notification_sms_enabled")
    @Builder.Default
    private Boolean notificationSmsEnabled = true;

    // === METADATA ===

    @Column(name = "referral_code", unique = true, length = 20)
    private String referralCode; // Mã giới thiệu của user này

    @Column(name = "referred_by", length = 20)
    private String referredBy; // Mã giới thiệu của người giới thiệu

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // Ghi chú nội bộ (chỉ admin thấy)

    // === SOFT DELETE ===

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // === HELPER METHODS ===

    @Transient
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return firstName != null ? firstName : (lastName != null ? lastName : "");
    }

    @Transient
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    @Transient
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    @Transient
    public boolean isDeleted() {
        return deletedAt != null || status == UserStatus.DELETED;
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (role == null) {
            role = UserRole.CUSTOMER;
        }
        if (status == null) {
            status = UserStatus.PENDING;
        }
        if (loyaltyPoints == null) {
            loyaltyPoints = 0;
        }
        if (membershipTier == null) {
            membershipTier = MembershipTier.BRONZE;
        }
    }
}
