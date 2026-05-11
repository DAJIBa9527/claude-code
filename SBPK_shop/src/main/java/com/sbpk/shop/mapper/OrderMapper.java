package com.sbpk.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sbpk.shop.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}