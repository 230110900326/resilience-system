package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resilience.entity.AssessSession;
import com.resilience.entity.TrainingTask;
import com.resilience.mapper.AssessSessionMapper;
import com.resilience.mapper.PlanItemMapper;
import com.resilience.mapper.SysUserMapper;
import com.resilience.mapper.TrainingPlanMapper;
import com.resilience.mapper.TrainingTaskMapper;
import com.resilience.service.StatsService;
import com.resilience.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计报表实现：只出汇总数据，不含任何个体记录（辅导员统计视图与个体隐私严格隔离）。
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("MM-dd");

    private final SysUserMapper sysUserMapper;
    private final AssessSessionMapper assessSessionMapper;
    private final TrainingPlanMapper trainingPlanMapper;
    private final TrainingTaskMapper trainingTaskMapper;
    private final PlanItemMapper planItemMapper;

    @Override
    public StatsVO summary() {
        StatsVO vo = new StatsVO();

        // 1. 总量看板
        vo.setUserCount(sysUserMapper.selectCount(null));
        vo.setSessionCount(assessSessionMapper.selectCount(null));
        vo.setPlanCount(trainingPlanMapper.selectCount(null));
        vo.setPublishedTaskCount(trainingTaskMapper.selectCount(new LambdaQueryWrapper<TrainingTask>()
                .eq(TrainingTask::getStatus, "PUBLISHED")));

        // 2. 各情境梳理量分布
        vo.setScenarioDist(assessSessionMapper.countByScenario());

        // 3. 近 7 天会话趋势（含今天）
        LocalDate today = LocalDate.now();
        LocalDateTime from = today.minusDays(6).atStartOfDay();
        List<AssessSession> recent = assessSessionMapper.selectList(new LambdaQueryWrapper<AssessSession>()
                .ge(AssessSession::getCreateTime, from));
        Map<String, Long> byDay = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            byDay.put(today.minusDays(i).format(DAY_FMT), 0L);
        }
        for (AssessSession s : recent) {
            if (s.getCreateTime() != null) {
                byDay.merge(s.getCreateTime().toLocalDate().format(DAY_FMT), 1L, Long::sum);
            }
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        byDay.forEach((day, cnt) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", day);
            m.put("cnt", cnt);
            trend.add(m);
        });
        vo.setWeekTrend(trend);

        // 4. 任务使用排行
        vo.setTaskRank(planItemMapper.rankTasks());
        return vo;
    }
}
