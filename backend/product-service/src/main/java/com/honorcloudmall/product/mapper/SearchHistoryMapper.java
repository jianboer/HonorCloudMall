package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SearchHistory;

@org.apache.ibatis.annotations.Mapper
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {
  SearchHistory selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}