package com.jsy.controller.h5;

import com.jsy.common.Result;
import com.jsy.entity.User;
import com.jsy.mapper.UserMapper;
import com.jsy.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/h5/user")
@RequiredArgsConstructor
public class UserControllerExtension {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @PostMapping("/wxLogin")
    public Result<?> wxLogin(@RequestBody Map<String, Object> body) {
        String code = (String) body.get("code");
        String encryptedData = (String) body.get("encryptedData");
        String iv = (String) body.get("iv");

        if (code == null || code.isEmpty()) {
            return Result.error("缺少微信登录code");
        }

        // 模拟微信登录: 用code的一部分哈希值作为唯一标识
        String openId = "wx_" + Math.abs(code.hashCode());

        // 查找是否已存在该openId的用户
        User user = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getPhone, openId));

        if (user == null) {
            user = new User();
            user.setNickname("微信用户" + openId.substring(openId.length() - 4));
            user.setPhone(openId);
            user.setAvatar("");
            user.setNowMoney(java.math.BigDecimal.ZERO);
            user.setIntegral(java.math.BigDecimal.ZERO);
            user.setCreateTime(LocalDateTime.now());
            user.setStatus(1);
            userMapper.insert(user);
        } else {
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
        }

        String token = jwtUtil.generateToken(user.getUid(), user.getPhone(), Map.of());

        Map<String, Object> result = new HashMap<>();
        result.put("uid", user.getUid());
        result.put("token", token);
        result.put("userInfo", Map.of(
            "nickname", user.getNickname() != null ? user.getNickname() : "",
            "phone", user.getPhone() != null ? user.getPhone() : "",
            "avatar", user.getAvatar() != null ? user.getAvatar() : ""
        ));

        return Result.ok(result);
    }
}
