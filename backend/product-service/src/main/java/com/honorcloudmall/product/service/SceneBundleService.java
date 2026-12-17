package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.SceneBundle;
import com.honorcloudmall.product.domain.SceneBundleItem;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.SceneBundleDto;
import com.honorcloudmall.product.dto.SceneBundleItemDto;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

public interface SceneBundleService {
  List<SceneBundleDto> listActive();

  SceneBundleDto getByCode(String code);

  List<SceneBundleItemDto> itemsForCart(Long bundleId);
}
