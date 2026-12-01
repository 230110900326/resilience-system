package com.resilience.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resilience.common.PageResult;
import com.resilience.common.Result;
import com.resilience.entity.KnowledgeItem;
import com.resilience.entity.TrainingTask;
import com.resilience.mapper.KnowledgeItemMapper;
import com.resilience.mapper.TrainingTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 知识与任务检索（登录用户）：仅返回 PUBLISHED 内容。
 * 知识关键词检索 + 任务关键词/分类检索（M8 简化检索）。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeItemMapper knowledgeItemMapper;
    private final TrainingTaskMapper trainingTaskMapper;

    /** 知识关键词检索 GET /api/knowledge?keyword=&page=&size= */
    @GetMapping("/knowledge")
    public Result<PageResult<KnowledgeItem>> knowledge(@RequestParam(required = false) String keyword,
                                                       @RequestParam(defaultValue = "1") long page,
                                                       @RequestParam(defaultValue = "10") long size) {
        LambdaQueryWrapper<KnowledgeItem> wrapper = new LambdaQueryWrapper<KnowledgeItem>()
                .eq(KnowledgeItem::getStatus, "PUBLISHED");
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(KnowledgeItem::getTitle, keyword)
                    .or().like(KnowledgeItem::getContent, keyword));
        }
        wrapper.orderByDesc(KnowledgeItem::getUpdateTime);
        Page<KnowledgeItem> result = knowledgeItemMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result.getRecords(), result.getTotal(), page, size));
    }

    /** 任务关键词检索 GET /api/tasks?keyword=&category=&page=&size= */
    @GetMapping("/tasks")
    public Result<PageResult<TrainingTask>> tasks(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String category,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        LambdaQueryWrapper<TrainingTask> wrapper = new LambdaQueryWrapper<TrainingTask>()
                .eq(TrainingTask::getStatus, "PUBLISHED");
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(TrainingTask::getTitle, keyword)
                    .or().like(TrainingTask::getContent, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(TrainingTask::getCategory, category);
        }
        wrapper.orderByDesc(TrainingTask::getUpdateTime);
        Page<TrainingTask> result = trainingTaskMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result.getRecords(), result.getTotal(), page, size));
    }
}
