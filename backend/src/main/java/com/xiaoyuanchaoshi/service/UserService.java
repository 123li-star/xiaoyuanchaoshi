package com.xiaoyuanchaoshi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyuanchaoshi.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    User register(User user);
}
