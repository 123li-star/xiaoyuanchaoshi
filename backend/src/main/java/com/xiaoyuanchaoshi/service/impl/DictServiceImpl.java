package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyuanchaoshi.entity.Dict;
import com.xiaoyuanchaoshi.mapper.DictMapper;
import com.xiaoyuanchaoshi.service.DictService;
import org.springframework.stereotype.Service;

@Service
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {
}
