package com.agentcrud.backend.controller;

import com.agentcrud.backend.common.PageResult;
import com.agentcrud.backend.common.Result;
import com.agentcrud.backend.entity.Customer;
import com.agentcrud.backend.service.CustomerService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户管理控制器
 *
 * 提供客户信息的增删改查 REST API
 * 所有接口使用统一的 Result 响应封装
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * 获取客户列表（全部）
     *
     * @param keyword 搜索关键词（可选，匹配姓名/电话/邮箱）
     * @return 客户列表
     */
    @GetMapping
    public Result<List<Customer>> list(@RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Customer::getName, keyword)
                    .or().like(Customer::getPhone, keyword)
                    .or().like(Customer::getEmail, keyword);
        }
        wrapper.orderByDesc(Customer::getId);
        return Result.success(customerService.list(wrapper));
    }

    /**
     * 分页查询客户列表
     *
     * @param current 当前页码
     * @param size    每页大小
     * @param keyword 搜索关键词（可选）
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<Customer>> page(@RequestParam(defaultValue = "1") Integer current,
                                             @RequestParam(defaultValue = "10") Integer size,
                                             @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Customer::getName, keyword)
                    .or().like(Customer::getPhone, keyword)
                    .or().like(Customer::getEmail, keyword);
        }
        wrapper.orderByDesc(Customer::getId);
        Page<Customer> page = customerService.page(new Page<>(current, size), wrapper);
        return Result.success(PageResult.of(page));
    }

    /**
     * 根据 ID 获取客户详情
     *
     * @param id 客户 ID
     * @return 客户信息
     */
    @GetMapping("/{id}")
    public Result<Customer> getById(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error(404, "客户不存在");
        }
        return Result.success(customer);
    }

    /**
     * 新增客户
     *
     * @param customer 客户信息
     * @return 新增结果
     */
    @PostMapping
    public Result<Customer> save(@RequestBody Customer customer) {
        boolean success = customerService.save(customer);
        if (success) {
            return Result.success("创建成功", customer);
        }
        return Result.error("创建失败");
    }

    /**
     * 更新客户信息
     *
     * @param customer 客户信息
     * @return 更新结果
     */
    @PutMapping
    public Result<Customer> update(@RequestBody Customer customer) {
        boolean success = customerService.updateById(customer);
        if (success) {
            return Result.success("更新成功", customer);
        }
        return Result.error("更新失败");
    }

    /**
     * 删除客户
     *
     * @param id 客户 ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = customerService.removeById(id);
        if (success) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}
