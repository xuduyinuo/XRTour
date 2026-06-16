package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.entity.Category;
import com.xrtour.mapper.CategoryMapper;
import com.xrtour.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
}
