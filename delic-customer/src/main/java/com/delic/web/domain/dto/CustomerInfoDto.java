package com.delic.web.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * api-客户信息对象 customer
 *
 * @author delic
 * @date 2025-05-17
 */
@Data
public class CustomerInfoDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long customerId;

    /**
     * 用户账号
     */
    private String userName;

    /**
     * 用户手机号
     */
    private String userPhone;

    /**
     * 别名
     */
    private String nickName;


    /**
     * 分享编号
     */
    private String shareNo;


    /**
     * 我的分享人Id
     */
    private Long parentShareId;

    /**
     * 我的成功分享次数
     */
    private Long shareNum;

    /**
     * 帐号状态（0正常 1停用）
     */
    private Integer status;

    /**
     * 上次登入时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date lastTime;

    /**
     * 出生时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthDate;

    /**
     * 出生时段，0-未知 1-上午 2-下午 3-晚上
     */
    private Integer birthTimePeriod;

    /**
     * 性别 0-未知 1-男 2-女
     */
    private Integer sex;

    /**
     * 地址
     */
    private String address;


}
