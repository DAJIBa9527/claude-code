package com.sbpk.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sbpk.shop.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
}