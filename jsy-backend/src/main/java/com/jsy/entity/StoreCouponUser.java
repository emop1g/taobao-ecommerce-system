package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("eb_store_coupon_user")
public class StoreCouponUser {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer uid;
    private Integer couponId;
    private BigDecimal couponPrice;
    private BigDecimal useMinPrice;
    private Integer status;
    private LocalDateTime useTime;
    private LocalDateTime createTime;
}
