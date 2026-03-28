package com.xiaoyuanchaoshi.controller;

import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.Admin;
import com.xiaoyuanchaoshi.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public Result<Admin> login(@RequestBody Admin admin) {
        logger.info("管理员登录请求 - 用户名: {}", admin.getUsername());
        try {
            Admin loginAdmin = adminService.login(admin.getUsername(), admin.getPassword());
            if (loginAdmin != null) {
                logger.info("管理员登录成功 - 用户名: {}, 昵称: {}", loginAdmin.getUsername(), loginAdmin.getNickname());
                return Result.success("登录成功", loginAdmin);
            }
            logger.warn("管理员登录失败 - 用户名或密码错误: {}", admin.getUsername());
            return Result.error("用户名或密码错误");
        } catch (Exception e) {
            logger.error("管理员登录异常 - 用户名: {}, 错误: {}", admin.getUsername(), e.getMessage());
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<Admin> register(@RequestBody Admin admin) {
        logger.info("管理员注册请求 - 用户名: {}", admin.getUsername());
        try {
            Admin registeredAdmin = adminService.register(admin);
            logger.info("管理员注册成功 - 用户名: {}", registeredAdmin.getUsername());
            return Result.success("注册成功", registeredAdmin);
        } catch (Exception e) {
            logger.error("管理员注册失败 - 用户名: {}, 错误: {}", admin.getUsername(), e.getMessage());
            return Result.error("注册失败：" + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Admin> getById(@PathVariable Long id) {
        Admin admin = adminService.getById(id);
        if (admin != null) {
            return Result.success(admin);
        }
        return Result.error("管理员不存在");
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestParam String username, @RequestParam String newPassword) {
        logger.info("重置密码请求 - 用户名: {}", username);
        try {
            boolean success = adminService.resetPassword(username, newPassword);
            if (success) {
                return Result.success("密码重置成功", null);
            }
            return Result.error("用户不存在");
        } catch (Exception e) {
            logger.error("重置密码失败 - 用户名: {}, 错误: {}", username, e.getMessage());
            return Result.error("重置密码失败：" + e.getMessage());
        }
    }
}
