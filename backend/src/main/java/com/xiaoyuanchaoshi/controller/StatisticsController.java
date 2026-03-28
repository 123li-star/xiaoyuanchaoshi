package com.xiaoyuanchaoshi.controller;

import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.dto.SalesData;
import com.xiaoyuanchaoshi.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private SalesService salesService;

    @GetMapping("/sales")
    public Result<SalesData> getSalesStatistics() {
        return Result.success(salesService.getSalesStatistics());
    }
}
