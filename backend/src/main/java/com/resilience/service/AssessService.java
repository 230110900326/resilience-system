package com.resilience.service;

import com.resilience.common.PageResult;
import com.resilience.dto.SessionCreateDTO;
import com.resilience.dto.SessionDraftDTO;
import com.resilience.entity.AssessSession;
import com.resilience.entity.TrainingPlan;

/** 结构化梳理：五步草稿 / 提交 / 生成（状态机 FILLING → SUBMITTED → GENERATED） */
public interface AssessService {

    /** 创建或复用同一情境下的 FILLING 会话 */
    AssessSession create(Long userId, SessionCreateDTO dto);

    PageResult<AssessSession> mine(Long userId, long page, long size);

    /** 详情（仅本人可见） */
    AssessSession detail(Long userId, Long id);

    /** 保存草稿（仅 FILLING 状态可保存，每步自动覆盖） */
    AssessSession saveDraft(Long userId, Long id, SessionDraftDTO dto);

    /** 提交：FILLING → SUBMITTED（校验第 2/4 步必填内容） */
    AssessSession submit(Long userId, Long id);

    /** 生成推荐与训练计划：SUBMITTED → GENERATED（M4 占位推荐实现） */
    TrainingPlan generate(Long userId, Long id);
}
