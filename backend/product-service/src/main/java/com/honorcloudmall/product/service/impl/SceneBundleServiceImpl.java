package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.SceneBundle;
import com.honorcloudmall.product.domain.SceneBundleItem;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.SceneBundleDto;
import com.honorcloudmall.product.dto.SceneBundleItemDto;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SceneBundleItemMapper;
import com.honorcloudmall.product.mapper.SceneBundleMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.service.SceneBundleService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SceneBundleServiceImpl implements SceneBundleService {
  private final SceneBundleMapper bundleMapper;
  private final SceneBundleItemMapper itemMapper;
  private final SkuMapper skuMapper;
  private final ProductMapper productMapper;

  public SceneBundleServiceImpl(
      SceneBundleMapper bundleMapper,
      SceneBundleItemMapper itemMapper,
      SkuMapper skuMapper,
      ProductMapper productMapper) {
    this.bundleMapper = bundleMapper;
    this.itemMapper = itemMapper;
    this.skuMapper = skuMapper;
    this.productMapper = productMapper;
  }

  @Override
  public List<SceneBundleDto> listActive() {
    List<SceneBundle> bundles = bundleMapper.selectActive();
    List<SceneBundleDto> out = new ArrayList<>();
    for (SceneBundle b : bundles) {
      out.add(toDto(b));
    }
    return out;
  }

  @Override
  public SceneBundleDto getByCode(String code) {
    SceneBundle b = bundleMapper.selectByCode(code);
    if (b == null || b.getStatus() == null || b.getStatus() != 1) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "场景套装不存在");
    }
    return toDto(b);
  }

  @Override
  public List<SceneBundleItemDto> itemsForCart(Long bundleId) {
    SceneBundle b = bundleMapper.selectById(bundleId);
    if (b == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "场景套装不存在");
    }
    return toDto(b).items();
  }

  private SceneBundleDto toDto(SceneBundle b) {
    List<SceneBundleItem> items = itemMapper.selectByBundleId(b.getId());
    List<SceneBundleItemDto> lines = new ArrayList<>();
    for (SceneBundleItem it : items) {
      Sku sku = skuMapper.selectById(it.getSkuId());
      String name = sku != null ? sku.getSkuName() : "SKU " + it.getSkuId();
      if (sku != null) {
        Product p = productMapper.selectById(sku.getProductId());
        if (p != null) {
          name = p.getName() + " · " + name;
        }
      }
      lines.add(new SceneBundleItemDto(it.getSkuId(), name, it.getQuantity()));
    }
    return new SceneBundleDto(b.getId(), b.getCode(), b.getTitle(), b.getSubtitle(), b.getCoverUrl(), b.getBundlePrice(), lines);
  }
}