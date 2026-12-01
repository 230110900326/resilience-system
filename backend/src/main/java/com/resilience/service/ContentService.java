package com.resilience.service;

import com.resilience.common.PageResult;
import com.resilience.dto.KnowledgeSaveDTO;
import com.resilience.dto.ReviewDTO;
import com.resilience.dto.TaskSaveDTO;
import com.resilience.entity.KnowledgeItem;
import com.resilience.entity.TrainingTask;

/** 后台内容管理：训练任务与知识条目 CRUD + 送审/终审/发布/下架状态机 */
public interface ContentService {

    // ---------- 训练任务 ----------
    PageResult<TrainingTask> taskPage(String keyword, String category, String status, long page, long size);

    TrainingTask saveTask(TaskSaveDTO dto, Long id);

    /** 提交送审：DRAFT/REJECTED → PENDING（内容管理员） */
    void submitTask(Long id);

    /** 终审：PENDING → PUBLISHED / REJECTED（心理教师） */
    void reviewTask(Long id, ReviewDTO dto);

    /** 直接发布：DRAFT → PUBLISHED（心理教师终审权的简化通道，跳过送审） */
    void publishTask(Long id);

    /** 下架：PUBLISHED → DRAFT（内容管理员/心理教师） */
    void offlineTask(Long id);

    void deleteTask(Long id);

    // ---------- 知识条目 ----------
    PageResult<KnowledgeItem> knowledgePage(String keyword, String category, String status, long page, long size);

    KnowledgeItem saveKnowledge(KnowledgeSaveDTO dto, Long id);

    void submitKnowledge(Long id);

    void reviewKnowledge(Long id, ReviewDTO dto);

    /** 直接发布：DRAFT → PUBLISHED（心理教师终审权的简化通道，跳过送审） */
    void publishKnowledge(Long id);

    void offlineKnowledge(Long id);

    void deleteKnowledge(Long id);
}
