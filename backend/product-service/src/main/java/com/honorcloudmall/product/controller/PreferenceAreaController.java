package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.product.domain.PreferenceArea;
import com.honorcloudmall.product.dto.PreferenceAreaDto;
import com.honorcloudmall.product.service.PreferenceAreaService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home/preference-areas")
public class PreferenceAreaController {
  private final PreferenceAreaService preferenceAreaService;

  public PreferenceAreaController(PreferenceAreaService preferenceAreaService) {
    this.preferenceAreaService = preferenceAreaService;
  }

  @GetMapping
  public ApiResponse<List<PreferenceAreaDto>> list() {
    return ApiResponse.ok(preferenceAreaService.listActive());
  }

  @GetMapping("/admin")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<List<PreferenceArea>> adminList() {
    return ApiResponse.ok(preferenceAreaService.listAll());
  }

  @PostMapping("/admin")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@RequestBody Map<String, Object> body) {
    PreferenceArea area = new PreferenceArea();
    if (body.get("id") != null) {
      area.setId(Long.valueOf(body.get("id").toString()));
    }
    area.setName(String.valueOf(body.get("name")));
    area.setSubtitle(body.get("subtitle") != null ? String.valueOf(body.get("subtitle")) : "");
    area.setImageUrl(body.get("imageUrl") != null ? String.valueOf(body.get("imageUrl")) : "");
    if (body.get("sortOrder") != null) {
      area.setSortOrder(Integer.valueOf(body.get("sortOrder").toString()));
    }
    if (body.get("status") != null) {
      area.setStatus(Integer.valueOf(body.get("status").toString()));
    }
    @SuppressWarnings("unchecked")
    List<Number> raw = (List<Number>) body.get("productIds");
    List<Long> productIds = raw != null ? raw.stream().map(Number::longValue).toList() : List.of();
    return ApiResponse.ok(preferenceAreaService.saveArea(area, productIds));
  }

  @DeleteMapping("/admin")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Void> delete(@RequestParam Long id) {
    preferenceAreaService.deleteArea(id);
    return ApiResponse.ok();
  }
}