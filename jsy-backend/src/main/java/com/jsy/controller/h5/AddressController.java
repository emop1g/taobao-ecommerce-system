package com.jsy.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jsy.common.Result;
import com.jsy.entity.UserAddress;
import com.jsy.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/h5/address")
@RequiredArgsConstructor
public class AddressController {

    private final UserAddressMapper mapper;

    @GetMapping("/list/{uid}")
    public Result<?> list(@PathVariable Integer uid) {
        List<UserAddress> list = mapper.selectList(
                new LambdaQueryWrapper<UserAddress>().eq(UserAddress::getUid, uid).orderByDesc(UserAddress::getIsDefault));
        return Result.ok(list);
    }

    @PostMapping
    public Result<?> save(@RequestBody UserAddress addr) {
        if (addr.getIsDefault() != null && addr.getIsDefault() == 1) {
            mapper.clearDefault(addr.getUid());
        }
        mapper.insert(addr);
        return Result.ok(addr.getId());
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody UserAddress addr) {
        addr.setId(id);
        if (addr.getIsDefault() != null && addr.getIsDefault() == 1) {
            mapper.clearDefault(addr.getUid());
        }
        mapper.updateById(addr);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        mapper.deleteById(id);
        return Result.ok("删除成功");
    }

    @PutMapping("/default/{id}")
    public Result<?> setDefault(@PathVariable Integer id) {
        UserAddress addr = mapper.selectById(id);
        if (addr != null) {
            mapper.clearDefault(addr.getUid());
            addr.setIsDefault(1);
            mapper.updateById(addr);
        }
        return Result.ok("已设为默认");
    }
}
