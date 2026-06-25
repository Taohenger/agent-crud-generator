# generate-frontend Skill

## 概述

生成前端 CRUD 页面的 Skill。

## 输入

YAML 格式的模块定义：

```yaml
ModuleName:
  - fieldName: fieldType
```

## 输出

- List.vue（列表页）
- Edit.vue（编辑页）
- api.ts（API 接口）
- router.ts（路由配置）
- menu.ts（菜单配置）

## 执行步骤

1. 解析模块定义
2. 生成 API 接口文件
3. 生成列表页面
4. 生成编辑页面
5. 生成路由配置
6. 生成菜单配置

## 依赖

- 无（独立 Skill）

## 验收标准

- [ ] 页面可以正常显示
- [ ] 列表页支持分页和搜索
- [ ] 编辑页支持新增和修改
- [ ] API 调用正确
