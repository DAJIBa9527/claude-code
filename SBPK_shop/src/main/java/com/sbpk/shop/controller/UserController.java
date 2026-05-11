package com.sbpk.shop.controller;

import com.sbpk.shop.common.result.Result;
import com.sbpk.shop.dto.UserLoginDTO;
import com.sbpk.shop.dto.UserRegisterDTO;
import com.sbpk.shop.entity.User;
import com.sbpk.shop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        String token = userService.login(loginDTO);
        return Result.success(token);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        return Result.success(user);
    }

    @PutMapping("/info")
    public Result<User> updateUserInfo(@AuthenticationPrincipal UserDetails userDetails,
                                     @Valid @RequestBody User user) {
        user.setUsername(userDetails.getUsername());
        User updatedUser = userService.updateUserInfo(user);
        return Result.success(updatedUser);
    }
}