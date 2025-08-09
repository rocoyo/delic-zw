package com.delic.web.mapper;


import com.delic.web.domain.entity.CustomerReport;

import java.util.List;

/**
 * api-客户命盘数据表Mapper接口
 *
 * @author delic
 * @date 2025-05-17
 */
public interface CustomerReportMapper {
    /**
     * 详情
     */
    public CustomerReport selectInfoByCustomerId(Long customerId);

    /**
     * 列表
     */
    public List<CustomerReport> selectList(CustomerReport customer);

    /**
     * 新增
     */
    public int insertCustomerReport(CustomerReport customer);

    /**
     * 修改
     */
    public int updateCustomerReport(CustomerReport customer);

    /**
     * 删除
     */
    public int deleteByCustomerId(Long customerId);

    /**
     * 批量删除
     */
    public int deleteByCustomerIds(String[] customerIds);

}
