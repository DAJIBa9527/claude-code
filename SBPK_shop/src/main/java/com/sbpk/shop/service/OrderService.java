package com.sbpk.shop.service;

import com.sbpk.shop.dto.OrderCreateDTO;
import com.sbpk.shop.entity.Order;

import java.util.List;

public interface OrderService {
    String createOrder(OrderCreateDTO orderDTO);
    List<Order> getUserOrders(Long userId);
    Order getOrderById(Long orderId, Long userId);
    void payOrder(Long orderId, Long userId);
    void cancelOrder(Long orderId, Long userId);
    void deleteOrder(Long orderId, Long userId);
    int getUnpaidOrderCount(Long userId);
}