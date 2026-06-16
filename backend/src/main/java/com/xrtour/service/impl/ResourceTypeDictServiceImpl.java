package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.entity.ResourceTypeDict;
import com.xrtour.mapper.ResourceTypeDictMapper;
import com.xrtour.service.ResourceTypeDictService;
import org.springframework.stereotype.Service;

@Service
public class ResourceTypeDictServiceImpl extends ServiceImpl<ResourceTypeDictMapper, ResourceTypeDict> implements ResourceTypeDictService {
}
