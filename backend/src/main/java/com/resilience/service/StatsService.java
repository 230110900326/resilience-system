package com.resilience.service;

import com.resilience.vo.StatsVO;

/** 统计报表：仅汇总数据，不含任何个体记录 */
public interface StatsService {

    /** 总量看板（用户/会话/计划/任务数） + 各情境分布 + 近 7 天趋势 + 任务使用排行 */
    StatsVO summary();
}
