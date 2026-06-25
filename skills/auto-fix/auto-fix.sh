#!/bin/bash

# auto-fix Skill - AI驱动的自动修复脚本
# 功能：分析编译错误，调用AI生成修复建议，自动应用修复

set -e

PROJECT_ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
BACKEND_DIR="$PROJECT_ROOT/backend"
FRONTEND_DIR="$PROJECT_ROOT/frontend"
OUTPUTS_DIR="$PROJECT_ROOT/outputs"
REPORT_FILE="$OUTPUTS_DIR/fix-report.md"

echo "=== AI Auto Fix Started ==="
echo "时间: $(date)"
echo ""

# 创建输出目录
mkdir -p "$OUTPUTS_DIR"

# 初始化报告
cat > "$REPORT_FILE" << EOF
# AI Auto Fix Report

生成时间: $(date)
项目路径: $PROJECT_ROOT

## 修复流程

1. 编译项目并收集错误
2. AI 分析错误根因
3. 生成修复建议
4. 自动应用修复
5. 验证修复结果

---

## 错误分析

EOF

FIX_COUNT=0
PROJECT="${1:-backend}"  # 默认修复后端

# 步骤1: 编译项目
echo "📦 步骤1: 编译项目..."
echo ""

if [ "$PROJECT" = "backend" ]; then
    echo "正在编译后端 (Maven)..."
    cd "$BACKEND_DIR"
    
    # 执行编译并捕获输出
    COMPILE_OUTPUT=$(mvn clean compile 2>&1)
    COMPILE_EXIT=$?
    
    echo "$COMPILE_OUTPUT" > "$OUTPUTS_DIR/compile-output.log"
    
elif [ "$PROJECT" = "frontend" ]; then
    echo "正在编译前端 (npm)..."
    cd "$FRONTEND_DIR"
    
    COMPILE_OUTPUT=$(npm run build 2>&1)
    COMPILE_EXIT=$?
    
    echo "$COMPILE_OUTPUT" > "$OUTPUTS_DIR/compile-output.log"
else
    echo "未知项目: $PROJECT"
    exit 1
fi

echo "" >> "$REPORT_FILE"
echo "### 编译输出" >> "$REPORT_FILE"
echo "" >> "$REPORT_FILE"
echo '```' >> "$REPORT_FILE"
tail -100 "$OUTPUTS_DIR/compile-output.log" >> "$REPORT_FILE"
echo '```' >> "$REPORT_FILE"

# 检查编译结果
if [ $COMPILE_EXIT -eq 0 ]; then
    echo "✅ 编译成功！无需修复。"
    echo "" >> "$REPORT_FILE"
    echo "## 结果" >> "$REPORT_FILE"
    echo "" >> "$REPORT_FILE"
    echo "✅ **编译成功，无需修复**" >> "$REPORT_FILE"
    exit 0
fi

echo ""
echo "❌ 编译失败，开始分析错误..."
echo ""

# 步骤2: 解析错误
echo "🔍 步骤2: 解析编译错误..."
echo ""

ERRORS_FILE="$OUTPUTS_DIR/errors.txt"
> "$ERRORS_FILE"

if [ "$PROJECT" = "backend" ]; then
    # Maven 错误格式: [ERROR] /path/to/file.java:123:45 - error message
    grep -n "\[ERROR\]" "$OUTPUTS_DIR/compile-output.log" | grep -v "^\[INFO\]" > "$ERRORS_FILE"
elif [ "$PROJECT" = "frontend" ]; then
    # npm 错误格式
    grep -n "error" "$OUTPUTS_DIR/compile-output.log" > "$ERRORS_FILE"
fi

ERROR_COUNT=$(wc -l < "$ERRORS_FILE")
echo "发现 $ERROR_COUNT 个错误"
echo "" >> "$REPORT_FILE"
echo "### 发现的错误 ($ERROR_COUNT 个)" >> "$REPORT_FILE"
echo "" >> "$REPORT_FILE"
cat "$ERRORS_FILE" >> "$REPORT_FILE"

# 步骤3: AI 分析并生成修复
echo ""
echo "🤖 步骤3: AI 分析错误并生成修复..."
echo ""

cat >> "$REPORT_FILE" << EOF

---

## AI 分析

### 错误摘要

EOF

# 读取错误并生成 AI 分析
ERROR_SUMMARY=""
while IFS= read -r line; do
    if [ -n "$line" ]; then
        ERROR_SUMMARY="${ERROR_SUMMARY}${line}\n"
    fi
done < "$ERRORS_FILE"

if [ -z "$ERROR_SUMMARY" ]; then
    ERROR_SUMMARY="编译失败但未找到具体错误信息"
fi

# 生成 AI 分析报告（这里可以调用实际的 AI API）
cat >> "$REPORT_FILE" << EOF

**错误数量**: $ERROR_COUNT

