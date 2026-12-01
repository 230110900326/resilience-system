package com.resilience.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/** 知识条目新建/编辑（内容管理员） */
@Data
public class KnowledgeSaveDTO {
    @NotBlank(message = "知识编码不能为空")
    @Size(max = 30, message = "知识编码不能超过 30 字符")
    private String code;

    @NotBlank(message = "知识标题不能为空")
    @Size(max = 100, message = "知识标题不能超过 100 字")
    private String title;

    @Size(max = 50, message = "分类不能超过 50 字")
    private String category;

    @NotBlank(message = "知识内容不能为空")
    private String content;

    /** 适用情境 code 数组 */
    private List<String> scenarioCodes;

    @Size(max = 200, message = "来源不能超过 200 字")
    private String sourceName;

    /** 可信等级 A/B/C */
    private String sourceLevel;
}
