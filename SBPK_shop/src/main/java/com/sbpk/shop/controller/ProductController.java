package com.sbpk.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sbpk.shop.common.result.PageResult;
import com.sbpk.shop.common.result.Result;
import com.sbpk.shop.dto.ProductQueryDTO;
import com.sbpk.shop.entity.Product;
import com.sbpk.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    @GetMapping("/list")
    public Result<PageResult<Product>> list(@RequestParam(defaultValue = "1") Integer current,
                                          @RequestParam(defaultValue = "12") Integer size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Long categoryId) {
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setCurrent(current);
        queryDTO.setSize(size);
        queryDTO.setKeyword(keyword);
        queryDTO.setCategoryId(categoryId);

        PageResult<Product> result = productService.list(queryDTO);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/hot")
    public Result<List<Product>> getHotProducts(@RequestParam(defaultValue = "5") Integer limit) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("is_hot", 1)
                   .orderByDesc("sales")
                   .last("LIMIT " + limit);

        List<Product> products = productService.list(queryWrapper);
        return Result.success(products);
    }

    @GetMapping("/new")
    public Result<List<Product>> getNewProducts(@RequestParam(defaultValue = "5") Integer limit) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("is_new", 1)
                   .orderByDesc("create_time")
                   .last("LIMIT " + limit);

        List<Product> products = productService.list(queryWrapper);
        return Result.success(products);
    }

    @GetMapping("/search")
    public Result<PageResult<Product>> search(@RequestParam(defaultValue = "1") Integer current,
                                            @RequestParam(defaultValue = "12") Integer size,
                                            @RequestParam String keyword) {
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setCurrent(current);
        queryDTO.setSize(size);
        queryDTO.setKeyword(keyword);

        PageResult<Product> result = productService.search(queryDTO);
        return Result.success(result);
    }
}