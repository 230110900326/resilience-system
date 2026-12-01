package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/** 规则配置（M4 占位表：雏形只读展示，最终版驱动规则推理） */
@Data
@TableName("rule_config")
public class RuleConfig {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String name;

    /** 条件表达 JSON 字符串（占位） */
    private String conditionJson;

    private Integer priority;

    /** 1 启用 0 停用 */
    private Integer enabled;

    private String remark;
}
