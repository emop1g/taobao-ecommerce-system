package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("eb_store_coupon")
public class StoreCoupon {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String title;
    private String couponType;
    private BigDecimal couponPrice;
    private BigDecimal useMinPrice;
    private Integer totalCount;
    private Integer remainCount;
    private Integer isLimit;
    private Integer limitCount;
    private String type;
    private Integer status;
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
