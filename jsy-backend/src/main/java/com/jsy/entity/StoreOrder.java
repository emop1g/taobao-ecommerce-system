package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("eb_store_order")
public class StoreOrder {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String orderId;
    private Integer uid;
    private String realName;
    private String userPhone;
    private String userAddress;
    private String cartId;
    private Integer totalNum;
    private BigDecimal totalPrice;
    private BigDecimal totalPostage;
    private Integer couponId;
    private BigDecimal couponPrice;
    private BigDecimal payPrice;
    private String payType;
    private LocalDateTime payTime;
    private Integer paid;
    private Integer status;
    private Integer refundStatus;
    private BigDecimal refundPrice;
    private String refundReason;
    private String deliveryId;
    private String deliveryName;
    private String deliveryType;
    private LocalDateTime deliveryTime;
    private String mark;
    private String remark;
    private Integer combinationId;
    private Integer seckillId;
    private Integer bargainId;
    @TableLogic
    private Integer isDel;
    private Integer isSystemDel;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
