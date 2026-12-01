package com.resilience.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 场景新建/编辑（管理员） */
@Data
public class SceneDTO {
    @NotBlank(message = "场景标题不能为空")
    @Size(max = 100, message = "场景标题不能超过 100 字")
    private String title;

    @Size(max = 500, message = "描述不能超过 500 字")
    private String description;

    private Integer sortOrder;

    private Integer enabled;
}
