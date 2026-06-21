package com.jsy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.*;
import com.jsy.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/marketing")
@RequiredArgsConstructor
public class MarketingRestController {

    private final StoreCouponMapper couponMapper;
    private final StoreCouponUserMapper couponUserMapper;

    // ============ 秒杀 ============
    @GetMapping("/seckill/list")
    public Result<?> seckillList() {
        return Result.ok(couponMapper.selectList(
            new LambdaQueryWrapper<StoreCoupon>().eq(StoreCoupon::getCouponType, "seckill")));
    }

    @PostMapping("/seckill")
    public Result<?> seckillSave(@RequestBody Map<String, Object> body) {
        StoreCoupon s = new StoreCoupon();
        s.setTitle((String) body.get("title"));
        s.setCouponType("seckill");
        s.setCouponPrice(new java.math.BigDecimal(String.valueOf(body.getOrDefault("price", "0"))));
        s.setTotalCount((Integer) body.getOrDefault("stock", 100));
        s.setRemainCount((Integer) body.getOrDefault("stock", 100));
        s.setStatus((Integer) body.getOrDefault("status", 1));
        couponMapper.insert(s);
        return Result.ok("添加成功");
    }

    @DeleteMapping("/seckill/{id}")
    public Result<?> seckillDelete(@PathVariable Integer id) {
        couponMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    // ============ 拼团 ============
    @GetMapping("/combination/list")
    public Result<?> combinationList() {
        return Result.ok(couponMapper.selectList(
            new LambdaQueryWrapper<StoreCoupon>().eq(StoreCoupon::getCouponType, "combination")));
    }

    @PostMapping("/combination")
    public Result<?> combinationSave(@RequestBody Map<String, Object> body) {
        StoreCoupon c = new StoreCoupon();
        c.setTitle((String) body.get("title"));
        c.setCouponType("combination");
        c.setCouponPrice(new java.math.BigDecimal(String.valueOf(body.getOrDefault("price", "0"))));
        c.setTotalCount((Integer) body.getOrDefault("stock", 100));
        c.setRemainCount((Integer) body.getOrDefault("stock", 100));
        c.setStatus((Integer) body.getOrDefault("status", 1));
        couponMapper.insert(c);
        return Result.ok("添加成功");
    }

    @DeleteMapping("/combination/{id}")
    public Result<?> combinationDelete(@PathVariable Integer id) {
        couponMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    // ============ 砍价 ============
    @GetMapping("/bargain/list")
    public Result<?> bargainList() {
        return Result.ok(couponMapper.selectList(
            new LambdaQueryWrapper<StoreCoupon>().eq(StoreCoupon::getCouponType, "bargain")));
    }

    @PostMapping("/bargain")
    public Result<?> bargainSave(@RequestBody Map<String, Object> body) {
        StoreCoupon b = new StoreCoupon();
        b.setTitle((String) body.get("title"));
        b.setCouponType("bargain");
        b.setCouponPrice(new java.math.BigDecimal(String.valueOf(body.getOrDefault("price", "0"))));
        b.setTotalCount((Integer) body.getOrDefault("stock", 100));
        b.setRemainCount((Integer) body.getOrDefault("stock", 100));
        b.setStatus((Integer) body.getOrDefault("status", 1));
        couponMapper.insert(b);
        return Result.ok("添加成功");
    }

    @DeleteMapping("/bargain/{id}")
    public Result<?> bargainDelete(@PathVariable Integer id) {
        couponMapper.deleteById(id);
        return Result.ok("删除成功");
    }
}
