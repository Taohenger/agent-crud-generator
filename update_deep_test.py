"""
深入研究：修改 A1 后 B1 为什么没有立即更新？
测试各种场景
"""
import subprocess
import json
import time
import os

FILE = "/workspace/update_test.xlsx"

def get_cell(path):
    result = subprocess.run(
        ["officecli", "get", FILE, path, "--json"],
        capture_output=True, text=True
    )
    data = json.loads(result.stdout)
    return data["data"]["results"][0]

def set_cell(path, prop, value):
    subprocess.run(
        ["officecli", "set", FILE, path, "--prop", f"{prop}={value}"],
        capture_output=True
    )

# 完全清理
if os.path.exists(FILE):
    os.remove(FILE)

print("=" * 60)
print(" 深度研究：公式自动更新的时机")
print("=" * 60)

# 创建文件
subprocess.run(["officecli", "create", FILE], capture_output=True)
for i in range(1, 6):
    subprocess.run(
        ["officecli", "add", FILE, "/Sheet1", "--type", "cell",
         "--prop", f"ref=A{i}", "--prop", f"value={i}"],
        capture_output=True
    )
subprocess.run(
    ["officecli", "add", FILE, "/Sheet1", "--type", "cell",
     "--prop", "ref=B1", "--prop", "formula=SUM(A1:A5)"],
    capture_output=True
)

print("\n[场景 1] 初始状态")
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

print("\n[场景 2] 修改 A1=100 后立即读取")
set_cell("/Sheet1/A1", "value", "100")
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

print("\n[场景 3] 等待 2 秒后再读取")
time.sleep(2)
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

print("\n[场景 4] save 之后再读取")
subprocess.run(["officecli", "save", FILE], capture_output=True)
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

print("\n[场景 5] close 之后重新打开读取")
subprocess.run(["officecli", "close", FILE], capture_output=True)
time.sleep(1)
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

print("\n[场景 6] 直接把 A1 改回 1 再读")
set_cell("/Sheet1/A1", "value", "1")
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

print("\n[场景 7] 重新设置 B1 的公式看看")
set_cell("/Sheet1/B1", "formula", "SUM(A1:A5)")
b1 = get_cell("/Sheet1/B1")
print(f"  B1 text={b1['text']}, cached={b1['format'].get('cachedValue')}, computed={b1['format'].get('computedValue')}")

# 清理
subprocess.run(["officecli", "close", FILE], capture_output=True)

print("\n" + "=" * 60)
print(" 实验结论")
print("=" * 60)
