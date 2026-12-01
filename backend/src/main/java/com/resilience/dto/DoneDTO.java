package com.resilience.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/** 清单项打卡（写训练记录） */
@Data
public class DoneDTO {
    /** 练习心得 */
    private String content;

    @Min(value = 1, message = "情绪自评取值 1-5")
    @Max(value = 5, message = "情绪自评取值 1-5")
    private Integer moodBefore;

    @Min(value = 1, message = "情绪自评取值 1-5")
    @Max(value = 5, message = "情绪自评取值 1-5")
    private Integer moodAfter;

    /** 用时（分钟） */
    private Integer durationMin;
}
