package com.xiaoyuanchaoshi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyuanchaoshi.common.Result;
import com.xiaoyuanchaoshi.entity.Cart;
import com.xiaoyuanchaoshi.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/list")
    public Result<List<Cart>> list(@RequestParam Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        return Result.success(cartService.list(wrapper));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Cart cart) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, cart.getUserId());
        wrapper.eq(Cart::getProductId, cart.getProductId());
        Cart existCart = cartService.getOne(wrapper);
        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + cart.getQuantity());
            cartService.updateById(existCart);
        } else {
            cartService.save(cart);
        }
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Cart cart) {
        cartService.updateById(cart);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.removeById(id);
        return Result.success();
    }
}
