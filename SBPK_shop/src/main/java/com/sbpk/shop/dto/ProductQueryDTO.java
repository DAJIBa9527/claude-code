package com.sbpk.shop.dto;

import lombok.Data;

@Data
public class ProductQueryDTO {
    private Long categoryId;
    private String keyword;
    private Integer current = 1;
    private Integer size = 12;
    private String sort = "create_time";
    private String order = "desc";
}
