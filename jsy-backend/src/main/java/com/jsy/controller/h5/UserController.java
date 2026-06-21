package com.jsy.controller.h5;

import com.jsy.common.Result;
import com.jsy.entity.User;
import com.jsy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/h5/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        return userService.login(body.get("phone"), body.getOrDefault("password", "123456"));
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> body) {
        User user = new User();
        user.setPhone(body.get("phone"));
        user.setPwd(body.get("password"));
        user.setNickname(body.get("nickname"));
        return userService.register(user);
    }

    @GetMapping("/info/{uid}")
    public Result<?> info(@PathVariable Integer uid) {
        return userService.info(uid);
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit) {
        return userService.list(page, limit);
    }
}
