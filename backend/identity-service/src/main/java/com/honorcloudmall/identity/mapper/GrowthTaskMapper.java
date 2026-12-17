package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.GrowthTask;
import org.apache.ibatis.annotations.Param;

public interface GrowthTaskMapper extends BaseMapper<GrowthTask> {

  GrowthTask selectByTaskCode(@Param("taskCode") String taskCode);
}
