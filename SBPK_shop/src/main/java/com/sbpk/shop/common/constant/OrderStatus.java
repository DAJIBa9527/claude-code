package com.sbpk.shop.common.constant;

public class OrderStatus {
    public static final int UNPAID = 0;
    public static final int PAID = 1;
    public static final int SHIPPED = 2;
    public static final int COMPLETED = 3;
    public static final int CANCELLED = 4;

    public static String desc(int status) {
        return switch (status) {
            case UNPAID -> "待付款";
            case PAID -> "已付款";
            case SHIPPED -> "已发货";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
            default -> "未知";
        };
    }
}
