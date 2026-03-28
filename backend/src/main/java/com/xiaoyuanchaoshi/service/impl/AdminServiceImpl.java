package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Admin;
import com.xiaoyuanchaoshi.mapper.AdminMapper;
import com.xiaoyuanchaoshi.service.AdminService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Admin login(String username, String password) {
        logger.info("管理员登录验证 - 用户名: {}", username);
        
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, username);
        Admin admin = getOne(wrapper);
        
        if (admin == null) {
            logger.warn("管理员不存在 - 用户名: {}", username);
            return null;
        }
        
        logger.info("找到管理员 - 用户名: {}, 昵称: {}, 状态: {}", admin.getUsername(), admin.getNickname(), admin.getStatus());
        
        if (admin.getStatus() != null && admin.getStatus() == 0) {
            logger.warn("管理员账号已禁用 - 用户名: {}", username);
            return null;
        }
        
        boolean passwordMatch = passwordEncoder.matches(password, admin.getPassword());
        logger.info("密码验证结果 - 用户名: {}, 匹配: {}", username, passwordMatch);
        
        if (passwordMatch) {
            logger.info("管理员登录成功 - 用户名: {}", username);
            return admin;
        }
        
        logger.warn("管理员密码错误 - 用户名: {}", username);
        return null;
    }

    @Override
    public Admin register(Admin admin) {
        logger.info("管理员注册 - 用户名: {}", admin.getUsername());
        
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, admin.getUsername());
        if (count(wrapper) > 0) {
            logger.warn("管理员用户名已存在 - 用户名: {}", admin.getUsername());
            throw new RuntimeException("用户名已存在");
        }
        
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        if (admin.getRole() == null) {
            admin.setRole("admin");
        }
        if (admin.getStatus() == null) {
            admin.setStatus(1);
        }
        
        save(admin);
        logger.info("管理员注册成功 - 用户名: {}", admin.getUsername());
        return admin;
    }

    @Override
    public boolean resetPassword(String username, String newPassword) {
        logger.info("重置管理员密码 - 用户名: {}", username);
        
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUsername, username);
        Admin admin = getOne(queryWrapper);
        
        if (admin == null) {
            logger.warn("管理员不存在 - 用户名: {}", username);
            return false;
        }
        
        LambdaUpdateWrapper<Admin> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Admin::getUsername, username)
                     .set(Admin::getPassword, passwordEncoder.encode(newPassword));
        
        boolean result = update(updateWrapper);
        if (result) {
            logger.info("管理员密码重置成功 - 用户名: {}", username);
        }
        return result;
    }
}
