package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 情境（5 类：ACAD/INTER/COMP/PLAN/CAREER） */
@Data
@TableName("scenario")
public class Scenario {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 情境编码，如 ACAD */
    private String code;

    private String name;

    private String description;

    private Integer sortOrder;

    /** 1 启用 0 停用 */
    private Integer enabled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
