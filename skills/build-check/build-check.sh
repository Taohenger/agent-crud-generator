#!/bin/bash

# build-check Skill - 自动构建检查脚本

set -e

PROJECT_ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
BACKEND_DIR="$PROJECT_ROOT/backend"
FRONTEND_DIR="$PROJECT_ROOT/frontend"
REPORT_FILE="$PROJECT_ROOT/outputs/build-report.md"

echo "=== Build Check Started ==="
echo "Project Root: $PROJECT_ROOT"

# 创建输出目录
mkdir -p "$PROJECT_ROOT/outputs"

# 初始化报告
cat > "$REPORT_FILE" << EOF
# Build Check Report

Generated: $(date)

## Summary

EOF

BACKEND_STATUS="PASS"
FRONTEND_STATUS="PASS"

# 后端构建检查
echo ""
echo "--- Backend Build Check ---"
cd "$BACKEND_DIR"

if mvn clean compile -q; then
    echo "Backend: COMPILE SUCCESS"
    echo "- Backend Compile: PASS" >> "$REPORT_FILE"
else
    echo "Backend: COMPILE FAILED"
    echo "- Backend Compile: FAIL" >> "$REPORT_FILE"
    BACKEND_STATUS="FAIL"
fi

if [ "$BACKEND_STATUS" = "PASS" ]; then
    if mvn test -q; then
        echo "Backend: TEST SUCCESS"
        echo "- Backend Test: PASS" >> "$REPORT_FILE"
    else
        echo "Backend: TEST FAILED"
        echo "- Backend Test: FAIL" >> "$REPORT_FILE"
        BACKEND_STATUS="FAIL"
    fi
fi

# 前端构建检查
echo ""
echo "--- Frontend Build Check ---"
cd "$FRONTEND_DIR"

if [ ! -d "node_modules" ]; then
    echo "Frontend: Installing dependencies..."
    npm install
fi

if npm run build; then
    echo "Frontend: BUILD SUCCESS"
    echo "- Frontend Build: PASS" >> "$REPORT_FILE"
else
    echo "Frontend: BUILD FAILED"
    echo "- Frontend Build: FAIL" >> "$REPORT_FILE"
    FRONTEND_STATUS="FAIL"
fi

# 生成总结
echo "" >> "$REPORT_FILE"
echo "## Result" >> "$REPORT_FILE"
echo "" >> "$REPORT_FILE"

if [ "$BACKEND_STATUS" = "PASS" ] && [ "$FRONTEND_STATUS" = "PASS" ]; then
    echo "**Overall: PASS**" >> "$REPORT_FILE"
    echo ""
    echo "=== Build Check: ALL PASSED ==="
    exit 0
else
    echo "**Overall: FAIL**" >> "$REPORT_FILE"
    echo ""
    echo "=== Build Check: FAILED ==="
    exit 1
fi
EOF

chmod +x /workspace/agent-crud-generator/skills/build-check/build-check.sh
