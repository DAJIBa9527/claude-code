package com.sbpk.shop.service;

import com.sbpk.shop.dto.CartAddDTO;
import com.sbpk.shop.dto.CartUpdateDTO;
import com.sbpk.shop.entity.CartItem;

import java.util.List;

public interface CartService {
    void addToCart(CartAddDTO cartDTO);
    List<CartItem> getCartItems(Long userId);
    void updateCartItem(CartUpdateDTO updateDTO);
    void deleteCartItem(Long userId, Long cartItemId);
    void selectCartItem(Long userId, Long cartItemId, boolean selected);
    void selectAll(Long userId, boolean selected);
    int getCartCount(Long userId);
}