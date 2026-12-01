package com.resilience.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 情境新建/编辑（管理员） */
@Data
public class ScenarioDTO {
    @NotBlank(message = "情境编码不能为空")
    @Size(max = 20, message = "情境编码不能超过 20 字符")
    private String code;

    @NotBlank(message = "情境名称不能为空")
    @Size(max = 50, message = "情境名称不能超过 50 字")
    private String name;

    @Size(max = 500, message = "描述不能超过 500 字")
    private String description;

    private Integer sortOrder;

    private Integer enabled;
}
