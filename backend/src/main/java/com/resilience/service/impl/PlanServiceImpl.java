package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resilience.common.BusinessException;
import com.resilience.common.PageResult;
import com.resilience.dto.DoneDTO;
import com.resilience.dto.FeedbackDTO;
import com.resilience.entity.PlanFeedback;
import com.resilience.entity.PlanItem;
import com.resilience.entity.TrainingPlan;
import com.resilience.entity.TrainingRecord;
import com.resilience.entity.TrainingTask;
import com.resilience.mapper.PlanFeedbackMapper;
import com.resilience.mapper.PlanItemMapper;
import com.resilience.mapper.TrainingPlanMapper;
import com.resilience.mapper.TrainingRecordMapper;
import com.resilience.mapper.TrainingTaskMapper;
import com.resilience.service.PlanService;
import com.resilience.vo.PlanDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 训练执行：打卡 / 反馈 / 完成判定。
 * 状态机：计划 ACTIVE → COMPLETED（全部清单项 DONE）→ 可 CLOSED（提交反馈后关闭）；
 * 清单项 PENDING → DONE。
 */
@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final TrainingPlanMapper trainingPlanMapper;
    private final PlanItemMapper planItemMapper;
    private final TrainingTaskMapper trainingTaskMapper;
    private final TrainingRecordMapper trainingRecordMapper;
    private final PlanFeedbackMapper planFeedbackMapper;

    @Override
    public PageResult<TrainingPlan> mine(Long userId, long page, long size) {
        Page<TrainingPlan> result = trainingPlanMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<TrainingPlan>()
                        .eq(TrainingPlan::getUserId, userId)
                        .orderByDesc(TrainingPlan::getCreateTime));
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public PlanDetailVO detail(Long userId, Long planId) {
        TrainingPlan plan = requireOwned(userId, planId);
        PlanDetailVO vo = PlanDetailVO.from(plan);
        List<PlanItem> items = planItemMapper.selectList(new LambdaQueryWrapper<PlanItem>()
                .eq(PlanItem::getPlanId, planId)
                .orderByAsc(PlanItem::getDayNo)
                .orderByAsc(PlanItem::getId));
        if (!items.isEmpty()) {
            Map<Long, TrainingTask> taskMap = trainingTaskMapper.selectBatchIds(
                    items.stream().map(PlanItem::getTaskId).distinct().toList()).stream()
                    .collect(Collectors.toMap(TrainingTask::getId, Function.identity()));
            vo.setItems(items.stream()
                    .map(i -> PlanDetailVO.ItemVO.from(i, taskMap.get(i.getTaskId())))
                    .toList());
        } else {
            vo.setItems(List.of());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void done(Long userId, Long planId, Long itemId, DoneDTO dto) {
        TrainingPlan plan = requireOwned(userId, planId);
        if ("CLOSED".equals(plan.getStatus())) {
            throw new BusinessException("计划已关闭，不能再打卡");
        }
        PlanItem item = planItemMapper.selectById(itemId);
        if (item == null || !item.getPlanId().equals(planId)) {
            throw new BusinessException("清单项不存在或不属于该计划");
        }
        if (!"PENDING".equals(item.getStatus())) {
            throw new BusinessException("该清单项已完成，无需重复打卡");
        }
        // 清单项打卡：PENDING → DONE
        item.setStatus("DONE");
        item.setDoneTime(LocalDateTime.now());
        planItemMapper.updateById(item);

        // 写训练记录（文字 + 练习前后情绪自评 + 用时）
        TrainingRecord record = new TrainingRecord();
        record.setPlanItemId(itemId);
        record.setUserId(userId);
        record.setContent(dto.getContent());
        record.setMoodBefore(dto.getMoodBefore());
        record.setMoodAfter(dto.getMoodAfter());
        record.setDurationMin(dto.getDurationMin() != null ? dto.getDurationMin() : 0);
        trainingRecordMapper.insert(record);

        // 完成判定：全部清单项 DONE → 计划 COMPLETED
        Long pending = planItemMapper.selectCount(new LambdaQueryWrapper<PlanItem>()
                .eq(PlanItem::getPlanId, planId)
                .eq(PlanItem::getStatus, "PENDING"));
        if (pending == 0 && "ACTIVE".equals(plan.getStatus())) {
            plan.setStatus("COMPLETED");
            trainingPlanMapper.updateById(plan);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void feedback(Long userId, Long planId, FeedbackDTO dto) {
        TrainingPlan plan = requireOwned(userId, planId);
        Long exists = planFeedbackMapper.selectCount(new LambdaQueryWrapper<PlanFeedback>()
                .eq(PlanFeedback::getPlanId, planId));
        if (exists > 0) {
            throw new BusinessException("该计划已提交过反馈");
        }
        PlanFeedback feedback = new PlanFeedback();
        feedback.setPlanId(planId);
        feedback.setRating(dto.getRating());
        feedback.setComment(dto.getComment() != null ? dto.getComment() : "");
        planFeedbackMapper.insert(feedback);

        // 提交反馈后计划关闭：ACTIVE/COMPLETED → CLOSED
        if (!"CLOSED".equals(plan.getStatus())) {
            plan.setStatus("CLOSED");
            trainingPlanMapper.updateById(plan);
        }
    }

    private TrainingPlan requireOwned(Long userId, Long planId) {
        TrainingPlan plan = trainingPlanMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException(404, "计划不存在");
        }
        return plan;
    }
}
