package com.jsy.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.User;
import com.jsy.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper mapper;

    public Result<?> login(String phone, String password) {
        User user = mapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        // 用户不存在 -> 自动注册
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setPwd(DigestUtil.md5Hex("123456"));
            user.setNickname("用户" + phone.substring(phone.length() - 4));
            user.setUserType("h5");
            user.setStatus(1);
            mapper.insert(user);
            user = mapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        }
        if (user.getStatus() == 0) return Result.error("账号已被禁用");

        user.setLastTime(LocalDateTime.now());
        user.setLoginCount((user.getLoginCount() == null ? 0 : user.getLoginCount()) + 1);
        mapper.updateById(user);

        return Result.ok(Map.of(
            "uid", user.getUid(), "nickname", user.getNickname(),
            "phone", user.getPhone(), "nowMoney", user.getNowMoney(), "integral", user.getIntegral()
        ));
    }

    public Result<?> register(User user) {
        User exist = mapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, user.getPhone()));
        if (exist != null) return Result.error("该手机号已注册");
        user.setPwd(DigestUtil.md5Hex(user.getPwd()));
        user.setUserType("h5");
        user.setStatus(1);
        mapper.insert(user);
        return Result.ok("注册成功");
    }

    public Result<?> info(Integer uid) {
        return Result.ok(mapper.selectById(uid));
    }

    public Result<?> list(int page, int limit) {
        var p = mapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, limit),
                new LambdaQueryWrapper<User>().orderByDesc(User::getUid));
        return Result.list(p.getRecords(), p.getTotal());
    }
}
