package com.resilience.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/** 训练任务新建/编辑（内容管理员） */
@Data
public class TaskSaveDTO {
    @NotBlank(message = "任务编码不能为空")
    @Size(max = 30, message = "任务编码不能超过 30 字符")
    private String code;

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 100, message = "任务标题不能超过 100 字")
    private String title;

    /** 接地/解套/按价值行动/善意/留空间 */
    @NotBlank(message = "任务分类不能为空")
    private String category;

    /** 适用情境 code 数组 */
    private List<String> scenarioCodes;

    /** 适用韧性因素数组 */
    private List<String> factorCodes;

    @NotBlank(message = "任务说明不能为空")
    private String content;

    @Size(max = 200, message = "来源不能超过 200 字")
    private String sourceName;

    /** 可信等级 A/B/C */
    private String sourceLevel;
}
