package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.entity.User;
import com.xrtour.mapper.UserMapper;
import com.xrtour.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
