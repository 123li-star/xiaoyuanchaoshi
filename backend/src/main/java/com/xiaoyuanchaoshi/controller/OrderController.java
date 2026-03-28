package com.xiaoyuanchaoshi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.Order;
import com.xiaoyuanchaoshi.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<Page<Order>> list(@RequestParam(defaultValue = "1") Integer current,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      @RequestParam Long userId,
                                      @RequestParam(required = false) Integer status) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return Result.success(orderService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @PostMapping("/create")
    public Result<Order> create(@RequestBody Order order) {
        order.setStatus(0);
        orderService.save(order);
        return Result.success(order);
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Order order) {
        orderService.updateById(order);
        return Result.success();
    }

    @PutMapping("/settle/{id}")
    public Result<Order> settle(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        order.setStatus(3);
        order.setPayTime(LocalDateTime.now());
        order.setFinishTime(LocalDateTime.now());
        orderService.updateById(order);
        return Result.success(order);
    }

    @GetMapping("/admin/list")
    public Result<Page<Order>> adminList(@RequestParam(defaultValue = "1") Integer current,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           @RequestParam(required = false) Integer status) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return Result.success(orderService.page(page, wrapper));
    }
}
