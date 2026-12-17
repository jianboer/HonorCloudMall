# 远程压测与鲁棒性测试

脚本面向**已经部署好的网关**（默认 `8080`），测试机只需要能访问该地址。开发者本机起不来全套微服务时，把仓库拉下来，对远程 `GATEWAY_URL` 跑即可。

## 准备

- Python **3.8+**（只用标准库，无需 pip）
- 可选：[k6](https://k6.io/)
- 目标环境网关已启动，种子账号可用：`buyer1` / `merchant1` / `admin`，密码 `123456`

把下面的 `http://HOST:8080` 换成实际网关，例如公网 IP、内网穿透或同学机器。

## 一键跑（推荐）

```bash
export GATEWAY_URL=http://HOST:8080
chmod +x deploy/scripts/run-loadtest.sh
./deploy/scripts/run-loadtest.sh --suite all --report loadtest-report.json
```

HTTPS 自签证书加 `--insecure`。

只跑部分套件：

```bash
./deploy/scripts/run-loadtest.sh --base "$GATEWAY_URL" --suite smoke,authz,concurrency
```

限流突发（会打出 429，**共享演示环境请先沟通**）：

```bash
./deploy/scripts/run-loadtest.sh --base "$GATEWAY_URL" --suite ratelimit --burst --workers 40
```

退出码：`0` 无 FAIL；`1` 有失败项；`2` 连不上网关或参数错误。详细结果见 `loadtest-report.json`。

## 套件说明

| suite | 测什么 |
|-------|--------|
| `smoke` | 首页/商品/搜索、三角色登录、解析 SKU、准备地址 |
| `authz` | 未登录、伪造 JWT、伪造 `X-User-Id`、角色越权、订单 IDOR、内部钱包接口是否对外暴露 |
| `malformed` | 坏 JSON / 非数字路径参数应 **HTTP 400**（勿 500「系统繁忙」）、空 body、超大分页、非法数量、缺幂等键、负充值 |
| `injection` | SQL/XSS/路径/超长关键词、登录注入、备注 XSS、CRLF 头 |
| `idempotency` | 充值/下单/支付/领券同一幂等键重放 |
| `concurrency` | 并发浏览、加购、同账号下单锁、同单并发支付、秒杀抢购、并发注册、refreshToken 一次性 |
| `business` | 售后缺键、部分退款超实付、Mock 回调是否公开、送礼预算、规格占比 |
| `ratelimit` | 需 `--burst`：登录突发、120 路公开读、突发后存活 |

`WARN` 表示行为可疑或依赖环境（例如当前没有进行中秒杀、售后需先发货），**不一定是缺陷**。`FAIL` 需要对照报告里的 HTTP 状态与 `message`。

## k6（可选）

```bash
k6 run -e GATEWAY_URL=http://HOST:8080 deploy/scripts/k6-smoke.js
k6 run -e GATEWAY_URL=http://HOST:8080 -e VUS=30 -e DURATION=40s deploy/scripts/k6-concurrency.js
k6 run -e GATEWAY_URL=http://HOST:8080 deploy/scripts/k6-robustness.js
```

## 注意

- 脚本会注册少量临时账号（用户名前缀 `lt`），并可能创建后立刻取消的待支付订单；支付成功的压测单会留在库里。
- 并发下单依赖交易服务 Redis 锁；若 Redis 未就绪，可能出现 WARN。
- 不要对生产真实用户数据开 `--burst`。
- 本套件是**对自有课设环境的防护性测试**，请只打约定的 `GATEWAY_URL`。

停服、熔断、Outbox 补偿等需要操作机器本身的演练，见 [chaos-demo.md](./chaos-demo.md)。
