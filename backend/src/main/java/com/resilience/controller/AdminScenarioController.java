package com.resilience.controller;

import com.resilience.common.Result;
import com.resilience.dto.ProblemItemDTO;
import com.resilience.dto.ScenarioDTO;
import com.resilience.dto.SceneDTO;
import com.resilience.entity.ProblemItem;
import com.resilience.entity.Scenario;
import com.resilience.entity.Scene;
import com.resilience.service.LogService;
import com.resilience.service.ScenarioService;
import com.resilience.vo.ScenarioVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 情境与场景/问题选项维护（/api/admin/scenarios，CONTENT_ADMIN） */
@RestController
@RequestMapping("/api/admin/scenarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CONTENT_ADMIN')")
public class AdminScenarioController {

    private final ScenarioService scenarioService;
    private final LogService logService;

    /** 全部情境（含场景与问题选项树） */
    @GetMapping
    public Result<List<ScenarioVO>> list() {
        return Result.ok(scenarioService.listAll());
    }

    /** 新建情境 */
    @PostMapping
    public Result<Scenario> create(@RequestBody @Valid ScenarioDTO dto) {
        Scenario s = scenarioService.create(dto);
        logService.record("SCENARIO_CREATE", "新建情境：" + s.getName());
        return Result.ok(s);
    }

    /** 编辑情境（含启用/停用） */
    @PutMapping("/{id}")
    public Result<Scenario> update(@PathVariable Long id, @RequestBody @Valid ScenarioDTO dto) {
        Scenario s = scenarioService.update(id, dto);
        logService.record("SCENARIO_UPDATE", "编辑情境：" + s.getName() + "（启用 " + s.getEnabled() + "）");
        return Result.ok(s);
    }

    /** 删除情境（级联删除场景与问题选项） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scenarioService.delete(id);
        logService.record("SCENARIO_DELETE", "删除情境 id=" + id);
        return Result.ok();
    }

    // ---------------- 场景维护 ----------------

    @PostMapping("/{id}/scenes")
    public Result<Scene> createScene(@PathVariable Long id, @RequestBody @Valid SceneDTO dto) {
        return Result.ok(scenarioService.createScene(id, dto));
    }

    @PutMapping("/{id}/scenes/{sceneId}")
    public Result<Scene> updateScene(@PathVariable Long id, @PathVariable Long sceneId,
                                     @RequestBody @Valid SceneDTO dto) {
        return Result.ok(scenarioService.updateScene(id, sceneId, dto));
    }

    @DeleteMapping("/{id}/scenes/{sceneId}")
    public Result<Void> deleteScene(@PathVariable Long id, @PathVariable Long sceneId) {
        scenarioService.deleteScene(id, sceneId);
        return Result.ok();
    }

    // ---------------- 问题选项维护 ----------------

    @PostMapping("/{id}/problems")
    public Result<ProblemItem> createProblem(@PathVariable Long id, @RequestBody @Valid ProblemItemDTO dto) {
        return Result.ok(scenarioService.createProblem(id, dto));
    }

    @PutMapping("/{id}/problems/{problemId}")
    public Result<ProblemItem> updateProblem(@PathVariable Long id, @PathVariable Long problemId,
                                             @RequestBody @Valid ProblemItemDTO dto) {
        return Result.ok(scenarioService.updateProblem(id, problemId, dto));
    }

    @DeleteMapping("/{id}/problems/{problemId}")
    public Result<Void> deleteProblem(@PathVariable Long id, @PathVariable Long problemId) {
        scenarioService.deleteProblem(id, problemId);
        return Result.ok();
    }
}
