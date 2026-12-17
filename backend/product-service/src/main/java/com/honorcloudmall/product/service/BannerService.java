package com.honorcloudmall.product.service;

import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.dto.BannerSaveRequest;
import java.util.List;

public interface BannerService {

  List<Banner> activeList(Long shopId);

  Long save(BannerSaveRequest request, Long shopId);
}