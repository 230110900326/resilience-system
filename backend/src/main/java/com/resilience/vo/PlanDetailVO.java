package com.resilience.vo;

import com.resilience.entity.PlanItem;
import com.resilience.entity.TrainingPlan;
import com.resilience.entity.TrainingTask;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 计划详情：计划 + 清单项（含任务内容）+ 推荐依据 */
@Data
public class PlanDetailVO {
    private Long id;
    private Long sessionId;
    private String title;
    private String status;
    private LocalDateTime createTime;

    /** 推荐匹配依据（知识图谱推理开发中，当前为规则兜底匹配） */
    private String basis;

    private List<ItemVO> items;

    @Data
    public static class ItemVO {
        private Long id;
        private Integer dayNo;
        private String status;
        private LocalDateTime doneTime;
        private Long taskId;
        private String taskTitle;
        private String taskCategory;
        private String taskContent;
        private String taskSourceName;
        private String taskSourceLevel;

        public static ItemVO from(PlanItem item, TrainingTask task) {
            ItemVO vo = new ItemVO();
            vo.id = item.getId();
            vo.dayNo = item.getDayNo();
            vo.status = item.getStatus();
            vo.doneTime = item.getDoneTime();
            vo.taskId = task.getId();
            vo.taskTitle = task.getTitle();
            vo.taskCategory = task.getCategory();
            vo.taskContent = task.getContent();
            vo.taskSourceName = task.getSourceName();
            vo.taskSourceLevel = task.getSourceLevel();
            return vo;
        }
    }

    public static PlanDetailVO from(TrainingPlan plan) {
        PlanDetailVO vo = new PlanDetailVO();
        vo.id = plan.getId();
        vo.sessionId = plan.getSessionId();
        vo.title = plan.getTitle();
        vo.status = plan.getStatus();
        vo.createTime = plan.getCreateTime();
        vo.basis = plan.getBasis();
        return vo;
    }
}
