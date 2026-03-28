package com.xiaoyuanchaoshi.controller;

import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.User;
import com.xiaoyuanchaoshi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody User user) {
        logger.info("用户登录请求 - 用户名: {}", user.getUsername());
        try {
            User loginUser = userService.login(user.getUsername(), user.getPassword());
            if (loginUser != null) {
                logger.info("用户登录成功 - 用户名: {}, 昵称: {}", loginUser.getUsername(), loginUser.getName());
                return Result.success("登录成功", loginUser);
            }
            logger.warn("用户登录失败 - 用户名或密码错误: {}", user.getUsername());
            return Result.error("用户名或密码错误");
        } catch (Exception e) {
            logger.error("用户登录异常 - 用户名: {}, 错误: {}", user.getUsername(), e.getMessage());
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        logger.info("用户注册请求 - 用户名: {}", user.getUsername());
        try {
            User registeredUser = userService.register(user);
            logger.info("用户注册成功 - 用户名: {}", registeredUser.getUsername());
            return Result.success("注册成功", registeredUser);
        } catch (Exception e) {
            logger.error("用户注册失败 - 用户名: {}, 错误: {}", user.getUsername(), e.getMessage());
            return Result.error("注册失败：" + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody User user) {
        try {
            userService.updateById(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error("更新失败：" + e.getMessage());
        }
    }
}
