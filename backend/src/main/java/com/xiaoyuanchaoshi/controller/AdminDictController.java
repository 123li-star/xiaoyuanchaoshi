package com.xiaoyuanchaoshi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.Dict;
import com.xiaoyuanchaoshi.service.DictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/dict")
public class AdminDictController {

    @Autowired
    private DictService dictService;

    @GetMapping("/list")
    public Result<Page<Dict>> list(@RequestParam(defaultValue = "1") Integer current,
                                     @RequestParam(defaultValue = "10") Integer size) {
        Page<Dict> page = new Page<>(current, size);
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Dict::getSort);
        return Result.success(dictService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result<Dict> getById(@PathVariable Long id) {
        return Result.success(dictService.getById(id));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Dict dict) {
        dictService.save(dict);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Dict dict) {
        dictService.updateById(dict);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dictService.removeById(id);
        return Result.success();
    }
}
