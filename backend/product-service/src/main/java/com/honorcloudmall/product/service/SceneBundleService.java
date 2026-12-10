package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.SceneBundle;
import com.honorcloudmall.product.domain.SceneBundleItem;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.SceneBundleDto;
import com.honorcloudmall.product.dto.SceneBundleItemDto;
import com.honorcloudmall.product.mapper.SceneBundleItemMapper;
import com.honorcloudmall.product.mapper.SceneBundleMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.mapper.ProductMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SceneBundleService {
  private final SceneBundleMapper bundleMapper;
  private final SceneBundleItemMapper itemMapper;
  private final SkuMapper skuMapper;
  private final ProductMapper productMapper;

  public SceneBundleService(
      SceneBundleMapper bundleMapper,
      SceneBundleItemMapper itemMapper,
      SkuMapper skuMapper,
      ProductMapper productMapper) {
    this.bundleMapper = bundleMapper;
    this.itemMapper = itemMapper;
    this.skuMapper = skuMapper;
    this.productMapper = productMapper;
  }

  public List<SceneBundleDto> listActive() {
    List<SceneBundle> bundles = bundleMapper.selectList(new LambdaQueryWrapper<SceneBundle>()
        .eq(SceneBundle::getStatus, 1));
    List<SceneBundleDto> out = new ArrayList<>();
    for (SceneBundle b : bundles) {
      out.add(toDto(b));
    }
    return out;
  }

  public SceneBundleDto getByCode(String code) {
    SceneBundle b = bundleMapper.selectOne(new LambdaQueryWrapper<SceneBundle>().eq(SceneBundle::getCode, code));
    if (b == null || b.getStatus() == null || b.getStatus() != 1) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "场景套装不存在");
    }
    return toDto(b);
  }

  public List<SceneBundleItemDto> itemsForCart(Long bundleId) {
    SceneBundle b = bundleMapper.selectById(bundleId);
    if (b == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "场景套装不存在");
    }
    return toDto(b).items();
  }

  private SceneBundleDto toDto(SceneBundle b) {
    List<SceneBundleItem> items = itemMapper.selectList(new LambdaQueryWrapper<SceneBundleItem>()
        .eq(SceneBundleItem::getBundleId, b.getId()));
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