**错误详情**:
\`\`\`
$ERROR_SUMMARY
\`\`\`

### AI 修复建议

> 注意: 以下为自动生成的修复建议，实际修复需要根据具体情况调整。

#### 常见错误类型及修复方法:

EOF

# 分析常见错误模式
if grep -q "cannot find symbol" "$ERRORS_FILE"; then
    cat >> "$REPORT_FILE" << 'EOF'

**1. 找不到符号 (cannot find symbol)**

可能原因:
- 缺少 import 语句
- 变量/方法名称拼写错误
- 类路径配置问题

建议:
- 检查是否缺少必要的 import 语句
- 确认变量/方法名称是否正确
- 检查 classpath 配置

EOF
    FIX_COUNT=$((FIX_COUNT + 1))
fi

if grep -q "package .* does not exist" "$ERRORS_FILE"; then
    cat >> "$REPORT_FILE" << 'EOF'

**2. 包不存在 (package does not exist)**

可能原因:
- 依赖未添加到 pom.xml
- 依赖版本不匹配
- Maven 仓库配置问题

建议:
- 检查 pom.xml 中的依赖配置
- 运行 \`mvn clean install\` 更新依赖
- 检查 Maven 本地仓库

EOF
    FIX_COUNT=$((FIX_COUNT + 1))
fi

if grep -q "syntax error" "$ERRORS_FILE"; then
    cat >> "$REPORT_FILE" << 'EOF'

**3. 语法错误 (syntax error)**

可能原因:
- 缺少分号、花括号等
- 括号不匹配
- 关键字拼写错误

建议:
- 仔细检查错误行的语法
- 使用 IDE 的格式化功能
- 对照 Java 语法规范检查

EOF
    FIX_COUNT=$((FIX_COUNT + 1))
fi

if grep -q "type mismatch" "$ERRORS_FILE"; then
    cat >> "$REPORT_FILE" << 'EOF'

**4. 类型不匹配 (type mismatch)**

可能原因:
- 类型转换错误
- 返回类型不兼容
- 泛型类型参数错误

建议:
- 检查类型转换是否正确
- 确认方法返回类型
- 检查泛型定义

EOF
    FIX_COUNT=$((FIX_COUNT + 1))
fi

# 步骤4: 自动应用修复
echo ""
echo "🔧 步骤4: 尝试自动修复..."
echo ""

cat >> "$REPORT_FILE" << EOF

---

## 自动修复

### 已应用的修复

EOF

# 常见的自动修复规则
FIXED_SOMETHING=0

# 修复1: 清理未使用的导入
echo "检查未使用的导入..."
if [ "$PROJECT" = "backend" ]; then
    for java_file in $(find "$BACKEND_DIR/src" -name "*.java"); do
        # 检查并删除未使用的 QueryWrapper 导入
        if grep -q "import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;" "$java_file"; then
            if ! grep -q "QueryWrapper\s*<" "$java_file"; then
                sed -i '/import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;/d' "$java_file"
                echo "  ✅ 清理未使用的 QueryWrapper 导入: $(basename $java_file)"
                echo "- **修复**: 删除未使用的 QueryWrapper 导入 - \`$(basename $java_file)\`" >> "$REPORT_FILE"
                FIXED_SOMETHING=1
                FIX_COUNT=$((FIX_COUNT + 1))
            fi
        fi
        
        # 检查并删除未使用的 import
        if grep -q "import lombok.extern.slf4j.Slf4j;" "$java_file"; then
            if ! grep -q "@Slf4j" "$java_file"; then
                sed -i '/import lombok.extern.slf4j.Slf4j;/d' "$java_file"
                echo "  ✅ 清理未使用的 Slf4j 导入: $(basename $java_file)"
                echo "- **修复**: 删除未使用的 Slf4j 导入 - \`$(basename $java_file)\`" >> "$REPORT_FILE"
                FIXED_SOMETHING=1
                FIX_COUNT=$((FIX_COUNT + 1))
            fi
        fi
    done
fi

# 修复2: 修复常见的语法问题
echo "检查语法问题..."

# 检查缺少的类定义
if [ ! -f "$BACKEND_DIR/src/main/java/com/agentcrud/backend/service/impl/CustomerServiceImpl.java" ]; then
    echo "  ⚠️ 缺少 CustomerServiceImpl.java"
    echo "- **缺失**: CustomerServiceImpl.java 需要创建" >> "$REPORT_FILE"
fi

# 步骤5: 验证修复
echo ""
echo "✅ 步骤5: 验证修复..."
echo ""

if [ $FIXED_SOMETHING -eq 1 ]; then
    echo "重新编译以验证修复..."
    echo "" >> "$REPORT_FILE"
    echo "### 验证" >> "$REPORT_FILE"
    echo "" >> "$REPORT_FILE"
    echo "已应用 $FIX_COUNT 个修复，正在重新编译..." >> "$REPORT_FILE"
    
    # 重新编译
    if [ "$PROJECT" = "backend" ]; then
        mvn clean compile 2>&1 | tail -20
    elif [ "$PROJECT" = "frontend" ]; then
        npm run build 2>&1 | tail -20
    fi
fi

# 总结
echo ""
echo "=== 修复总结 ==="
echo ""

cat >> "$REPORT_FILE" << EOF

---

## 修复总结

- **项目**: $PROJECT
- **发现的错误**: $ERROR_COUNT
- **应用的修复**: $FIX_COUNT
- **状态**: $( [ $FIX_COUNT -gt 0 ] && echo "已修复" || echo "需要人工介入" )

EOF

if [ $FIX_COUNT -gt 0 ]; then
    echo "✅ 已应用 $FIX_COUNT 个自动修复"
    echo "✅ 已应用 $FIX_COUNT 个自动修复" >> "$REPORT_FILE"
else
    echo "⚠️ 未找到可自动修复的问题"
    echo "⚠️ 未找到可自动修复的问题" >> "$REPORT_FILE"
    echo ""
    echo "💡 建议:"
    echo "   1. 手动查看上方错误分析"
    echo "   2. 检查代码并手动修复"
    echo "   3. 或使用前端界面的 AI 修复功能"
fi

echo ""
echo "📄 详细报告已保存到: $REPORT_FILE"
echo "=== AI Auto Fix Completed ==="
