# -*- coding: utf-8 -*-
"""部署后验证脚本：探活 + 登录 + 列表页，三步都通过才算部署成功。"""
import sys, urllib.request, urllib.parse, http.cookiejar

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080/banjiguanli"
ok = True

def check(name, fn):
    global ok
    try:
        msg = fn()
        print(f"[PASS] {name} {msg}")
    except Exception as e:
        ok = False
        print(f"[FAIL] {name} {e}")

# 1. 健康检查
def health():
    with urllib.request.urlopen(BASE + "/health", timeout=10) as r:
        body = r.read().decode("utf-8")
        if "db=UP" not in body:
            raise RuntimeError(body.strip())
        return "-> " + body.replace("\n", " ").strip()

# 2. 登录
jar = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))

def login():
    data = urllib.parse.urlencode({"username": "admin", "password": "123456"}).encode()
    with opener.open(BASE + "/login", data=data, timeout=10) as r:
        if "/student/list" not in r.geturl():
            raise RuntimeError("未跳转到学生列表，实际 " + r.geturl())
        return "-> " + r.geturl()

# 3. 学生列表可见
def student_list():
    with opener.open(BASE + "/student/list", timeout=10) as r:
        html = r.read().decode("utf-8")
        if "学生列表" not in html:
            raise RuntimeError("页面缺少标题")
        return "-> 页面正常渲染"

check("健康检查 /health", health)
check("登录 admin/123456", login)
check("学生列表 /student/list", student_list)

print("部署验证结果：" + ("全部通过" if ok else "存在失败项"))
sys.exit(0 if ok else 1)
