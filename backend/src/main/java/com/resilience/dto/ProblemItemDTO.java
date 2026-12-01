package com.resilience.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 问题表现选项新建/编辑（管理员） */
@Data
public class ProblemItemDTO {
    @NotBlank(message = "选项内容不能为空")
    @Size(max = 200, message = "选项内容不能超过 200 字")
    private String content;

    private Integer sortOrder;
}
