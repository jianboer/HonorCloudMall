package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.SearchProductIndex;

@org.apache.ibatis.annotations.Mapper
public interface SearchProductIndexMapper extends BaseMapper<SearchProductIndex> {
  SearchProductIndex selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}