package com.xiaoyuanchaoshi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.StockRecord;
import com.xiaoyuanchaoshi.service.StockRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/stock")
public class AdminStockController {

    @Autowired
    private StockRecordService stockRecordService;

    @GetMapping("/list")
    public Result<Page<StockRecord>> list(@RequestParam(defaultValue = "1") Integer current,
                                           @RequestParam(defaultValue = "10") Integer size) {
        Page<StockRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<StockRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StockRecord::getCreateTime);
        return Result.success(stockRecordService.page(page, wrapper));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody StockRecord stockRecord) {
        stockRecordService.save(stockRecord);
        return Result.success();
    }
}
