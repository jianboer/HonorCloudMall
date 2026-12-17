package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserTaskProgress;
import java.time.LocalDate;
import org.apache.ibatis.annotations.Param;

public interface UserTaskProgressMapper extends BaseMapper<UserTaskProgress> {

  UserTaskProgress selectByUserIdTaskIdAndDate(
      @Param("userId") Long userId,
      @Param("taskId") Long taskId,
      @Param("progressDate") LocalDate progressDate);
}
