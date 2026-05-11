package com.sbpk.shop.controller;

import com.sbpk.shop.common.result.Result;
import com.sbpk.shop.dto.OrderCreateDTO;
import com.sbpk.shop.entity.Order;
import com.sbpk.shop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<String> create(@RequestBody OrderCreateDTO orderDTO,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        orderDTO.setUserId(userId);
        String orderNo = orderService.createOrder(orderDTO);
        return Result.success("订单创建成功，订单号：" + orderNo);
    }

    @GetMapping("/list")
    public Result<List<Order>> list(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        List<Order> orders = orderService.getUserOrders(userId);
        return Result.success(orders);
    }

    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        Order order = orderService.getOrderById(id, userId);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        return Result.success(order);
    }

    @PutMapping("/pay/{id}")
    public Result<String> pay(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        orderService.payOrder(id, userId);
        return Result.success("支付成功");
    }

    @PutMapping("/cancel/{id}")
    public Result<String> cancel(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        orderService.cancelOrder(id, userId);
        return Result.success("订单已取消");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        orderService.deleteOrder(id, userId);
        return Result.success("订单已删除");
    }

    @GetMapping("/count")
    public Result<Integer> count(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        int count = orderService.getUnpaidOrderCount(userId);
        return Result.success(count);
    }

    private Long getUserId(UserDetails userDetails) {
        // 这里需要从JWT中获取用户ID，先模拟一个值
        return 1L;
    }
}