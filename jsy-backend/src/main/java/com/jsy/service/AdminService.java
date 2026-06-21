package com.jsy.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jsy.common.Result;
import com.jsy.entity.SystemAdmin;
import com.jsy.mapper.SystemAdminMapper;
import com.jsy.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final SystemAdminMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public Result<?> login(String account, String password) {
        SystemAdmin admin = mapper.selectOne(
                new LambdaQueryWrapper<SystemAdmin>().eq(SystemAdmin::getAccount, account));
        if (admin == null || admin.getStatus() == 0) return Result.error("账号或密码错误");
        if (!passwordEncoder.matches(password, admin.getPwd())) return Result.error("账号或密码错误");

        // 更新登录信息
        admin.setLastLoginTime(LocalDateTime.now());
        admin.setLoginCount((admin.getLoginCount() == null ? 0 : admin.getLoginCount()) + 1);
        mapper.updateById(admin);

        String token = jwtUtil.generateToken(admin.getId(), admin.getAccount(),
                Map.of("realName", admin.getRealName() != null ? admin.getRealName() : ""));
        return Result.ok(Map.of("token", token, "realName", admin.getRealName(), "account", admin.getAccount()));
    }

    public Result<?> list(int page, int limit) {
        Page<SystemAdmin> p = mapper.selectPage(
                new Page<>(page, limit),
                new LambdaQueryWrapper<SystemAdmin>().orderByDesc(SystemAdmin::getId));
        return Result.list(p.getRecords(), p.getTotal());
    }

    public Result<?> getById(Integer id) {
        return Result.ok(mapper.selectById(id));
    }

    public Result<?> save(SystemAdmin admin) {
        admin.setPwd(passwordEncoder.encode(admin.getPwd()));
        mapper.insert(admin);
        return Result.ok("添加成功");
    }

    public Result<?> update(SystemAdmin admin) {
        if (admin.getPwd() != null && !admin.getPwd().isEmpty()) {
            admin.setPwd(passwordEncoder.encode(admin.getPwd()));
        }
        mapper.updateById(admin);
        return Result.ok("更新成功");
    }

    public Result<?> delete(Integer id) {
        mapper.deleteById(id);
        return Result.ok("删除成功");
    }

    public Result<?> toggleStatus(Integer id) {
        SystemAdmin a = mapper.selectById(id);
        if (a != null) {
            a.setStatus(a.getStatus() == 1 ? 0 : 1);
            mapper.updateById(a);
        }
        return Result.ok("状态已切换");
    }
}
