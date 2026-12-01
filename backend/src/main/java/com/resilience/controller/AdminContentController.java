package com.resilience.controller;

import com.resilience.common.PageResult;
import com.resilience.common.Result;
import com.resilience.dto.KnowledgeSaveDTO;
import com.resilience.dto.ReviewDTO;
import com.resilience.dto.TaskSaveDTO;
import com.resilience.entity.KnowledgeItem;
import com.resilience.entity.TrainingTask;
import com.resilience.service.ContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台内容管理：训练任务与知识条目（同构接口）。
 * 维护/送审 → CONTENT_ADMIN；终审 → PSY_TEACHER；下架 → CONTENT_ADMIN 或 PSY_TEACHER。
 * 内容状态机：DRAFT → PENDING → PUBLISHED / REJECTED（驳回后可改回 DRAFT 再送审）；发布可下架回 DRAFT。
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminContentController {

    private final ContentService contentService;

    // ==================== 训练任务 ====================

    /** 任务列表/搜索/分页 ?keyword=&category=&status=&page=&size= */
    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('CONTENT_ADMIN','PSY_TEACHER','SYS_ADMIN')")
    public Result<PageResult<TrainingTask>> tasks(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String category,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.ok(contentService.taskPage(keyword, category, status, page, size));
    }

    /** 新建任务（DRAFT） */
    @PostMapping("/tasks")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<TrainingTask> createTask(@RequestBody @Valid TaskSaveDTO dto) {
        return Result.ok(contentService.saveTask(dto, null));
    }

    /** 编辑任务（仅 DRAFT/REJECTED） */
    @PutMapping("/tasks/{id}")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<TrainingTask> updateTask(@PathVariable Long id, @RequestBody @Valid TaskSaveDTO dto) {
        return Result.ok(contentService.saveTask(dto, id));
    }

    /** 删除任务（已发布不可删） */
    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<Void> deleteTask(@PathVariable Long id) {
        contentService.deleteTask(id);
        return Result.ok();
    }

    /** 提交送审：DRAFT/REJECTED → PENDING（内容管理员） */
    @PostMapping("/tasks/{id}/submit")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<Void> submitTask(@PathVariable Long id) {
        contentService.submitTask(id);
        return Result.ok();
    }

    /** 终审 {approve,comment}：PENDING → PUBLISHED/REJECTED（心理教师） */
    @PostMapping("/tasks/{id}/review")
    @PreAuthorize("hasRole('PSY_TEACHER')")
    public Result<Void> reviewTask(@PathVariable Long id, @RequestBody @Valid ReviewDTO dto) {
        contentService.reviewTask(id, dto);
        return Result.ok();
    }

    /** 直接发布：DRAFT → PUBLISHED（心理教师，跳过送审） */
    @PostMapping("/tasks/{id}/publish")
    @PreAuthorize("hasRole('PSY_TEACHER')")
    public Result<Void> publishTask(@PathVariable Long id) {
        contentService.publishTask(id);
        return Result.ok();
    }

    /** 下架：PUBLISHED → DRAFT（内容管理员/心理教师） */
    @PostMapping("/tasks/{id}/offline")
    @PreAuthorize("hasAnyRole('CONTENT_ADMIN','PSY_TEACHER')")
    public Result<Void> offlineTask(@PathVariable Long id) {
        contentService.offlineTask(id);
        return Result.ok();
    }

    // ==================== 知识条目（同构） ====================

    /** 知识列表/搜索/分页 ?keyword=&category=&status=&page=&size= */
    @GetMapping("/knowledge")
    @PreAuthorize("hasAnyRole('CONTENT_ADMIN','PSY_TEACHER','SYS_ADMIN')")
    public Result<PageResult<KnowledgeItem>> knowledge(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String category,
                                                       @RequestParam(required = false) String status,
                                                       @RequestParam(defaultValue = "1") long page,
                                                       @RequestParam(defaultValue = "10") long size) {
        return Result.ok(contentService.knowledgePage(keyword, category, status, page, size));
    }

    @PostMapping("/knowledge")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<KnowledgeItem> createKnowledge(@RequestBody @Valid KnowledgeSaveDTO dto) {
        return Result.ok(contentService.saveKnowledge(dto, null));
    }

    @PutMapping("/knowledge/{id}")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<KnowledgeItem> updateKnowledge(@PathVariable Long id, @RequestBody @Valid KnowledgeSaveDTO dto) {
        return Result.ok(contentService.saveKnowledge(dto, id));
    }

    @DeleteMapping("/knowledge/{id}")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        contentService.deleteKnowledge(id);
        return Result.ok();
    }

    /** 知识提交送审 */
    @PostMapping("/knowledge/{id}/submit")
    @PreAuthorize("hasRole('CONTENT_ADMIN')")
    public Result<Void> submitKnowledge(@PathVariable Long id) {
        contentService.submitKnowledge(id);
        return Result.ok();
    }

    /** 知识终审 */
    @PostMapping("/knowledge/{id}/review")
    @PreAuthorize("hasRole('PSY_TEACHER')")
    public Result<Void> reviewKnowledge(@PathVariable Long id, @RequestBody @Valid ReviewDTO dto) {
        contentService.reviewKnowledge(id, dto);
        return Result.ok();
    }

    /** 知识直接发布：DRAFT → PUBLISHED（心理教师，跳过送审） */
    @PostMapping("/knowledge/{id}/publish")
    @PreAuthorize("hasRole('PSY_TEACHER')")
    public Result<Void> publishKnowledge(@PathVariable Long id) {
        contentService.publishKnowledge(id);
        return Result.ok();
    }

    /** 知识下架 */
    @PostMapping("/knowledge/{id}/offline")
    @PreAuthorize("hasAnyRole('CONTENT_ADMIN','PSY_TEACHER')")
    public Result<Void> offlineKnowledge(@PathVariable Long id) {
        contentService.offlineKnowledge(id);
        return Result.ok();
    }
}
