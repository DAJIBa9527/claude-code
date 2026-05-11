package com.sbpk.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sbpk.shop.dto.CartAddDTO;
import com.sbpk.shop.dto.CartUpdateDTO;
import com.sbpk.shop.entity.CartItem;
import com.sbpk.shop.mapper.CartItemMapper;
import com.sbpk.shop.service.CartService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartService {

    @Override
    public void addToCart(CartAddDTO cartDTO) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", cartDTO.getUserId())
                   .eq("product_id", cartDTO.getProductId());

        CartItem existingItem = getOne(queryWrapper);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + cartDTO.getQuantity());
            updateById(existingItem);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(cartDTO.getUserId());
            cartItem.setProductId(cartDTO.getProductId());
            cartItem.setQuantity(cartDTO.getQuantity());
            cartItem.setSelected(1);
            save(cartItem);
        }
    }

    @Override
    public List<CartItem> getCartItems(Long userId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("create_time");

        return list(queryWrapper);
    }

    @Override
    public void updateCartItem(CartUpdateDTO updateDTO) {
        CartItem cartItem = getById(updateDTO.getCartItemId());
        if (cartItem != null && cartItem.getUserId().equals(updateDTO.getUserId())) {
            cartItem.setQuantity(updateDTO.getQuantity());
            updateById(cartItem);
        }
    }

    @Override
    public void deleteCartItem(Long userId, Long cartItemId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("id", cartItemId);

        remove(queryWrapper);
    }

    @Override
    public void selectCartItem(Long userId, Long cartItemId, boolean selected) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("id", cartItemId);

        CartItem cartItem = getOne(queryWrapper);
        if (cartItem != null) {
            cartItem.setSelected(selected ? 1 : 0);
            updateById(cartItem);
        }
    }

    @Override
    public void selectAll(Long userId, boolean selected) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        List<CartItem> cartItems = list(queryWrapper);
        cartItems.forEach(item -> item.setSelected(selected ? 1 : 0));
        updateBatchById(cartItems);
    }

    @Override
    public int getCartCount(Long userId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("selected", 1);

        return (int) count(queryWrapper);
    }
}