package com.jsy.controller;

import com.jsy.common.Result;
import com.jsy.entity.StoreProduct;
import com.jsy.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String keyword, @RequestParam(required = false) Integer cateId) {
        return productService.list(page, limit, keyword, cateId, null);
    }

    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return productService.getById(id);
    }

    @PostMapping
    public Result<?> save(@RequestBody StoreProduct product) {
        return productService.save(product);
    }

    @PutMapping
    public Result<?> update(@RequestBody StoreProduct product) {
        return productService.update(product);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        return productService.delete(id);
    }

    @PutMapping("/toggle/{id}")
    public Result<?> toggle(@PathVariable Integer id) {
        return productService.toggleStatus(id);
    }
}
