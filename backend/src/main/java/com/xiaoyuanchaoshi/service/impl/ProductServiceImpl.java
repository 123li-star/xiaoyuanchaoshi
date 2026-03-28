package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Product;
import com.xiaoyuanchaoshi.mapper.ProductMapper;
import com.xiaoyuanchaoshi.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {
}
