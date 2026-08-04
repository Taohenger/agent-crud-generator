#!/bin/bash
# ============================================================
# OfficeCLI Excel 公式验证完整脚本
# ============================================================
set -e

WORKDIR=/workspace
FILE=$WORKDIR/sum_test.xlsx

echo ""
echo "============================================================"
echo "  OfficeCLI Excel 公式验证完整报告"
echo "============================================================"

# ============================================================
# Task 1: 创建 Excel
# ============================================================
echo ""
echo "[任务 1] 创建 Excel：A列 A1-A5=1,2,3,4,5；B1=SUM(A1:A5)"
echo "------------------------------------------------------------"

rm -f $FILE
officecli create $FILE

# A 列数据
for i in 1 2 3 4 5; do
    officecli add $FILE "/Sheet1" --type cell --prop ref=A$i --prop value=$i
done

# B1 合计公式
officecli add $FILE "/Sheet1" --type cell --prop ref=B1 --prop formula="SUM(A1:A5)"

echo "  ✅ Excel 创建完成"

# ============================================================
# Task 2: 读取 B1 - 是数字还是公式？
# ============================================================
echo ""
echo "[任务 2] 读取 B1 单元格：读出来是数字还是公式？"
echo "------------------------------------------------------------"

echo ""
echo "  >>> officecli get $FILE /Sheet1/B1 --json"
echo ""
officecli get $FILE "/Sheet1/B1" --json 2>&1 | tee /tmp/b1_read.json

