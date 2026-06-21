package com.jsy.controller.h5;

import com.jsy.common.Result;
import com.jsy.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/h5/product")
@RequiredArgsConstructor
public class H5ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String keyword, @RequestParam(required = false) Integer cateId,
            @RequestParam(required = false) Integer hot) {
        return productService.list(page, limit, keyword, cateId, hot);
    }

    @GetMapping("/recommend")
    public Result<?> recommend() {
        return productService.recommend();
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Integer id) {
        return productService.getById(id);
    }
}
