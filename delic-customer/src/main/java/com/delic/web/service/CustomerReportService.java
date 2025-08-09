package com.delic.web.service;

import com.delic.common.core.text.Convert;
import com.delic.common.utils.DateUtils;
import com.delic.common.utils.StringUtils;
import com.delic.web.domain.dto.CustomerChartSubmitDto;
import com.delic.web.domain.dto.CustomerReportSubmitDto;
import com.delic.web.domain.entity.CustomerChart;
import com.delic.web.domain.entity.CustomerReport;
import com.delic.web.mapper.CustomerReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * api-客户命盘数据表Service业务层处理
 *
 * @author delic
 * @date 2025-05-17
 */
@Service
public class CustomerReportService {

    @Autowired
    private CustomerReportMapper customerReportMapper;

    /**
     * 查询
     */
    public CustomerReport selectInfoByCustomerId(Long customerId) {
        return customerReportMapper.selectInfoByCustomerId(customerId);
    }

    /**
     * 列表
     */

    public List<CustomerReport> selectList(CustomerReport customerReport) {
        return customerReportMapper.selectList(customerReport);
    }

    /**
     * 新增
     */

    public int insertCustomerReport(CustomerReport customerReport) {
        customerReport.setCreateTime(DateUtils.getNowDate());
        return customerReportMapper.insertCustomerReport(customerReport);
    }

    /**
     * 修改
     */

    public int updateCustomerReport(CustomerReport customerReport) {
        customerReport.setUpdateTime(DateUtils.getNowDate());
        return customerReportMapper.updateCustomerReport(customerReport);
    }

    /**
     * 批量删除
     */

    public int deleteByCustomerIds(String customerIds) {
        return customerReportMapper.deleteByCustomerIds(Convert.toStrArray(customerIds));
    }

    /**
     * 删除
     */
    public int deleteByCustomerId(Long customerId) {
        return customerReportMapper.deleteByCustomerId(customerId);
    }

    public int reportSubmit(CustomerReportSubmitDto submitDto) {

        // 查询出是否已有数据,已有则替换
        CustomerReport customerReport = customerReportMapper.selectInfoByCustomerId(submitDto.getCustomerId());
        if (customerReport == null) {
            customerReport = new CustomerReport();
            customerReport.setCustomerId(submitDto.getCustomerId());
            customerReport.setSolarDate(submitDto.getSolarDate());
            customerReport.setTimePeriod(submitDto.getTimeIndex());
            customerReport.setSex(Objects.equals(submitDto.getGender(), "男") ? 1 : 2);
            customerReport.setMbti(customerReport.getMbti());
            customerReport.setZwJson(customerReport.getZwJson());
            customerReport.setZwReport(customerReport.getZwReport());

            customerReportMapper.insertCustomerReport(customerReport);
        } else {
            if (StringUtils.isNotBlank(submitDto.getSolarDate())) {
                customerReport.setSolarDate(customerReport.getSolarDate());
            }
            if (submitDto.getTimeIndex() != null) {
                customerReport.setTimePeriod(submitDto.getTimeIndex());
            }
            if (StringUtils.isNotBlank(submitDto.getGender())) {
                customerReport.setSex(Objects.equals(submitDto.getGender(), "男") ? 1 : 2);
            }
            if (StringUtils.isNotBlank(submitDto.getMbti())) {
                customerReport.setMbti(customerReport.getMbti());
            }
            if (StringUtils.isNotBlank(submitDto.getZwJson())) {
                customerReport.setZwJson(customerReport.getZwJson());
            }
            if (StringUtils.isNotBlank(submitDto.getZwReport())) {
                customerReport.setZwReport(customerReport.getZwReport());
            }
            return customerReportMapper.updateCustomerReport(customerReport);
        }
        return 0;
    }

}
