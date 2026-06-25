#!/bin/bash

# ui-check Skill - UI 测试脚本

set -e

PROJECT_ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
REPORT_FILE="$PROJECT_ROOT/outputs/ui-report.md"

echo "=== UI Check Started ==="

mkdir -p "$PROJECT_ROOT/outputs"

cat > "$REPORT_FILE" << EOF
# UI Check Report

Generated: $(date)

## Checks

EOF

# 检查前端页面文件是否存在
echo "--- Checking frontend pages ---"

if [ -f "$PROJECT_ROOT/frontend/src/views/HomeView.vue" ]; then
    echo "- HomeView.vue: EXISTS" >> "$REPORT_FILE"
else
    echo "- HomeView.vue: MISSING" >> "$REPORT_FILE"
fi

if [ -f "$PROJECT_ROOT/frontend/src/views/customer/CustomerList.vue" ]; then
    echo "- CustomerList.vue: EXISTS" >> "$REPORT_FILE"
else
    echo "- CustomerList.vue: MISSING" >> "$REPORT_FILE"
fi

if [ -f "$PROJECT_ROOT/frontend/src/api/customer.ts" ]; then
    echo "- customer API: EXISTS" >> "$REPORT_FILE"
else
    echo "- customer API: MISSING" >> "$REPORT_FILE"
fi

# 检查路由配置
if grep -q "/customer" "$PROJECT_ROOT/frontend/src/router/index.ts"; then
    echo "- Customer route: CONFIGURED" >> "$REPORT_FILE"
else
    echo "- Customer route: MISSING" >> "$REPORT_FILE"
fi

echo "" >> "$REPORT_FILE"
echo "## Result" >> "$REPORT_FILE"
echo "" >> "$REPORT_FILE"
echo "UI components check completed." >> "$REPORT_FILE"

echo ""
echo "=== UI Check Completed ==="
