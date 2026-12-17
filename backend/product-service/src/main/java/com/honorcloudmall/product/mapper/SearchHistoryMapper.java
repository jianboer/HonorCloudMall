package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SearchHistory;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {
  List<SearchHistory> selectRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);
}
