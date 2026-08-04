"""
深入研究：为什么修改 A1 后 B1 没有更新？
测试各种刷新策略
"""
import subprocess
import json
import time

FILE = "/workspace/sum_test.xlsx"

def officecli_get(path):
    result = subprocess.run(
        ["officecli", "get", FILE, path, "--json"],
        capture_output=True, text=True
    )
    data = json.loads(result.stdout)
    return data["data"]["results"][0]

def officecli_set(path, prop, value):
    subprocess.run(
        ["officecli", "set", FILE, path, "--prop", f"{prop}={value}"],
        capture_output=True
    )

def officecli(cmd):
    result = subprocess.run(
        ["officecli"] + cmd.split(),
        capture_output=True, text=True
    )
    return result

print("=" * 60)
print(" 深入研究：公式自动更新问题")
print("=" * 60)

# 先确认初始状态
print("\n初始状态:")
b1 = officecli_get("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

# 修改 A1 = 100
print("\n修改 A1 = 100...")
officecli_set("/Sheet1/A1", "value", "100")

# 立即读
print("\n修改后立即读取 B1:")
b1 = officecli_get("/Sheet1/B1")
print(f"  B1 text={b1['text']}")
print(f"  cachedValue={b1['format'].get('cachedValue')}")
print(f"  computedValue={b1['format'].get('computedValue')}")
print(f"  evaluated={b1['format'].get('evaluated')}")

# 检查 computedValue 有没有变化
print(f"\n  💡 注意：text=15 但 computedValue={b1['format'].get('computedValue')}")

# 方案1: 尝试 save
print("\n--- 方案 1: save 之后再读 ---")
officecli("save /workspace/sum_test.xlsx")
b1 = officecli_get("/Sheet1/B1")
print(f"  B1 text={b1['text']}, computed={b1['format'].get('computedValue')}")

# 方案2: close + 重新打开
print("\n--- 方案 2: close 再重新读 ---")
officecli("close /workspace/sum_test.xlsx")
time.sleep(1)
b1 = officecli_get("/Sheet1/B1")
print(f"  B1 text={b1['text']}, computed={b1['format'].get('computedValue')}")

# 方案3: 看看修改后写回的 A1 是不是真的变了
print("\n--- 检查 A1 是不是真的改成 100 ---")
a1 = officecli_get("/Sheet1/A1")
print(f"  A1 text={a1['text']}")

# 方案4: 用 officecli 重新设置公式看看
print("\n--- 方案 4: 重新设置 B1 公式 ---")
officecli_set("/Sheet1/B1", "formula", "SUM(A1:A5)")
b1 = officecli_get("/Sheet1/B1")
print(f"  B1 text={b1['text']}, computed={b1['format'].get('computedValue')}")

# 方案5: 查看直接读 cachedValue 和 computedValue 的区别
print("\n--- 详细 JSON 输出 ---")
result = subprocess.run(
    ["officecli", "get", FILE, "/Sheet1/B1", "--json"],
    capture_output=True, text=True
)
print(result.stdout)

# 改回 A1=1
print("\n--- 恢复 A1=1 ---")
officecli_set("/Sheet1/A1", "value", "1")
officecli("close /workspace/sum_test.xlsx")
