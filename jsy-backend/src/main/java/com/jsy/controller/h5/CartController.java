package com.jsy.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.StoreCart;
import com.jsy.entity.StoreProduct;
import com.jsy.mapper.StoreCartMapper;
import com.jsy.mapper.StoreProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/h5/cart")
@RequiredArgsConstructor
public class CartController {

    private final StoreCartMapper cartMapper;
    private final StoreProductMapper productMapper;

    @GetMapping("/list/{uid}")
    public Result<?> list(@PathVariable Integer uid) {
        List<StoreCart> carts = cartMapper.selectList(
                new LambdaQueryWrapper<StoreCart>().eq(StoreCart::getUid, uid)
                        .eq(StoreCart::getIsPay, 0));
        List<Map<String, Object>> result = new ArrayList<>();
        for (StoreCart cart : carts) {
            StoreProduct p = productMapper.selectById(cart.getProductId());
            if (p != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", cart.getId());
                item.put("productId", p.getId());
                item.put("storeName", p.getStoreName());
                item.put("image", p.getImage());
                item.put("price", p.getPrice());
                item.put("cartNum", cart.getCartNum());
                item.put("stock", p.getStock());
                result.add(item);
            }
        }
        return Result.ok(result);
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Map<String, Object> body) {
        StoreCart cart = new StoreCart();
        cart.setUid((Integer) body.get("uid"));
        cart.setProductId((Integer) body.get("productId"));
        cart.setCartNum(body.get("cartNum") != null ? (Integer) body.get("cartNum") : 1);
        cart.setProductAttrUnique(String.valueOf(body.get("productId")));
        cart.setType("product");
        cartMapper.insert(cart);
        return Result.ok("已加入购物车");
    }

    @PutMapping("/update/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        StoreCart cart = cartMapper.selectById(id);
        if (cart != null) {
            cart.setCartNum(body.get("cartNum"));
            cartMapper.updateById(cart);
        }
        return Result.ok();
    }

    @DeleteMapping("/remove/{id}")
    public Result<?> remove(@PathVariable Integer id) {
        cartMapper.deleteById(id);
        return Result.ok("已移除");
    }
}
