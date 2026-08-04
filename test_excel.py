"""
创建测试用 Excel 文件，包含公式和隐藏值
"""
import openpyxl
from openpyxl.styles import Font, PatternFill
from openpyxl.utils import get_column_letter

wb = openpyxl.Workbook()

# Sheet1: 数据和公式
ws1 = wb.active
ws1.title = "销售数据"

# 标题行
ws1['A1'] = "产品"
ws1['B1'] = "单价"
ws1['C1'] = "数量"
ws1['D1'] = "总价"  # 公式列
ws1['E1'] = "折扣后价格"  # 隐藏列

# 数据行
products = ["产品A", "产品B", "产品C", "产品D"]
prices = [100, 200, 150, 300]
quantities = [5, 3, 8, 2]

for i in range(4):
    row = i + 2
    ws1[f'A{row}'] = products[i]
    ws1[f'B{row}'] = prices[i]
    ws1[f'C{row}'] = quantities[i]
    # 公式：总价 = 单价 * 数量
    ws1[f'D{row}'] = f'=B{row}*C{row}'
    # 隐藏列：折扣后价格 = 总价 * 0.8
    ws1[f'E{row}'] = f'=D{row}*0.8'

# 隐藏 E 列
ws1.column_dimensions['E'].hidden = True

# 隐藏第6行（添加一些备注数据）
ws1['A6'] = "隐藏行备注：以上数据仅供内部参考"
ws1.row_dimensions[6].hidden = True

# 添加一个汇总公式
ws1['A8'] = "合计"
ws1['D8'] = '=SUM(D2:D5)'

# Sheet2: 更多公式测试
ws2 = wb.create_sheet("公式测试")

# 各种类型的公式
ws2['A1'] = "类型"
ws2['B1'] = "公式"
ws2['C1'] = "结果"

test_formulas = [
    ("SUM", "=1+1", 2),
    ("AVERAGE", "=AVERAGE(1,2,3,4,5)", 3),
    ("IF", '=IF(1>0,"是的","不是")', "是的"),
    ("VLOOKUP", '=VLOOKUP("产品A",\'销售数据\'!A2:D5,4,FALSE)', "会返回#N/A(需打开文件时计算)"),
    ("日期", "=TODAY()", "当前日期"),
]

for i, (f_type, formula, desc) in enumerate(test_formulas):
    row = i + 2
    ws2[f'A{row}'] = f_type
    ws2[f'B{row}'] = formula
    ws2[f'C{row}'] = formula  # 写入公式本身

# 自定义数字格式隐藏值（;;;）
ws2['A8'] = "自定义隐藏"
ws2['B8'] = "此单元格值被隐藏"
ws2['B8'].number_format = ';;;'

# Sheet3: 隐藏的工作表
ws3 = wb.create_sheet("隐藏Sheet")
ws3['A1'] = "这是一个隐藏的工作表"
ws3.sheet_state = 'hidden'

# 保存文件
wb.save('/workspace/test_data.xlsx')
print("✅ 测试文件已创建: /workspace/test_data.xlsx")
print()
print("文件包含:")
print("  - Sheet1 '销售数据': 含公式列、隐藏列(E)、隐藏行(6)")
print("  - Sheet2 '公式测试': 各类公式示例、自定义格式隐藏值")
print("  - Sheet3 '隐藏Sheet': 完全隐藏的工作表")
