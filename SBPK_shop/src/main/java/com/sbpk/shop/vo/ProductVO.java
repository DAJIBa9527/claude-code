package com.sbpk.shop.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductVO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private Long categoryId;
    private String mainImage;
    private String subImages;
    private String detail;
    private Integer isHot;
    private Integer isNew;
    private String categoryName;
}
