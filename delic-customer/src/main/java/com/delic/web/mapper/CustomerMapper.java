package com.delic.web.mapper;


import com.delic.web.domain.entity.Customer;

import java.util.List;

/**
 * api-客户信息Mapper接口
 *
 * @author delic
 * @date 2025-05-17
 */
public interface CustomerMapper {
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
     * 删除api-客户信息
     *
     * @param customerId api-客户信息主键
     * @return 结果
     */
    public int deleteCustomerByCustomerId(Long customerId);

    /**
     * 批量删除api-客户信息
     *
     * @param customerIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCustomerByCustomerIds(String[] customerIds);

    Customer selectCustomerByUserName(String userName);

    Customer selectCustomerByPromotionNo(String promotionNo);
}
