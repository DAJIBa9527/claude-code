package com.sbpk.shop.utils;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private static final AtomicLong userIdGenerator = new AtomicLong(1000);
    private static final AtomicLong categoryIdGenerator = new AtomicLong(1000);
    private static final AtomicLong productIdGenerator = new AtomicLong(1000);
    private static final AtomicLong addressIdGenerator = new AtomicLong(1000);
    private static final AtomicLong reviewIdGenerator = new AtomicLong(1000);

    public static long generateUserId() {
        return userIdGenerator.incrementAndGet();
    }

    public static long generateCategoryId() {
        return categoryIdGenerator.incrementAndGet();
    }

    public static long generateProductId() {
        return productIdGenerator.incrementAndGet();
    }

    public static long generateAddressId() {
        return addressIdGenerator.incrementAndGet();
    }

    public static long generateReviewId() {
        return reviewIdGenerator.incrementAndGet();
    }
}