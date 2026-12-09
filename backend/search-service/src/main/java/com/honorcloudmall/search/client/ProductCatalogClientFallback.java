package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.RemoteCatalogProduct;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProductCatalogClientFallback implements ProductCatalogClient {
  @Override
  public ApiResponse<PageResult<RemoteCatalogProduct>> catalogPage(int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用，无法重建索引");
  }

  @Override
  public ApiResponse<RemoteCatalogProduct> catalogProduct(Long productId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }
}