package com.resilience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resilience.entity.AssessSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface AssessSessionMapper extends BaseMapper<AssessSession> {

    /** 各情境梳理量分布（统计模块用） */
    @Select("SELECT s.code, s.name, COUNT(*) AS cnt FROM assess_session a " +
            "JOIN scenario s ON a.scenario_id = s.id " +
            "GROUP BY a.scenario_id, s.code, s.name ORDER BY cnt DESC")
    List<Map<String, Object>> countByScenario();
}
