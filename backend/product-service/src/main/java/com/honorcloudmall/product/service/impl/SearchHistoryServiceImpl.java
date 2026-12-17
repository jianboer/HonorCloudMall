package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.service.*;

import com.honorcloudmall.product.service.SearchHistoryService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.SearchHistory;
import com.honorcloudmall.product.mapper.SearchHistoryMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SearchHistoryServiceImpl implements SearchHistoryService {
  private final SearchHistoryMapper searchHistoryMapper;

  public SearchHistoryServiceImpl(SearchHistoryMapper searchHistoryMapper) {
    this.searchHistoryMapper = searchHistoryMapper;
  }

  public void log(Long userId, String keyword) {
    if (userId == null || keyword == null || keyword.isBlank()) {
      return;
    }
    SearchHistory row = new SearchHistory();
    row.setUserId(userId);
    row.setKeyword(keyword.trim());
    row.setCreatedAt(LocalDateTime.now());
    searchHistoryMapper.insert(row);
  }

  public List<SearchHistory> recent(Long userId) {
    return searchHistoryMapper.selectList(new LambdaQueryWrapper<SearchHistory>()
        .eq(SearchHistory::getUserId, userId).orderByDesc(SearchHistory::getId).last("LIMIT 20"));
  }
}