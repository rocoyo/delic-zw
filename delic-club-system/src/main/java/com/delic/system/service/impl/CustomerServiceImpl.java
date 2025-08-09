package com.delic.system.service.impl;

import java.util.List;
import com.delic.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.delic.system.mapper.CustomerMapper;
import com.delic.system.domain.Customer;
import com.delic.system.service.ICustomerService;
import com.delic.common.core.text.Convert;

/**
 * api-客户信息Service业务层处理
 * 
 * @author delic
 * @date 2025-05-17
 */
@Service
public class CustomerServiceImpl implements ICustomerService 
{
    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 查询api-客户信息
     * 
     * @param customerId api-客户信息主键
     * @return api-客户信息
     */
    @Override
    public Customer selectCustomerByCustomerId(Long customerId)
    {
        return customerMapper.selectCustomerByCustomerId(customerId);
    }

    /**
     * 查询api-客户信息列表
     * 
     * @param customer api-客户信息
     * @return api-客户信息
     */
    @Override
    public List<Customer> selectCustomerList(Customer customer)
    {
        return customerMapper.selectCustomerList(customer);
    }

    /**
     * 新增api-客户信息
     * 
     * @param customer api-客户信息
     * @return 结果
     */
    @Override
    public int insertCustomer(Customer customer)
    {
        customer.setCreateTime(DateUtils.getNowDate());
        return customerMapper.insertCustomer(customer);
    }

    /**
     * 修改api-客户信息
     * 
     * @param customer api-客户信息
     * @return 结果
     */
    @Override
    public int updateCustomer(Customer customer)
    {
        customer.setUpdateTime(DateUtils.getNowDate());
        return customerMapper.updateCustomer(customer);
    }

    /**
     * 批量删除api-客户信息
     * 
     * @param customerIds 需要删除的api-客户信息主键
     * @return 结果
     */
    @Override
    public int deleteCustomerByCustomerIds(String customerIds)
    {
        return customerMapper.deleteCustomerByCustomerIds(Convert.toStrArray(customerIds));
    }

    /**
     * 删除api-客户信息信息
     * 
     * @param customerId api-客户信息主键
     * @return 结果
     */
    @Override
    public int deleteCustomerByCustomerId(Long customerId)
    {
        return customerMapper.deleteCustomerByCustomerId(customerId);
    }
}
