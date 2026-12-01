package com.resilience.service;

import com.resilience.common.PageResult;
import com.resilience.dto.DoneDTO;
import com.resilience.dto.FeedbackDTO;
import com.resilience.entity.TrainingPlan;
import com.resilience.vo.PlanDetailVO;

/** 训练执行：我的计划 / 打卡 / 反馈 / 完成判定 */
public interface PlanService {

    PageResult<TrainingPlan> mine(Long userId, long page, long size);

    /** 计划详情（含清单项与任务内容，仅本人） */
    PlanDetailVO detail(Long userId, Long planId);

    /** 清单项打卡：PENDING → DONE，写训练记录；全部 DONE 时计划转 COMPLETED */
    void done(Long userId, Long planId, Long itemId, DoneDTO dto);

    /** 计划整体反馈：写反馈并将计划关闭（ACTIVE/COMPLETED → CLOSED） */
    void feedback(Long userId, Long planId, FeedbackDTO dto);
}
