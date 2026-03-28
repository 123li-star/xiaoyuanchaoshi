package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Order;
import com.xiaoyuanchaoshi.mapper.OrderMapper;
import com.xiaoyuanchaoshi.service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
}
