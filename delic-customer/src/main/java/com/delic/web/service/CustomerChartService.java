package com.delic.web.service;

import com.delic.common.core.text.Convert;
import com.delic.common.utils.DateUtils;
import com.delic.common.utils.StringUtils;
import com.delic.web.domain.dto.CustomerChartSubmitDto;
import com.delic.web.domain.entity.CustomerChart;
import com.delic.web.mapper.CustomerChartMapper;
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
public class CustomerChartService {

    @Autowired
    private CustomerChartMapper customerChartMapper;

    /**
     * 查询
     */
    public CustomerChart selectInfoByCustomerId(Long customerId) {
        return customerChartMapper.selectInfoByCustomerId(customerId);
    }

    /**
     * 列表
     */

    public List<CustomerChart> selectList(CustomerChart customerChart) {
        return customerChartMapper.selectList(customerChart);
    }

    /**
     * 新增
     */

    public int insertCustomerChart(CustomerChart customerChart) {
        customerChart.setCreateTime(DateUtils.getNowDate());
        return customerChartMapper.insertCustomerChart(customerChart);
    }

    /**
     * 修改
     */

    public int updateCustomerChart(CustomerChart customerChart) {
        customerChart.setUpdateTime(DateUtils.getNowDate());
        return customerChartMapper.updateCustomerChart(customerChart);
    }

    /**
     * 批量删除
     */

    public int deleteByCustomerIds(String customerIds) {
        return customerChartMapper.deleteByCustomerIds(Convert.toStrArray(customerIds));
    }

    /**
     * 删除
     */

    public int deleteByCustomerId(Long customerId) {
        return customerChartMapper.deleteByCustomerId(customerId);
    }


    public int chartSubmit(CustomerChartSubmitDto submitDto) {

        // 查询出是否已有数据,已有则替换
        CustomerChart customerChart = customerChartMapper.selectInfoByCustomerId(submitDto.getCustomerId());
        if (customerChart == null) {
            customerChart = new CustomerChart();
            customerChart.setCustomerId(submitDto.getCustomerId());
            customerChart.setSolarDate(submitDto.getSolarDate());
            customerChart.setTimePeriod(submitDto.getTimeIndex());
            customerChart.setSex(Objects.equals(submitDto.getGender(), "男") ? 1 : 2);
            customerChart.setMbti(submitDto.getMbti());
            customerChart.setZwJson(submitDto.getZwJson());

            customerChartMapper.insertCustomerChart(customerChart);
        } else {
            if (StringUtils.isNotBlank(submitDto.getSolarDate())) {
                customerChart.setSolarDate(submitDto.getSolarDate());
            }
            if (submitDto.getTimeIndex() != null) {
                customerChart.setTimePeriod(submitDto.getTimeIndex());
            }
            if (StringUtils.isNotBlank(submitDto.getGender())) {
                customerChart.setSex(Objects.equals(submitDto.getGender(), "男") ? 1 : 2);
            }
            if (StringUtils.isNotBlank(submitDto.getMbti())) {
                customerChart.setMbti(submitDto.getMbti());
            }
            if (StringUtils.isNotBlank(submitDto.getZwJson())) {
                customerChart.setZwJson(submitDto.getZwJson());
            }
            return customerChartMapper.updateCustomerChart(customerChart);
        }
        return 0;
    }


}
