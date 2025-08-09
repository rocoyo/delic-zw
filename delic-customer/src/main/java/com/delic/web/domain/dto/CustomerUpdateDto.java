package com.delic.web.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;
import java.util.Date;

/**
 * api-客户信息对象 customer
 *
 * @author delic
 * @date 2025-05-17
 */
@Data
public class CustomerUpdateDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户手机号
     */
    @Length(max = 16,message = "手机号不能超过16字符")
    private String userPhone;

    /**
     * 别名
     */
    @Length(max = 32,message = "别名不能超过32字符")
    private String nickName;

    /**
     * 出生时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthDate;

    /**
     * 出生时段，0-未知 1-上午 2-下午 3-晚上
     */
    @Range(min = 0,max = 11,message = "出生时段超出取值范围")
    private Integer birthTimePeriod;

    /**
     * 性别 0-未知 1-男 2-女
     */
    @Range(min = 1,max = 2,message = "性别超出取值范围")
    private Integer sex;

    /**
     * 地址
     */
    @Length(max = 255,message = "地址不能超过255字符")
    private String address;


}
