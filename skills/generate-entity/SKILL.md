# generate-entity Skill

## 概述

生成 Java Entity 类的 Skill。

## 输入

YAML 格式的实体定义：

```yaml
EntityName:
  - fieldName: fieldType
  - fieldName: fieldType
```

## 输出

Java Entity 类文件。

## 执行步骤

1. 解析 YAML 输入
2. 生成 Entity 类代码
3. 添加 Lombok 注解
4. 添加 MyBatis Plus 注解
5. 输出到指定目录

## 示例

### 输入

```yaml
Customer:
  - id: Long
  - name: String
  - email: String
```

### 输出

```java
package com.agentcrud.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("customer")
public class Customer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String email;
}
```

## 依赖

- 无（独立 Skill）

## 验收标准

- [ ] 生成的代码可以编译通过
- [ ] 包含正确的包名和导入
- [ ] 使用 Lombok 和 MyBatis Plus 注解
