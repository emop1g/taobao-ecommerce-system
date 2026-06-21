package com.jsy.controller.admin;

import com.jsy.common.Result;
import com.jsy.mapper.ArticleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/content")
@RequiredArgsConstructor
public class ContentController {

    private final ArticleMapper articleMapper;

    @GetMapping("/list")
    public Result<?> list() {
        return Result.list(articleMapper.findAll(), articleMapper.findAll().size());
    }

    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.ok(articleMapper.findById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Map<String, Object> body) {
        articleMapper.insert(body);
        return Result.ok("添加成功");
    }

    @PutMapping
    public Result<?> update(@RequestBody Map<String, Object> body) {
        articleMapper.update(body);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        articleMapper.delete(id);
        return Result.ok("删除成功");
    }
}
