package com.honorcloudmall.product.service;
import com.honorcloudmall.product.dto.CompareSummaryDto;
import com.honorcloudmall.product.dto.ProductDetailDto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

public interface CompareInsightService {
  CompareSummaryDto summarize(List<Long> productIds);
}
