#!/usr/bin/env python3
"""
HonorCloudMall 远程压测 / 并发 / 鲁棒性套件。

仅依赖 Python 3.8+ 标准库，可对任意已部署网关运行：
  python3 deploy/scripts/loadtest.py --base http://HOST:8080 --suite all

默认账号 buyer1 / merchant1 / admin，密码 123456。
报告写入当前目录 loadtest-report.json；存在 FAIL 时进程退出码为 1。
"""
from __future__ import annotations

import argparse
import json
import os
import random
import ssl
import sys
import time
import traceback
import uuid
from concurrent.futures import ThreadPoolExecutor, as_completed
from dataclasses import asdict, dataclass, field
from typing import Any, Callable, Optional
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode
from urllib.request import Request, urlopen


PASS, FAIL, WARN, SKIP = "PASS", "FAIL", "WARN", "SKIP"


@dataclass
class CaseResult:
    suite: str
    name: str
    status: str
    detail: str = ""
    http: Optional[int] = None
    elapsed_ms: int = 0


@dataclass
class HttpResp:
    status: int
    body: Any
    raw: str
    headers: dict
    error: str = ""


@dataclass
class Ctx:
    base: str
    timeout: float
    insecure: bool
    workers: int
    burst: bool
    results: list = field(default_factory=list)
    buyer: Optional[dict] = None
    merchant: Optional[dict] = None
    admin: Optional[dict] = None
    product_id: Optional[int] = None
    sku_id: Optional[int] = None
    address_id: Optional[int] = None


class Http:
    def __init__(self, ctx: Ctx):
        self.ctx = ctx
        self.ssl_ctx = ssl._create_unverified_context() if ctx.insecure else None

    def call(
        self,
        method: str,
        path: str,
        token: Optional[str] = None,
        json_body: Any = None,
        data: Optional[bytes] = None,
        headers: Optional[dict] = None,
        query: Optional[dict] = None,
        content_type: str = "application/json",
    ) -> HttpResp:
        url = self.ctx.base.rstrip("/") + path
        if query:
            url += ("&" if "?" in url else "?") + urlencode(query, doseq=True)
        hdrs = {"Accept": "application/json", "User-Agent": "HonorCloudMall-loadtest/1.0"}
        if token:
            hdrs["Authorization"] = f"Bearer {token}"
        if headers:
            hdrs.update(headers)
        payload = data
        if json_body is not None:
            payload = json.dumps(json_body, ensure_ascii=False).encode("utf-8")
            hdrs.setdefault("Content-Type", content_type)
        elif data is not None:
            hdrs.setdefault("Content-Type", content_type)
        req = Request(url, data=payload, headers=hdrs, method=method.upper())
        t0 = time.perf_counter()
        try:
            with urlopen(req, timeout=self.ctx.timeout, context=self.ssl_ctx) as resp:
                raw = resp.read().decode("utf-8", errors="replace")
                parsed = _parse(raw)
                return HttpResp(resp.status, parsed, raw, dict(resp.headers))
        except HTTPError as e:
            raw = e.read().decode("utf-8", errors="replace") if e.fp else ""
            return HttpResp(e.code, _parse(raw), raw, dict(e.headers or {}))
        except URLError as e:
            return HttpResp(0, None, "", {}, error=str(e.reason if hasattr(e, "reason") else e))
        except Exception as e:
            return HttpResp(0, None, "", {}, error=str(e))
        finally:
            _ = t0


def _parse(raw: str) -> Any:
    if not raw:
        return None
    try:
        return json.loads(raw)
    except json.JSONDecodeError:
        return raw


def _code(resp: HttpResp) -> Optional[int]:
    if isinstance(resp.body, dict) and "code" in resp.body:
        try:
            return int(resp.body["code"])
        except (TypeError, ValueError):
            return None
    return None


def _data(resp: HttpResp) -> Any:
    if isinstance(resp.body, dict):
        return resp.body.get("data")
    return None


def _msg(resp: HttpResp) -> str:
    if resp.error:
        return resp.error
    if isinstance(resp.body, dict):
        return str(resp.body.get("message") or "")
    return (resp.raw or "")[:200]


def record(ctx: Ctx, suite: str, name: str, status: str, detail: str = "", http: Optional[int] = None, elapsed_ms: int = 0):
    ctx.results.append(CaseResult(suite, name, status, detail, http, elapsed_ms))
    mark = {"PASS": "✓", "FAIL": "✗", "WARN": "!", "SKIP": "-"}.get(status, "?")
    extra = f"  {detail}" if detail else ""
    print(f"  [{mark} {status:4}] {name}{extra}")


def run_case(ctx: Ctx, suite: str, name: str, fn: Callable[[], tuple]):
    t0 = time.perf_counter()
    try:
        status, detail, http = fn()
    except Exception as e:
        status, detail, http = FAIL, f"exception: {e}", None
        traceback.print_exc()
    elapsed = int((time.perf_counter() - t0) * 1000)
    record(ctx, suite, name, status, detail, http, elapsed)


def login(http: Http, username: str, password: str = "123456") -> Optional[dict]:
    r = http.call("POST", "/api/auth/login", json_body={"username": username, "password": password})
    data = _data(r) or {}
    if r.status == 200 and _code(r) == 0 and data.get("token"):
        return data
    return None


def pick_sku(http: Http, ctx: Ctx) -> bool:
    r = http.call("GET", "/api/products", query={"page": 1, "size": 8, "sort": "sales"})
    records = (_data(r) or {}).get("records") if isinstance(_data(r), dict) else None
    if not records:
        return False
    for p in records:
        pid = p.get("id")
        if not pid:
            continue
        d = http.call("GET", f"/api/products/{pid}")
        detail = _data(d) or {}
        skus = detail.get("skus") or []
        if skus:
            ctx.product_id = int(pid)
            ctx.sku_id = int(skus[0]["id"])
            return True
    return False


