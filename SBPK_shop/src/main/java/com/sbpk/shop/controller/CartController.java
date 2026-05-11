package com.sbpk.shop.controller;

import com.sbpk.shop.common.result.Result;
import com.sbpk.shop.dto.CartAddDTO;
import com.sbpk.shop.dto.CartUpdateDTO;
import com.sbpk.shop.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CartController.class);

    private final CartService cartService;

    @PostMapping("/add")
    public Result<String> add(@RequestBody CartAddDTO cartDTO,
                            @AuthenticationPrincipal UserDetails userDetails) {
        cartDTO.setUserId(getUserId(userDetails));
        cartService.addToCart(cartDTO);
        return Result.success("已添加到购物车");
    }

    @GetMapping("/list")
    public Result<?> list(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return Result.success(cartService.getCartItems(userId));
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody CartUpdateDTO updateDTO,
                               @AuthenticationPrincipal UserDetails userDetails) {
        updateDTO.setUserId(getUserId(userDetails));
        cartService.updateCartItem(updateDTO);
        return Result.success("更新成功");
    }

    @DeleteMapping("/delete/{cartItemId}")
    public Result<String> delete(@PathVariable Long cartItemId,
                              @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        cartService.deleteCartItem(userId, cartItemId);
        return Result.success("删除成功");
    }

    @PutMapping("/select/{cartItemId}")
    public Result<String> select(@PathVariable Long cartItemId,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        cartService.selectCartItem(userId, cartItemId, true);
        return Result.success("已选中");
    }

    @PutMapping("/unselect/{cartItemId}")
    public Result<String> unselect(@PathVariable Long cartItemId,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        cartService.selectCartItem(userId, cartItemId, false);
        return Result.success("已取消选中");
    }

    @PutMapping("/select-all")
    public Result<String> selectAll(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        cartService.selectAll(userId, true);
        return Result.success("已全部选中");
    }

    @PutMapping("/unselect-all")
    public Result<String> unselectAll(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        cartService.selectAll(userId, false);
        return Result.success("已全部取消选中");
    }

    @GetMapping("/count")
    public Result<Integer> count(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        int count = cartService.getCartCount(userId);
        return Result.success(count);
    }

    private Long getUserId(UserDetails userDetails) {
        // 这里需要从JWT中获取用户ID，先模拟一个值
        return 1L;
    }
}