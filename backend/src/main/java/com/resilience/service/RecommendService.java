package com.resilience.service;

import com.resilience.entity.AssessSession;
import com.resilience.entity.TrainingPlan;

/**
 * 推荐服务（M4 知识图谱推理接入点）。
 * 雏形实现为 SimpleRuleRecommendService：按情境 + 目标因素与任务标签做匹配兜底；
 * 最终版将替换为「规则匹配 → 图谱召回 → 冲突消解 → 排序 → 三段式解释」，
 * 本接口签名保持不变，后续只替换实现。
 */
public interface RecommendService {

    /**
     * 依据已提交的梳理会话生成训练计划（含清单项与推荐依据 basis）。
     * // TODO(M3/M4): 知识图谱推理接入点 —— 召回、多跳推理与解释生成替换此处实现
     */
    TrainingPlan generate(AssessSession session);
}
