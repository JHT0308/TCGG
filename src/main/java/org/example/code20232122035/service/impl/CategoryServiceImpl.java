package org.example.code20232122035.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.code20232122035.entity.Category;
import org.example.code20232122035.mapper.CategoryMapper;
import org.example.code20232122035.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
}