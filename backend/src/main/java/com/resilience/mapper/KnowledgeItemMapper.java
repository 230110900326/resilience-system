package com.resilience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resilience.entity.KnowledgeItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface KnowledgeItemMapper extends BaseMapper<KnowledgeItem> {
}
