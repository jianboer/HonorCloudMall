package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.ProductReview;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface ProductReviewMapper extends BaseMapper<ProductReview> {
  List<ProductReview> selectByProductIdOrdered(@Param("productId") Long productId);
  long countByProductAndUser(@Param("productId") Long productId, @Param("userId") Long userId);
  List<ProductReview> selectByProductIdsLimited(@Param("productIds") List<Long> productIds, @Param("limit") int limit);
}
