package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/** 问题表现选项（按情境，梳理第 2 步多选） */
@Data
@TableName("problem_item")
public class ProblemItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scenarioId;

    private String content;

    private Integer sortOrder;
}
