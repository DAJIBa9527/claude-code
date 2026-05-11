package com.sbpk.shop.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewVO {
    private Long id;
    private Long productId;
    private Long userId;
    private String username;
    private String userAvatar;
    private Integer rating;
    private String content;
    private String images;
    private LocalDateTime createTime;
}
