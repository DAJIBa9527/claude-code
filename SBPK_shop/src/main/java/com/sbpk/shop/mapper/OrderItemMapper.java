package com.sbpk.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sbpk.shop.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
    int insertBatch(List<OrderItem> list);
}