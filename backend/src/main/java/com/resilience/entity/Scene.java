package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/** 场景（情境下的具体案例场景） */
@Data
@TableName("scene")
public class Scene {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scenarioId;

    private String title;

    private String description;

    private Integer sortOrder;

    /** 1 启用 0 停用 */
    private Integer enabled;
}
