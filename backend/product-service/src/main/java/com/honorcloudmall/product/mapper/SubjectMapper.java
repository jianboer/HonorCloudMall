package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Subject;

@org.apache.ibatis.annotations.Mapper
public interface SubjectMapper extends BaseMapper<Subject> {
  Subject selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}