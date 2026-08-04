"""
演示 AI 读完 Excel 后能做的事情
"""
import subprocess
import json
import os

FILE = "/workspace/ai_demo.xlsx"

def get(path):
    r = subprocess.run(["officecli", "get", FILE, path, "--json"], capture_output=True, text=True)
    return json.loads(r.stdout)["data"]["results"][0]

def set(path, **props):
    args = ["officecli", "set", FILE, path]
    for k, v in props.items():
        args.extend(["--prop", f"{k}={v}"])
    subprocess.run(args, capture_output=True)

def add(parent, **props):
    args = ["officecli", "add", FILE, parent]
    for k, v in props.items():
        args.extend(["--prop", f"{k}={v}"])
    subprocess.run(args, capture_output=True)

# 清理并创建
if os.path.exists(FILE):
    os.remove(FILE)
subprocess.run(["officecli", "create", FILE], capture_output=True)

print("=" * 60)
print(" AI 读完 Excel 后能做什么？")
print("=" * 60)

# ============================================================
# 场景1: AI 读取销售数据并自动分析
# ============================================================
print("\n[场景 1] AI 读取数据并自动分析")
print("-" * 60)

# 创建销售数据
print("  步骤1: AI 创建销售数据表...")
add("/Sheet1", type="cell", ref="A1", value="产品")
add("/Sheet1", type="cell", ref="B1", value="Q1")
add("/Sheet1", type="cell", ref="C1", value="Q2")
add("/Sheet1", type="cell", ref="D1", value="Q3")
add("/Sheet1", type="cell", ref="E1", value="Q4")

sales_data = [
    ("产品A", 100, 150, 120, 200),
    ("产品B", 80, 90, 100, 110),
    ("产品C", 200, 180, 220, 250),
]
for i, row in enumerate(sales_data):
    r = i + 2
    add("/Sheet1", type="cell", ref=f"A{r}", value=row[0])
    for j, val in enumerate(row[1:]):
        col = chr(ord('B') + j)
        add("/Sheet1", type="cell", ref=f"{col}{r}", value=val)

# AI 自动添加合计和平均值
print("  步骤2: AI 自动添加合计和平均值...")
add("/Sheet1", type="cell", ref="A6", value="合计")
for col in "BCDE":
    add("/Sheet1", type="cell", ref=f"{col}6", formula=f"SUM({col}2:{col}4)")

add("/Sheet1", type="cell", ref="A7", value="平均")
for col in "BCDE":
    add("/Sheet1", type="cell", ref=f"{col}7", formula=f"AVERAGE({col}2:{col}4)")

add("/Sheet1", type="cell", ref="A8", value="最高")
for col in "BCDE":
    add("/Sheet1", type="cell", ref=f"{col}8", formula=f"MAX({col}2:{col}4)")

print("  步骤3: AI 读取计算结果做分析...")
for col in "BCDE":
    quarter = f"Q{ord(col)-ord('A')}"
    total = get(f"/Sheet1/{col}6")['text']
    avg = get(f"/Sheet1/{col}7")['text']
    best = get(f"/Sheet1/{col}8")['text']
    print(f"    {quarter}: 合计={total}, 平均={avg}, 最高={best}")

# ============================================================
# 场景2: AI 自动设置格式
# ============================================================
print("\n[场景 2] AI 自动美化格式")
print("-" * 60)

print("  AI 设置表头样式: 加粗 + 蓝色背景...")
for col in "ABCDE":
    set(f"/Sheet1/{col}1", bold="true", fill="4472C4", font_color="FFFFFF")

print("  AI 设置合计行: 加粗 + 黄色背景...")
for col in "ABCDE":
    set(f"/Sheet1/{col}6", bold="true", fill="FFC000")

print("  AI 添加边框...")
for row in range(1, 9):
    for col in "ABCDE":
        set(f"/Sheet1/{col}{row}", border="thin")

# ============================================================
# 场景3: AI 生成可视化预览
# ============================================================
print("\n[场景 3] AI 生成可视化预览")
print("-" * 60)

html_path = "/workspace/ai_demo.html"
subprocess.run(["officecli", "view", FILE, "html", "-o", html_path], capture_output=True)
print(f"  HTML 预览: {html_path} ({os.path.getsize(html_path)} bytes)")
print("  AI 可以打开这个 HTML 检查排版是否正确")

# ============================================================
# 场景4: AI 批量操作
# ============================================================
print("\n[场景 4] AI 批量操作（一次命令完成多件事）")
print("-" * 60)

batch_cmds = json.dumps([
    {"command": "add", "parent": "/Sheet1", "type": "cell", "props": {"ref": "A10", "value": "批量添加的行"}},
    {"command": "add", "parent": "/Sheet1", "type": "cell", "props": {"ref": "B10", "formula": "SUM(B2:B4)"}},
    {"command": "set", "path": "/Sheet1/A10", "props": {"bold": "true", "fill": "00FF00"}},
])
subprocess.run(["officecli", "batch", FILE, "--commands", batch_cmds], capture_output=True)
print("  批量执行了 3 个操作: 添加2个单元格 + 设置样式")

# ============================================================
# 场景5: AI 导出为其他格式
# ============================================================
print("\n[场景 5] AI 导出数据")
print("-" * 60)

# 读取所有数据为 JSON
result = subprocess.run(
    ["officecli", "query", FILE, "cell", "--json"],
    capture_output=True, text=True
)
data = json.loads(result.stdout)
print(f"  AI 可以把整个 Excel 读成 JSON: {len(data['data']['results'])} 个单元格")
print("  这些数据可以:")
print("    - 传给数据库")
print("    - 生成报告")
print("    - 做数据分析")
print("    - 导入到其他系统")

print("\n" + "=" * 60)
print(" 总结：AI 用 OfficeCLI 能做什么？")
print("=" * 60)
print("""
1. 📖 读取数据
   - 读任意单元格的值、公式、格式
   - 获得自动计算的结果 (computedValue)
   - 查询整个工作簿的结构

2. ✏️ 写入/修改
   - 写入新数据、新公式
   - 修改已有内容
   - 设置格式（字体、颜色、边框、填充）

3. 📊 计算
   - 150+ 内置函数自动求值
   - 跨表公式（VLOOKUP等）
   - 修改数据源后自动重算（用 computedValue）

4. 🎨 美化
   - 条件格式
   - 数据透视表
   - 图表

5. 🔄 批量
   - 一次命令执行多个操作
   - 模板合并（JSON填充{{key}}）
   - 批量导入/导出

6. 👁️ 可视化
   - HTML 渲染预览
   - PNG 截图（给多模态 AI 看）
   - 大纲视图

7. 💾 输出
   - JSON（AI 解析）
   - HTML（浏览器查看）
   - PNG（截图）
""")
print(f"📁 生成的文件:")
print(f"  - {FILE}")
print(f"  - {html_path}")
print("=" * 60)
