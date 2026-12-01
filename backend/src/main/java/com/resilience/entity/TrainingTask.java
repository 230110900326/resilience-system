package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 训练任务（WHO 五技术分类 + 韧性五因素标签 + 来源分级）；状态机 DRAFT→PENDING→PUBLISHED/REJECTED */
@Data
@TableName(value = "training_task", autoResultMap = true)
public class TrainingTask {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String title;

    /** 接地/解套/按价值行动/善意/留空间 */
    private String category;

    /** 适用情境 code 数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> scenarioCodes;

    /** 适用韧性因素数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> factorCodes;

    /** 任务说明 */
    private String content;

    /** 来源，如 WHO《压力之下，做重要的事》 */
    private String sourceName;

    /** 可信等级 A/B/C */
    private String sourceLevel;

    /** DRAFT/PENDING/PUBLISHED/REJECTED */
    private String status;

    private Long reviewerId;

    private String reviewComment;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
