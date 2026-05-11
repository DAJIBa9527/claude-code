package com.sbpk.shop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sbpk.shop.common.result.PageResult;
import com.sbpk.shop.dto.ProductQueryDTO;
import com.sbpk.shop.entity.Product;

import java.util.List;

public interface ProductService extends IService<Product> {
    PageResult<Product> list(ProductQueryDTO queryDTO);
    PageResult<Product> search(ProductQueryDTO queryDTO);
    List<Product> getHotProducts(Integer limit);
    List<Product> getNewProducts(Integer limit);
}