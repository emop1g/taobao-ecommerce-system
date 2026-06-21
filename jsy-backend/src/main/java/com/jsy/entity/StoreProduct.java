package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("eb_store_product")
public class StoreProduct {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String image;
    private String sliderImage;
    private String storeName;
    private String storeInfo;
    private String keyword;
    private Integer cateId;
    private BigDecimal price;
    private BigDecimal otPrice;
    private BigDecimal postage;
    private String unitName;
    private Integer sort;
    private Integer sales;
    private Integer stock;
    private Integer ficti;
    private Integer browse;
    private Integer isShow;
    private Integer isHot;
    private Integer isNew;
    private Integer isBenefit;
    private Integer isBest;
    private Integer isPostage;
    private Integer isGood;
    private Integer specType;
    private Integer giveIntegral;
    @TableLogic
    private Integer isDel;
    private BigDecimal cost;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
