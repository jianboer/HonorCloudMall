package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Banner;

@org.apache.ibatis.annotations.Mapper
public interface BannerMapper extends BaseMapper<Banner> {
  Banner selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}