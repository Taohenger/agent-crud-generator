import api from './index'
import type { ApiResponse, PageData } from './index'

/**
 * 客户实体接口
 */
export interface Customer {
  id?: number
  name: string
  phone: string
  email: string
}

export const customerApi = {
  /**
   * 获取客户列表
   * @param keyword 搜索关键词
   */
  list(keyword?: string) {
    return api.get<ApiResponse<Customer[]>>('/customer', { params: { keyword } })
  },

  /**
   * 分页查询客户
   * @param current 当前页
   * @param size 每页大小
   * @param keyword 搜索关键词
   */
  page(current: number, size: number, keyword?: string) {
    return api.get<ApiResponse<PageData<Customer>>>('/customer/page', {
      params: { current, size, keyword }
    })
  },

  /**
   * 根据 ID 获取客户
   * @param id 客户 ID
   */
  getById(id: number) {
    return api.get<ApiResponse<Customer>>(`/customer/${id}`)
  },

  /**
   * 创建客户
   * @param data 客户数据
   */
  create(data: Customer) {
    return api.post<ApiResponse<Customer>>('/customer', data)
  },

  /**
   * 更新客户
   * @param data 客户数据
   */
  update(data: Customer) {
    return api.put<ApiResponse<Customer>>('/customer', data)
  },

  /**
   * 删除客户
   * @param id 客户 ID
   */
  delete(id: number) {
    return api.delete<ApiResponse<void>>(`/customer/${id}`)
  }
}
