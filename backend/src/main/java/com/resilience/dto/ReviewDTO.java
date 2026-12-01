package com.resilience.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 内容终审：PENDING → PUBLISHED（approve=true）/ REJECTED（approve=false） */
@Data
public class ReviewDTO {
    @NotNull(message = "approve 不能为空")
    private Boolean approve;

    /** 审核意见 */
    private String comment;
}
