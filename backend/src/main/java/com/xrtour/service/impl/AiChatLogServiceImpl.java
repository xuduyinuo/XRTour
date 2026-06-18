package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.entity.AiChatLog;
import com.xrtour.mapper.AiChatLogMapper;
import com.xrtour.service.AiChatLogService;
import org.springframework.stereotype.Service;

@Service
public class AiChatLogServiceImpl extends ServiceImpl<AiChatLogMapper, AiChatLog> implements AiChatLogService {
}
