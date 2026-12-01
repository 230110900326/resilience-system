package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resilience.common.BusinessException;
import com.resilience.common.PageResult;
import com.resilience.entity.OperationLog;
import com.resilience.mapper.OperationLogMapper;
import com.resilience.security.CurrentUser;
import com.resilience.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public void record(String action, String detail) {
        try {
            OperationLog logEntry = new OperationLog();
            // 认证上下文可能不存在（如登录失败），此时 userId 置空
            try {
                logEntry.setUserId(CurrentUser.id());
            } catch (BusinessException ignored) {
                // 未登录上下文
            }
            logEntry.setAction(action);
            logEntry.setDetail(detail != null && detail.length() > 1000 ? detail.substring(0, 1000) : detail);
            logEntry.setIp(currentIp());
            operationLogMapper.insert(logEntry);
        } catch (Exception e) {
            // 日志记录失败不影响主流程
            log.warn("操作日志写入失败: action={}, err={}", action, e.getMessage());
        }
    }

    @Override
    public PageResult<OperationLog> page(long page, long size, String action) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(action)) {
            wrapper.eq(OperationLog::getAction, action);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> result = operationLogMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    private String currentIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            String xff = request.getHeader("X-Forwarded-For");
            if (StringUtils.hasText(xff)) {
                return xff.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "";
    }
}
