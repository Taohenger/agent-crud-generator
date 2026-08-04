#!/bin/bash
# OfficeCLI Excel 能力全面测试

set -e

echo "="
echo " OfficeCLI Excel 能力测试"
echo "="

# ============================================================
# 测试 1: 创建带公式的 Excel 文件
# ============================================================
echo ""
echo "[测试 1] 创建带公式的 Excel 文件..."

officecli create /workspace/oc_test.xlsx

# 添加表头
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=A1 --prop value="产品"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=B1 --prop value="单价"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=C1 --prop value="数量"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=D1 --prop value="总价"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=E1 --prop value="折扣后"

# 添加数据
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=A2 --prop value="产品A"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=B2 --prop value=100
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=C2 --prop value=5
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=D2 --prop formula="B2*C2"

officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=A3 --prop value="产品B"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=B3 --prop value=200
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=C3 --prop value=3
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=D3 --prop formula="B3*C3"

# 公式: 折扣后 = 总价 * 0.8
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=E2 --prop formula="D2*0.8"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=E3 --prop formula="D3*0.8"

# 合计行
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=A5 --prop value="合计"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=D5 --prop formula="SUM(D2:D3)"

echo "  创建成功!"

# ============================================================
# 测试 2: 读取公式和计算值
# ============================================================
echo ""
echo "[测试 2] 读取公式和计算值..."

echo "  D2 单元格 (公式 B2*C2):"
officecli get /workspace/oc_test.xlsx "/Sheet1/D2" --json 2>&1

echo ""
echo "  D5 单元格 (SUM 公式):"
officecli get /workspace/oc_test.xlsx "/Sheet1/D5" --json 2>&1

# ============================================================
# 测试 3: 创建隐藏工作表并测试
# ============================================================
echo ""
echo "[测试 3] 创建隐藏工作表..."

officecli add /workspace/oc_test.xlsx "/" --type sheet --prop name="隐藏Sheet" --prop hidden=true
officecli add /workspace/oc_test.xlsx "/隐藏Sheet" --type cell --prop ref=A1 --prop value="这是隐藏的工作表内容"

echo "  隐藏工作表已创建"

echo ""
echo "  所有工作表列表:"
officecli query /workspace/oc_test.xlsx sheet --json 2>&1

# ============================================================
# 测试 4: 自定义格式隐藏值 (;;;)
# ============================================================
echo ""
echo "[测试 4] 自定义格式隐藏值测试..."

officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=G1 --prop value="格式隐藏测试"
officecli add /workspace/oc_test.xlsx "/Sheet1" --type cell --prop ref=G2 --prop value="这个值被隐藏了" --prop numberformat=";;;"

echo ""
echo "  G2 单元格 (自定义格式 ;;;):"
officecli get /workspace/oc_test.xlsx "/Sheet1/G2" --json 2>&1

# ============================================================
# 测试 5: 用 OfficeCLI 读取之前的测试文件
# ============================================================
echo ""
echo "[测试 5] 读取之前创建的 test_data.xlsx..."

echo "  销售数据 Sheet 的单元格:"
officecli get /workspace/test_data.xlsx "/销售数据/D2" --json 2>&1

echo ""
echo "  所有工作表 (含隐藏的):"
officecli query /workspace/test_data.xlsx sheet --json 2>&1

# ============================================================
# 测试 6: 视图模式
# ============================================================
echo ""
echo "[测试 6] 导出 HTML 预览..."
officecli view /workspace/oc_test.xlsx html -o /workspace/oc_test_preview.html 2>&1
echo "  HTML 预览已导出到 /workspace/oc_test_preview.html"

echo ""
echo "="
echo "  测试完成!"
echo "="
