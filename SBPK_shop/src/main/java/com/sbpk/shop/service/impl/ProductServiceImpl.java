package com.sbpk.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sbpk.shop.common.result.PageResult;
import com.sbpk.shop.dto.ProductQueryDTO;
import com.sbpk.shop.entity.Product;
import com.sbpk.shop.mapper.ProductMapper;
import com.sbpk.shop.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public PageResult<Product> list(ProductQueryDTO queryDTO) {
        Page<Product> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());

        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);

        if (queryDTO.getCategoryId() != null) {
            queryWrapper.eq("category_id", queryDTO.getCategoryId());
        }

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                .like("name", queryDTO.getKeyword())
                .or()
                .like("description", queryDTO.getKeyword())
            );
        }

        queryWrapper.orderByDesc("sales").orderByDesc("create_time");

        page = page(page, queryWrapper);

        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public PageResult<Product> search(ProductQueryDTO queryDTO) {
        Page<Product> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());

        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                .like("name", queryDTO.getKeyword())
                .or()
                .like("description", queryDTO.getKeyword())
                .or()
                .like("detail", queryDTO.getKeyword())
            );
        }

        queryWrapper.orderByDesc("sales");

        page = page(page, queryWrapper);

        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<Product> getHotProducts(Integer limit) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("is_hot", 1)
                   .orderByDesc("sales")
                   .last("LIMIT " + limit);

        return list(queryWrapper);
    }

    @Override
    public List<Product> getNewProducts(Integer limit) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("is_new", 1)
                   .orderByDesc("create_time")
                   .last("LIMIT " + limit);

        return list(queryWrapper);
    }
}