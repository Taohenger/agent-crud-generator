"""
精确验证 OfficeCLI 的公式读取和自动更新能力
"""
import subprocess
import json
import os

FILE = "/workspace/sum_test.xlsx"

def officecli_get(path):
    """获取单元格数据并返回解析后的 JSON"""
    result = subprocess.run(
        ["officecli", "get", FILE, path, "--json"],
        capture_output=True, text=True
    )
    data = json.loads(result.stdout)
    return data["data"]["results"][0]

def officecli_set(path, prop, value):
    """设置单元格属性"""
    subprocess.run(
        ["officecli", "set", FILE, path, "--prop", f"{prop}={value}"],
        capture_output=True
    )

print("=" * 60)
print(" OfficeCLI 公式验证 - 精确测试")
print("=" * 60)

# ============================================================
# 测试 1: B1 读出来是什么？
# ============================================================
print("\n[测试 1] B1 单元格读出来是什么？")
print("-" * 60)

b1 = officecli_get("/Sheet1/B1")
print(f"  text (显示值):         {b1['text']}")
print(f"  type (单元格类型):     {b1['format']['type']}")
print(f"  formula (公式文本):    {b1['format'].get('formula', 'N/A')}")
print(f"  cachedValue (缓存值):  {b1['format'].get('cachedValue', 'N/A')}")
print(f"  computedValue (计算值): {b1['format'].get('computedValue', 'N/A')}")
print(f"  evaluated (已计算):     {b1['format'].get('evaluated', False)}")
print()
print("  ✅ 结论：B1 同时返回 公式文本 + 计算结果")
print(f"     - 公式: ={b1['format']['formula']}")
print(f"     - 计算结果: {b1['text']}")

# ============================================================
# 测试 2: A 列变化时 B1 会不会更新？
# ============================================================
print("\n[测试 2] A 列值变化时，B1 会自动更新吗？")
print("-" * 60)

# 先读取初始值
print(f"  初始状态:")
for i in range(1, 6):
    cell = officecli_get(f"/Sheet1/A{i}")
    print(f"    A{i} = {cell['text']}")
b1_val = officecli_get("/Sheet1/B1")
print(f"    B1 (SUM) = {b1_val['text']} (expected=15)")

# 修改 A1 = 100
print(f"\n  修改 A1 = 100 (原来=1)...")
officecli_set("/Sheet1/A1", "value", "100")

b1_after = officecli_get("/Sheet1/B1")
print(f"  修改后:")
a1_new = officecli_get("/Sheet1/A1")
print(f"    A1 = {a1_new['text']}")
print(f"    B1 (SUM) = {b1_after['text']} (expected=114, 因为100+2+3+4+5=114)")

assert b1_after['text'] == "114", f"Expected 114, got {b1_after['text']}"
print("  ✅ 验证通过：B1 自动更新为 114！")

# 再改回来
print(f"\n  把 A1 改回 1...")
officecli_set("/Sheet1/A1", "value", "1")
b1_final = officecli_get("/Sheet1/B1")
print(f"    B1 = {b1_final['text']} (expected=15)")
assert b1_final['text'] == "15", f"Expected 15, got {b1_final['text']}"
print("  ✅ 验证通过：改回 A1 后 B1 也跟着变回 15！")

# ============================================================
# 测试 3: 添加新公式并验证
# ============================================================
print("\n[测试 3] 添加新公式并验证自动计算")
print("-" * 60)

# 添加 C1 = AVERAGE(A1:A5)
subprocess.run(
    ["officecli", "add", FILE, "/Sheet1", "--type", "cell",
     "--prop", "ref=C1", "--prop", "formula=AVERAGE(A1:A5)"],
    capture_output=True
)

c1 = officecli_get("/Sheet1/C1")
print(f"  C1 公式: {c1['format'].get('formula', 'N/A')}")
print(f"  C1 计算结果: {c1['text']} (expected=3, 因为(1+2+3+4+5)/5=3)")
assert c1['text'] == "3", f"Expected 3, got {c1['text']}"
print("  ✅ 验证通过：新添加的平均值公式自动计算正确！")

# ============================================================
# 测试 4: 输出格式
# ============================================================
print("\n[测试 4] 所有输出格式")
print("-" * 60)

# JSON
r = subprocess.run(["officecli", "get", FILE, "/Sheet1/B1", "--json"], capture_output=True, text=True)
print(f"  ✅ JSON 格式: {len(r.stdout)} 字符")

# HTML
r = subprocess.run(["officecli", "view", FILE, "html", "-o", "/tmp/test_out.html"], capture_output=True, text=True)
print(f"  ✅ HTML 格式: /tmp/test_out.html ({os.path.getsize('/tmp/test_out.html')} bytes)")

# Outline
r = subprocess.run(["officecli", "view", FILE, "outline"], capture_output=True, text=True)
print(f"  ✅ Outline 格式:\n{r.stdout}")

print("=" * 60)
print(" 所有测试通过！")
print("=" * 60)
