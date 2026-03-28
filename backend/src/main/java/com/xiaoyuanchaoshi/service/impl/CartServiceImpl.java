package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Cart;
import com.xiaoyuanchaoshi.mapper.CartMapper;
import com.xiaoyuanchaoshi.service.CartService;
import org.springframework.stereotype.Service;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {
}
