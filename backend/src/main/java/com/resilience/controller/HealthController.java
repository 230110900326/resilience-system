package com.resilience.controller;

import com.resilience.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 健康检查（公开） */
@RestController
public class HealthController {

    /** GET /api/health 存活检查 */
    @GetMapping("/api/health")
    public Result<String> health() {
        return Result.ok("UP");
    }
}
