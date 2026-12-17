package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.PreferenceArea;
import com.honorcloudmall.product.domain.PreferenceAreaProduct;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.dto.PreferenceAreaDto;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

public interface PreferenceAreaService {
  List<PreferenceAreaDto> listActive();

  List<PreferenceArea> listAll();

  Long saveArea(PreferenceArea area, List<Long> productIds);

  void deleteArea(Long id);

  PreferenceArea require(Long id);
}
