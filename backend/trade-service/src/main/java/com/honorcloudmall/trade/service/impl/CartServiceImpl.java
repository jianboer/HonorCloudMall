package com.honorcloudmall.trade.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.InventoryClient;
import com.honorcloudmall.trade.client.ProductClient;
import com.honorcloudmall.trade.client.dto.RemoteProductDetail;
import com.honorcloudmall.trade.client.dto.RemoteSku;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import com.honorcloudmall.trade.domain.CartItem;
import com.honorcloudmall.trade.dto.CartAddRequest;
import com.honorcloudmall.trade.dto.CartLineDto;
import com.honorcloudmall.trade.mapper.CartItemMapper;
import com.honorcloudmall.trade.service.CartService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CartServiceImpl implements CartService {
  private static final int MAX_CART_LINE_QTY = 99;

  private final CartItemMapper cartItemMapper;
  private final ProductClient productClient;
  private final InventoryClient inventoryClient;

  public CartServiceImpl(
      CartItemMapper cartItemMapper,
      ProductClient productClient,
      InventoryClient inventoryClient) {
    this.cartItemMapper = cartItemMapper;
    this.productClient = productClient;
    this.inventoryClient = inventoryClient;
  }

  @Override
  public void addCart(Long userId, Long skuId, int quantity) {
    ensureCartQuantity(quantity);
    CartItem existing = cartItemMapper.selectByUserIdAndSkuId(userId, skuId);
    if (existing == null) {
      CartItem item = new CartItem();
      item.setUserId(userId);
      item.setSkuId(skuId);
      item.setQuantity(quantity);
      cartItemMapper.insert(item);
    } else {
      int next = existing.getQuantity() + quantity;
      if (next > MAX_CART_LINE_QTY) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "单 SKU 购物车数量不能超过 " + MAX_CART_LINE_QTY);
      }
      existing.setQuantity(next);
      cartItemMapper.updateById(existing);
    }
  }

  @Override
  public void updateCart(Long userId, Long skuId, int quantity) {
    ensureCartQuantity(quantity);
    CartItem existing = cartItemMapper.selectByUserIdAndSkuId(userId, skuId);
    if (existing == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "购物车条目不存在");
    }
    existing.setQuantity(quantity);
    cartItemMapper.updateById(existing);
  }

  @Override
  public void removeCart(Long userId, Long skuId) {
    cartItemMapper.deleteByUserIdAndSkuId(userId, skuId);
  }

  @Override
  public void mergeCart(Long userId, List<CartAddRequest> lines) {
    if (lines == null) {
      return;
    }
    for (var line : lines) {
      if (line.skuId() != null && line.quantity() != null) {
        addCart(userId, line.skuId(), line.quantity());
      }
    }
  }

  @Override
  public List<CartItem> cart(Long userId) {
    return cartItemMapper.selectByUserId(userId);
  }

  @Override
  public int cartCount(Long userId) {
    return cart(userId).stream().mapToInt(CartItem::getQuantity).sum();
  }

  @Override
  public List<CartLineDto> cartDetails(Long userId) {
    List<CartLineDto> lines = new ArrayList<>();
    for (CartItem item : cart(userId)) {
      try {
        RemoteSku sku = unwrap(productClient.getSku(item.getSkuId()), "商品服务不可用");
        RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
        RemoteStock stock = unwrap(inventoryClient.getStock(item.getSkuId()), "库存服务不可用");
        boolean valid = stock.getAvailable() >= item.getQuantity();
        String reason = valid ? null : "库存不足";
        lines.add(new CartLineDto(
            item.getSkuId(), item.getQuantity(), sku.getSkuName(), sku.getPrice(), product.getName(), valid, reason));
      } catch (BusinessException ex) {
        lines.add(new CartLineDto(item.getSkuId(), item.getQuantity(), null, null, null, false, ex.getMessage()));
      }
    }
    return lines;
  }

  @Override
  public void clearCart(Long userId, List<Long> skuIds) {
    if (skuIds != null && !skuIds.isEmpty()) {
      cartItemMapper.deleteByUserIdAndSkuIds(userId, skuIds);
    } else {
      cartItemMapper.deleteByUserId(userId);
    }
  }

  private static void ensureCartQuantity(int quantity) {
    if (quantity <= 0 || quantity > MAX_CART_LINE_QTY) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "数量须为 1～" + MAX_CART_LINE_QTY);
    }
  }

  private <T> T unwrap(ApiResponse<T> response, String fallback) {
    if (response == null) {
      throw new BusinessException(ErrorCodes.INTERNAL, fallback);
    }
    if (response.code() != 0) {
      throw new BusinessException(response.code(), response.message());
    }
    return response.data();
  }
}
