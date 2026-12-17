package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.TradeInQuote;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface TradeInQuoteMapper extends BaseMapper<TradeInQuote> {

  List<TradeInQuote> selectByUserIdRecent(@Param("userId") Long userId, @Param("limit") int limit);
}