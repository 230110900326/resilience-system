package com.resilience.controller;

import com.resilience.common.PageResult;
import com.resilience.common.Result;
import com.resilience.dto.SessionCreateDTO;
import com.resilience.dto.SessionDraftDTO;
import com.resilience.entity.AssessSession;
import com.resilience.entity.TrainingPlan;
import com.resilience.security.CurrentUser;
import com.resilience.service.AssessService;
import com.resilience.service.PlanService;
import com.resilience.vo.PlanDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 结构化梳理（登录用户）：五步草稿 / 提交 / 生成 */
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final AssessService assessService;
    private final PlanService planService;

    /** 创建/复用 FILLING 会话 {scenarioId} */
    @PostMapping
    public Result<AssessSession> create(@RequestBody @Valid SessionCreateDTO dto) {
        return Result.ok(assessService.create(CurrentUser.id(), dto));
    }

    /** 我的会话列表 */
    @GetMapping("/mine")
    public Result<PageResult<AssessSession>> mine(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.ok(assessService.mine(CurrentUser.id(), page, size));
    }

    /** 会话详情（仅本人） */
    @GetMapping("/{id}")
    public Result<AssessSession> detail(@PathVariable Long id) {
        return Result.ok(assessService.detail(CurrentUser.id(), id));
    }

    /** 存草稿：{step, situationDesc?, problemIds?, thoughts?, emotionTags?, goalFactors?} */
    @PutMapping("/{id}/draft")
    public Result<AssessSession> draft(@PathVariable Long id, @RequestBody @Valid SessionDraftDTO dto) {
        return Result.ok(assessService.saveDraft(CurrentUser.id(), id, dto));
    }

    /** 提交：FILLING → SUBMITTED */
    @PostMapping("/{id}/submit")
    public Result<AssessSession> submit(@PathVariable Long id) {
        return Result.ok(assessService.submit(CurrentUser.id(), id));
    }

    /** 生成推荐与训练计划：SUBMITTED → GENERATED（M4 占位实现，返回计划含匹配依据 basis） */
    @PostMapping("/{id}/generate")
    public Result<PlanDetailVO> generate(@PathVariable Long id) {
        TrainingPlan plan = assessService.generate(CurrentUser.id(), id);
        // 生成后直接回查计划详情（清单项 + 任务 + 依据），前端可一步跳转
        return Result.ok(planService.detail(CurrentUser.id(), plan.getId()));
    }
}
