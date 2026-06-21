package com.jsy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.StoreCoupon;
import com.jsy.mapper.StoreCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final StoreCouponMapper couponMapper;

    @GetMapping("/list")
    public Result<?> list() {
        List<StoreCoupon> list = couponMapper.selectList(
                new LambdaQueryWrapper<StoreCoupon>().orderByDesc(StoreCoupon::getSort));
        return Result.list(list, list.size());
    }

    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.ok(couponMapper.selectById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody StoreCoupon coupon) {
        coupon.setRemainCount(coupon.getTotalCount());
        couponMapper.insert(coupon);
        return Result.ok("添加成功");
    }

    @PutMapping
    public Result<?> update(@RequestBody StoreCoupon coupon) {
        couponMapper.updateById(coupon);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        couponMapper.deleteById(id);
        return Result.ok("删除成功");
    }
}
