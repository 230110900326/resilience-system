package com.resilience.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 创建梳理会话：选情境 */
@Data
public class SessionCreateDTO {
    @NotNull(message = "请选择情境")
    private Long scenarioId;
}
