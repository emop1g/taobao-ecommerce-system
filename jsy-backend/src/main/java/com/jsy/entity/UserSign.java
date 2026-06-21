package com.jsy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("eb_user_sign")
public class UserSign {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer uid;
    private String title;
    private Integer number;
    private Integer balance;
    private LocalDate signTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
