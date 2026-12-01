package com.resilience.service;

import com.resilience.common.PageResult;
import com.resilience.entity.OperationLog;

/** 操作日志：记录登录、内容发布/审核、用户变更等关键动作 */
public interface LogService {

    /** 记录一条操作日志（自动补充当前用户与请求 IP，匿名上下文下 userId 置空） */
    void record(String action, String detail);

    /** 日志分页查询（系统管理员） */
    PageResult<OperationLog> page(long page, long size, String action);
}
