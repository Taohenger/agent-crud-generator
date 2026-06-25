# generate-backend Skill

## 概述

生成完整后端 CRUD 代码的 Skill。

## 输入

YAML 格式的模块定义：

```yaml
ModuleName:
  - fieldName: fieldType
```

## 输出

- Entity.java
- Mapper.java
- Service.java
- ServiceImpl.java
- Controller.java

## 执行步骤

1. 调用 generate-entity 生成 Entity
2. 生成 Mapper 接口
3. 生成 Service 接口和实现
4. 生成 Controller
5. 输出到指定目录

## 依赖

- generate-entity

## 验收标准

- [ ] 所有代码可以编译通过
- [ ] Controller 提供完整的 CRUD 接口
- [ ] Service 包含业务逻辑
- [ ] Mapper 继承 BaseMapper
