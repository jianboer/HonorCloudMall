package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.honorcloudmall.product.domain.Shop;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ShopMapper extends BaseMapper<Shop> {
  Shop selectByName(@Param("name") String name);
  Shop selectFirstByOwnerUserId(@Param("userId") Long userId);
  List<Shop> selectByOwnerUserIdOrdered(@Param("userId") Long userId);
  List<Shop> selectAllOrderedById();
  IPage<Shop> selectActivePage(IPage<Shop> page, @Param("keyword") String keyword);
}
