package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 计划整体反馈（每计划一条） */
@Data
@TableName("plan_feedback")
public class PlanFeedback {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    /** 1-5 */
    private Integer rating;

    private String comment;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
