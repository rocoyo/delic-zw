package com.delic.web.domain.dto;

import com.delic.common.annotation.Excel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * api-客户命盘数据表 customer
 *
 * @author delic
 * @date 2025-05-17
 */
@Data
public class CustomerReportSubmitDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long customerId;

    @NotBlank(message = "阳历日期不能为空")
    private String solarDate;

    @NotNull(message = "出生时段不能为空")
    private Integer timeIndex;

    @NotBlank(message = "性别不能为空")
    private String gender;

    @NotBlank(message = "MBTI不能为空")
    private String mbti;

    @NotBlank(message = "命盘数据不能为空")
    private String zwJson;

    @NotBlank(message = "报告不能为空")
    private String zwReport;


}
