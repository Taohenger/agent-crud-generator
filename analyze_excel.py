"""
Excel 读写能力全面测试：公式、隐藏值检测
对比 openpyxl 和 OpenCLI(lark-cli) 的能力
"""
import openpyxl
from openpyxl import load_workbook

print("=" * 70)
print("📊 Excel 处理能力全面分析报告")
print("=" * 70)
print()

# ============================================================
# 1. 使用 openpyxl 读取测试
# ============================================================
print("📌 第一部分：Python openpyxl 库能力测试")
print("-" * 70)

wb = load_workbook('/workspace/test_data.xlsx')

# 1.1 读取所有工作表（包括隐藏的）
print("\n1.1 所有工作表列表（含隐藏）：")
for sheet_name in wb.sheetnames:
    ws = wb[sheet_name]
    state = ws.sheet_state
    hidden = "❌ 可见" if state == 'visible' else f"⚠️  隐藏"
    print(f"  - {sheet_name} [{hidden}]")

# 1.2 读取销售数据 sheet
print("\n1.2 销售数据 Sheet 详细分析：")
ws = wb['销售数据']

# 检测隐藏列
print("  隐藏列检测：")
for col_idx, col_dim in ws.column_dimensions.items():
    if col_dim.hidden:
        print(f"    - 列 {col_idx} 是隐藏的")

# 检测隐藏行
print("  隐藏行检测：")
for row_idx, row_dim in ws.row_dimensions.items():
    if row_dim.hidden:
        print(f"    - 行 {row_idx} 是隐藏的")

# 读取单元格（包括公式和值
print("\n  单元格内容分析（值 vs 公式）：")
for row in range(1, 9):
    for col in range(1, 6):
        cell = ws.cell(row=row, column=col)
        col_letter = openpyxl.utils.get_column_letter(col)
        cell_ref = f"{col_letter}{row}"
        value = cell.value
        is_formula = isinstance(value, str) and value.startswith('=')
        formula_mark = " [公式]" if is_formula else ""
        hidden_col = " (隐藏列)" if ws.column_dimensions.get(col_letter) and ws.column_dimensions[col_letter].hidden else ""
        hidden_row = " (隐藏行)" if ws.row_dimensions.get(row) and ws.row_dimensions[row].hidden else ""
        if value is not None:
            print(f"    {cell_ref}{hidden_col}{hidden_row}: {value}{formula_mark}")

# 1.3 公式测试 Sheet
print("\n1.3 公式测试 Sheet 分析：")
ws2 = wb['公式测试']
print("  公式列表：")
for row in range(2, 7):
    type_cell = ws2.cell(row=row, column=1)
    formula_cell = ws2.cell(row=row, column=3)
    if type_cell.value:
        formula = formula_cell.value
        print(f"    {type_cell.value}: {formula}")

# 检测自定义格式隐藏的单元格
print("\n  自定义格式隐藏值检测：")
cell_b8 = ws2['B8']
print(f"    B8 值: {cell_b8.value}")
print(f"    B8 数字格式: {cell_b8.number_format}")
print(f"    是否为隐藏格式(;;;): {'是' if cell_b8.number_format == ';;;' else '否'}")

# ============================================================
# 2. OpenCLI (lark-cli) 能力说明
# ============================================================
print("\n" + "=" * 70)
print("📌 第二部分：OpenCLI (lark-cli) 能力分析")
print("-" * 70)

print("""
OpenCLI 本身不直接处理本地 Excel 文件。
它通过集成的 lark-cli（飞书CLI）提供以下电子表格能力：

✅ 支持的能力：
  1. 导入本地 .xlsx/.xls/.csv 文件到飞书表格
     命令：lark-cli sheets +workbook-import --file <路径>

  2. 读取单元格（值、公式、样式、注释、数据验证）
     命令：lark-cli sheets +cells-get --include value,formula,style

  3. 写入单元格（值、公式、样式、注释）
     命令：lark-cli sheets +cells-set

  4. 检测隐藏行/列
     命令：lark-cli sheets +sheet-info --include hidden_rows,hidden_cols

  5. 隐藏/显示行列
     命令：lark-cli sheets +dim-hide / +dim-unhide

  6. 隐藏/显示工作表
     命令：lark-cli sheets +sheet-hide / +sheet-unhide

  7. 导出为 xlsx/csv
     命令：lark-cli sheets +workbook-export

  8. 公式验证
     命令：lark-cli sheets +formula-verify

⚠️ 重要限制：
  - 需要飞书账号认证（首次使用需要 lark-cli auth）
  - 所有操作在飞书云端进行，不是本地离线处理
  - 无法读取 Excel VBA 宏
  - 自定义数字格式隐藏值（;;;）可能无法直接检测
  - 需要联网

📋 典型工作流：
  本地 xlsx → 导入飞书 → 操作（读写/公式/隐藏） → 导出 xlsx
""")

# ============================================================
# 3. 能力对比总结
# ============================================================
print("=" * 70)
print("📌 第三部分：能力对比总结")
print("-" * 70)

print("""
┌─────────────────────────┬──────────────┬──────────────────┐
│ 功能                    │ openpyxl     │ OpenCLI+lark-cli │
├─────────────────────────┼──────────────┼──────────────────┤
│ 读取本地 .xlsx          │ ✅ 直接      │ ⚠️ 需导入飞书    │
│ 写入/修改公式           │ ✅ 直接      │ ✅ 支持         │
│ 读取公式文本            │ ✅ 直接      │ ✅ 支持         │
│ 读取公式计算结果         │ ❌ 不计算    │ ✅ 云端计算     │
│ 检测隐藏行/列           │ ✅ 直接      │ ✅ 支持         │
│ 检测隐藏工作表         │ ✅ 直接      │ ✅ 支持         │
│ 自定义格式隐藏(;;;)     │ ✅ 可检测   │ ⚠️ 不确定      │
│ 隐藏行列/工作表          │ ✅ 直接      │ ✅ 支持         │
│ 离线操作                │ ✅ 完全      │ ❌ 需要联网     │
│ 需要账号认证            │ ❌ 不需要    │ ✅ 需要飞书账号 │
│ VBA 宏支持             │ ❌ 不支持    │ ❌ 不支持       │
│ 批量大数据处理          │ ✅ 高效      │ ⚠️ 受API限制   │
└─────────────────────────┴──────────────┴──────────────────┘

📝 关键结论：
  1. 如果需要处理本地 Excel 文件的公式和隐藏值：推荐使用 openpyxl
  2. 如果需要团队协作和在线表格处理：使用 OpenCLI + lark-cli
  3. OpenCLI 本身是 Web/浏览器自动化工具，不是专门的 Excel 处理库
  4. OpenCLI 的真正价值是：把任何网站变成 CLI，供 AI Agent 调用
""")

print("=" * 70)
