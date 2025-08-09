package com.delic.system.service;

import java.util.List;
import com.delic.system.domain.Customer;

/**
 * api-客户信息Service接口
 * 
 * @author delic
 * @date 2025-05-17
 */
public interface ICustomerService 
{
    /**
     * 查询api-客户信息
     * 
     * @param customerId api-客户信息主键
     * @return api-客户信息
     */
    public Customer selectCustomerByCustomerId(Long customerId);

    /**
     * 查询api-客户信息列表
     * 
     * @param customer api-客户信息
     * @return api-客户信息集合
     */
    public List<Customer> selectCustomerList(Customer customer);

    /**
     * 新增api-客户信息
     * 
     * @param customer api-客户信息
     * @return 结果
     */
    public int insertCustomer(Customer customer);

    /**
     * 修改api-客户信息
     * 
     * @param customer api-客户信息
     * @return 结果
     */
    public int updateCustomer(Customer customer);

    /**
     * 批量删除api-客户信息
     * 
     * @param customerIds 需要删除的api-客户信息主键集合
     * @return 结果
     */
    public int deleteCustomerByCustomerIds(String customerIds);

    /**
     * 删除api-客户信息信息
     * 
     * @param customerId api-客户信息主键
     * @return 结果
     */
    public int deleteCustomerByCustomerId(Long customerId);
}
