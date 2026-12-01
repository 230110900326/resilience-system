package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resilience.entity.AssessSession;
import com.resilience.entity.PlanItem;
import com.resilience.entity.Scenario;
import com.resilience.entity.TrainingPlan;
import com.resilience.entity.TrainingTask;
import com.resilience.mapper.PlanItemMapper;
import com.resilience.mapper.ScenarioMapper;
import com.resilience.mapper.TrainingPlanMapper;
import com.resilience.mapper.TrainingTaskMapper;
import com.resilience.service.RecommendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * M4 占位推荐实现：SimpleRuleRecommendService。
 * 策略：读取 PUBLISHED 训练任务的 scenario_codes / factor_codes JSON 标签，
 * 与会话的情境 code、第 4 步目标因素做标签匹配打分，Top-3 任务 + 7 天排期；
 * 匹配不足时用「接地」类通用任务兜底，保证总能生成可执行计划。
 * <p>
 * TODO(M3/M4): 知识图谱推理接入点 —— 最终版实现为
 * 「规则匹配 → 图谱召回（Neo4j + Cypher 多跳）→ 冲突消解 → 排序 → 三段式解释
 * （命中规则 — 图谱路径 — 知识来源）」，本类整体替换，RecommendService 接口签名不变。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SimpleRuleRecommendService implements RecommendService {

    private static final int TOP_N = 3;
    private static final int PLAN_DAYS = 7;

    private final TrainingTaskMapper trainingTaskMapper;
    private final ScenarioMapper scenarioMapper;
    private final TrainingPlanMapper trainingPlanMapper;
    private final PlanItemMapper planItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TrainingPlan generate(AssessSession session) {
        Scenario scenario = scenarioMapper.selectById(session.getScenarioId());
        String scenarioCode = scenario != null ? scenario.getCode() : "";
        List<String> goalFactors = session.getGoalFactors() != null ? session.getGoalFactors() : List.of();

        // 候选任务：仅 PUBLISHED
        List<TrainingTask> published = trainingTaskMapper.selectList(new LambdaQueryWrapper<TrainingTask>()
                .eq(TrainingTask::getStatus, "PUBLISHED"));
        if (published.isEmpty()) {
            throw new IllegalStateException("没有已发布的训练任务，请先在后台发布任务");
        }

        // 简单规则打分：情境匹配 +2，每命中一个目标因素 +1，来源 A 级 +0.5（同分按 id 升序稳定排序）
        List<Scored> scored = published.stream()
                .map(t -> new Scored(t, score(t, scenarioCode, goalFactors)))
                .sorted(Comparator.comparingDouble((Scored s) -> s.score).reversed()
                        .thenComparing(s -> s.task.getId()))
                .toList();

        // Top-N 命中任务（得分 > 0），不足时用其余已发布任务兜底补齐
        List<TrainingTask> selected = scored.stream()
                .filter(s -> s.score > 0)
                .limit(TOP_N)
                .map(s -> s.task)
                .collect(Collectors.toCollection(ArrayList::new));
        List<String> matchedTitles = new ArrayList<>(selected.stream().map(TrainingTask::getTitle).toList());
        for (Scored s : scored) {
            if (selected.size() >= TOP_N) break;
            if (!selected.contains(s.task)) {
                selected.add(s.task);
            }
        }

        // 生成计划（每会话一份，session_id 唯一）
        TrainingPlan plan = new TrainingPlan();
        plan.setUserId(session.getUserId());
        plan.setSessionId(session.getId());
        plan.setTitle("情境训练计划：" + (scenario != null ? scenario.getName() : "综合练习"));
        plan.setStatus("ACTIVE");
        trainingPlanMapper.insert(plan);

        // Top-3 任务 × 7 天排期（每天 3 个清单项）
        for (TrainingTask task : selected) {
            for (int day = 1; day <= PLAN_DAYS; day++) {
                PlanItem item = new PlanItem();
                item.setPlanId(plan.getId());
                item.setTaskId(task.getId());
                item.setDayNo(day);
                item.setStatus("PENDING");
                planItemMapper.insert(item);
            }
        }

        // 匹配依据（推荐解释占位）
        plan.setBasis(buildBasis(scenarioCode, goalFactors, matchedTitles, selected.size() > matchedTitles.size()));
        log.info("为会话 {} 生成计划 {}：Top-{} 任务 × {} 天排期", session.getId(), plan.getId(), TOP_N, PLAN_DAYS);
        return plan;
    }

    /** 标签匹配打分 */
    private double score(TrainingTask task, String scenarioCode, List<String> goalFactors) {
        double s = 0;
        if (StringUtils.hasText(scenarioCode) && !CollectionUtils.isEmpty(task.getScenarioCodes())
                && task.getScenarioCodes().contains(scenarioCode)) {
            s += 2;
        }
        if (!CollectionUtils.isEmpty(goalFactors) && !CollectionUtils.isEmpty(task.getFactorCodes())) {
            s += goalFactors.stream().filter(task.getFactorCodes()::contains).count();
        }
        if ("A".equals(task.getSourceLevel())) {
            s += 0.5;
        }
        return s;
    }

    /** 匹配依据字符串：注明图谱推理开发中 */
    private String buildBasis(String scenarioCode, List<String> goalFactors,
                              List<String> matchedTitles, boolean usedFallback) {
        StringBuilder sb = new StringBuilder();
        sb.append("匹配依据：情境「").append(scenarioCode.isEmpty() ? "未标注" : scenarioCode).append("」");
        if (!CollectionUtils.isEmpty(goalFactors)) {
            sb.append("，目标因素【").append(String.join("、", goalFactors)).append("】");
        }
        sb.append("。命中的训练任务：").append(String.join("、", matchedTitles)).append("。");
        if (usedFallback) {
            sb.append("部分任务为通用兜底任务。");
        }
        sb.append("（知识图谱推理模块开发中，当前为基于标签匹配的规则兜底推荐；最终版将输出三段式解释：命中规则—图谱路径—知识来源。）");
        return sb.toString();
    }

    private record Scored(TrainingTask task, double score) {
    }
}
