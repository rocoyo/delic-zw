package com.delic.web.domain.entity;

import com.delic.common.annotation.Excel;
import com.delic.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * api-客命盘报告表 customer
 *
 * @author delic
 * @date 2025-05-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerReport extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long customerId;


    @Excel(name = "阳历日期")
    private String solarDate;


    @Excel(name = "出生时段，0-12")
    private Integer timePeriod;


    @Excel(name = "性别 0-未知 1-男 2-女")
    private Integer sex;


    @Excel(name = "MBTI类型")
    private String mbti;


    @Excel(name = "紫薇斗数JSON")
    private String zwJson;

    @Excel(name = "紫薇斗数报告")
    private String zwReport;


}
