package com.sbpk.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sbpk.shop.common.constant.Constant;
import com.sbpk.shop.dto.OrderCreateDTO;
import com.sbpk.shop.entity.Order;
import com.sbpk.shop.entity.OrderItem;
import com.sbpk.shop.entity.Product;
import com.sbpk.shop.mapper.OrderItemMapper;
import com.sbpk.shop.mapper.OrderMapper;
import com.sbpk.shop.mapper.ProductMapper;
import com.sbpk.shop.service.OrderService;
import com.sbpk.shop.service.ProductService;
import com.sbpk.shop.utils.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final ProductService productService;
    private final OrderItemMapper orderItemMapper;

    @Override
    public String createOrder(OrderCreateDTO orderDTO) {
        // 创建订单号
        String orderNo = "SBPK" + System.currentTimeMillis();

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(orderDTO.getUserId());
        order.setTotalAmount(orderDTO.getTotalAmount());
        order.setStatus(Constant.ORDER_STATUS_PENDING);
        order.setReceiverName(orderDTO.getReceiverName());
        order.setReceiverPhone(orderDTO.getReceiverPhone());
        order.setReceiverAddress(orderDTO.getReceiverAddress());
        order.setRemark(orderDTO.getRemark());

        save(order);

        // 创建订单项
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderCreateDTO.OrderItemDTO item : orderDTO.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getProductName());
            orderItem.setProductImage(item.getProductImage());
            orderItem.setPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalPrice(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
            orderItems.add(orderItem);

            // 减少库存
            Product product = productService.getById(item.getProductId());
            if (product != null && product.getStock() >= item.getQuantity()) {
                product.setStock(product.getStock() - item.getQuantity());
                product.setSales(product.getSales() + item.getQuantity());
                productService.updateById(product);
            }
        }

        orderItemMapper.insertBatch(orderItems);

        return orderNo;
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("create_time");

        return list(queryWrapper);
    }

    @Override
    public Order getOrderById(Long orderId, Long userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", orderId)
                   .eq("user_id", userId);

        return getOne(queryWrapper);
    }

    @Override
    public void payOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order != null && order.getUserId().equals(userId)) {
            order.setStatus(Constant.ORDER_STATUS_PAID);
            order.setPayTime(LocalDateTime.now());
            updateById(order);
        }
    }

    @Override
    public void cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order != null && order.getUserId().equals(userId) &&
            order.getStatus() == Constant.ORDER_STATUS_PENDING) {
            order.setStatus(Constant.ORDER_STATUS_CANCELLED);
            order.setCloseTime(LocalDateTime.now());
            updateById(order);

            // 恢复库存
            QueryWrapper<OrderItem> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("order_id", orderId);

            List<OrderItem> orderItems = orderItemMapper.selectList(queryWrapper);
            for (OrderItem item : orderItems) {
                Product product = productService.getById(item.getProductId());
                if (product != null) {
                    product.setStock(product.getStock() + item.getQuantity());
                    productService.updateById(product);
                }
            }
        }
    }

    @Override
    public void deleteOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order != null && order.getUserId().equals(userId) &&
            order.getStatus() == Constant.ORDER_STATUS_COMPLETED) {
            removeById(orderId);
        }
    }

    @Override
    public int getUnpaidOrderCount(Long userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("status", Constant.ORDER_STATUS_PENDING);

        return (int) count(queryWrapper);
    }
}