package com.jsy.controller.admin;

import com.jsy.common.Result;
import com.jsy.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    @GetMapping
    public Result<?> getAll() {
        return systemConfigService.getAll();
    }

    @PutMapping
    public Result<?> save(@RequestBody Map<String, String> configs) {
        return systemConfigService.save(configs);
    }
}
