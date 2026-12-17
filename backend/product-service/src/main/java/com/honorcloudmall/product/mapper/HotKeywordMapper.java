package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.HotKeyword;

@org.apache.ibatis.annotations.Mapper
public interface HotKeywordMapper extends BaseMapper<HotKeyword> {
  HotKeyword selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}