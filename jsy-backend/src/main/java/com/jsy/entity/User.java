package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("eb_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer uid;
    private String account;
    private String pwd;
    private String realName;
    private String nickname;
    private String avatar;
    private String phone;
    private String birthday;
    private Integer sex;
    private BigDecimal nowMoney;
    private BigDecimal integral;
    private Integer experience;
    private Integer level;
    private String groupId;
    private String tagId;
    private String userType;
    private Integer status;
    private Integer isPromoter;
    private Integer spreadUid;
    private LocalDateTime spreadTime;
    private String addIp;
    private String lastIp;
    private LocalDateTime lastTime;
    private Integer loginCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
