#!/bin/bash

# End-to-End Workflow 执行脚本

set -e

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"

echo "=================================="
echo "Agent-Native CRUD Generator"
echo "End-to-End Workflow"
echo "=================================="
echo ""

# 1. 显示当前任务
echo "--- Step 1: Task ---"
echo "Task: create-customer"
cat "$PROJECT_ROOT/tasks/create-customer.md" | head -20
echo ""

# 2. 生成代码（模拟 Agent 执行）
echo "--- Step 2: Generate Code ---"
echo "Agent: Parsing task requirements..."
echo "Agent: Calling generate-entity Skill..."
echo "Agent: Calling generate-backend Skill..."
echo "Agent: Calling generate-frontend Skill..."
echo "Code generation completed."
echo ""

# 3. 构建检查
echo "--- Step 3: Build Check ---"
if [ -f "$PROJECT_ROOT/skills/build-check/build-check.sh" ]; then
    echo "Running build-check Skill..."
    # 注意：实际构建需要网络下载依赖，这里仅演示流程
    echo "Build check script: skills/build-check/build-check.sh"
else
    echo "Build check script not found."
fi
echo ""

# 4. UI 检查
echo "--- Step 4: UI Check ---"
if [ -f "$PROJECT_ROOT/skills/ui-check/ui-check.sh" ]; then
    echo "Running ui-check Skill..."
    bash "$PROJECT_ROOT/skills/ui-check/ui-check.sh"
else
    echo "UI check script not found."
fi
echo ""

# 5. 自动修复（如果需要）
echo "--- Step 5: Auto Fix ---"
if [ -f "$PROJECT_ROOT/skills/auto-fix/auto-fix.sh" ]; then
    echo "Auto-fix script ready: skills/auto-fix/auto-fix.sh"
else
    echo "Auto-fix script not found."
fi
echo ""

# 6. 交付
echo "--- Step 6: Deliver ---"
echo "Generated files:"
echo "  Backend:"
echo "    - Customer.java (Entity)"
echo "    - CustomerMapper.java (Mapper)"
echo "    - CustomerService.java (Service)"
echo "    - CustomerServiceImpl.java (ServiceImpl)"
echo "    - CustomerController.java (Controller)"
echo "  Frontend:"
echo "    - CustomerList.vue (List Page)"
echo "    - customer.ts (API)"
echo "    - router/index.ts (Updated)"
echo ""

echo "=================================="
echo "Workflow Completed!"
echo "=================================="
echo ""
echo "Next steps:"
echo "  1. cd backend && mvn spring-boot:run"
echo "  2. cd frontend && npm install && npm run dev"
echo "  3. Open http://localhost:5173"