def ensure_address(http: Http, ctx: Ctx) -> bool:
    token = ctx.buyer["token"]
    listed = http.call("GET", "/api/users/addresses", token=token)
    addrs = _data(listed) or []
    if isinstance(addrs, list) and addrs:
        ctx.address_id = int(addrs[0]["id"])
        return True
    body = {
        "receiverName": "压测收件人",
        "receiverPhone": "13800138000",
        "province": "广东",
        "city": "深圳",
        "district": "南山",
        "detail": f"压测地址 {uuid.uuid4().hex[:8]}",
        "asDefault": True,
    }
    created = http.call("POST", "/api/users/addresses", token=token, json_body=body)
    listed = http.call("GET", "/api/users/addresses", token=token)
    addrs = _data(listed) or []
    if isinstance(addrs, list) and addrs:
        ctx.address_id = int(addrs[0]["id"])
        return True
    return created.status in (200, 201) and ctx.address_id is not None


def add_cart(http: Http, token: str, sku_id: int, qty: int = 1) -> HttpResp:
    return http.call("POST", "/api/trade/cart", token=token, json_body={"skuId": sku_id, "quantity": qty})


# ---------- suites ----------

def suite_smoke(http: Http, ctx: Ctx):
    print("\n== smoke ==")

    def ping():
        r = http.call("GET", "/api/home/content")
        ok = r.status == 200 and _code(r) == 0
        return (PASS if ok else FAIL, f"status={r.status} code={_code(r)} {_msg(r)}", r.status)

    run_case(ctx, "smoke", "网关首页 /api/home/content", ping)

    def products():
        r = http.call("GET", "/api/products", query={"page": 1, "size": 10})
        recs = (_data(r) or {}).get("records") if isinstance(_data(r), dict) else None
        ok = r.status == 200 and recs is not None
        return (PASS if ok else FAIL, f"n={len(recs or [])} {_msg(r)}", r.status)

    run_case(ctx, "smoke", "商品分页", products)

    def search():
        r = http.call("GET", "/api/search/products", query={"q": "手机", "page": 1, "size": 5})
        ok = r.status == 200
        return (PASS if ok else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "smoke", "搜索接口", search)

    def login_buyer():
        data = login(http, "buyer1")
        if data:
            ctx.buyer = data
            return PASS, f"userId={data.get('userId')}", 200
        return FAIL, "buyer1 登录失败，后续用例可能跳过", None

    run_case(ctx, "smoke", "买家登录 buyer1", login_buyer)

    def login_merchant():
        data = login(http, "merchant1")
        if data:
            ctx.merchant = data
            return PASS, "ok", 200
        return WARN, "merchant1 登录失败", None

    run_case(ctx, "smoke", "商家登录 merchant1", login_merchant)

    def login_admin():
        data = login(http, "admin")
        if data:
            ctx.admin = data
            return PASS, "ok", 200
        return WARN, "admin 登录失败", None

    run_case(ctx, "smoke", "管理员登录 admin", login_admin)

    def sku():
        ok = pick_sku(http, ctx)
        return (PASS if ok else FAIL, f"product={ctx.product_id} sku={ctx.sku_id}", None)

    run_case(ctx, "smoke", "解析可用 SKU", sku)

    def addr():
        if not ctx.buyer:
            return SKIP, "未登录", None
        ok = ensure_address(http, ctx)
        return (PASS if ok else FAIL, f"addressId={ctx.address_id}", None)

    run_case(ctx, "smoke", "准备收货地址", addr)


