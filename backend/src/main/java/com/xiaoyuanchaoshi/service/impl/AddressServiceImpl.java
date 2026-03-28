package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Address;
import com.xiaoyuanchaoshi.mapper.AddressMapper;
import com.xiaoyuanchaoshi.service.AddressService;
import org.springframework.stereotype.Service;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {
}
