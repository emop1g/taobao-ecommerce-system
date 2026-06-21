package com.jsy.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.entity.SystemAdmin;
import com.jsy.mapper.SystemAdminMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初始化数据 - 确保管理员密码正确
 */
@Component
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {

    private final SystemAdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        SystemAdmin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<SystemAdmin>().eq(SystemAdmin::getAccount, "admin"));
        if (admin != null) {
            String encoded = passwordEncoder.encode("admin123");
            admin.setPwd(encoded);
            adminMapper.updateById(admin);
            System.out.println(">>> 管理员密码已重置为: admin123");
        }
    }
}
