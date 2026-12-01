package com.resilience.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 梳理五步草稿：各步字段均可选，按当前步覆盖保存 */
@Data
public class SessionDraftDTO {
    @NotNull(message = "step 不能为空")
    @Min(value = 1, message = "step 取值 1-5")
    @Max(value = 5, message = "step 取值 1-5")
    private Integer step;

    /** 第 2 步：问题与场景描述 */
    private String situationDesc;

    /** 第 2 步：选中的问题表现 id 数组 */
    private List<Long> problemIds;

    /** 第 3 步：想法与情绪 */
    private String thoughts;

    /** 第 3 步：情绪标签 */
    private List<String> emotionTags;

    /** 第 4 步：目标因素 */
    private List<String> goalFactors;
}
