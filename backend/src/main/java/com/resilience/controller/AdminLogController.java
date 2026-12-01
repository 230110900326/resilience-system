package com.resilience.controller;

import com.resilience.common.PageResult;
import com.resilience.common.Result;
import com.resilience.entity.OperationLog;
import com.resilience.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 操作日志查询（/api/admin/logs，仅 SYS_ADMIN） */
@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SYS_ADMIN')")
public class AdminLogController {

    private final LogService logService;

    /** 日志分页 ?page=&size=&action= */
    @GetMapping
    public Result<PageResult<OperationLog>> page(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) String action) {
        return Result.ok(logService.page(page, size, action));
    }
}
