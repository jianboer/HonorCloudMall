package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SubjectProduct;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface SubjectProductMapper extends BaseMapper<SubjectProduct> {
  List<SubjectProduct> selectBySubjectId(@Param("subjectId") Long subjectId);
}
