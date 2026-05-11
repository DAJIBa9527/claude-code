package com.sbpk.shop.common.constant;

public class Constant {

    // JWT
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    // 用户角色
    public static final String ROLE_BUYER = "BUYER";
    public static final String ROLE_SELLER = "SELLER";
    public static final String ROLE_ADMIN = "ADMIN";

    // 订单状态
    public static final int ORDER_STATUS_PENDING = 0;  // 待付款
    public static final int ORDER_STATUS_PAID = 1;     // 已付款
    public static final int ORDER_STATUS_SHIPPED = 2;  // 已发货
    public static final int ORDER_STATUS_DELIVERED = 3;// 已完成
    public static final int ORDER_STATUS_COMPLETED = 3;// 已完成（与DELIVERED相同）
    public static final int ORDER_STATUS_CANCELLED = 4; // 已取消

    // 用户状态
    public static final int USER_STATUS_ACTIVE = 1;     // 启用
    public static final int USER_STATUS_INACTIVE = 0;  // 禁用
    public static final int USER_STATUS_BANNED = 2;    // 封禁

    // 商品状态
    public static final int PRODUCT_STATUS_ACTIVE = 1;  // 上架
    public static final int PRODUCT_STATUS_INACTIVE = 0; // 下架

    // 错误码
    public static final int SUCCESS_CODE = 200;
    public static final int ERROR_CODE = 500;
    public static final int UNAUTHORIZED_CODE = 401;
    public static final int FORBIDDEN_CODE = 403;
    public static final int NOT_FOUND_CODE = 404;
    public static final int VALIDATION_ERROR_CODE = 400;

    // 分页默认值
    public static final int DEFAULT_PAGE_SIZE = 12;
    public static final int DEFAULT_CURRENT_PAGE = 1;
}