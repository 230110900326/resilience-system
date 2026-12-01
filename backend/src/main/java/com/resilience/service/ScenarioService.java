package com.resilience.service;

import com.resilience.dto.ProblemItemDTO;
import com.resilience.dto.ScenarioDTO;
import com.resilience.dto.SceneDTO;
import com.resilience.entity.ProblemItem;
import com.resilience.entity.Scenario;
import com.resilience.entity.Scene;
import com.resilience.vo.ScenarioVO;

import java.util.List;

/** 情境与场景：学生端列表 + 管理端 CRUD */
public interface ScenarioService {

    /** 学生端：启用情境 + 场景 + 问题选项一次带出 */
    List<ScenarioVO> listEnabled();

    /** 管理端：全部情境（含场景与问题选项树） */
    List<ScenarioVO> listAll();

    Scenario create(ScenarioDTO dto);

    Scenario update(Long id, ScenarioDTO dto);

    void delete(Long id);

    Scene createScene(Long scenarioId, SceneDTO dto);

    Scene updateScene(Long scenarioId, Long sceneId, SceneDTO dto);

    void deleteScene(Long scenarioId, Long sceneId);

    ProblemItem createProblem(Long scenarioId, ProblemItemDTO dto);

    ProblemItem updateProblem(Long scenarioId, Long problemId, ProblemItemDTO dto);

    void deleteProblem(Long scenarioId, Long problemId);
}
