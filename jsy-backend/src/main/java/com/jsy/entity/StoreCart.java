package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("eb_store_cart")
public class StoreCart {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer uid;
    private String type;
    private Integer productId;
    private String productAttrUnique;
    private Integer cartNum;
    private Integer isNew;
    private Integer isPay;
    @TableLogic
    private Integer isDel;
    private Integer combinationId;
    private Integer seckillId;
    private Integer bargainId;
    private LocalDateTime createTime;
}
