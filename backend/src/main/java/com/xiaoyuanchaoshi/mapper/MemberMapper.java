package com.xiaoyuanchaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyuanchaoshi.entity.Member;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
