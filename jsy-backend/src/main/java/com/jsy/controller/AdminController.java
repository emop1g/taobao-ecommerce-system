package com.jsy.controller;

import com.jsy.common.Result;
import com.jsy.entity.SystemAdmin;
import com.jsy.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        return adminService.login(body.get("account"), body.get("password"));
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit) {
        return adminService.list(page, limit);
    }

    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return adminService.getById(id);
    }

    @PostMapping
    public Result<?> save(@RequestBody SystemAdmin admin) {
        return adminService.save(admin);
    }

    @PutMapping
    public Result<?> update(@RequestBody SystemAdmin admin) {
        return adminService.update(admin);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        return adminService.delete(id);
    }

    @PutMapping("/toggle/{id}")
    public Result<?> toggle(@PathVariable Integer id) {
        return adminService.toggleStatus(id);
    }
}
