package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resilience.common.BusinessException;
import com.resilience.common.PageResult;
import com.resilience.dto.KnowledgeSaveDTO;
import com.resilience.dto.ReviewDTO;
import com.resilience.dto.TaskSaveDTO;
import com.resilience.entity.KnowledgeItem;
import com.resilience.entity.TrainingTask;
import com.resilience.mapper.KnowledgeItemMapper;
import com.resilience.mapper.TrainingTaskMapper;
import com.resilience.security.CurrentUser;
import com.resilience.service.ContentService;
import com.resilience.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

/**
 * 后台内容管理实现。
 * 内容状态机：DRAFT 草稿 → PENDING 待审 → PUBLISHED 已发布 / REJECTED 已驳回（可改回 DRAFT 再送审）；
 * 发布可下架回 DRAFT。每条内容带 source_name 来源与 source_level 可信等级，为 M3 知识图谱入库预留。
 */
@Service
@RequiredArgsConstructor
public class ContentServiceImpl implements ContentService {

    private static final Set<String> VALID_LEVELS = Set.of("A", "B", "C");

    private final TrainingTaskMapper trainingTaskMapper;
    private final KnowledgeItemMapper knowledgeItemMapper;
    private final LogService logService;

    // ==================== 训练任务 ====================

    @Override
    public PageResult<TrainingTask> taskPage(String keyword, String category, String status, long page, long size) {
        LambdaQueryWrapper<TrainingTask> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(TrainingTask::getTitle, keyword)
                    .or().like(TrainingTask::getCode, keyword)
                    .or().like(TrainingTask::getContent, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(TrainingTask::getCategory, category);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(TrainingTask::getStatus, status);
        }
        wrapper.orderByDesc(TrainingTask::getUpdateTime);
        Page<TrainingTask> result = trainingTaskMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public TrainingTask saveTask(TaskSaveDTO dto, Long id) {
        if (dto.getSourceLevel() != null && !VALID_LEVELS.contains(dto.getSourceLevel())) {
            throw new BusinessException("可信等级只能为 A/B/C");
        }
        TrainingTask task;
        if (id == null) {
            // 新建：编码唯一性校验
            Long count = trainingTaskMapper.selectCount(new LambdaQueryWrapper<TrainingTask>()
                    .eq(TrainingTask::getCode, dto.getCode()));
            if (count > 0) {
                throw new BusinessException("任务编码已存在：" + dto.getCode());
            }
            task = new TrainingTask();
            applyTask(task, dto);
            task.setStatus("DRAFT");
            trainingTaskMapper.insert(task);
            logService.record("TASK_CREATE", "新建训练任务：" + task.getTitle());
        } else {
            task = trainingTaskMapper.selectById(id);
            if (task == null) {
                throw new BusinessException("任务不存在");
            }
            // 已送审/已发布的任务不允许直接编辑，需先下架或驳回后修改
            if (!"DRAFT".equals(task.getStatus()) && !"REJECTED".equals(task.getStatus())) {
                throw new BusinessException("仅草稿或已驳回状态的任务可编辑");
            }
            Long count = trainingTaskMapper.selectCount(new LambdaQueryWrapper<TrainingTask>()
                    .eq(TrainingTask::getCode, dto.getCode()).ne(TrainingTask::getId, id));
            if (count > 0) {
                throw new BusinessException("任务编码已存在：" + dto.getCode());
            }
            applyTask(task, dto);
            // 驳回后编辑自动回草稿，便于再送审
            if ("REJECTED".equals(task.getStatus())) {
                task.setStatus("DRAFT");
            }
            trainingTaskMapper.updateById(task);
            logService.record("TASK_UPDATE", "编辑训练任务：" + task.getTitle());
        }
        return task;
    }

    private void applyTask(TrainingTask task, TaskSaveDTO dto) {
        task.setCode(dto.getCode());
        task.setTitle(dto.getTitle());
        task.setCategory(dto.getCategory());
        task.setScenarioCodes(dto.getScenarioCodes());
        task.setFactorCodes(dto.getFactorCodes());
        task.setContent(dto.getContent());
        task.setSourceName(dto.getSourceName() != null ? dto.getSourceName() : "");
        task.setSourceLevel(dto.getSourceLevel() != null ? dto.getSourceLevel() : "B");
    }

    @Override
    public void submitTask(Long id) {
        TrainingTask task = trainingTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        // DRAFT（或驳回后回草稿）→ PENDING
        if (!"DRAFT".equals(task.getStatus()) && !"REJECTED".equals(task.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可提交送审，当前状态：" + task.getStatus());
        }
        task.setStatus("PENDING");
        trainingTaskMapper.updateById(task);
        logService.record("TASK_SUBMIT", "提交任务送审：" + task.getTitle());
    }

    @Override
    public void reviewTask(Long id, ReviewDTO dto) {
        TrainingTask task = trainingTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        // PENDING → PUBLISHED / REJECTED
        if (!"PENDING".equals(task.getStatus())) {
            throw new BusinessException("仅待审状态可终审，当前状态：" + task.getStatus());
        }
        boolean approve = Boolean.TRUE.equals(dto.getApprove());
        task.setStatus(approve ? "PUBLISHED" : "REJECTED");
        task.setReviewerId(CurrentUser.id());
        task.setReviewComment(dto.getComment() != null ? dto.getComment() : "");
        trainingTaskMapper.updateById(task);
        logService.record(approve ? "TASK_PUBLISH" : "TASK_REVIEW",
                (approve ? "终审通过并发布任务：" : "驳回任务：") + task.getTitle()
                        + "；意见：" + task.getReviewComment());
    }

    @Override
    public void publishTask(Long id) {
        TrainingTask task = trainingTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        // DRAFT → PUBLISHED：心理教师凭终审权直接发布，跳过送审环节
        if (!"DRAFT".equals(task.getStatus()) && !"REJECTED".equals(task.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可直接发布，当前状态：" + task.getStatus());
        }
        task.setStatus("PUBLISHED");
        task.setReviewerId(CurrentUser.id());
        trainingTaskMapper.updateById(task);
        logService.record("TASK_PUBLISH", "直接发布任务：" + task.getTitle());
    }

    @Override
    public void offlineTask(Long id) {
        TrainingTask task = trainingTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        // PUBLISHED → DRAFT 下架
        if (!"PUBLISHED".equals(task.getStatus())) {
            throw new BusinessException("仅已发布状态可下架，当前状态：" + task.getStatus());
        }
        task.setStatus("DRAFT");
        trainingTaskMapper.updateById(task);
        logService.record("TASK_OFFLINE", "下架任务：" + task.getTitle());
    }

    @Override
    public void deleteTask(Long id) {
        TrainingTask task = trainingTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if ("PUBLISHED".equals(task.getStatus())) {
            throw new BusinessException("已发布任务不能删除，请先下架");
        }
        trainingTaskMapper.deleteById(id);
        logService.record("TASK_DELETE", "删除训练任务：" + task.getTitle());
    }

    // ==================== 知识条目（与任务同构） ====================

    @Override
    public PageResult<KnowledgeItem> knowledgePage(String keyword, String category, String status, long page, long size) {
        LambdaQueryWrapper<KnowledgeItem> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(KnowledgeItem::getTitle, keyword)
                    .or().like(KnowledgeItem::getCode, keyword)
                    .or().like(KnowledgeItem::getContent, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(KnowledgeItem::getCategory, category);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(KnowledgeItem::getStatus, status);
        }
        wrapper.orderByDesc(KnowledgeItem::getUpdateTime);
        Page<KnowledgeItem> result = knowledgeItemMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public KnowledgeItem saveKnowledge(KnowledgeSaveDTO dto, Long id) {
        if (dto.getSourceLevel() != null && !VALID_LEVELS.contains(dto.getSourceLevel())) {
            throw new BusinessException("可信等级只能为 A/B/C");
        }
        KnowledgeItem item;
        if (id == null) {
            Long count = knowledgeItemMapper.selectCount(new LambdaQueryWrapper<KnowledgeItem>()
                    .eq(KnowledgeItem::getCode, dto.getCode()));
            if (count > 0) {
                throw new BusinessException("知识编码已存在：" + dto.getCode());
            }
            item = new KnowledgeItem();
            applyKnowledge(item, dto);
            item.setStatus("DRAFT");
            knowledgeItemMapper.insert(item);
            logService.record("KNOWLEDGE_CREATE", "新建知识条目：" + item.getTitle());
        } else {
            item = knowledgeItemMapper.selectById(id);
            if (item == null) {
                throw new BusinessException("知识条目不存在");
            }
            if (!"DRAFT".equals(item.getStatus()) && !"REJECTED".equals(item.getStatus())) {
                throw new BusinessException("仅草稿或已驳回状态的条目可编辑");
            }
            Long count = knowledgeItemMapper.selectCount(new LambdaQueryWrapper<KnowledgeItem>()
                    .eq(KnowledgeItem::getCode, dto.getCode()).ne(KnowledgeItem::getId, id));
            if (count > 0) {
                throw new BusinessException("知识编码已存在：" + dto.getCode());
            }
            applyKnowledge(item, dto);
            if ("REJECTED".equals(item.getStatus())) {
                item.setStatus("DRAFT");
            }
            knowledgeItemMapper.updateById(item);
            logService.record("KNOWLEDGE_UPDATE", "编辑知识条目：" + item.getTitle());
        }
        return item;
    }

    private void applyKnowledge(KnowledgeItem item, KnowledgeSaveDTO dto) {
        item.setCode(dto.getCode());
        item.setTitle(dto.getTitle());
        item.setCategory(dto.getCategory() != null ? dto.getCategory() : "");
        item.setContent(dto.getContent());
        item.setScenarioCodes(dto.getScenarioCodes());
        item.setSourceName(dto.getSourceName() != null ? dto.getSourceName() : "");
        item.setSourceLevel(dto.getSourceLevel() != null ? dto.getSourceLevel() : "B");
    }

    @Override
    public void submitKnowledge(Long id) {
        KnowledgeItem item = knowledgeItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("知识条目不存在");
        }
        if (!"DRAFT".equals(item.getStatus()) && !"REJECTED".equals(item.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可提交送审，当前状态：" + item.getStatus());
        }
        item.setStatus("PENDING");
        knowledgeItemMapper.updateById(item);
        logService.record("KNOWLEDGE_SUBMIT", "提交知识送审：" + item.getTitle());
    }

    @Override
    public void reviewKnowledge(Long id, ReviewDTO dto) {
        KnowledgeItem item = knowledgeItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("知识条目不存在");
        }
        if (!"PENDING".equals(item.getStatus())) {
            throw new BusinessException("仅待审状态可终审，当前状态：" + item.getStatus());
        }
        boolean approve = Boolean.TRUE.equals(dto.getApprove());
        item.setStatus(approve ? "PUBLISHED" : "REJECTED");
        item.setReviewerId(CurrentUser.id());
        item.setReviewComment(dto.getComment() != null ? dto.getComment() : "");
        knowledgeItemMapper.updateById(item);
        logService.record(approve ? "KNOWLEDGE_PUBLISH" : "KNOWLEDGE_REVIEW",
                (approve ? "终审通过并发布知识：" : "驳回知识：") + item.getTitle()
                        + "；意见：" + item.getReviewComment());
    }

    @Override
    public void publishKnowledge(Long id) {
        KnowledgeItem item = knowledgeItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("知识条目不存在");
        }
        // DRAFT → PUBLISHED：心理教师凭终审权直接发布，跳过送审环节
        if (!"DRAFT".equals(item.getStatus()) && !"REJECTED".equals(item.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可直接发布，当前状态：" + item.getStatus());
        }
        item.setStatus("PUBLISHED");
        item.setReviewerId(CurrentUser.id());
        knowledgeItemMapper.updateById(item);
        logService.record("KNOWLEDGE_PUBLISH", "直接发布知识：" + item.getTitle());
    }

    @Override
    public void offlineKnowledge(Long id) {
        KnowledgeItem item = knowledgeItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("知识条目不存在");
        }
        if (!"PUBLISHED".equals(item.getStatus())) {
            throw new BusinessException("仅已发布状态可下架，当前状态：" + item.getStatus());
        }
        item.setStatus("DRAFT");
        knowledgeItemMapper.updateById(item);
        logService.record("KNOWLEDGE_OFFLINE", "下架知识：" + item.getTitle());
    }

    @Override
    public void deleteKnowledge(Long id) {
        KnowledgeItem item = knowledgeItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("知识条目不存在");
        }
        if ("PUBLISHED".equals(item.getStatus())) {
            throw new BusinessException("已发布知识不能删除，请先下架");
        }
        knowledgeItemMapper.deleteById(id);
        logService.record("KNOWLEDGE_DELETE", "删除知识条目：" + item.getTitle());
    }
}
