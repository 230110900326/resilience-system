package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 知识条目（M3 迁移知识图谱前的知识承载）；状态机与训练任务同构 */
@Data
@TableName(value = "knowledge_item", autoResultMap = true)
public class KnowledgeItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String title;

    private String category;

    private String content;

    /** 适用情境 code 数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> scenarioCodes;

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
