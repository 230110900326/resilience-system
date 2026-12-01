package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 结构化梳理会话（五步，可存草稿）；状态机 FILLING → SUBMITTED → GENERATED */
@Data
@TableName(value = "assess_session", autoResultMap = true)
public class AssessSession {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long scenarioId;

    /** 当前进度 1-5 */
    private Integer step;

    /** FILLING/SUBMITTED/GENERATED */
    private String status;

    /** 第 2 步：问题与场景描述 */
    private String situationDesc;

    /** 第 2 步：选中的问题表现 id 数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> problemIds;

    /** 第 3 步：想法与情绪（自由文本） */
    private String thoughts;

    /** 第 3 步：情绪标签数组 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> emotionTags;

    /** 第 4 步：目标因素 ["目标专注","情绪控制","积极认知","家庭支持","人际协助"] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> goalFactors;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private LocalDateTime submitTime;
}
