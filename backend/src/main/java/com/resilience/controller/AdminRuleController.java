package com.resilience.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resilience.common.Result;
import com.resilience.entity.RuleConfig;
import com.resilience.mapper.RuleConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 规则配置只读列表（M4 占位页数据源）。
 * TODO(M3/M4): 知识图谱推理接入点 —— 最终版由 rule_config 驱动规则推理，并提供规则审定（写）能力。
 */
@RestController
@RequestMapping("/api/admin/rules")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('PSY_TEACHER','SYS_ADMIN')")
public class AdminRuleController {

    private final RuleConfigMapper ruleConfigMapper;

    /** 规则只读列表（按优先级倒序） */
    @GetMapping
    public Result<List<RuleConfig>> list() {
        return Result.ok(ruleConfigMapper.selectList(new LambdaQueryWrapper<RuleConfig>()
                .orderByDesc(RuleConfig::getPriority)));
    }
}
