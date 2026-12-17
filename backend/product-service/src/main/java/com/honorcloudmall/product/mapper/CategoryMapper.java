package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Category;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CategoryMapper extends BaseMapper<Category> {
  List<Category> selectAllOrdered();
  long countByParentId(@Param("parentId") Long parentId);
  Category selectByNameAndParentId(@Param("name") String name, @Param("parentId") Long parentId);

  Category selectByName(@Param("name") String name);
}
