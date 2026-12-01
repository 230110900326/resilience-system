package com.resilience.vo;

import com.resilience.entity.ProblemItem;
import com.resilience.entity.Scenario;
import com.resilience.entity.Scene;
import lombok.Data;

import java.util.List;

/** 学生端情境列表：情境 + 场景 + 问题选项一次带出，供梳理页 */
@Data
public class ScenarioVO {
    private Long id;
    private String code;
    private String name;
    private String description;
    private List<SceneVO> scenes;
    private List<ProblemVO> problems;

    @Data
    public static class SceneVO {
        private Long id;
        private String title;
        private String description;

        public static SceneVO from(Scene s) {
            SceneVO vo = new SceneVO();
            vo.id = s.getId();
            vo.title = s.getTitle();
            vo.description = s.getDescription();
            return vo;
        }
    }

    @Data
    public static class ProblemVO {
        private Long id;
        private String content;

        public static ProblemVO from(ProblemItem p) {
            ProblemVO vo = new ProblemVO();
            vo.id = p.getId();
            vo.content = p.getContent();
            return vo;
        }
    }

    public static ScenarioVO from(Scenario s) {
        ScenarioVO vo = new ScenarioVO();
        vo.id = s.getId();
        vo.code = s.getCode();
        vo.name = s.getName();
        vo.description = s.getDescription();
        return vo;
    }
}
