package com.delic.web.domain.entity;

import com.delic.common.annotation.Excel;
import com.delic.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * api-客户信息对象 customer
 * 
 * @author delic
 * @date 2025-05-17
 */
public class Customer extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long customerId;

    /** 用户账号 */
    @Excel(name = "用户账号")
    private String userName;

    /** 用户邮箱 */
    @Excel(name = "用户邮箱")
    private String userEmail;

    /** 用户手机号 */
    @Excel(name = "用户手机号")
    private String userPhone;

    /** 密码 */
    @Excel(name = "密码")
    private String password;

    /** 别名 */
    @Excel(name = "别名")
    private String nickName;

    /** 分享编号 */
    @Excel(name = "分享编号")
    private String shareNo;

    /** 我的分享人Id */
    @Excel(name = "我的分享人Id")
    private Long parentShareId;

    /** 我的成功分享次数 */
    @Excel(name = "我的成功分享次数")
    private Long shareNum;

    /** 帐号状态（0正常 1停用） */
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    private Integer status;

    /** 上次登入时间 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Excel(name = "上次登入时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date lastTime;

    /** 出生时间 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Excel(name = "出生时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date birthDate;

    /** 出生时段，0-未知 1-上午 2-下午 3-晚上 */
    @Excel(name = "出生时段，0-未知 1-上午 2-下午 3-晚上")
    private Integer birthTimePeriod;

    /** 性别 0-未知 1-男 2-女 */
    @Excel(name = "性别 0-未知 1-男 2-女")
    private Integer sex;

    /** 地址 */
    @Excel(name = "地址")
    private String address;

    public void setCustomerId(Long customerId) 
    {
        this.customerId = customerId;
    }

    public Long getCustomerId() 
    {
        return customerId;
    }

    public void setUserName(String userName) 
    {
        this.userName = userName;
    }

    public String getUserName() 
    {
        return userName;
    }

    public void setUserEmail(String userEmail) 
    {
        this.userEmail = userEmail;
    }

    public String getUserEmail() 
    {
        return userEmail;
    }

    public void setUserPhone(String userPhone) 
    {
        this.userPhone = userPhone;
    }

    public String getUserPhone() 
    {
        return userPhone;
    }

    public void setPassword(String password) 
    {
        this.password = password;
    }

    public String getPassword() 
    {
        return password;
    }

    public void setNickName(String nickName) 
    {
        this.nickName = nickName;
    }

    public String getNickName() 
    {
        return nickName;
    }

    public void setShareNo(String shareNo) 
    {
        this.shareNo = shareNo;
    }

    public String getShareNo() 
    {
        return shareNo;
    }

    public void setParentShareId(Long parentShareId) 
    {
        this.parentShareId = parentShareId;
    }

    public Long getParentShareId() 
    {
        return parentShareId;
    }

    public void setShareNum(Long shareNum) 
    {
        this.shareNum = shareNum;
    }

    public Long getShareNum() 
    {
        return shareNum;
    }

    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }

    public void setLastTime(Date lastTime) 
    {
        this.lastTime = lastTime;
    }

    public Date getLastTime() 
    {
        return lastTime;
    }

    public void setBirthDate(Date birthDate) 
    {
        this.birthDate = birthDate;
    }

    public Date getBirthDate() 
    {
        return birthDate;
    }

    public void setBirthTimePeriod(Integer birthTimePeriod) 
    {
        this.birthTimePeriod = birthTimePeriod;
    }

    public Integer getBirthTimePeriod() 
    {
        return birthTimePeriod;
    }

    public void setSex(Integer sex) 
    {
        this.sex = sex;
    }

    public Integer getSex() 
    {
        return sex;
    }

    public void setAddress(String address) 
    {
        this.address = address;
    }

    public String getAddress() 
    {
        return address;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("customerId", getCustomerId())
            .append("userName", getUserName())
            .append("userEmail", getUserEmail())
            .append("userPhone", getUserPhone())
            .append("password", getPassword())
            .append("nickName", getNickName())
            .append("shareNo", getShareNo())
            .append("parentShareId", getParentShareId())
            .append("shareNum", getShareNum())
            .append("status", getStatus())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("lastTime", getLastTime())
            .append("remark", getRemark())
            .append("birthDate", getBirthDate())
            .append("birthTimePeriod", getBirthTimePeriod())
            .append("sex", getSex())
            .append("address", getAddress())
            .toString();
    }
}
