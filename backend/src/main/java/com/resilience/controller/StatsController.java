package com.resilience.controller;

import com.resilience.common.Result;
import com.resilience.service.StatsService;
import com.resilience.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计报表（COUNSELOR/SYS_ADMIN/PSY_TEACHER 可读，仅汇总，不出个体数据）。
 * 辅导员统计视图与本接口相同——天然只含汇总。
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('COUNSELOR','PSY_TEACHER','SYS_ADMIN')")
public class StatsController {

    private final StatsService statsService;

    /** 总量看板 + 各情境分布 + 近 7 天趋势 + 任务使用排行 */
    @GetMapping("/summary")
    public Result<StatsVO> summary() {
        return Result.ok(statsService.summary());
    }
}
