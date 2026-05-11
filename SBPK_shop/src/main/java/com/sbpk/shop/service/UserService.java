package com.sbpk.shop.service;

import com.sbpk.shop.dto.UserLoginDTO;
import com.sbpk.shop.dto.UserRegisterDTO;
import com.sbpk.shop.entity.User;

public interface UserService {
    void register(UserRegisterDTO registerDTO);
    String login(UserLoginDTO loginDTO);
    User getByUsername(String username);
    User updateUserInfo(User user);
}