package com.resilience.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 计划整体反馈 */
@Data
public class FeedbackDTO {
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分取值 1-5")
    @Max(value = 5, message = "评分取值 1-5")
    private Integer rating;

    @Size(max = 1000, message = "评语不能超过 1000 字")
    private String comment;
}
