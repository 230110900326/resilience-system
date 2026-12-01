package com.resilience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resilience.common.BusinessException;
import com.resilience.dto.ProblemItemDTO;
import com.resilience.dto.ScenarioDTO;
import com.resilience.dto.SceneDTO;
import com.resilience.entity.ProblemItem;
import com.resilience.entity.Scenario;
import com.resilience.entity.Scene;
import com.resilience.mapper.ProblemItemMapper;
import com.resilience.mapper.ScenarioMapper;
import com.resilience.mapper.SceneMapper;
import com.resilience.service.ScenarioService;
import com.resilience.vo.ScenarioVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScenarioServiceImpl implements ScenarioService {

    private final ScenarioMapper scenarioMapper;
    private final SceneMapper sceneMapper;
    private final ProblemItemMapper problemItemMapper;

    @Override
    public List<ScenarioVO> listEnabled() {
        List<Scenario> scenarios = scenarioMapper.selectList(new LambdaQueryWrapper<Scenario>()
                .eq(Scenario::getEnabled, 1)
                .orderByAsc(Scenario::getSortOrder));
        return buildTree(scenarios, true);
    }

    @Override
    public List<ScenarioVO> listAll() {
        List<Scenario> scenarios = scenarioMapper.selectList(new LambdaQueryWrapper<Scenario>()
                .orderByAsc(Scenario::getSortOrder));
        return buildTree(scenarios, false);
    }

    /** 组装情境树（情境 + 场景 + 问题选项） */
    private List<ScenarioVO> buildTree(List<Scenario> scenarios, boolean enabledOnly) {
        if (scenarios.isEmpty()) {
            return List.of();
        }
        Map<Long, List<Scene>> sceneMap = sceneMapper.selectList(new LambdaQueryWrapper<Scene>()
                        .orderByAsc(Scene::getSortOrder)).stream()
                .collect(Collectors.groupingBy(Scene::getScenarioId));
        Map<Long, List<ProblemItem>> problemMap = problemItemMapper.selectList(new LambdaQueryWrapper<ProblemItem>()
                        .orderByAsc(ProblemItem::getSortOrder)).stream()
                .collect(Collectors.groupingBy(ProblemItem::getScenarioId));
        return scenarios.stream().map(s -> {
            ScenarioVO vo = ScenarioVO.from(s);
            vo.setScenes(sceneMap.getOrDefault(s.getId(), List.of()).stream()
                    .filter(sc -> !enabledOnly || Integer.valueOf(1).equals(sc.getEnabled()))
                    .map(ScenarioVO.SceneVO::from).toList());
            vo.setProblems(problemMap.getOrDefault(s.getId(), List.of()).stream()
                    .map(ScenarioVO.ProblemVO::from).toList());
            return vo;
        }).toList();
    }

    @Override
    public Scenario create(ScenarioDTO dto) {
        Long count = scenarioMapper.selectCount(new LambdaQueryWrapper<Scenario>()
                .eq(Scenario::getCode, dto.getCode()));
        if (count > 0) {
            throw new BusinessException("情境编码已存在：" + dto.getCode());
        }
        Scenario s = new Scenario();
        applyDto(s, dto);
        scenarioMapper.insert(s);
        return s;
    }

    @Override
    public Scenario update(Long id, ScenarioDTO dto) {
        Scenario s = scenarioMapper.selectById(id);
        if (s == null) {
            throw new BusinessException("情境不存在");
        }
        // code 唯一性校验（排除自身）
        Long count = scenarioMapper.selectCount(new LambdaQueryWrapper<Scenario>()
                .eq(Scenario::getCode, dto.getCode()).ne(Scenario::getId, id));
        if (count > 0) {
            throw new BusinessException("情境编码已存在：" + dto.getCode());
        }
        applyDto(s, dto);
        scenarioMapper.updateById(s);
        return s;
    }

    private void applyDto(Scenario s, ScenarioDTO dto) {
        s.setCode(dto.getCode());
        s.setName(dto.getName());
        s.setDescription(dto.getDescription() != null ? dto.getDescription() : "");
        s.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        s.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (scenarioMapper.selectById(id) == null) {
            throw new BusinessException("情境不存在");
        }
        scenarioMapper.deleteById(id);
        // 级联清理该情境下的场景与问题选项
        sceneMapper.delete(new LambdaQueryWrapper<Scene>().eq(Scene::getScenarioId, id));
        problemItemMapper.delete(new LambdaQueryWrapper<ProblemItem>().eq(ProblemItem::getScenarioId, id));
    }

    // ---------------- 场景维护 ----------------

    @Override
    public Scene createScene(Long scenarioId, SceneDTO dto) {
        requireScenario(scenarioId);
        Scene scene = new Scene();
        scene.setScenarioId(scenarioId);
        scene.setTitle(dto.getTitle());
        scene.setDescription(dto.getDescription() != null ? dto.getDescription() : "");
        scene.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        scene.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 1);
        sceneMapper.insert(scene);
        return scene;
    }

    @Override
    public Scene updateScene(Long scenarioId, Long sceneId, SceneDTO dto) {
        Scene scene = requireScene(scenarioId, sceneId);
        scene.setTitle(dto.getTitle());
        scene.setDescription(dto.getDescription() != null ? dto.getDescription() : scene.getDescription());
        if (dto.getSortOrder() != null) scene.setSortOrder(dto.getSortOrder());
        if (dto.getEnabled() != null) scene.setEnabled(dto.getEnabled());
        sceneMapper.updateById(scene);
        return scene;
    }

    @Override
    public void deleteScene(Long scenarioId, Long sceneId) {
        requireScene(scenarioId, sceneId);
        sceneMapper.deleteById(sceneId);
    }

    // ---------------- 问题选项维护 ----------------

    @Override
    public ProblemItem createProblem(Long scenarioId, ProblemItemDTO dto) {
        requireScenario(scenarioId);
        ProblemItem item = new ProblemItem();
        item.setScenarioId(scenarioId);
        item.setContent(dto.getContent());
        item.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        problemItemMapper.insert(item);
        return item;
    }

    @Override
    public ProblemItem updateProblem(Long scenarioId, Long problemId, ProblemItemDTO dto) {
        ProblemItem item = problemItemMapper.selectById(problemId);
        if (item == null || !item.getScenarioId().equals(scenarioId)) {
            throw new BusinessException("问题选项不存在或不属于该情境");
        }
        item.setContent(dto.getContent());
        if (dto.getSortOrder() != null) item.setSortOrder(dto.getSortOrder());
        problemItemMapper.updateById(item);
        return item;
    }

    @Override
    public void deleteProblem(Long scenarioId, Long problemId) {
        ProblemItem item = problemItemMapper.selectById(problemId);
        if (item == null || !item.getScenarioId().equals(scenarioId)) {
            throw new BusinessException("问题选项不存在或不属于该情境");
        }
        problemItemMapper.deleteById(problemId);
    }

    private void requireScenario(Long scenarioId) {
        if (scenarioMapper.selectById(scenarioId) == null) {
            throw new BusinessException("情境不存在");
        }
    }

    private Scene requireScene(Long scenarioId, Long sceneId) {
        Scene scene = sceneMapper.selectById(sceneId);
        if (scene == null || !scene.getScenarioId().equals(scenarioId)) {
            throw new BusinessException("场景不存在或不属于该情境");
        }
        return scene;
    }
}
