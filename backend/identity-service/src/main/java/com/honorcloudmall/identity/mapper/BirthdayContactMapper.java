package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.BirthdayContact;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BirthdayContactMapper extends BaseMapper<BirthdayContact> {

  List<BirthdayContact> selectByUserId(@Param("userId") Long userId);
}
