package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products/upload")
public class UploadController {
  @Value("${honor.upload.dir:uploads}")
  private String uploadDir;

  @PostMapping
  public ApiResponse<String> upload(MultipartFile file) throws IOException {
    if (file == null || file.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "文件为空");
    }
    if (file.getSize() > 5 * 1024 * 1024) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "文件不能超过 5MB");
    }
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "仅支持图片上传");
    }
    Path dir = Path.of(uploadDir);
    Files.createDirectories(dir);
    String ext = "";
    String original = file.getOriginalFilename();
    if (original != null && original.contains(".")) {
      ext = original.substring(original.lastIndexOf('.'));
    }
    String name = UUID.randomUUID() + ext;
    Path target = dir.resolve(name);
    Files.copy(file.getInputStream(), target);
    return ApiResponse.ok("/uploads/" + name);
  }
}