package com.xiaoyuanchaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyuanchaoshi.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
