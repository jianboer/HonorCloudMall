package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.SearchHistory;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

public interface SearchHistoryService {
  void log(Long userId, String keyword);

  List<SearchHistory> recent(Long userId);
}
