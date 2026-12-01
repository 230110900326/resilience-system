package com.resilience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resilience.entity.PlanItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PlanItemMapper extends BaseMapper<PlanItem> {

    /** 任务使用排行（被纳入计划的清单项数量） */
    @Select("SELECT t.title, t.category, COUNT(*) AS cnt FROM plan_item p " +
            "JOIN training_task t ON p.task_id = t.id " +
            "GROUP BY p.task_id, t.title, t.category ORDER BY cnt DESC LIMIT 10")
    List<Map<String, Object>> rankTasks();
}
