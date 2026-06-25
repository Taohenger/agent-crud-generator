# End-to-End Workflow

## 完整工作流

```
Task (create-customer.md)
    ↓
Agent 解析需求
    ↓
generate-entity Skill
    ↓
生成 Customer.java
    ↓
generate-backend Skill
    ↓
生成 Mapper/Service/Controller
    ↓
generate-frontend Skill
    ↓
生成 Vue 页面/API/路由
    ↓
build-check Skill
    ↓
编译 + 测试
    ↓
┌─────────┴─────────┐
↓                   ↓
Success            Failed
↓                   ↓
ui-check         auto-fix
↓                   ↓
UI 验证          自动修复
↓                   ↓
Deliver          重新验证
```

## 工作流步骤

### 1. 需求输入

通过 Task 文件描述需求：

```yaml
Customer:
  - id: Long
  - name: String
  - phone: String
  - email: String
```

### 2. Agent 解析

Agent 读取 Task 文件，理解需求：

- 模块名称：Customer
- 字段列表：id, name, phone, email
- 需要生成：后端 + 前端

### 3. Skill 调度

Agent 按顺序调用 Skill：

1. generate-entity → 生成 Entity
2. generate-backend → 生成后端代码
3. generate-frontend → 生成前端代码

### 4. 构建验证

调用 build-check：

- 后端编译
- 后端测试
- 前端构建

### 5. 自动修复

如果构建失败：

- 调用 auto-fix 分析错误
- 尝试自动修复
- 重新构建验证

### 6. UI 验证

调用 ui-check：

- 检查页面文件
- 检查路由配置
- 检查 API 接口

### 7. 交付

所有验证通过后，输出：

- 后端代码（Entity/Mapper/Service/Controller）
- 前端代码（List.vue/API/Router）
- 构建报告
- UI 测试报告

## 执行脚本

```bash
# 执行完整工作流
cd /workspace/agent-crud-generator

# 1. 生成代码
# Agent 读取 tasks/create-customer.md
# 调用 generate-entity, generate-backend, generate-frontend

# 2. 构建检查
./skills/build-check/build-check.sh

# 3. 如果失败，自动修复
if [ $? -ne 0 ]; then
    ./skills/auto-fix/auto-fix.sh
    ./skills/build-check/build-check.sh
fi

# 4. UI 检查
./skills/ui-check/ui-check.sh

# 5. 完成交付
echo "Workflow completed successfully!"
```

## 里程碑

| 里程碑 | 状态 | 说明 |
|--------|------|------|
| M1 | 完成 | Harness Foundation + generate-entity |
| M2 | 完成 | generate-backend |
| M3 | 完成 | generate-frontend |
| M4 | 完成 | build-check + ui-check |
| M5 | 完成 | auto-fix |
| M6 | 完成 | End-to-End Workflow |
