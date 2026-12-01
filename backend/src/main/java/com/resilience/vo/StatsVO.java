package com.resilience.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/** 统计总量看板：总量 + 各情境分布 + 近 7 天趋势 + 任务使用排行（仅汇总，不含个体数据） */
@Data
public class StatsVO {
    private long userCount;
    private long sessionCount;
    private long planCount;
    private long publishedTaskCount;

    /** 各情境梳理量分布：[{name, cnt}] */
    private List<Map<String, Object>> scenarioDist;

    /** 近 7 天会话趋势：[{date, cnt}] */
    private List<Map<String, Object>> weekTrend;

    /** 任务使用排行：[{title, category, cnt}] */
    private List<Map<String, Object>> taskRank;
}
