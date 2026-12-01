package com.resilience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resilience.entity.ProblemItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProblemItemMapper extends BaseMapper<ProblemItem> {
}
