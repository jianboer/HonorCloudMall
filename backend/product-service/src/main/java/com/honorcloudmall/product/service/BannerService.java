package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.dto.BannerSaveRequest;
import com.honorcloudmall.product.mapper.BannerMapper;
import java.util.List;
import org.springframework.stereotype.Service;

public interface BannerService {
  public List<Banner> activeList(Long shopId);
  public Long save(BannerSaveRequest request, Long shopId);
}
