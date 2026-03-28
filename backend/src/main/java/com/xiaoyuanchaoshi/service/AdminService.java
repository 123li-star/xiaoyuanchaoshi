package com.xiaoyuanchaoshi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyuanchaoshi.entity.Admin;

public interface AdminService extends IService<Admin> {
    Admin login(String username, String password);
    Admin register(Admin admin);
    boolean resetPassword(String username, String newPassword);
}
