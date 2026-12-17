package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Subject;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface SubjectMapper extends BaseMapper<Subject> {
  List<Subject> selectActiveOrderedWithLimit(@Param("limit") int limit);
  Subject selectByTitle(@Param("title") String title);
}
