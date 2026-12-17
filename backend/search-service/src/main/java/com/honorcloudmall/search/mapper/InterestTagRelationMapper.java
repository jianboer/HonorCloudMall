package com.honorcloudmall.search.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.InterestTagRelation;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface InterestTagRelationMapper extends BaseMapper<InterestTagRelation> {
  List<InterestTagRelation> selectBySourceTag(@Param("sourceTag") String sourceTag);
}
