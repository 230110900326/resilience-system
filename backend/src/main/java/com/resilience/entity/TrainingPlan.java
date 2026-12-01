package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 训练计划（一次梳理生成一份）；状态机 ACTIVE → COMPLETED → CLOSED */
@Data
@TableName("training_plan")
public class TrainingPlan {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long sessionId;

    private String title;

    /** ACTIVE/COMPLETED/CLOSED */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 推荐依据说明（匹配依据字符串，注明图谱推理开发中）。不入库，仅供接口返回。 */
    @TableField(exist = false)
    private String basis;
}
