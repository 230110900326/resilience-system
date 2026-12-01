package com.resilience.controller;

import com.resilience.common.PageResult;
import com.resilience.common.Result;
import com.resilience.dto.DoneDTO;
import com.resilience.dto.FeedbackDTO;
import com.resilience.entity.TrainingPlan;
import com.resilience.security.CurrentUser;
import com.resilience.service.PlanService;
import com.resilience.vo.PlanDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 训练执行（登录用户）：计划列表 / 详情 / 打卡 / 反馈 */
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    /** 我的计划列表 */
    @GetMapping("/mine")
    public Result<PageResult<TrainingPlan>> mine(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size) {
        return Result.ok(planService.mine(CurrentUser.id(), page, size));
    }

    /** 计划详情（含清单项与任务，仅本人） */
    @GetMapping("/{id}")
    public Result<PlanDetailVO> detail(@PathVariable Long id) {
        return Result.ok(planService.detail(CurrentUser.id(), id));
    }

    /** 清单项打卡 {content,moodBefore,moodAfter,durationMin} */
    @PostMapping("/{id}/items/{itemId}/done")
    public Result<Void> done(@PathVariable Long id, @PathVariable Long itemId,
                             @RequestBody @Valid DoneDTO dto) {
        planService.done(CurrentUser.id(), id, itemId, dto);
        return Result.ok();
    }

    /** 计划整体反馈 {rating,comment} */
    @PostMapping("/{id}/feedback")
    public Result<Void> feedback(@PathVariable Long id, @RequestBody @Valid FeedbackDTO dto) {
        planService.feedback(CurrentUser.id(), id, dto);
        return Result.ok();
    }
}
