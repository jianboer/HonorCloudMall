package com.honorcloudmall.search.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.UserInterestTag;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface UserInterestTagMapper extends BaseMapper<UserInterestTag> {
  List<UserInterestTag> selectTopByUserId(@Param("userId") Long userId, @Param("limit") int limit);
  int deleteByUserId(@Param("userId") Long userId);
}
