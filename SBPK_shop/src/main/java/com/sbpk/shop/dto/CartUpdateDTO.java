package com.sbpk.shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartUpdateDTO {
    @NotNull(message = "购物车项ID不能为空")
    private Long cartItemId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Min(value = 1, message = "数量最少为1")
    private Integer quantity;

    private Integer selected;
}
