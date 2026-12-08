# HonorCloudMall API 概览

网关前缀：`http://localhost:8080`

## 身份认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录 |

## 用户

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/users/me` | 个人资料 |
| PUT | `/api/users/me` | 更新资料 |
| PUT | `/api/users/me/password` | 修改密码 |
| CRUD | `/api/users/addresses` | 收货地址 |
| GET/POST/DELETE | `/api/users/favorites/{productId}` | 收藏 |

## 商品

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/products` | 分页列表 |
| GET | `/api/products/{id}` | 详情 |
| GET | `/api/products/banners` | 轮播图 |
| GET/POST | `/api/products/{id}/reviews` | 评价 |

## 交易

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/trade/cart/details` | 购物车明细 |
| POST | `/api/trade/orders` | 下单（body: couponCode, addressId, remark） |
| POST | `/api/trade/orders/{id}/pay` | 支付 |
| POST | `/api/trade/orders/{id}/cancel` | 取消 |
| POST | `/api/trade/orders/{id}/confirm` | 确认收货 |

## 管理端（需 ADMIN）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/trade/admin/stats` | 订单统计 |
| GET | `/api/trade/admin/orders` | 订单列表 |
| POST | `/api/trade/admin/orders/{id}/ship` | 发货 |
| GET | `/api/aftersale/admin/requests` | 售后列表 |
| GET | `/api/users/admin/list` | 用户列表 |

统一响应：`{ "code": 0, "message": "success", "data": ... }`