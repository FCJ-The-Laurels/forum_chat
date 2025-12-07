package com.example.ojt_prj.security;

/**
 * Định nghĩa các roles trong hệ thống
 * Hệ thống chỉ có 3 roles: ADMIN, COACH, CUSTOMER
 */
public class Roles {
    
    // ✅ 3 ROLES TRONG HỆ THỐNG
    public static final String ADMIN = "ROLE_ADMIN";
    public static final String COACH = "ROLE_COACH";
    public static final String CUSTOMER = "ROLE_CUSTOMER";
    
    // Role names không có prefix (để normalize từ Cognito groups)
    public static final String ADMIN_NAME = "admin";
    public static final String COACH_NAME = "coach";
    public static final String CUSTOMER_NAME = "customer";
    
    /**
     * Normalize role name từ Cognito group hoặc internal role
     * Chỉ chấp nhận: admin, coach, customer (case-insensitive)
     * 
     * @param role Role name từ token (có thể có prefix ROLE_ hoặc không)
     * @return Role name đã normalize với prefix ROLE_, hoặc null nếu không hợp lệ
     */
    public static String normalizeRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return null;
        }
        
        // Bỏ prefix ROLE_ nếu có, chuyển về lowercase
        String normalized = role.replaceFirst("^ROLE_", "").toLowerCase().trim();
        
        // Map thành role chuẩn
        switch (normalized) {
            case ADMIN_NAME:
                return ADMIN;
            case COACH_NAME:
                return COACH;
            case CUSTOMER_NAME:
                return CUSTOMER;
            default:
                return null; // Role không hợp lệ
        }
    }
    
    /**
     * Kiểm tra role có hợp lệ không
     */
    public static boolean isValidRole(String role) {
        return normalizeRole(role) != null;
    }
}

