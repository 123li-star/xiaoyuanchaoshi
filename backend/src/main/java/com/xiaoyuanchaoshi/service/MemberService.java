package com.xiaoyuanchaoshi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyuanchaoshi.entity.Member;

public interface MemberService extends IService<Member> {
    Member getByUserId(Long userId);
    void addPoints(Long userId, Integer points);
}
