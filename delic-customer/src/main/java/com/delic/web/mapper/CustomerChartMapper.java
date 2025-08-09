package com.delic.web.mapper;


import com.delic.web.domain.entity.CustomerChart;

import java.util.List;

/**
 * api-客户命盘数据表Mapper接口
 *
 * @author delic
 * @date 2025-05-17
 */
public interface CustomerChartMapper {
    /**
     * 详情
     */
    public CustomerChart selectInfoByCustomerId(Long customerId);

    /**
     * 列表
     */
    public List<CustomerChart> selectList(CustomerChart customer);

    /**
     * 新增
     */
    public int insertCustomerChart(CustomerChart customer);

    /**
     * 修改
     */
    public int updateCustomerChart(CustomerChart customer);

    /**
     * 删除
     */
    public int deleteByCustomerId(Long customerId);

    /**
     * 批量删除
     */
    public int deleteByCustomerIds(String[] customerIds);

}