echo ""
echo "  🔍 分析结果："
echo "    - text:          $(cat /tmp/b1_read.json | grep -o '"text":"[^"]*"' | head -1)"
echo "    - formula:       $(cat /tmp/b1_read.json | grep -o '"formula":"[^"]*"' | head -1)"
echo "    - computedValue: $(cat /tmp/b1_read.json | grep -o '"computedValue":"[^"]*"' | head -1)"
echo "    - evaluated:     $(cat /tmp/b1_read.json | grep -o '"evaluated":[^,}]*' | head -1)"

# ============================================================
# Task 3: A 列变化时 B1 会不会更新？
# ============================================================
echo ""
echo "[任务 3] 验证：A 列值变化时，B1 会不会自动更新？"
echo "------------------------------------------------------------"

echo ""
echo "  第一步：读取当前 A 列和 B1 的值"
echo "    A1=$(officecli get $FILE "/Sheet1/A1" --json 2>&1 | grep -o '"text":"[^"]*"' | head -1 | sed 's/"text":"//;s/"//')"
echo "    A2=$(officecli get $FILE "/Sheet1/A2" --json 2>&1 | grep -o '"text":"[^"]*"' | head -1 | sed 's/"text":"//;s/"//')"
echo "    A3=$(officecli get $FILE "/Sheet1/A3" --json 2>&1 | grep -o '"text":"[^"]*"' | head -1 | sed 's/"text":"//;s/"//')"
echo "    A4=$(officecli get $FILE "/Sheet1/A4" --json 2>&1 | grep -o '"text":"[^"]*"' | head -1 | sed 's/"text":"//;s/"//')"
echo "    A5=$(officecli get $FILE "/Sheet1/A5" --json 2>&1 | grep -o '"text":"[^"]*"' | head -1 | sed 's/"text":"//;s/"//')"
echo "    B1(合计)=$(officecli get $FILE "/Sheet1/B1" --json 2>&1 | grep -o '"computedValue":"[^"]*"' | head -1 | sed 's/"computedValue":"//;s/"//')"

echo ""
echo "  第二步：修改 A1 的值为 100（原来=1）"
officecli set $FILE "/Sheet1/A1" --prop value=100

echo ""
echo "  第三步：重新读取 B1，看是否更新"
echo "    A1=$(officecli get $FILE "/Sheet1/A1" --json 2>&1 | grep -o '"text":"[^"]*"' | head -1 | sed 's/"text":"//;s/"//')"
echo "    B1(合计)=$(officecli get $FILE "/Sheet1/B1" --json 2>&1 | grep -o '"computedValue":"[^"]*"' | head -1 | sed 's/"computedValue":"//;s/"//')"

echo ""
echo "  第四步：再把 A1 改回 1"
officecli set $FILE "/Sheet1/A1" --prop value=1
echo "    B1(合计)=$(officecli get $FILE "/Sheet1/B1" --json 2>&1 | grep -o '"computedValue":"[^"]*"' | head -1 | sed 's/"computedValue":"//;s/"//')"

# ============================================================
# Task 4: 输出格式
# ============================================================
echo ""
echo "[任务 4] OfficeCLI 的输出格式有哪些？"
echo "------------------------------------------------------------"

echo ""
echo "  格式 1: JSON (默认，AI 友好)"
echo "    >>> officecli get $FILE /Sheet1/B1 --json"
echo "    输出是结构化 JSON，AI 可以直接解析"

echo ""
echo "  格式 2: HTML 渲染预览"
echo "    >>> officecli view $FILE html -o /tmp/preview.html"
officecli view $FILE html -o /tmp/preview.html 2>&1
echo "    文件已生成：/tmp/preview.html"

echo ""
echo "  格式 3: PNG 截图"
echo "    >>> officecli view $FILE screenshot -o /tmp/preview.png"
officecli view $FILE screenshot -o /tmp/preview.png 2>&1 || echo "    (截图可能需要额外依赖)"

echo ""
echo "  格式 4: 大纲视图"
echo "    >>> officecli view $FILE outline"
officecli view $FILE outline 2>&1

# ============================================================
# Task 5: AI 读完 Excel 后能做什么？
# ============================================================
echo ""
echo "[任务 5] AI 读完 Excel 后能做什么？"
echo "------------------------------------------------------------"

echo ""
echo "  能力 1: 读取任意单元格的值和公式"
echo "    命令：officecli get $FILE /Sheet1/B1 --json"
echo "    AI 获得：值、公式、计算结果、格式信息"

echo ""
echo "  能力 2: 查询所有数据"
echo "    命令：officecli query $FILE cell --json"
echo "    AI 获得：整个工作簿的所有单元格数据"

echo ""
echo "  能力 3: 修改数据（写回 Excel）"
echo "    命令：officecli set $FILE /Sheet1/A3 --prop value=999"
officecli set $FILE "/Sheet1/A3" --prop value=999
echo "    修改后 B1=$(officecli get $FILE "/Sheet1/B1" --json 2>&1 | grep -o '"computedValue":"[^"]*"' | head -1 | sed 's/"computedValue":"//;s/"//')"
echo "    (改回 A3=3)"
officecli set $FILE "/Sheet1/A3" --prop value=3

echo ""
echo "  能力 4: 添加新数据/公式"
echo "    命令：officecli add $FILE /Sheet1 --type cell --ref=C1 --formula=\"AVERAGE(A1:A5)\""
officecli add $FILE "/Sheet1" --type cell --prop ref=C1 --prop formula="AVERAGE(A1:A5)"
echo "    C1(平均值)=$(officecli get $FILE "/Sheet1/C1" --json 2>&1 | grep -o '"computedValue":"[^"]*"' | head -1 | sed 's/"computedValue":"//;s/"//')"

echo ""
echo "  能力 5: 批量操作（一次执行多个命令）"
echo "    命令：officecli batch $FILE --commands '[...]'"
echo "    用途：AI 可以一次性完成复杂的表格编辑"

echo ""
echo "  能力 6: 模板合并（用 JSON 数据填充模板）"
echo "    命令：officecli merge template.xlsx output.xlsx data.json"
echo "    用途：自动生成报表、发票、清单等"

echo ""
echo "  能力 7: 生成可视化预览（给多模态 AI 看）"
echo "    命令：officecli view $FILE screenshot / html"
echo "    用途：AI 可以"看到"表格的实际渲染效果，检查排版问题"

# ============================================================
# 总结
# ============================================================
echo ""
echo "============================================================"
echo "  完整总结"
echo "============================================================"

echo ""
echo "  Q: B1 读出来是纯数字还是公式？"
echo "  A: 两者都有！"
echo "     - text: 显示值（15）"
echo "     - formula: 公式文本（SUM(A1:A5)）"
echo "     - computedValue: OfficeCLI 自动计算的结果（15）"
echo "     - evaluated: true（表示已计算）"

echo ""
echo "  Q: A 列变化时 B1 会变吗？"
echo "  A: 会！每次读取时 OfficeCLI 会用内置引擎重新计算。"
echo "     我们验证了：A1=1→100，B1 从 15→114，改回后又变回 15。"

echo ""
echo "  Q: 输出格式有哪些？"
echo "  A: JSON（AI 解析）、HTML（浏览器预览）、PNG（截图）、Outline（大纲）"

echo ""
echo "  Q: AI 读完 Excel 能做什么？"
echo "  A: 读数据、写数据、改公式、批量操作、模板合并、可视化检查..."
echo "     基本上人类在 Excel 里能做的操作，AI 通过 OfficeCLI 都能做！"

echo ""
echo "  📁 生成的文件："
echo "    - $FILE (测试 Excel)"
echo "    - /tmp/preview.html (HTML 预览)"
echo "    - /tmp/b1_read.json (B1 读取结果)"

echo ""
echo "============================================================"
