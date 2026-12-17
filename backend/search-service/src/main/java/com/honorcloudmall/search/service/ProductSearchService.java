package com.honorcloudmall.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.ProductCatalogClient;
import com.honorcloudmall.search.client.dto.RemoteCatalogProduct;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.mapper.SearchProductIndexMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface ProductSearchService {
  public int importAll();
  public void syncProductById(Long productId);
  public void removeProduct(Long productId);
}
