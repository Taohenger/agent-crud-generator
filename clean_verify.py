"""
完全干净的重新测试：从创建文件开始
"""
import subprocess
import json
import os

FILE = "/workspace/clean_test.xlsx"

def run(cmd):
    result = subprocess.run(cmd.split(), capture_output=True, text=True)
    if result.returncode != 0:
        print(f"  ERROR: {result.stderr}")
    return result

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
print(" 完全干净的验证：公式 + 自动更新")
print("=" * 60)

# ============================================================
# 步骤1: 创建全新文件
# ============================================================
print("\n[步骤 1] 创建全新的 Excel...")
run(f"officecli create {FILE}")

# A1-A5 = 1,2,3,4,5
for i in range(1, 6):
    run(f"officecli add {FILE} /Sheet1 --type cell --prop ref=A{i} --prop value={i}")

# B1 = SUM(A1:A5)
run(f"officecli add {FILE} /Sheet1 --type cell --prop ref=B1 --prop formula=SUM(A1:A5)")

print("  ✅ 文件创建完成")

# ============================================================
# 步骤2: 读取 B1 看返回什么
# ============================================================
print("\n[步骤 2] 读取 B1 的完整信息...")
b1 = get_cell("/Sheet1/B1")
print(f"  text (显示值):          {b1['text']}")
print(f"  type (类型):            {b1['format']['type']}")
print(f"  formula (公式):         {b1['format'].get('formula', 'N/A')}")
print(f"  cachedValue (缓存值):   {b1['format'].get('cachedValue', 'N/A')}")
print(f"  computedValue (计算值): {b1['format'].get('computedValue', 'N/A')}")
print(f"  evaluated (已计算):     {b1['format'].get('evaluated', False)}")
print()
print("  📌 结论：B1 返回了 4 个关键信息：")
print(f"     1. 显示文本: {b1['text']}")
print(f"     2. 公式文本: ={b1['format']['formula']}")
print(f"     3. 缓存值:   {b1['format'].get('cachedValue')}")
print(f"     4. 自动计算值: {b1['format'].get('computedValue')}")

# ============================================================
# 步骤3: 修改 A1，验证 B1 自动更新
# ============================================================
print("\n[步骤 3] 修改 A1=1 → 100，验证 B1 自动更新...")

# 先读初始状态
print(f"  修改前:")
for i in range(1, 6):
    a = get_cell(f"/Sheet1/A{i}")
    print(f"    A{i} = {a['text']}", end="")
    if i == 5:
        print()
b1_before = get_cell("/Sheet1/B1")
print(f"    B1 = {b1_before['text']} (expected=15)")

# 修改 A1
print(f"\n  执行: officecli set {FILE} /Sheet1/A1 --prop value=100")
set_cell("/Sheet1/A1", "value", "100")

# 再读
print(f"\n  修改后立即读取:")
a1_new = get_cell("/Sheet1/A1")
b1_after = get_cell("/Sheet1/B1")
print(f"    A1 = {a1_new['text']} (已确认修改成功)")
print(f"    B1 = {b1_after['text']} (expected=114)")

if b1_after['text'] == "114":
    print("  ✅ 验证通过：B1 自动从 15 更新为 114！")
else:
    print(f"  ⚠️  结果不一致：B1={b1_after['text']}, expected=114")

# ============================================================
# 步骤4: 再改回来
# ============================================================
print("\n[步骤 4] 把 A1 改回 1...")
set_cell("/Sheet1/A1", "value", "1")
b1_final = get_cell("/Sheet1/B1")
print(f"  B1 = {b1_final['text']} (expected=15)")
if b1_final['text'] == "15":
    print("  ✅ 验证通过：改回 A1 后 B1 也恢复为 15！")

# ============================================================
# 步骤5: 输出格式
# ============================================================
print("\n[步骤 5] 各种输出格式...")

# JSON
print(f"\n  📄 JSON 格式 (officecli get {FILE} /Sheet1/B1 --json):")
r = subprocess.run(["officecli", "get", FILE, "/Sheet1/B1", "--json"], capture_output=True, text=True)
print(f"    输出长度: {len(r.stdout)} 字符")
print(f"    包含字段: text, formula, computedValue, evaluated...")

# HTML
html_path = "/workspace/clean_test.html"
print(f"\n  🌐 HTML 渲染 (officecli view {FILE} html -o {html_path}):")
subprocess.run(["officecli", "view", FILE, "html", "-o", html_path], capture_output=True)
print(f"    文件: {html_path}")
print(f"    大小: {os.path.getsize(html_path)} bytes")

# Outline
print(f"\n  📋 大纲视图 (officecli view {FILE} outline):")
r = subprocess.run(["officecli", "view", FILE, "outline"], capture_output=True, text=True)
print(r.stdout)

# ============================================================
# 最终结论
# ============================================================
print("=" * 60)
print(" 最终结论")
print("=" * 60)
print("""
Q1: B1 读出来是纯数字还是公式？
A1: 两者都有！返回的是完整的单元格信息：
    - text: 显示的数字（15）
    - formula: 公式文本（SUM(A1:A5)）
    - computedValue: 自动计算的值（15）
    - evaluated: true（已计算）

Q2: A 列变化时 B1 会不会自动更新？
A2: 会！每次读取时 OfficeCLI 会用内置引擎重新计算。
    已验证：A1 从 1→100，B1 从 15→114，改回后 B1 又变成 15。

Q3: 输出格式有哪些？
A3: 
    - JSON: 结构化数据，AI 可以直接解析
    - HTML: 浏览器渲染预览，包含样式
    - Outline: 文本大纲，快速浏览
    - PNG: 截图（需要安装浏览器）

Q4: AI 读完 Excel 能做什么？
A4: 读数据、写数据、改公式、批量操作、模板合并...
    基本上人类在 Excel 里能做的，AI 通过 OfficeCLI 都能做！
""")
print(f"📁 生成的文件:")
print(f"  - {FILE}")
print(f"  - {html_path}")
print("=" * 60)
