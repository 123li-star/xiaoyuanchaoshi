package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Member;
import com.xiaoyuanchaoshi.mapper.MemberMapper;
import com.xiaoyuanchaoshi.service.MemberService;
import org.springframework.stereotype.Service;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Override
    public Member getByUserId(Long userId) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public void addPoints(Long userId, Integer points) {
        Member member = getByUserId(userId);
        if (member != null) {
            member.setPoints(member.getPoints() + points);
            updateById(member);
        }
    }
}
