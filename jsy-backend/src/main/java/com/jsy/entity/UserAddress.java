package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("eb_user_address")
public class UserAddress {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer uid;
    private String realName;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detail;
    private String postCode;
    private Integer isDefault;
    private Integer status;
    private LocalDateTime createTime;
}
