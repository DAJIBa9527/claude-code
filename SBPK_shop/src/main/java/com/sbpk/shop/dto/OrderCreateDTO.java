package com.sbpk.shop.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderCreateDTO {
    private Long userId;

    @NotNull(message = "总金额不能为空")
    private BigDecimal totalAmount;

    @NotEmpty(message = "订单项不能为空")
    private List<OrderItemDTO> items;

    @NotNull(message = "收货人不能为空")
    private String receiverName;

    @NotNull(message = "收货电话不能为空")
    private String receiverPhone;

    @NotNull(message = "收货地址不能为空")
    private String receiverAddress;

    private String remark;

    @Data
    public static class OrderItemDTO {
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal price;
        private Integer quantity;
    }
}
