package com.delic.web.service;

import com.delic.common.utils.DateUtils;
import com.delic.common.utils.StringUtils;
import com.delic.utils.CommonUtils;
import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.dto.CustomerUpdateDto;
import com.delic.web.domain.entity.Customer;
import com.delic.web.mapper.CustomerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * api-客户信息Service业务层处理
 *
 * @author delic
 * @date 2025-05-17
 */
@Service
public class CustomerService {
    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 查询api-客户信息
     *
     * @param customerId api-客户信息主键
     * @return api-客户信息
     */

    public Customer selectCustomerByCustomerId(Long customerId) {
        return customerMapper.selectCustomerByCustomerId(customerId);
    }

    public int updateCustomer(CustomerUpdateDto updateDto) {
        Customer customer = new Customer();
        customer.setCustomerId(CustomerSecurityUtils.getUserId());
        if (StringUtils.isNotBlank(updateDto.getUserPhone())) {
            customer.setUserPhone(updateDto.getUserPhone());
        }
        if (StringUtils.isNotBlank(updateDto.getNickName())) {
            customer.setNickName(updateDto.getNickName());
        }
        if (updateDto.getBirthDate() != null) {
            customer.setBirthDate(updateDto.getBirthDate());
        }
        if (updateDto.getBirthTimePeriod() != null) {
            customer.setBirthTimePeriod(updateDto.getBirthTimePeriod());
        }
        if (updateDto.getSex() != null) {
            customer.setSex(updateDto.getSex());
        }
        if (StringUtils.isNotBlank(updateDto.getAddress())) {
            customer.setAddress(updateDto.getAddress());
        }
        customer.setUpdateTime(DateUtils.getNowDate());
        return customerMapper.updateCustomer(customer);
    }

    public int updateCustomerByInfo(Customer customer) {
        customer.setUpdateTime(DateUtils.getNowDate());
        return customerMapper.updateCustomer(customer);
    }


    /**
     * 查询api-客户信息列表
     *
     * @param customer api-客户信息
     * @return api-客户信息
     */

    public List<Customer> selectCustomerList(Customer customer) {
        return customerMapper.selectCustomerList(customer);
    }

    public Customer selectCustomerByUserName(String username) {
        if (StringUtils.isBlank(username)) {
            return null;
        }
        return customerMapper.selectCustomerByUserName(username);
    }

    public Customer selectCustomerByShareNo(String shareNo) {
        if (StringUtils.isBlank(shareNo)) {
            return null;
        }
        return customerMapper.selectCustomerByPromotionNo(shareNo);
    }


    @Transactional(rollbackFor = Exception.class)
    public boolean registerCustomer(Customer customer) {
        String promotionNo = CommonUtils.generatePromotionNoNew(customer.getUserName());
        boolean flag = false;
        for (int i = 0; i < 5; i++) {
            Customer data = customerMapper.selectCustomerByPromotionNo(promotionNo);
            if (null == data) {
                flag = true;
                break;
            } else {
                promotionNo = CommonUtils.generatePromotionNoNew(customer.getUserName());
            }
        }
        if (!flag) {
            return flag;
        }
        customer.setShareNo(promotionNo);

        int res = customerMapper.insertCustomer(customer);

        return res > 0;
    }
}
