package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.AdminAuditLog;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminAuditLogMapper extends BaseMapper<AdminAuditLog> {

  List<AdminAuditLog> selectRecent(@Param("limit") int limit);
}
