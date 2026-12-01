package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

/** 清单项（计划 × 任务 × 天）；状态机 PENDING → DONE / SKIPPED */
@Data
@TableName("plan_item")
public class PlanItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    private Long taskId;

    /** 第几天 1-7 */
    private Integer dayNo;

    /** PENDING/DONE/SKIPPED */
    private String status;

    private LocalDateTime doneTime;
}
