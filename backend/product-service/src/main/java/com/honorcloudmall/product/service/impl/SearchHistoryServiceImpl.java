package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.domain.SearchHistory;
import com.honorcloudmall.product.mapper.SearchHistoryMapper;
import com.honorcloudmall.product.service.SearchHistoryService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SearchHistoryServiceImpl implements SearchHistoryService {
  private final SearchHistoryMapper searchHistoryMapper;

  public SearchHistoryServiceImpl(SearchHistoryMapper searchHistoryMapper) {
    this.searchHistoryMapper = searchHistoryMapper;
  }

  @Override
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

  @Override
  public List<SearchHistory> recent(Long userId) {
    return searchHistoryMapper.selectRecentByUser(userId, 20);
  }
}