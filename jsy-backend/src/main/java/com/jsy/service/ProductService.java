package com.jsy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jsy.common.Result;
import com.jsy.entity.StoreProduct;
import com.jsy.mapper.StoreProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final StoreProductMapper mapper;

    public Result<?> list(int page, int limit, String keyword, Integer cateId, Integer hot) {
        LambdaQueryWrapper<StoreProduct> w = new LambdaQueryWrapper<>();
        w.eq(StoreProduct::getIsShow, 1);
        if (StringUtils.hasText(keyword))
            w.like(StoreProduct::getStoreName, keyword).or().like(StoreProduct::getKeyword, keyword);
        if (cateId != null && cateId > 0) w.eq(StoreProduct::getCateId, cateId);
        if (hot != null && hot == 1) w.eq(StoreProduct::getIsHot, 1);
        w.orderByDesc(StoreProduct::getSort).orderByDesc(StoreProduct::getId);
        Page<StoreProduct> p = mapper.selectPage(new Page<>(page, limit), w);
        return Result.list(p.getRecords(), p.getTotal());
    }

    public Result<?> getById(Integer id) {
        return Result.ok(mapper.selectById(id));
    }

    public Result<?> save(StoreProduct p) {
        if (p.getImage() == null) p.setImage("");
        if (p.getUnitName() == null) p.setUnitName("件");
        if (p.getIsShow() == null) p.setIsShow(1);
        if (p.getStock() == null) p.setStock(0);
        if (p.getCateId() == null) p.setCateId(1);
        if (p.getPrice() == null) p.setPrice(java.math.BigDecimal.ZERO);
        if (p.getOtPrice() == null) p.setOtPrice(java.math.BigDecimal.ZERO);
        if (p.getPostage() == null) p.setPostage(java.math.BigDecimal.ZERO);
        mapper.insert(p);
        return Result.ok("添加成功");
    }

    public Result<?> update(StoreProduct p) {
        mapper.updateById(p);
        return Result.ok("更新成功");
    }

    public Result<?> delete(Integer id) {
        mapper.deleteById(id);
        return Result.ok("删除成功");
    }

    public Result<?> toggleStatus(Integer id) {
        StoreProduct p = mapper.selectById(id);
        if (p != null) {
            p.setIsShow(p.getIsShow() == 1 ? 0 : 1);
            mapper.updateById(p);
        }
        return Result.ok("状态已切换");
    }

    public Result<?> recommend() {
        // 推荐排序：热门优先 → 新品 → 销量 → 排序值
        LambdaQueryWrapper<StoreProduct> w = new LambdaQueryWrapper<>();
        w.eq(StoreProduct::getIsShow, 1)
         .orderByDesc(StoreProduct::getIsHot)
         .orderByDesc(StoreProduct::getIsNew)
         .orderByDesc(StoreProduct::getIsBest)
         .orderByDesc(StoreProduct::getSales)
         .orderByDesc(StoreProduct::getSort)
         .last("LIMIT 20");
        return Result.ok(mapper.selectList(w));
    }
}
