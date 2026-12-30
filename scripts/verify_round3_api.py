#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""主系统 API 回归与并发接单压测（第 3 轮评语整改的可复现版本）。

覆盖：健康检查、钱包字段、提现手续费/到账/驳回/通过、截止排序状态过滤、发布者自接单、
待接单取消退款、评价标签筛选（收到/发出、精确匹配、无匹配）、并发接单压测。

脚本只依赖 Python 3 标准库，会注册带随机后缀的测试用户与测试任务，因此可以在一套
已运行的主系统上重复执行；但提现金额断言假设“测试用跑腿员”初始余额为 0（每次新注册），
不会使用或改动 demo 账号 runner001 的余额。管理员使用 demo 账号 admin，默认密码 123456。

用法（后端需已启动，数据库已初始化）：
    python3 scripts/verify_round3_api.py --base http://127.0.0.1:8080/api
    python3 scripts/verify_round3_api.py --base http://127.0.0.1:8080/api \
        --stress-tasks 20 --stress-workers 5
    python3 scripts/verify_round3_api.py --base http://127.0.0.1:8080/api \
        --javaee8-base http://127.0.0.1:18080 --javaee8-health-only

不要对生产库或正在使用的开发库执行本脚本；建议使用隔离测试库。
"""

from __future__ import annotations

import argparse
import json
import random
import sys
import threading
import urllib.error
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8")

ADMIN_USER = "admin"
ADMIN_PASSWORD = "123456"
USER_PASSWORD = "r3pass123"
TAG_PREFIX = "E2E标签"


def unique_suffix() -> str:
    return str(random.randint(100000, 999999))


def short_json(value, limit: int = 600) -> str:
    text = json.dumps(value, ensure_ascii=False) if not isinstance(value, str) else value
    return text if len(text) <= limit else text[:limit] + "..."


class Api:
    def __init__(self, base: str):
        self.base = base.rstrip("/")

    def call(self, method: str, path: str, body=None, token: str | None = None, timeout: int = 40):
        data = None
        headers = {"Accept": "application/json"}
        if body is not None:
            data = json.dumps(body, ensure_ascii=False).encode("utf-8")
            headers["Content-Type"] = "application/json; charset=utf-8"
        if token:
            headers["Authorization"] = "Bearer " + token
        request = urllib.request.Request(
            self.base + path, data=data, headers=headers, method=method
        )
        status = 0
        raw = ""
        try:
            with urllib.request.urlopen(request, timeout=timeout) as response:
                status = response.status
                raw = response.read().decode("utf-8")
        except urllib.error.HTTPError as exc:
            status = exc.code
            raw = exc.read().decode("utf-8", errors="replace")
        try:
            payload = json.loads(raw) if raw else {}
        except ValueError:
            payload = raw
        return status, payload


def expect_ok(response, label: str):
    status, payload = response
    if not (
        status == 200
        and isinstance(payload, dict)
        and payload.get("code") == 200
    ):
        raise AssertionError(f"{label} 失败：HTTP {status}，响应 {short_json(payload)}")
    return payload.get("data")


def expect_business_error(response, label: str, message_part: str | None = None):
    status, payload = response
    if not isinstance(payload, dict) or payload.get("code") == 200:
        raise AssertionError(f"{label} 应返回业务错误：HTTP {status}，响应 {short_json(payload)}")
    if message_part and message_part not in str(payload.get("message", "")):
        raise AssertionError(
            f"{label} 错误提示不符：期望包含“{message_part}”，实际 {short_json(payload)}"
        )
    return payload


def check(condition: bool, label: str):
    if not condition:
        raise AssertionError(label)


def register(api: Api, role: str, prefix: str):
    username = f"{prefix}{unique_suffix()}"
    payload = expect_ok(
        api.call(
            "POST",
            "/auth/register",
            {
                "username": username,
                "password": USER_PASSWORD,
                "nickname": username,
                "role": role,
            },
        ),
        f"注册 {role} {username}",
    )
    return {"username": username, "password": USER_PASSWORD, "token": payload["token"]}


def login(api: Api, username: str, password: str):
    payload = expect_ok(
        api.call("POST", "/auth/login", {"username": username, "password": password}),
        f"登录 {username}",
    )
    return payload["token"]


def recharge(api: Api, token: str, amount: float):
    return expect_ok(
        api.call("POST", "/auth/recharge", {"amount": amount}, token),
        f"充值 {amount}",
    )


def wallet(api: Api, token: str):
    return expect_ok(api.call("GET", "/wallet", token=token), "GET /wallet")


def wallet_legacy(api: Api, token: str):
    return expect_ok(
        api.call("GET", "/settlements/wallet", token=token),
        "GET /settlements/wallet",
    )


def publish(api: Api, token: str, title: str, reward: float = 1):
    return expect_ok(
        api.call(
            "POST",
            "/tasks",
            {
                "title": title,
                "description": "round3 automated verification",
                "category": "OTHER",
                "reward": reward,
                "pickupAddress": "A 点",
                "deliveryAddress": "B 点",
            },
            token,
        ),
        f"发布任务 {title}",
    )


def task_list(api: Api, token: str, **params):
    query = urllib.parse.urlencode(params)
    return expect_ok(
        api.call("GET", "/tasks?" + query, token=token),
        "任务列表 " + query,
    )


def task_detail(api: Api, token: str, task_id: int):
    return expect_ok(
        api.call("GET", f"/tasks/{task_id}", token=token), f"任务详情 {task_id}"
    )


def evaluate(api: Api, token: str, task_id: int, tags: list[str], content: str):
    return expect_ok(
        api.call(
            "POST",
            "/evaluations",
            {
                "taskId": task_id,
                "rating": 5,
                "speedRating": 5,
                "serviceRating": 5,
                "qualityRating": 4,
                "content": content,
                "tags": tags,
                "anonymous": False,
            },
            token,
        ),
        f"评价任务 {task_id}",
    )


def evaluation_page(api: Api, token: str, kind: str, page: int = 1, size: int = 10, tag=None):
    params = {"page": page, "size": size}
    if tag is not None:
        params["tag"] = tag
    query = urllib.parse.urlencode(params)
    return expect_ok(
        api.call("GET", f"/evaluations/{kind}?" + query, token=token),
        f"评价列表 {kind} {query}",
    )


def complete_task(api: Api, publisher_token: str, runner_token: str, title: str, reward: float = 1):
    task = publish(api, publisher_token, title, reward)
    task_id = task["id"]
    expect_ok(api.call("POST", f"/tasks/{task_id}/accept", {}, runner_token), "接单")
    expect_ok(api.call("POST", f"/tasks/{task_id}/start", {}, runner_token), "开始配送")
    expect_ok(api.call("POST", f"/tasks/{task_id}/finish", {}, runner_token), "标记送达")
    expect_ok(api.call("POST", f"/tasks/{task_id}/confirm", {}, publisher_token), "确认完成")
    return task_id


def fetch_raw(url: str):
    with urllib.request.urlopen(url, timeout=30) as response:
        return response.status, response.read().decode("utf-8")


def check_health(api: Api, args):
    expected = {
        "status": "UP",
        "components": {
            "db": {
                "status": "UP",
                "details": {
                    "database": "MySQL",
                    "validation": "Connection.isValid(2)",
                },
            }
        },
    }
    status, payload = api.call("GET", "/health")
    check(status == 200 and payload == expected, f"主系统 /health 不符：HTTP {status}，{short_json(payload)}")
    print("PASS health(主系统)")
    if args.javaee8_base:
        status2, raw2 = fetch_raw(args.javaee8_base.rstrip("/") + "/health")
        try:
            payload2 = json.loads(raw2)
        except ValueError:
            raise AssertionError(f"JavaEE8 /health 非 JSON：{raw2[:300]}")
        check(status2 == 200 and payload2 == expected, f"JavaEE8 /health 不符：{short_json(payload2)}")
        check(payload == payload2, "主系统与 JavaEE8 /health JSON 不同构")
        print("PASS health(主系统 == JavaEE8)")
    if args.javaee8_health_only:
        return


def check_fee_flow(api: Api, admin_token: str):
    runner = register(api, "RUNNER", "r3fee")
    recharge(api, runner["token"], 100)
    w = wallet(api, runner["token"])
    legacy = wallet_legacy(api, runner["token"])
    expected_keys = {
        "balance",
        "availableBalance",
        "frozenBalance",
        "totalIncome",
        "totalExpense",
        "totalWithdrawn",
        "completedOrders",
    }
    check(expected_keys.issubset(w.keys()), f"/wallet 字段缺失：{sorted(w.keys())}")
    check(expected_keys.issubset(legacy.keys()), f"/settlements/wallet 字段缺失：{sorted(legacy.keys())}")
    check(w == legacy, "新旧钱包接口数值不一致")
    check(float(w["availableBalance"]) == 100.0 and float(w["frozenBalance"]) == 0.0, f"初始钱包异常：{w}")
    print("PASS wallet(availableBalance/frozenBalance/旧路径兼容)")

    def my_withdrawals(token):
        return expect_ok(
            api.call("GET", "/settlements/withdrawals?page=1&size=50", token=token),
            "我的提现记录",
        )["records"]

    def admin_withdrawals(status):
        return expect_ok(
            api.call(
                "GET",
                f"/admin/withdrawals?page=1&size=50&status={status}",
                token=admin_token,
            ),
            "管理员提现列表",
        )["records"]

    def pending_id():
        records = [
            r
            for r in my_withdrawals(runner["token"])
            if r["status"] == "PENDING"
        ]
        check(len(records) >= 1, "找不到新提现申请")
        return max(r["id"] for r in records)

    # 1) 申请 10.00 → 手续费 1.00、到账 9.00、余额 90；驳回全额退回
    expect_ok(api.call("POST", "/settlements/withdrawals", {"amount": 10.00}, runner["token"]), "申请提现 10")
    wid = pending_id()
    pending = admin_withdrawals("PENDING")
    record = next((r for r in pending if r["id"] == wid), None)
    check(record is not None, "管理员 PENDING 列表中没有新申请")
    check(
        float(record["amount"]) == 10.0
        and float(record["fee"]) == 1.0
        and float(record["actualAmount"]) == 9.0,
        f"提现记录手续费/到账不符：{record}",
    )
    w = wallet(api, runner["token"])
    check(float(w["availableBalance"]) == 90.0, f"申请后余额应为 90：{w}")
    expect_ok(
        api.call(
            "POST",
            f"/admin/withdrawals/{wid}/reject",
            {"remark": "automated fee regression"},
            admin_token,
        ),
        "驳回提现 10",
    )
    rejected = next(r for r in my_withdrawals(runner["token"]) if r["id"] == wid)
    check(
        rejected["status"] == "REJECTED" and float(rejected["actualAmount"]) == 0.0,
        f"驳回后记录不符：{rejected}",
    )
    w = wallet(api, runner["token"])
    check(
        float(w["availableBalance"]) == 100.0 and float(w["totalWithdrawn"]) == 0.0,
        f"驳回后余额/累计提现不符：{w}",
    )
    print("PASS fee 10.00→fee 1.00/actual 9.00；驳回→actual 0/余额 100/totalWithdrawn 0")

    # 2) 2.50：最低手续费 1.00，通过后累计提现按申请金额（gross）计
    expect_ok(api.call("POST", "/settlements/withdrawals", {"amount": 2.50}, runner["token"]), "申请提现 2.50")
    wid = pending_id()
    expect_ok(api.call("POST", f"/admin/withdrawals/{wid}/approve", {}, admin_token), "通过提现 2.50")
    approved = next(r for r in my_withdrawals(runner["token"]) if r["id"] == wid)
    check(
        float(approved["fee"]) == 1.0 and float(approved["actualAmount"]) == 1.5,
        f"2.50 手续费/到账不符：{approved}",
    )
    w = wallet(api, runner["token"])
    check(
        float(w["availableBalance"]) == 97.5 and float(w["totalWithdrawn"]) == 2.5,
        f"2.50 通过后钱包不符：{w}",
    )
    print("PASS fee 2.50→fee 1.00/actual 1.50；通过后 totalWithdrawn=2.50（按申请金额）")

    # 3) 1.00：金额不大于手续费，接口拒绝且不扣余额
    resp = api.call("POST", "/settlements/withdrawals", {"amount": 1.00}, runner["token"])
    expect_business_error(resp, "申请提现 1.00", "手续费")
    w = wallet(api, runner["token"])
    check(float(w["availableBalance"]) == 97.5, f"1.00 被拒后余额不应变化：{w}")
    print("PASS fee 1.00 rejected (business code 400)")

    # 4) 充值 500 后申请 200：手续费 2.00、到账 198.00
    recharge(api, runner["token"], 500)
    expect_ok(api.call("POST", "/settlements/withdrawals", {"amount": 200.00}, runner["token"]), "申请提现 200")
    wid = pending_id()
    record = next(r for r in admin_withdrawals("PENDING") if r["id"] == wid)
    check(
        float(record["fee"]) == 2.0 and float(record["actualAmount"]) == 198.0,
        f"200 手续费/到账不符：{record}",
    )
    expect_ok(api.call("POST", f"/admin/withdrawals/{wid}/approve", {}, admin_token), "通过提现 200")
    w = wallet(api, runner["token"])
    check(
        float(w["availableBalance"]) == 397.5 and float(w["totalWithdrawn"]) == 202.5,
        f"200 通过后钱包不符：{w}",
    )
    check(len(my_withdrawals(runner["token"])) == 3, "提现记录应只有 3 条（被拒的 1.00 不落库）")
    print("PASS fee 200→fee 2.00/actual 198.00；余额 397.50；totalWithdrawn=202.50；记录 3 条")


def check_tasks_and_tags(api: Api, admin_token: str):
    publisher = register(api, "STUDENT", "r3pub")
    runner = register(api, "RUNNER", "r3run")
    recharge(api, publisher["token"], 100)
    suffix = unique_suffix()
    prefix = f"R3CI{suffix}"
    titles = [f"{prefix}-待接单", f"{prefix}-将取消", f"{prefix}-已接单"]
    pending = publish(api, publisher["token"], titles[0], 1)
    cancelled = publish(api, publisher["token"], titles[1], 1)
    accepted = publish(api, publisher["token"], titles[2], 1)
    expect_ok(
        api.call("POST", f"/tasks/{cancelled['id']}/cancel", {"reason": "automated cancel"}, publisher["token"]),
        "取消任务",
    )
    expect_ok(api.call("POST", f"/tasks/{accepted['id']}/accept", {}, runner["token"]), "接单")

    deadline = task_list(api, publisher["token"], keyword=prefix, sort="deadline", page=1, size=20)
    check(
        deadline["total"] == 1 and [t["title"] for t in deadline["records"]] == [titles[0]],
        f"deadline 无状态筛选应只返回 PENDING：{deadline}",
    )
    for status, expected_title in (("ACCEPTED", titles[2]), ("CANCELLED", titles[1])):
        data = task_list(api, publisher["token"], keyword=prefix, sort="deadline", status=status, page=1, size=20)
        check(
            data["total"] == 1 and data["records"][0]["title"] == expected_title,
            f"deadline 显式 status={status} 结果不符：{data}",
        )
    latest = task_list(api, publisher["token"], keyword=prefix, sort="latest", page=1, size=20)
    check(latest["total"] == 3, f"latest 应返回 3 条：{latest}")
    print("PASS deadline 默认仅 PENDING；显式状态优先；latest 返回 3 条")

    resp = api.call("POST", f"/tasks/{pending['id']}/accept", {}, publisher["token"])
    expect_business_error(resp, "发布者自接单", "不能接自己发布的任务")
    print("PASS self-accept rejected")

    before = wallet(api, publisher["token"])
    expect_ok(
        api.call("POST", f"/tasks/{pending['id']}/cancel", {"reason": "automated pending cancel"}, publisher["token"]),
        "取消待接单任务",
    )
    after = wallet(api, publisher["token"])
    check(
        float(after["availableBalance"]) == float(before["availableBalance"]) + 1.0
        and float(after["frozenBalance"]) == float(before["frozenBalance"]) - 1.0,
        f"待接单取消退款金额不符：before={before} after={after}",
    )
    detail = task_detail(api, publisher["token"], pending["id"])
    check(detail["status"] == "CANCELLED", f"待接单取消后状态不符：{detail}")
    print("PASS pending cancel refunded (balance +1.00, frozen -1.00)")

    expect_ok(api.call("POST", f"/tasks/{accepted['id']}/start", {}, runner["token"]), "开始配送")
    expect_ok(api.call("POST", f"/tasks/{accepted['id']}/finish", {}, runner["token"]), "标记送达")
    expect_ok(api.call("POST", f"/tasks/{accepted['id']}/confirm", {}, publisher["token"]), "确认完成")
    check(task_detail(api, publisher["token"], accepted["id"])["status"] == "COMPLETED", "确认后任务非 COMPLETED")

    # 标签筛选：2 个完成任务，标签唯一；验证收到/发出、精确匹配、无匹配
    tags = ["准时送达", "态度好"]
    task_a = complete_task(api, publisher["token"], runner["token"], f"{prefix}-标签A", 2)
    evaluate(api, publisher["token"], task_a, tags, "automated tag A")
    task_b = complete_task(api, publisher["token"], runner["token"], f"{prefix}-标签B", 2)
    evaluate(api, publisher["token"], task_b, ["速度快"], "automated tag B")
    evaluate(api, runner["token"], task_b, ["礼貌耐心"], "automated reverse evaluation")

    received_all = evaluation_page(api, runner["token"], "received", size=20)
    check(received_all["total"] == 2, f"收到评价总数应为 2：{received_all}")
    for tag, expected in (("准时送达", 1), ("速度快", 1), ("速度", 0), ("不存在", 0)):
        data = evaluation_page(api, runner["token"], "received", size=20, tag=tag)
        check(data["total"] == expected, f"收到标签“{tag}”应为 {expected}：{data}")
    sent_all = evaluation_page(api, publisher["token"], "sent", size=20)
    check(sent_all["total"] == 2, f"发布者发出的评价总数应为 2：{sent_all}")
    sent_tag = evaluation_page(api, publisher["token"], "sent", size=20, tag="准时送达")
    check(sent_tag["total"] == 1, f"发布者发出标签“准时送达”应为 1：{sent_tag}")
    sent_none = evaluation_page(api, publisher["token"], "sent", size=20, tag="礼貌耐心")
    check(sent_none["total"] == 0, f"发布者发出标签“礼貌耐心”应为 0：{sent_none}")
    runner_sent = evaluation_page(api, runner["token"], "sent", size=20)
    check(runner_sent["total"] == 1, f"跑腿员发出的评价总数应为 1：{runner_sent}")
    runner_sent_tag = evaluation_page(api, runner["token"], "sent", size=20, tag="礼貌耐心")
    check(runner_sent_tag["total"] == 1, f"跑腿员发出标签“礼貌耐心”应为 1：{runner_sent_tag}")
    print(
        "PASS tags(received all=2, 准时送达=1, 速度快=1, 速度=0, 不存在=0; "
        "publisher sent=2, 准时送达=1, 礼貌耐心=0; runner sent 礼貌耐心=1)"
    )


def check_stress(api: Api, tasks_count: int, workers_count: int):
    if tasks_count <= 0 or workers_count < 2:
        print("SKIP stress (need --stress-tasks > 0 and --stress-workers >= 2)")
        return
    publisher = register(api, "STUDENT", "r3str")
    recharge(api, publisher["token"], tasks_count + 20)
    workers = [register(api, "RUNNER", "r3wrk") for _ in range(workers_count)]
    suffix = unique_suffix()
    total_success = 0
    total_rejected = 0
    task_ids = []
    for i in range(tasks_count):
        task = publish(api, publisher["token"], f"R3STRESS{suffix}-{i + 1}", 1)
        task_ids.append(task["id"])

    def race(task_id: int, tokens: list[str], barrier: threading.Barrier):
        barrier.wait()
        return api.call("POST", f"/tasks/{task_id}/accept", {}, tokens[0])

    for task_id in task_ids:
        barrier = threading.Barrier(workers_count)
        with ThreadPoolExecutor(max_workers=workers_count) as pool:
            futures = [
                pool.submit(race, task_id, [worker["token"]], barrier)
                for worker in workers
            ]
            results = [future.result(timeout=60) for future in futures]
        successes = sum(
            1
            for status, payload in results
            if status == 200 and isinstance(payload, dict) and payload.get("code") == 200
        )
        rejected = workers_count - successes
        check(successes == 1, f"任务 {task_id} 并发接单应恰好 1 个成功，实际 {successes}：{short_json(results)}")
        detail = task_detail(api, publisher["token"], task_id)
        check(detail["status"] == "ACCEPTED" and detail.get("runnerId") is not None, f"并发后任务状态异常：{detail}")
        total_success += successes
        total_rejected += rejected
    print(
        "PASS stress: "
        f"tasks={tasks_count} workers={workers_count} requests={tasks_count * workers_count} "
        f"success={total_success} rejected={total_rejected} "
        f"(每任务恰好 1 个成功、状态 ACCEPTED)"
    )


def main() -> int:
    parser = argparse.ArgumentParser(description="第 3 轮评语整改 API 回归/并发接单压测")
    parser.add_argument("--base", default="http://127.0.0.1:8080/api", help="主系统 API 根地址")
    parser.add_argument("--admin-password", default=ADMIN_PASSWORD)
    parser.add_argument("--javaee8-base", default="", help="可选：JavaEE8 根地址，用于 /health 同构比较")
    parser.add_argument("--javaee8-health-only", action="store_true", help="只做 /health 比较")
    parser.add_argument("--stress-tasks", type=int, default=0)
    parser.add_argument("--stress-workers", type=int, default=4)
    args = parser.parse_args()

    api = Api(args.base)
    check_health(api, args)
    if args.javaee8_health_only:
        print("JAVAEE8 HEALTH CHECK PASSED")
        return 0

    admin_token = login(api, ADMIN_USER, args.admin_password)
    print("PASS login admin")
    check_fee_flow(api, admin_token)
    check_tasks_and_tags(api, admin_token)
    check_stress(api, args.stress_tasks, args.stress_workers)
    print("ALL API REGRESSION CHECKS PASSED")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except AssertionError as exc:
        print("TEST FAILED:", exc, file=sys.stderr)
        raise SystemExit(1)
    except Exception as exc:  # noqa: BLE001 - 命令行脚本需要明确的失败输出
        print("TEST ERROR:", repr(exc), file=sys.stderr)
        raise SystemExit(1)
