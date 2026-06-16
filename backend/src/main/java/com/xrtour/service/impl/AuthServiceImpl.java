package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.dto.LoginRequest;
import com.xrtour.dto.ProfileUpdateRequest;
import com.xrtour.dto.RegisterRequest;
import com.xrtour.entity.User;
import com.xrtour.enums.UserRole;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.UserMapper;
import com.xrtour.security.JwtTokenProvider;
import com.xrtour.security.SecurityUtils;
import com.xrtour.service.AuthService;
import com.xrtour.service.UploadService;
import com.xrtour.vo.LoginVO;
import com.xrtour.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UploadService uploadService;

    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider, UploadService uploadService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.uploadService = uploadService;
    }

    @Override
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BizException(403, "账号已被禁用");
        }
        return new LoginVO(tokenProvider.createToken(user), user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    @Override
    public UserVO register(RegisterRequest request) {
        Long count = userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() == null ? request.getUsername() : request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole(UserRole.USER.name());
        user.setStatus(1);
        userMapper.insert(user);
        return toVO(user);
    }

    @Override
    public UserVO current() {
        return toVO(SecurityUtils.currentUser());
    }

    @Override
    public LoginVO updateProfile(ProfileUpdateRequest request) {
        User current = SecurityUtils.currentUser();
        User existed = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .ne(User::getId, current.getId()));
        if (existed != null) {
            throw new BizException("用户名已存在");
        }
        User user = userMapper.selectById(current.getId());
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname() == null || request.getNickname().isBlank() ? request.getUsername() : request.getNickname());
        user.setAvatar(request.getAvatar());
        userMapper.updateById(user);
        uploadService.markPersistent(java.util.Collections.singletonList(request.getAvatar()));
        return new LoginVO(tokenProvider.createToken(user), user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