def suite_authz(http: Http, ctx: Ctx):
    print("\n== authz / 越权 / 伪造 ==")

    def unauth_cart():
        r = http.call("GET", "/api/trade/cart")
        ok = r.status in (401, 403)
        return (PASS if ok else FAIL, f"期望 401/403，实际 {r.status} {_msg(r)}", r.status)

    run_case(ctx, "authz", "未登录访问购物车", unauth_cart)

    def unauth_orders():
        r = http.call("GET", "/api/trade/orders")
        ok = r.status in (401, 403)
        return (PASS if ok else FAIL, f"期望 401/403，实际 {r.status}", r.status)

    run_case(ctx, "authz", "未登录访问订单", unauth_orders)

    def fake_jwt():
        r = http.call("GET", "/api/users/me", token="totally.fake.jwt")
        ok = r.status in (401, 403)
        return (PASS if ok else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "authz", "伪造 JWT", fake_jwt)

    def spoof_header():
        r = http.call("GET", "/api/users/me", headers={"X-User-Id": "1", "X-User-Role": "ADMIN"})
        ok = r.status in (401, 403)
        return (PASS if ok else FAIL, f"无 JWT 仅伪造头 status={r.status}", r.status)

    run_case(ctx, "authz", "无票伪造 X-User-Id", spoof_header)

    def buyer_admin():
        if not ctx.buyer:
            return SKIP, "无买家 token", None
        r = http.call("GET", "/api/admin/health", token=ctx.buyer["token"])
        ok = r.status in (401, 403) or _code(r) in (401, 403)
        return (PASS if ok else FAIL, f"status={r.status} code={_code(r)} {_msg(r)}", r.status)

    run_case(ctx, "authz", "买家访问管理健康检查", buyer_admin)

    def merchant_admin():
        if not ctx.merchant:
            return SKIP, "无商家 token", None
        r = http.call("GET", "/api/users/admin/list", token=ctx.merchant["token"])
        ok = r.status in (401, 403) or _code(r) in (401, 403)
        return (PASS if ok else FAIL, f"status={r.status} code={_code(r)}", r.status)

    run_case(ctx, "authz", "商家访问用户管理", merchant_admin)

    def buyer_merchant_api():
        if not ctx.buyer:
            return SKIP, "无买家 token", None
        r = http.call("GET", "/api/merchant/orders", token=ctx.buyer["token"])
        # 网关可能放行后业务拒绝；只要不能当商家拉全店订单即可
        if r.status in (401, 403) or (_code(r) not in (0, None) and r.status < 500):
            return PASS, f"status={r.status} code={_code(r)}", r.status
        if _code(r) == 0:
            return FAIL, "买家拿到了商家订单列表", r.status
        return WARN, f"status={r.status} {_msg(r)}", r.status

    run_case(ctx, "authz", "买家调用商家订单接口", buyer_merchant_api)

    def jwt_spoof_userid():
        if not ctx.buyer:
            return SKIP, "无买家 token", None
        me = http.call("GET", "/api/users/me", token=ctx.buyer["token"])
        spoof = http.call(
            "GET",
            "/api/users/me",
            token=ctx.buyer["token"],
            headers={"X-User-Id": "1", "X-User-Role": "ADMIN"},
        )
        me_id = (_data(me) or {}).get("id") or (_data(me) or {}).get("userId")
        spoof_id = (_data(spoof) or {}).get("id") or (_data(spoof) or {}).get("userId")
        if me.status == 200 and spoof.status == 200 and me_id is not None and me_id == spoof_id:
            return PASS, f"网关按 JWT 覆盖身份 userId={me_id}", spoof.status
        if spoof.status in (401, 403):
            return PASS, "伪造角色被拒绝", spoof.status
        return FAIL, f"me={me_id} spoof={spoof_id} status={spoof.status}", spoof.status

    run_case(ctx, "authz", "已登录伪造 X-User-Id/Role", jwt_spoof_userid)

    def idor_orders():
        if not ctx.buyer:
            return SKIP, "无买家 token", None
        suffix = uuid.uuid4().hex[:8]
        a_name, b_name = f"lta{suffix}", f"ltb{suffix}"
        http.call("POST", "/api/auth/register", json_body={"username": a_name, "password": "123456", "nickname": "A"})
        http.call("POST", "/api/auth/register", json_body={"username": b_name, "password": "123456", "nickname": "B"})
        a = login(http, a_name)
        b = login(http, b_name)
        if not a or not b:
            return WARN, "注册压测账号失败，跳过 IDOR", None
        # B 下单一笔（若环境允许）
        ensure_ctx = Ctx(ctx.base, ctx.timeout, ctx.insecure, ctx.workers, ctx.burst)
        ensure_ctx.buyer = b
        pick_sku(http, ensure_ctx)
        ensure_address(http, ensure_ctx)
        order_id = None
        if ensure_ctx.sku_id and ensure_ctx.address_id:
            add_cart(http, b["token"], ensure_ctx.sku_id, 1)
            created = http.call(
                "POST",
                "/api/trade/orders",
                token=b["token"],
                json_body={"addressId": ensure_ctx.address_id, "skuIds": [ensure_ctx.sku_id]},
                headers={"X-Idempotent-Key": str(uuid.uuid4())},
            )
            data = _data(created) or {}
            order = data.get("order") if isinstance(data, dict) else None
            if order:
                order_id = order.get("id")
        if not order_id:
            # 退而求其次：扫一批 id，确认 A 读不到非本人订单详情
            mine = http.call("GET", "/api/trade/orders", token=a["token"], query={"page": 1, "size": 5})
            recs = (_data(mine) or {}).get("records") if isinstance(_data(mine), dict) else []
            foreign = None
            listed_b = http.call("GET", "/api/trade/orders", token=b["token"], query={"page": 1, "size": 5})
            recs_b = (_data(listed_b) or {}).get("records") if isinstance(_data(listed_b), dict) else []
            if recs_b:
                foreign = recs_b[0].get("id")
            if not foreign:
                return SKIP, "无法构造他人订单", None
            r = http.call("GET", f"/api/trade/orders/{foreign}", token=a["token"])
            if r.status in (401, 403, 404) or _code(r) not in (0, None):
                return PASS, f"A 读 B 订单被拒绝 status={r.status} code={_code(r)}", r.status
            if _code(r) == 0 and (_data(r) or {}).get("order", {}).get("userId") not in (a.get("userId"), None):
                return FAIL, "A 读到了 B 的订单详情", r.status
            return WARN, f"status={r.status} {_msg(r)}", r.status
        r = http.call("GET", f"/api/trade/orders/{order_id}", token=a["token"])
        if r.status in (401, 403, 404) or _code(r) not in (0, None):
            return PASS, f"跨用户读单被拒绝 orderId={order_id}", r.status
        owner = ((_data(r) or {}).get("order") or {}).get("userId")
        if owner and owner != a.get("userId"):
            return FAIL, f"IDOR：A 看到 userId={owner} 的订单", r.status
        return FAIL, f"跨用户读单返回成功 status={r.status}", r.status

    run_case(ctx, "authz", "订单水平越权 IDOR", idor_orders)

    def internal_wallet():
        # 网关把 /internal/ 当公开路径；探测是否未鉴权即可调内部钱包
        r = http.call(
            "POST",
            "/api/users/wallet/internal/pay",
            json_body={"userId": 2, "amount": 0.01, "refNo": "loadtest-probe"},
        )
        if r.status in (401, 403):
            return PASS, "内部钱包接口对外拒绝", r.status
        if r.status >= 500:
            return WARN, f"内部接口对外可达且 5xx: {r.status} {_msg(r)}", r.status
        return FAIL, f"内部钱包接口未鉴权可达 status={r.status} code={_code(r)} {_msg(r)}", r.status

    run_case(ctx, "authz", "内部钱包接口是否对外暴露", internal_wallet)

    def admin_ok():
        if not ctx.admin:
            return SKIP, "无 admin", None
        r = http.call("GET", "/api/admin/health", token=ctx.admin["token"])
        ok = r.status == 200
        return (PASS if ok else WARN, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "authz", "管理员健康检查可访问", admin_ok)


