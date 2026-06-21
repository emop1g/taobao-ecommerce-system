package com.jsy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.SystemConfig;
import com.jsy.mapper.SystemConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SystemConfigService {

    private final SystemConfigMapper mapper;

    public Result<?> getAll() {
        List<SystemConfig> list = mapper.selectList(new LambdaQueryWrapper<>());
        Map<String, String> map = new LinkedHashMap<>();
        for (SystemConfig c : list) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        return Result.ok(map);
    }

    public Result<?> save(Map<String, String> configs) {
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            SystemConfig exist = mapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, entry.getKey()));
            if (exist != null) {
                exist.setConfigValue(entry.getValue());
                mapper.updateById(exist);
            } else {
                SystemConfig c = new SystemConfig();
                c.setConfigKey(entry.getKey());
                c.setConfigValue(entry.getValue());
                c.setDescription(entry.getKey());
                mapper.insert(c);
            }
        }
        return Result.ok("保存成功");
    }
}
