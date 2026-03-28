package com.xiaoyuanchaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyuanchaoshi.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
