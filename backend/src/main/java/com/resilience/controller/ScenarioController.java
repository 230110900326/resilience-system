package com.resilience.controller;

import com.resilience.common.Result;
import com.resilience.service.ScenarioService;
import com.resilience.vo.ScenarioVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 情境（登录即可读）：启用情境 + 场景 + 问题选项一次带出，供梳理页 */
@RestController
@RequestMapping("/api/scenarios")
@RequiredArgsConstructor
public class ScenarioController {

    private final ScenarioService scenarioService;

    @GetMapping
    public Result<List<ScenarioVO>> list() {
        return Result.ok(scenarioService.listEnabled());
    }
}
