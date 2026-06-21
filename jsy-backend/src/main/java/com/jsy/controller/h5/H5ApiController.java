package com.jsy.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.*;
import com.jsy.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/h5")
@RequiredArgsConstructor
public class H5ApiController {

    private final UserMapper userMapper;
    private final UserSignMapper signMapper;
    private final StoreCouponMapper couponMapper;
    private final StoreCouponUserMapper couponUserMapper;

    // ==================== 签到 ====================

    @PostMapping("/sign/{uid}")
    public Result<?> sign(@PathVariable Integer uid) {
        String today = LocalDate.now().toString();
        long count = signMapper.selectCount(
                new LambdaQueryWrapper<UserSign>().eq(UserSign::getUid, uid).eq(UserSign::getSignTime, today));
        if (count > 0) return Result.error("今日已签到");

        // 算连续天数
        long streak = 1;
        for (int i = 2; i <= 30; i++) {
            String d = LocalDate.now().minusDays(i).toString();
            if (signMapper.selectCount(new LambdaQueryWrapper<UserSign>().eq(UserSign::getUid, uid).eq(UserSign::getSignTime, d)) > 0)
                streak++;
            else break;
        }
        int points = (int) Math.min(5 + (streak - 1) * 3, 50);

        // 签
        UserSign sign = new UserSign();
        sign.setUid(uid);
        sign.setTitle("连续第" + streak + "天");
        sign.setNumber(points);
        sign.setSignTime(LocalDate.now());
        signMapper.insert(sign);

        // 加积分
        User user = userMapper.selectById(uid);
        if (user != null) {
            user.setIntegral((user.getIntegral() != null ? user.getIntegral() : BigDecimal.ZERO).add(new BigDecimal(points)));
            userMapper.updateById(user);
        }

        return Result.ok(Map.of("points", points, "streak", streak,
                "totalPoints", user != null ? user.getIntegral() : 0));
    }

    @GetMapping("/sign/history/{uid}")
    public Result<?> signHistory(@PathVariable Integer uid) {
        String thirtyAgo = LocalDate.now().minusDays(30).toString();
        String today = LocalDate.now().toString();
        List<UserSign> list = signMapper.selectList(
                new LambdaQueryWrapper<UserSign>().eq(UserSign::getUid, uid)
                        .ge(UserSign::getSignTime, thirtyAgo).orderByDesc(UserSign::getSignTime));

        int streak = 0;
        for (int i = 0; i < 30; i++) {
            String d = LocalDate.now().minusDays(i).toString();
            boolean found = list.stream().anyMatch(s -> s.getSignTime().toString().equals(d));
            if (found) streak++; else break;
        }
        boolean todaySigned = list.stream().anyMatch(s -> s.getSignTime().toString().equals(today));
        return Result.ok(Map.of("records", list, "streak", streak, "todaySigned", todaySigned));
    }

    // ==================== 积分中心 ====================

    @GetMapping("/points/{uid}")
    public Result<?> points(@PathVariable Integer uid) {
        User user = userMapper.selectById(uid);
        if (user == null) return Result.error("用户不存在");
        List<UserSign> records = signMapper.selectList(
                new LambdaQueryWrapper<UserSign>().eq(UserSign::getUid, uid)
                        .orderByDesc(UserSign::getCreateTime).last("LIMIT 50"));
        return Result.ok(Map.of(
                "totalPoints", user.getIntegral() != null ? user.getIntegral() : BigDecimal.ZERO,
                "records", records
        ));
    }

    // ==================== 优惠券 ====================

    @GetMapping("/coupon/available/{uid}")
    public Result<?> availableCoupons(@PathVariable Integer uid) {
        List<StoreCoupon> all = couponMapper.selectList(
                new LambdaQueryWrapper<StoreCoupon>().eq(StoreCoupon::getStatus, 1)
                        .gt(StoreCoupon::getRemainCount, 0).orderByDesc(StoreCoupon::getSort));
        return Result.ok(all);
    }

    @GetMapping("/coupon/my/{uid}")
    public Result<?> myCoupons(@PathVariable Integer uid) {
        List<StoreCouponUser> list = couponUserMapper.selectList(
                new LambdaQueryWrapper<StoreCouponUser>().eq(StoreCouponUser::getUid, uid)
                        .orderByDesc(StoreCouponUser::getId));
        return Result.ok(list);
    }

    @PostMapping("/coupon/receive")
    public Result<?> receiveCoupon(@RequestBody Map<String, Integer> body) {
        Integer uid = body.get("uid"), couponId = body.get("couponId");
        StoreCoupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() == 0 || coupon.getRemainCount() <= 0)
            return Result.error("已领完");

        long cnt = couponUserMapper.selectCount(
                new LambdaQueryWrapper<StoreCouponUser>().eq(StoreCouponUser::getUid, uid)
                        .eq(StoreCouponUser::getCouponId, couponId));
        if (cnt > 0) return Result.error("已领取");

        StoreCouponUser cu = new StoreCouponUser();
        cu.setUid(uid); cu.setCouponId(couponId);
        cu.setCouponPrice(coupon.getCouponPrice()); cu.setUseMinPrice(coupon.getUseMinPrice());
        cu.setStatus(0);
        couponUserMapper.insert(cu);

        coupon.setRemainCount(coupon.getRemainCount() - 1);
        couponMapper.updateById(coupon);
        return Result.ok("领取成功");
    }
}
