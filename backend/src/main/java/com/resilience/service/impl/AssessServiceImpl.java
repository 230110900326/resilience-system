package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resilience.common.BusinessException;
import com.resilience.common.PageResult;
import com.resilience.dto.SessionCreateDTO;
import com.resilience.dto.SessionDraftDTO;
import com.resilience.entity.AssessSession;
import com.resilience.entity.Scenario;
import com.resilience.entity.TrainingPlan;
import com.resilience.mapper.AssessSessionMapper;
import com.resilience.mapper.ScenarioMapper;
import com.resilience.service.AssessService;
import com.resilience.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 结构化梳理：五步草稿 / 提交 / 生成。
 * 状态机：FILLING（填写中，可反复存草稿）→ SUBMITTED（已提交）→ GENERATED（已生成推荐/计划）
 */
@Service
@RequiredArgsConstructor
public class AssessServiceImpl implements AssessService {

    private final AssessSessionMapper assessSessionMapper;
    private final ScenarioMapper scenarioMapper;
    private final RecommendService recommendService;

    @Override
    public AssessSession create(Long userId, SessionCreateDTO dto) {
        Scenario scenario = scenarioMapper.selectById(dto.getScenarioId());
        if (scenario == null || !Integer.valueOf(1).equals(scenario.getEnabled())) {
            throw new BusinessException("情境不存在或已停用");
        }
        // 复用同一情境下未完成的 FILLING 会话，避免草稿碎片
        AssessSession existing = assessSessionMapper.selectOne(new LambdaQueryWrapper<AssessSession>()
                .eq(AssessSession::getUserId, userId)
                .eq(AssessSession::getScenarioId, dto.getScenarioId())
                .eq(AssessSession::getStatus, "FILLING")
                .orderByDesc(AssessSession::getId)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        AssessSession session = new AssessSession();
        session.setUserId(userId);
        session.setScenarioId(dto.getScenarioId());
        session.setStep(1);
        session.setStatus("FILLING");
        assessSessionMapper.insert(session);
        return session;
    }

    @Override
    public PageResult<AssessSession> mine(Long userId, long page, long size) {
        Page<AssessSession> result = assessSessionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<AssessSession>()
                        .eq(AssessSession::getUserId, userId)
                        .orderByDesc(AssessSession::getUpdateTime));
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public AssessSession detail(Long userId, Long id) {
        AssessSession session = requireOwned(userId, id);
        return session;
    }

    @Override
    public AssessSession saveDraft(Long userId, Long id, SessionDraftDTO dto) {
        AssessSession session = requireOwned(userId, id);
        if (!"FILLING".equals(session.getStatus())) {
            throw new BusinessException("会话已提交，不能再修改草稿");
        }
        // 每步自动覆盖保存草稿
        session.setStep(dto.getStep());
        if (dto.getSituationDesc() != null) session.setSituationDesc(dto.getSituationDesc());
        if (dto.getProblemIds() != null) session.setProblemIds(dto.getProblemIds());
        if (dto.getThoughts() != null) session.setThoughts(dto.getThoughts());
        if (dto.getEmotionTags() != null) session.setEmotionTags(dto.getEmotionTags());
        if (dto.getGoalFactors() != null) session.setGoalFactors(dto.getGoalFactors());
        assessSessionMapper.updateById(session);
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssessSession submit(Long userId, Long id) {
        AssessSession session = requireOwned(userId, id);
        if (!"FILLING".equals(session.getStatus())) {
            throw new BusinessException("会话不是填写中状态，无法重复提交");
        }
        // 提交前校验关键内容：第 2 步问题表现与描述、第 4 步目标因素
        if (!StringUtils.hasText(session.getSituationDesc())) {
            throw new BusinessException("请先完成第 2 步：描述问题与场景");
        }
        if (CollectionUtils.isEmpty(session.getProblemIds())) {
            throw new BusinessException("请先完成第 2 步：至少选择一个问题表现");
        }
        if (CollectionUtils.isEmpty(session.getGoalFactors())) {
            throw new BusinessException("请先完成第 4 步：至少选择一个训练目标因素");
        }
        session.setStep(5);
        session.setStatus("SUBMITTED");
        session.setSubmitTime(LocalDateTime.now());
        assessSessionMapper.updateById(session);
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TrainingPlan generate(Long userId, Long id) {
        AssessSession session = requireOwned(userId, id);
        if (!"SUBMITTED".equals(session.getStatus())) {
            throw new BusinessException("请先提交梳理会话，再生成推荐");
        }
        // M4 占位推荐：标签匹配兜底 + 7 天排期；接口签名与最终图谱推理版一致
        // TODO(M3/M4): 知识图谱推理接入点 —— 后续在此调用图谱召回与解释生成
        TrainingPlan plan = recommendService.generate(session);
        session.setStatus("GENERATED");
        assessSessionMapper.updateById(session);
        return plan;
    }

    /** 会话存在且仅本人可见（个体训练记录只有学生本人可见，含辅导员） */
    private AssessSession requireOwned(Long userId, Long id) {
        AssessSession session = assessSessionMapper.selectById(id);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException(404, "会话不存在");
        }
        return session;
    }
}
