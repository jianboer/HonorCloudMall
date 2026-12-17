package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.PreferenceArea;
import com.honorcloudmall.product.domain.PreferenceAreaProduct;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.dto.PreferenceAreaDto;
import com.honorcloudmall.product.mapper.PreferenceAreaMapper;
import com.honorcloudmall.product.mapper.PreferenceAreaProductMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.service.PreferenceAreaService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenceAreaServiceImpl implements PreferenceAreaService {
  private final PreferenceAreaMapper areaMapper;
  private final PreferenceAreaProductMapper linkMapper;
  private final ProductMapper productMapper;

  public PreferenceAreaServiceImpl(
      PreferenceAreaMapper areaMapper,
      PreferenceAreaProductMapper linkMapper,
      ProductMapper productMapper) {
    this.areaMapper = areaMapper;
    this.linkMapper = linkMapper;
    this.productMapper = productMapper;
  }

  @Override
  public List<PreferenceAreaDto> listActive() {
    List<PreferenceArea> areas = areaMapper.selectActiveOrdered();
    List<PreferenceAreaDto> out = new ArrayList<>();
    for (PreferenceArea area : areas) {
      out.add(toDto(area));
    }
    return out;
  }

  @Override
  public List<PreferenceArea> listAll() {
    return areaMapper.selectAllOrdered();
  }

  @Override
  @Transactional
  public Long saveArea(PreferenceArea area, List<Long> productIds) {
    if (area.getStatus() == null) {
      area.setStatus(1);
    }
    if (area.getSortOrder() == null) {
      area.setSortOrder(0);
    }
    if (area.getId() == null) {
      areaMapper.insert(area);
    } else {
      areaMapper.updateById(area);
      linkMapper.deleteByAreaId(area.getId());
    }
    if (productIds != null) {
      int sort = 0;
      for (Long pid : productIds) {
        if (pid == null) {
          continue;
        }
        PreferenceAreaProduct link = new PreferenceAreaProduct();
        link.setAreaId(area.getId());
        link.setProductId(pid);
        link.setSortOrder(sort++);
        linkMapper.insert(link);
      }
    }
    return area.getId();
  }

  @Override
  public void deleteArea(Long id) {
    areaMapper.deleteById(id);
    linkMapper.deleteByAreaId(id);
  }

  @Override
  public PreferenceArea require(Long id) {
    PreferenceArea area = areaMapper.selectById(id);
    if (area == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "优选专区不存在");
    }
    return area;
  }

  private PreferenceAreaDto toDto(PreferenceArea area) {
    List<PreferenceAreaProduct> links = linkMapper.selectByAreaIdOrdered(area.getId());
    List<Product> products = new ArrayList<>();
    for (PreferenceAreaProduct link : links) {
      Product p = productMapper.selectById(link.getProductId());
      if (p != null && p.getStatus() != null && p.getStatus() == 1) {
        products.add(p);
      }
    }
    return new PreferenceAreaDto(area.getId(), area.getName(), area.getSubtitle(), area.getImageUrl(), products);
  }
}