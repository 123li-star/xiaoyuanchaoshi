package com.xiaoyuanchaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyuanchaoshi.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
