package com.xrtour.service;

import com.xrtour.dto.LoginRequest;
import com.xrtour.dto.ProfileUpdateRequest;
import com.xrtour.dto.RegisterRequest;
import com.xrtour.vo.LoginVO;
import com.xrtour.vo.UserVO;

public interface AuthService {
    LoginVO login(LoginRequest request);

    UserVO register(RegisterRequest request);

    UserVO current();

    LoginVO updateProfile(ProfileUpdateRequest request);
}
