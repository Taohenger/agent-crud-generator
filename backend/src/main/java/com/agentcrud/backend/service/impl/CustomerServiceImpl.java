package com.agentcrud.backend.service.impl;

import com.agentcrud.backend.entity.Customer;
import com.agentcrud.backend.mapper.CustomerMapper;
import com.agentcrud.backend.service.CustomerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 客户服务实现类
 *
 * 提供客户相关的业务逻辑实现
 * 继承 MyBatis Plus 的 ServiceImpl，获得基础 CRUD 能力
 */
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {
}
