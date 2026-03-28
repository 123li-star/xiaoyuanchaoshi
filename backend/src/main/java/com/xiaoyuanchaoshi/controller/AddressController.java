package com.xiaoyuanchaoshi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.Address;
import com.xiaoyuanchaoshi.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping("/list")
    public Result<List<Address>> list(@RequestParam Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.orderByDesc(Address::getIsDefault);
        return Result.success(addressService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result<Address> getById(@PathVariable Long id) {
        return Result.success(addressService.getById(id));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Address address) {
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        
        if (address.getIsDefault() == 1) {
            LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Address::getUserId, address.getUserId());
            List<Address> addresses = addressService.list(wrapper);
            addresses.forEach(addr -> addr.setIsDefault(0));
            addressService.updateBatchById(addresses);
        }
        
        addressService.save(address);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Address address) {
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        
        if (address.getIsDefault() == 1) {
            LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Address::getUserId, address.getUserId());
            wrapper.ne(Address::getId, address.getId());
            List<Address> addresses = addressService.list(wrapper);
            addresses.forEach(addr -> addr.setIsDefault(0));
            addressService.updateBatchById(addresses);
        }
        
        addressService.updateById(address);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.removeById(id);
        return Result.success();
    }

    @PutMapping("/setDefault/{id}")
    public Result<Void> setDefault(@PathVariable Long id, @RequestParam Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        List<Address> addresses = addressService.list(wrapper);
        addresses.forEach(addr -> addr.setIsDefault(0));
        addressService.updateBatchById(addresses);
        
        Address defaultAddress = addressService.getById(id);
        defaultAddress.setIsDefault(1);
        addressService.updateById(defaultAddress);
        return Result.success();
    }
}
