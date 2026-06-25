#!/bin/bash

# auto-fix Skill - 自动修复脚本

set -e

PROJECT_ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
BACKEND_DIR="$PROJECT_ROOT/backend"
REPORT_FILE="$PROJECT_ROOT/outputs/fix-report.md"

echo "=== Auto Fix Started ==="

mkdir -p "$PROJECT_ROOT/outputs"

cat > "$REPORT_FILE" << EOF
# Auto Fix Report

Generated: $(date)

## Issues Found

EOF

FIX_COUNT=0

# 检查并修复缺少的 import
echo "--- Checking for missing imports ---"

# 检查 Controller 中未使用的 import
if grep -r "import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;" "$BACKEND_DIR/src/main/java/com/agentcrud/backend/controller/" > /dev/null 2>&1; then
    if ! grep -r "QueryWrapper" "$BACKEND_DIR/src/main/java/com/agentcrud/backend/controller/" | grep -v "import" > /dev/null 2>&1; then
        echo "Found unused import: QueryWrapper in Controller"
        sed -i '/import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;/d' "$BACKEND_DIR/src/main/java/com/agentcrud/backend/controller/CustomerController.java"
        echo "- Fixed: Removed unused QueryWrapper import" >> "$REPORT_FILE"
        FIX_COUNT=$((FIX_COUNT + 1))
    fi
fi

# 检查 application.yml 配置
if [ ! -f "$BACKEND_DIR/src/main/resources/application.yml" ]; then
    echo "Missing application.yml"
    echo "- Issue: Missing application.yml" >> "$REPORT_FILE"
else
    echo "- application.yml exists" >> "$REPORT_FILE"
fi

# 检查 MyBatis Plus 配置
if [ ! -f "$BACKEND_DIR/src/main/java/com/agentcrud/backend/config/MyBatisPlusConfig.java" ]; then
    echo "Missing MyBatisPlusConfig"
    echo "- Issue: Missing MyBatisPlusConfig" >> "$REPORT_FILE"
else
    echo "- MyBatisPlusConfig exists" >> "$REPORT_FILE"
fi

# 总结
echo "" >> "$REPORT_FILE"
echo "## Fix Summary" >> "$REPORT_FILE"
echo "" >> "$REPORT_FILE"
echo "Total fixes applied: $FIX_COUNT" >> "$REPORT_FILE"

echo ""
echo "=== Auto Fix Completed: $FIX_COUNT fixes applied ==="