def suite_malformed(http: Http, ctx: Ctx):
    print("\n== malformed / 异常输入 ==")

    def bad_json():
        r = http.call("POST", "/api/auth/login", data=b"{not-json", content_type="application/json")
        # 期望明确 400，而不是笼统 500「系统繁忙」
        if r.status == 400 or _code(r) == 400:
            return PASS, f"status={r.status} code={_code(r)} {_msg(r)}", r.status
        if r.status >= 500:
            return FAIL, f"损坏 JSON 不应 5xx: status={r.status} {_msg(r)}", r.status
        return WARN, f"期望 HTTP/业务 400，实际 status={r.status} code={_code(r)}", r.status

    run_case(ctx, "malformed", "损坏 JSON 登录", bad_json)

    def empty_login():
        r = http.call("POST", "/api/auth/login", json_body={})
        ok = r.status < 500
        return (PASS if ok else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "malformed", "空 body 登录", empty_login)

    def huge_page():
        r = http.call("GET", "/api/products", query={"page": 1, "size": 99999})
        ok = r.status < 500
        return (PASS if ok else FAIL, f"status={r.status}", r.status)

    run_case(ctx, "malformed", "超大 page size", huge_page)

    def neg_page():
        r = http.call("GET", "/api/products", query={"page": -3, "size": 0})
        ok = r.status < 500
        return (PASS if ok else FAIL, f"status={r.status}", r.status)

    run_case(ctx, "malformed", "负页码 / size=0", neg_page)

    def bad_id():
        r = http.call("GET", "/api/products/not-a-number")
        if r.status == 400 or _code(r) == 400:
            return PASS, f"status={r.status} code={_code(r)} {_msg(r)}", r.status
        if r.status >= 500:
            return FAIL, f"非数字 ID 不应 5xx: status={r.status} {_msg(r)}", r.status
        return WARN, f"期望 HTTP/业务 400，实际 status={r.status} code={_code(r)}", r.status

    run_case(ctx, "malformed", "非数字商品 ID", bad_id)

    def missing_id():
        r = http.call("GET", "/api/products/999999999")
        ok = r.status < 500
        return (PASS if ok else FAIL, f"status={r.status} code={_code(r)}", r.status)

    run_case(ctx, "malformed", "不存在商品 ID", missing_id)

    def cart_qty():
        if not ctx.buyer or not ctx.sku_id:
            return SKIP, "缺登录或 SKU", None
        r = add_cart(http, ctx.buyer["token"], ctx.sku_id, 10000)
        ok = r.status < 500 and (_code(r) not in (0,) or r.status >= 400)
        if _code(r) == 0:
            return FAIL, "数量 10000 被接受（上限应为 99）", r.status
        return (PASS if r.status < 500 else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "malformed", "购物车超量", cart_qty)

    def cart_neg():
        if not ctx.buyer or not ctx.sku_id:
            return SKIP, "缺登录或 SKU", None
        r = add_cart(http, ctx.buyer["token"], ctx.sku_id, -1)
        if _code(r) == 0:
            return FAIL, "负数量被接受", r.status
        return (PASS if r.status < 500 else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "malformed", "购物车负数量", cart_neg)

    def no_idempotent():
        if not ctx.buyer or not ctx.address_id:
            return SKIP, "缺登录或地址", None
        r = http.call("POST", "/api/trade/orders", token=ctx.buyer["token"], json_body={"addressId": ctx.address_id})
        if _code(r) == 0:
            return FAIL, "无幂等键仍创建成功", r.status
        return (PASS if r.status < 500 else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "malformed", "下单缺少幂等键", no_idempotent)

    def recharge_neg():
        if not ctx.buyer:
            return SKIP, "无买家", None
        r = http.call(
            "POST",
            "/api/users/wallet/recharge",
            token=ctx.buyer["token"],
            json_body={"amount": -50},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        if _code(r) == 0:
            return FAIL, "负充值成功", r.status
        return (PASS if r.status < 500 else FAIL, f"status={r.status} {_msg(r)}", r.status)

    run_case(ctx, "malformed", "钱包负金额充值", recharge_neg)

    def review_no_buy():
        if not ctx.buyer or not ctx.product_id:
            return SKIP, "缺数据", None
        r = http.call(
            "POST",
            f"/api/products/{ctx.product_id}/reviews",
            token=ctx.buyer["token"],
            json_body={"rating": 5, "content": "loadtest review"},
        )
        # 未购买应失败；若种子账号已买过则可能成功，记 WARN
        if r.status >= 500:
            return FAIL, f"5xx {_msg(r)}", r.status
        if _code(r) == 0:
            return WARN, "评价成功（演示账号可能已购买过该商品）", r.status
        return PASS, f"未购评价被拒绝 {_msg(r)}", r.status

    run_case(ctx, "malformed", "评价鉴权/已购校验", review_no_buy)


def suite_injection(http: Http, ctx: Ctx):
    print("\n== injection / XSS / 异常字符 ==")
    payloads = [
        "' OR '1'='1",
        "1; DROP TABLE users;--",
        "<script>alert(1)</script>",
        "../../etc/passwd",
        "%00%0d%0a",
        "{{7*7}}",
        "${jndi:ldap://127.0.0.1/a}",
        "手机'\"<>&",
        "A" * 2000,
    ]

    def search_payloads():
        bad = []
        for p in payloads:
            r = http.call("GET", "/api/products", query={"keyword": p, "page": 1, "size": 5})
            if r.status >= 500 or r.status == 0:
                bad.append(f"{p[:24]!r}->{r.status}")
            r2 = http.call("GET", "/api/search/products", query={"q": p, "page": 1, "size": 5})
            if r2.status >= 500 or r2.status == 0:
                bad.append(f"search {p[:24]!r}->{r2.status}")
        if bad:
            return FAIL, "; ".join(bad[:8]), None
        return PASS, f"{len(payloads)} 组 payload 均未 5xx", 200

    run_case(ctx, "injection", "搜索/列表注入与超长关键词", search_payloads)

    def login_inject():
        r = http.call("POST", "/api/auth/login", json_body={"username": "admin'--", "password": "' OR 1=1 --"})
        if r.status >= 500:
            return FAIL, f"5xx {_msg(r)}", r.status
        if _code(r) == 0:
            return FAIL, "注入登录成功", r.status
        return PASS, f"拒绝 status={r.status}", r.status

    run_case(ctx, "injection", "登录 SQL 注入尝试", login_inject)

    def remark_xss():
        if not ctx.buyer or not ctx.sku_id or not ctx.address_id:
            return SKIP, "缺数据", None
        add_cart(http, ctx.buyer["token"], ctx.sku_id, 1)
        r = http.call(
            "POST",
            "/api/trade/orders",
            token=ctx.buyer["token"],
            json_body={
                "addressId": ctx.address_id,
                "skuIds": [ctx.sku_id],
                "remark": "<img src=x onerror=alert(1)>" + ("测" * 50),
            },
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        if r.status >= 500:
            return FAIL, f"XSS 备注导致 5xx {_msg(r)}", r.status
        # 创建成功则尽量取消，避免堆积待支付单
        data = _data(r) or {}
        order = data.get("order") if isinstance(data, dict) else None
        if order and order.get("id"):
            http.call("POST", f"/api/trade/orders/{order['id']}/cancel", token=ctx.buyer["token"])
        return PASS, f"status={r.status} code={_code(r)}", r.status

    run_case(ctx, "injection", "订单备注 XSS / 长文本", remark_xss)

    def header_crlf():
        r = http.call("GET", "/api/home/content", headers={"X-Trace-Id": "abc\r\nX-Injected: 1"})
        # urllib 可能直接拒绝非法头
        if r.status == 0 and "header" in (r.error or "").lower():
            return PASS, f"客户端拒绝非法头: {r.error}", None
        ok = r.status < 500
        return (PASS if ok else FAIL, f"status={r.status}", r.status)

    run_case(ctx, "injection", "Trace 头 CRLF", header_crlf)


def suite_idempotency(http: Http, ctx: Ctx):
    print("\n== idempotency ==")

    def recharge_replay():
        if not ctx.buyer:
            return SKIP, "无买家", None
        key = str(uuid.uuid4())
        before = http.call("GET", "/api/users/wallet", token=ctx.buyer["token"])
        bal0 = float((_data(before) or {}).get("balance") or 0)
        r1 = http.call(
            "POST",
            "/api/users/wallet/recharge",
            token=ctx.buyer["token"],
            json_body={"amount": 1},
            headers={"X-Idempotent-Key": key},
        )
        r2 = http.call(
            "POST",
            "/api/users/wallet/recharge",
            token=ctx.buyer["token"],
            json_body={"amount": 1},
            headers={"X-Idempotent-Key": key},
        )
        after = http.call("GET", "/api/users/wallet", token=ctx.buyer["token"])
        bal1 = float((_data(after) or {}).get("balance") or 0)
        delta = round(bal1 - bal0, 2)
        if _code(r1) != 0:
            return WARN, f"首次充值失败 {_msg(r1)}", r1.status
        if delta > 1.01:
            return FAIL, f"相同幂等键充值两次，余额 +{delta}（r2={_msg(r2)}）", r2.status
        return PASS, f"余额增量 {delta}；二次 {_msg(r2) or r2.status}", r2.status

    run_case(ctx, "idempotency", "钱包充值幂等重放", recharge_replay)

    def order_replay():
        if not ctx.buyer or not ctx.sku_id or not ctx.address_id:
            return SKIP, "缺数据", None
        add_cart(http, ctx.buyer["token"], ctx.sku_id, 1)
        key = str(uuid.uuid4())
        body = {"addressId": ctx.address_id, "skuIds": [ctx.sku_id], "remark": "idem-loadtest"}
        r1 = http.call("POST", "/api/trade/orders", token=ctx.buyer["token"], json_body=body, headers={"X-Idempotent-Key": key})
        r2 = http.call("POST", "/api/trade/orders", token=ctx.buyer["token"], json_body=body, headers={"X-Idempotent-Key": key})
        id1 = ((_data(r1) or {}).get("order") or {}).get("id")
        id2 = ((_data(r2) or {}).get("order") or {}).get("id")
        if not id1:
            return WARN, f"首单失败 {_msg(r1)}", r1.status
        http.call("POST", f"/api/trade/orders/{id1}/cancel", token=ctx.buyer["token"])
        if id2 and id1 != id2:
            return FAIL, f"相同幂等键生成两单 {id1} vs {id2}", r2.status
        return PASS, f"两笔返回同一订单 {id1}", r2.status

    run_case(ctx, "idempotency", "下单幂等重放", order_replay)

    def pay_replay():
        if not ctx.buyer or not ctx.sku_id or not ctx.address_id:
            return SKIP, "缺数据", None
        add_cart(http, ctx.buyer["token"], ctx.sku_id, 1)
        created = http.call(
            "POST",
            "/api/trade/orders",
            token=ctx.buyer["token"],
            json_body={"addressId": ctx.address_id, "skuIds": [ctx.sku_id]},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        oid = ((_data(created) or {}).get("order") or {}).get("id")
        if not oid:
            return WARN, f"下单失败 {_msg(created)}", created.status
        key = str(uuid.uuid4())
        p1 = http.call("POST", f"/api/trade/orders/{oid}/pay", token=ctx.buyer["token"], query={"payChannel": "MOCK"}, headers={"X-Idempotent-Key": key})
        p2 = http.call("POST", f"/api/trade/orders/{oid}/pay", token=ctx.buyer["token"], query={"payChannel": "MOCK"}, headers={"X-Idempotent-Key": key})
        st = ((_data(http.call("GET", f"/api/trade/orders/{oid}", token=ctx.buyer["token"])) or {}).get("order") or {}).get("status")
        if _code(p1) != 0:
            http.call("POST", f"/api/trade/orders/{oid}/cancel", token=ctx.buyer["token"])
            return WARN, f"支付失败 {_msg(p1)}", p1.status
        if p2.status >= 500:
            return FAIL, f"重复支付 5xx {_msg(p2)}", p2.status
        return PASS, f"status={st} 二次支付 code={_code(p2)} {_msg(p2)}", p2.status

    run_case(ctx, "idempotency", "支付幂等重放", pay_replay)

    def coupon_replay():
        if not ctx.buyer:
            return SKIP, "无买家", None
        listed = http.call("GET", "/api/promotions/coupons")
        coupons = _data(listed) or []
        if not coupons:
            return SKIP, "无可领券", None
        code = coupons[0].get("code")
        key = str(uuid.uuid4())
        c1 = http.call("POST", f"/api/promotions/coupons/{code}/claim", token=ctx.buyer["token"], headers={"X-Idempotent-Key": key})
        c2 = http.call("POST", f"/api/promotions/coupons/{code}/claim", token=ctx.buyer["token"], headers={"X-Idempotent-Key": key})
        if c1.status >= 500 or c2.status >= 500:
            return FAIL, f"领券 5xx {c1.status}/{c2.status}", c2.status
        return PASS, f"首次 {_msg(c1) or c1.status} 二次 {_msg(c2) or c2.status}", c2.status

    run_case(ctx, "idempotency", "领券幂等重放", coupon_replay)


def _parallel(n: int, fn: Callable[[int], Any]) -> list:
    out = []
    with ThreadPoolExecutor(max_workers=max(1, n)) as pool:
        futs = [pool.submit(fn, i) for i in range(n)]
        for f in as_completed(futs):
            out.append(f.result())
    return out


def suite_concurrency(http: Http, ctx: Ctx):
    print("\n== concurrency ==")
    n = max(8, ctx.workers)

    def browse():
        def one(_i):
            return http.call("GET", "/api/products", query={"page": 1, "size": 10}).status

        t0 = time.perf_counter()
        statuses = _parallel(n, one)
        elapsed = time.perf_counter() - t0
        ok_n = sum(1 for s in statuses if s == 200)
        rate_n = sum(1 for s in statuses if s == 429)
        fail_n = sum(1 for s in statuses if s not in (200, 429) or s == 0)
        detail = f"n={n} 200={ok_n} 429={rate_n} other={fail_n} {elapsed:.2f}s"
        if fail_n:
            return FAIL, detail, None
        if ok_n == 0:
            return FAIL, detail, None
        return PASS, detail, 200

    run_case(ctx, "concurrency", f"{n} 路并发浏览商品", browse)

    def home_mix():
        paths = ["/api/home/content", "/api/home/hot-products", "/api/brands/recommend", "/api/promotions/full-reduction/rules"]

        def one(i):
            return http.call("GET", paths[i % len(paths)]).status

        statuses = _parallel(n, one)
        fail_n = sum(1 for s in statuses if s not in (200, 429))
        return (PASS if fail_n == 0 else FAIL, f"fail={fail_n} sample={statuses[:8]}", None)

    run_case(ctx, "concurrency", f"{n} 路混合公开读", home_mix)

    def cart_race():
        if not ctx.buyer or not ctx.sku_id:
            return SKIP, "缺登录或 SKU", None
        token = ctx.buyer["token"]
        sku = ctx.sku_id

        def one(_i):
            return add_cart(http, token, sku, 1)

        resps = _parallel(min(n, 20), one)
        fivexx = [r.status for r in resps if r.status >= 500 or r.status == 0]
        if fivexx:
            return FAIL, f"并发加购出现 {fivexx[:6]}", None
        details = http.call("GET", "/api/trade/cart/details", token=token)
        rows = _data(details) or []
        line = next((x for x in rows if x.get("skuId") == sku), None)
        qty = int(line.get("quantity") or 0) if line else 0
        if qty > 99:
            return FAIL, f"并发加购后数量 {qty} 超过 99", None
        return PASS, f"并发加购完成 qty={qty} ok={sum(1 for r in resps if _code(r)==0)}", 200

    run_case(ctx, "concurrency", "同 SKU 并发加购", cart_race)

    def order_lock():
        if not ctx.buyer or not ctx.sku_id or not ctx.address_id:
            return SKIP, "缺数据", None
        token = ctx.buyer["token"]
        add_cart(http, token, ctx.sku_id, 1)

        def one(i):
            return http.call(
                "POST",
                "/api/trade/orders",
                token=token,
                json_body={"addressId": ctx.address_id, "skuIds": [ctx.sku_id], "remark": f"conc-{i}"},
                headers={"X-Idempotent-Key": str(uuid.uuid4())},
            )

        resps = _parallel(8, one)
        created_ids = []
        conflict = 0
        other = []
        for r in resps:
            oid = ((_data(r) or {}).get("order") or {}).get("id") if _code(r) == 0 else None
            if oid:
                created_ids.append(oid)
            elif "正在创建订单" in _msg(r) or r.status == 409 or _code(r) == 409:
                conflict += 1
            elif r.status >= 500:
                other.append(f"5xx:{_msg(r)}")
            else:
                other.append(_msg(r) or str(r.status))
        for oid in created_ids:
            http.call("POST", f"/api/trade/orders/{oid}/cancel", token=token)
        uniq = len(set(created_ids))
        detail = f"created={uniq} lock_conflict={conflict} other={other[:4]}"
        if any(s.startswith("5xx") for s in other):
            return FAIL, detail, None
        # 同账号并发下单：理想情况成功单很少，冲突提示若干；若全部成功也不一定错（锁释放后串行），但 5xx 不行
        if uniq > 6:
            return WARN, detail + "（并发几乎全部落单，锁可能未生效）", None
        return PASS, detail, 200

    run_case(ctx, "concurrency", "同账号并发下单（Redis 锁）", order_lock)

    def pay_race():
        if not ctx.buyer or not ctx.sku_id or not ctx.address_id:
            return SKIP, "缺数据", None
        token = ctx.buyer["token"]
        add_cart(http, token, ctx.sku_id, 1)
        created = http.call(
            "POST",
            "/api/trade/orders",
            token=token,
            json_body={"addressId": ctx.address_id, "skuIds": [ctx.sku_id]},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        oid = ((_data(created) or {}).get("order") or {}).get("id")
        if not oid:
            return WARN, f"下单失败 {_msg(created)}", created.status

        def one(_i):
            return http.call(
                "POST",
                f"/api/trade/orders/{oid}/pay",
                token=token,
                query={"payChannel": "MOCK"},
                headers={"X-Idempotent-Key": str(uuid.uuid4())},
            )

        resps = _parallel(8, one)
        success = sum(1 for r in resps if _code(r) == 0)
        conflict = sum(
            1
            for r in resps
            if r.status == 409
            or _code(r) == 409
            or "正在支付" in _msg(r)
            or "重复支付" in _msg(r)
            or "不可支付" in _msg(r)
            or "已支付" in _msg(r)
        )
        fivexx = sum(1 for r in resps if r.status >= 500 or r.status == 0)
        detail_r = http.call("GET", f"/api/trade/orders/{oid}", token=token)
        st = ((_data(detail_r) or {}).get("order") or {}).get("status")
        detail = f"pay_ok={success} conflict={conflict} 5xx={fivexx} order_status={st}"
        if fivexx:
            return FAIL, detail, None
        if success > 1:
            return FAIL, detail + "（同一订单并发出现多次支付成功）", None
        if success == 0:
            return WARN, detail + "（无一成功，可能库存/环境问题）", None
        if st not in ("PAID", "SHIPPED", "COMPLETED", "REFUNDING", "REFUNDED"):
            return WARN, detail, None
        return PASS, detail, 200

    run_case(ctx, "concurrency", "同一订单并发支付", pay_race)

    def seckill_race():
        ongoing = http.call("GET", "/api/promotions/seckill/ongoing")
        acts = _data(ongoing) or []
        if not acts:
            return SKIP, "当前无进行中秒杀", None
        if not ctx.buyer:
            return SKIP, "无买家", None
        act_id = acts[0].get("id")
        token = ctx.buyer["token"]

        def one(_i):
            return http.call(
                "POST",
                f"/api/promotions/seckill/{act_id}/claim",
                token=token,
                headers={"X-Idempotent-Key": str(uuid.uuid4())},
            )

        resps = _parallel(min(n, 16), one)
        fivexx = sum(1 for r in resps if r.status >= 500 or r.status == 0)
        ok = sum(1 for r in resps if _code(r) == 0)
        limited = sum(1 for r in resps if r.status == 429)
        detail = f"activity={act_id} ok={ok} 429={limited} 5xx={fivexx}"
        if fivexx:
            return FAIL, detail, None
        if ok > 3:
            return WARN, detail + "（同用户多次抢到名额？）", None
        return PASS, detail, 200

    run_case(ctx, "concurrency", "秒杀并发抢购", seckill_race)

    def register_race():
        def one(i):
            name = f"ltc{uuid.uuid4().hex[:10]}{i}"
            return http.call("POST", "/api/auth/register", json_body={"username": name, "password": "123456", "nickname": "c"})

        resps = _parallel(min(n, 12), one)
        fivexx = sum(1 for r in resps if r.status >= 500 or r.status == 0)
        ok = sum(1 for r in resps if _code(r) == 0)
        if fivexx:
            return FAIL, f"注册 5xx={fivexx} ok={ok}", None
        return PASS, f"ok={ok}/{len(resps)}", 200

    run_case(ctx, "concurrency", "并发注册不同用户", register_race)

    def refresh_race():
        if not ctx.buyer or not ctx.buyer.get("refreshToken"):
            return SKIP, "无 refreshToken", None
        rt = ctx.buyer["refreshToken"]

        def one(_i):
            return http.call("POST", "/api/auth/refresh", json_body={"refreshToken": rt})

        resps = _parallel(8, one)
        success = [r for r in resps if _code(r) == 0 and (_data(r) or {}).get("token")]
        fivexx = sum(1 for r in resps if r.status >= 500 or r.status == 0)
        if fivexx:
            return FAIL, f"refresh 5xx={fivexx}", None
        # refresh 为一次性消费：应至多 1 次成功
        if len(success) > 1:
            return FAIL, f"同一 refreshToken 并发成功 {len(success)} 次（应最多 1 次）", None
        # 刷新后 buyer token 可能失效，重新登录
        ctx.buyer = login(http, "buyer1") or ctx.buyer
        return PASS, f"success={len(success)} others={[(_code(r), _msg(r)[:40]) for r in resps if r not in success][:3]}", 200

    run_case(ctx, "concurrency", "同一 refreshToken 并发续期", refresh_race)


def suite_business(http: Http, ctx: Ctx):
    print("\n== business robustness ==")

    def aftersale_missing_key():
        if not ctx.buyer:
            return SKIP, "无买家", None
        r = http.call(
            "POST",
            "/api/aftersale/requests",
            token=ctx.buyer["token"],
            json_body={"orderNo": "O-NOT-EXIST", "reason": "压测", "refundType": "FULL"},
        )
        if r.status >= 500:
            return FAIL, f"5xx {_msg(r)}", r.status
        return PASS, f"status={r.status} {_msg(r)}", r.status

    run_case(ctx, "business", "售后缺少幂等键 / 假订单号", aftersale_missing_key)

    def partial_over_price():
        if not ctx.buyer or not ctx.sku_id or not ctx.address_id:
            return SKIP, "缺数据", None
        token = ctx.buyer["token"]
        add_cart(http, token, ctx.sku_id, 1)
        created = http.call(
            "POST",
            "/api/trade/orders",
            token=token,
            json_body={"addressId": ctx.address_id, "skuIds": [ctx.sku_id]},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        order = (_data(created) or {}).get("order") or {}
        oid, ono, pay = order.get("id"), order.get("orderNo"), float(order.get("payAmount") or 0)
        if not oid:
            return WARN, f"下单失败 {_msg(created)}", created.status
        paid = http.call(
            "POST",
            f"/api/trade/orders/{oid}/pay",
            token=token,
            query={"payChannel": "MOCK"},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        if _code(paid) != 0:
            http.call("POST", f"/api/trade/orders/{oid}/cancel", token=token)
            return WARN, f"支付失败，无法测售后 {_msg(paid)}", paid.status
        amount = round(pay + 20, 2) if pay else 999
        r = http.call(
            "POST",
            "/api/aftersale/requests",
            token=token,
            json_body={"orderNo": ono, "reason": "压测部分退款超原价", "refundType": "PARTIAL", "refundAmount": amount},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        if r.status >= 500:
            return FAIL, f"5xx {_msg(r)}", r.status
        if _code(r) == 0:
            return PASS, f"部分退款 ¥{amount}（实付 ¥{pay}）可提交", r.status
        # 资格可能要求已收货
        return WARN, f"未建成售后：{_msg(r)}（可能需发货/收货后才能申请）", r.status

    run_case(ctx, "business", "部分退款金额超过实付", partial_over_price)

    def mock_callback_public():
        r = http.call(
            "POST",
            "/api/trade/payments/mock/callback",
            json_body={"orderNo": "O-LOADTEST-FAKE"},
            headers={"X-Idempotent-Key": str(uuid.uuid4())},
        )
        if r.status in (401, 403):
            return PASS, "模拟回调需要登录", r.status
        if r.status >= 500:
            return FAIL, f"公开回调 5xx {_msg(r)}", r.status
        return WARN, f"模拟支付回调对外公开 status={r.status} {_msg(r)}（课设 Mock 可接受，生产需鉴权）", r.status

    run_case(ctx, "business", "模拟支付回调是否公开", mock_callback_public)

    def gift_budget():
        r = http.call("GET", "/api/search/recommend/gifts", query={"relation": "MOTHER", "limit": 6, "maxBudget": 200})
        if r.status >= 500:
            return FAIL, f"5xx {_msg(r)}", r.status
        data = _data(r) or {}
        products = data.get("products") or []
        over = [p.get("name") for p in products if p.get("minPrice") is not None and float(p["minPrice"]) > 200]
        if over:
            return FAIL, f"超预算商品仍返回: {over[:3]}", r.status
        return PASS, f"products={len(products)} bundles={len(data.get('bundles') or [])}", r.status

    run_case(ctx, "business", "送礼预算 maxBudget 过滤", gift_budget)

    def sku_stats():
        if not ctx.product_id:
            return SKIP, "无商品", None
        r = http.call("GET", f"/api/products/{ctx.product_id}/sku-choice-stats")
        rows = _data(r) or []
        if r.status >= 500:
            return FAIL, f"5xx {_msg(r)}", r.status
        if r.status != 200:
            return WARN, f"status={r.status} {_msg(r)}", r.status
        total = sum(int(x.get("orderSharePercent") or 0) for x in rows) if isinstance(rows, list) else 0
        if rows and not (90 <= total <= 110):
            return WARN, f"占比合计 {total}，期望约 100", r.status
        return PASS, f"skus={len(rows) if isinstance(rows, list) else 0} sum%={total}", r.status

    run_case(ctx, "business", "别人怎么选占比接口", sku_stats)

    def wrong_password():
        r = http.call("POST", "/api/auth/login", json_body={"username": "buyer1", "password": "wrong-pass"})
        if r.status >= 500:
            return FAIL, "错密 5xx", r.status
        if _code(r) == 0:
            return FAIL, "错误密码仍登录成功", r.status
        return PASS, _msg(r) or str(r.status), r.status

    run_case(ctx, "business", "错误密码登录", wrong_password)


def suite_ratelimit(http: Http, ctx: Ctx):
    print("\n== ratelimit ==")
    if not ctx.burst:
        record(ctx, "ratelimit", "突发限流", SKIP, "默认跳过（避免打满共享环境）。加 --burst 启用")
        return

    def login_burst():
        def one(_i):
            return http.call("POST", "/api/auth/login", json_body={"username": "buyer1", "password": "123456"}).status

        statuses = _parallel(40, one)
        n429 = sum(1 for s in statuses if s == 429)
        n5 = sum(1 for s in statuses if s >= 500 or s == 0)
        detail = f"429={n429}/40 5xx={n5}"
        if n5:
            return FAIL, detail, None
        if n429 == 0:
            return WARN, detail + "（登录限流可能按用户名 20/min 或 IP 30/min，窗口未打满）", None
        return PASS, detail, 429

    run_case(ctx, "ratelimit", "登录突发 40 次", login_burst)

    def api_burst():
        # 网关 IP 400/min：用 120 并发读，观察 429 或是否雪崩
        def one(_i):
            return http.call("GET", "/api/home/hot-products").status

        statuses = _parallel(120, one)
        n429 = sum(1 for s in statuses if s == 429)
        n5 = sum(1 for s in statuses if s >= 500 or s == 0)
        n200 = sum(1 for s in statuses if s == 200)
        detail = f"200={n200} 429={n429} 5xx={n5}"
        if n5:
            return FAIL, detail, None
        return PASS, detail, 200

    run_case(ctx, "ratelimit", "公开读 120 并发", api_burst)

    def health_after():
        time.sleep(1)
        r = http.call("GET", "/api/home/content")
        if r.status in (200, 429):
            return PASS, f"突发后仍可响应 status={r.status}", r.status
        return FAIL, f"突发后不可用 status={r.status} {r.error}", r.status

    run_case(ctx, "ratelimit", "突发后服务仍存活", health_after)


SUITES = {
    "smoke": suite_smoke,
    "authz": suite_authz,
    "malformed": suite_malformed,
    "injection": suite_injection,
    "idempotency": suite_idempotency,
    "concurrency": suite_concurrency,
    "business": suite_business,
    "ratelimit": suite_ratelimit,
}


def parse_args():
    p = argparse.ArgumentParser(description="HonorCloudMall 并发 / 鲁棒性远程测试")
    p.add_argument("--base", default=os.environ.get("GATEWAY_URL", "http://127.0.0.1:8080"), help="网关地址，或环境变量 GATEWAY_URL")
    p.add_argument(
        "--suite",
        default="all",
        help="smoke,authz,malformed,injection,idempotency,concurrency,business,ratelimit,all（逗号分隔）",
    )
    p.add_argument("--workers", type=int, default=int(os.environ.get("LOADTEST_WORKERS", "20")))
    p.add_argument("--timeout", type=float, default=20)
    p.add_argument("--insecure", action="store_true", help="跳过 HTTPS 证书校验")
    p.add_argument("--burst", action="store_true", help="启用限流突发（可能触发 429，共享环境慎用）")
    p.add_argument("--report", default="loadtest-report.json")
    return p.parse_args()


def main() -> int:
    args = parse_args()
    ctx = Ctx(
        base=args.base.rstrip("/"),
        timeout=args.timeout,
        insecure=args.insecure,
        workers=max(4, args.workers),
        burst=args.burst,
    )
    http = Http(ctx)
    wanted = [s.strip() for s in args.suite.split(",") if s.strip()]
    if "all" in wanted:
        wanted = list(SUITES.keys())
    unknown = [s for s in wanted if s not in SUITES]
    if unknown:
        print("未知 suite:", ",".join(unknown))
        print("可选:", ",".join(SUITES))
        return 2

    print(f"HonorCloudMall loadtest → {ctx.base}")
    print(f"suites={wanted} workers={ctx.workers} burst={ctx.burst}")

    probe = http.call("GET", "/api/home/content")
    if probe.status == 0:
        print(f"无法连接网关: {probe.error}")
        print("请确认 GATEWAY_URL / --base 指向已启动的网关（默认端口 8080）。")
        return 2

    # smoke 始终先跑，给后续套件准备 token / sku
    if "smoke" not in wanted:
        suite_smoke(http, ctx)
    for name in wanted:
        SUITES[name](http, ctx)

    counts = {PASS: 0, FAIL: 0, WARN: 0, SKIP: 0}
    for r in ctx.results:
        counts[r.status] = counts.get(r.status, 0) + 1
    report = {
        "base": ctx.base,
        "generatedAt": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "summary": counts,
        "cases": [asdict(r) for r in ctx.results],
    }
    with open(args.report, "w", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=2)

    print("\n======== 汇总 ========")
    print(f"PASS={counts[PASS]}  FAIL={counts[FAIL]}  WARN={counts[WARN]}  SKIP={counts[SKIP]}")
    print(f"报告: {os.path.abspath(args.report)}")
    fails = [r for r in ctx.results if r.status == FAIL]
    if fails:
        print("失败项:")
        for r in fails:
            print(f"  - [{r.suite}] {r.name}: {r.detail}")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
