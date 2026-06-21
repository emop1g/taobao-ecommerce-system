package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("eb_system_admin")
public class SystemAdmin {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String account;
    private String pwd;
    private String realName;
    private String phone;
    private String roles;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private String lastLoginIp;
    private Integer loginCount;
    private Integer isSms;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
