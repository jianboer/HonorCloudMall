package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.SearchHistory;
import com.honorcloudmall.product.mapper.SearchHistoryMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

public interface SearchHistoryService {
  public void log(Long userId, String keyword);
  public List<SearchHistory> recent(Long userId);
}
