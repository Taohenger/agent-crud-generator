# Task: Create Customer Module

## 目标

创建 Customer 模块，包含完整的后端 CRUD 功能。

## 输入

```yaml
Customer:
  - id: Long
  - name: String
  - phone: String
  - email: String
```

## 执行步骤

1. 调用 generate-entity Skill 生成 Customer.java
2. 调用 generate-backend Skill 生成完整后端代码
3. 验证编译是否通过

## 输出

- Customer.java (Entity)
- CustomerMapper.java (Mapper)
- CustomerService.java (Service)
- CustomerServiceImpl.java (ServiceImpl)
- CustomerController.java (Controller)

## 验收标准

- [ ] 所有代码编译通过
- [ ] Controller 提供 /api/customer 接口
- [ ] 支持 CRUD 操作
