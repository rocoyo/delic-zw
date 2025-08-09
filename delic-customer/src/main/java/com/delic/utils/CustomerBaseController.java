package com.delic.utils;


import com.delic.common.constant.HttpStatus;
import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.common.core.page.PageDomain;
import com.delic.common.core.page.TableDataInfo;
import com.delic.common.core.page.TableSupport;
import com.delic.common.utils.DateUtils;
import com.delic.common.utils.PageUtils;
import com.delic.common.utils.StringUtils;
import com.delic.common.utils.sql.SqlUtil;
import com.delic.web.domain.BasePage;
import com.delic.web.domain.login.LoginCustomerVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;


public class CustomerBaseController {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                setValue(DateUtils.parseDate(text));
            }
        });
    }


    protected void startPage() {
        PageUtils.startPage();
    }


    protected void startPage(BasePage page) {
        PageUtils.startPage(page);
    }


    protected void startOrderBy() {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        if (StringUtils.isNotEmpty(pageDomain.getOrderBy())) {
            String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.orderBy(orderBy);
        }
    }


    protected void clearPage() {
        PageUtils.clearPage();
    }


    @SuppressWarnings({"rawtypes", "unchecked"})
    protected TableDataInfo getDataTable(List<?> list) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(new PageInfo(list).getTotal());
        return rspData;
    }


    public AjaxCustomerResult success() {
        return AjaxCustomerResult.success();
    }


    public AjaxCustomerResult error() {
        return AjaxCustomerResult.error();
    }


//    public AjaxCustomerResult success(String message)
//    {
//        return AjaxCustomerResult.success(message);
//    }


    public AjaxCustomerResult success(Object data) {
        return AjaxCustomerResult.success(data);
    }


    public AjaxCustomerResult error(String message) {
        return AjaxCustomerResult.error(message);
    }


    public AjaxCustomerResult warn(String message) {
        return AjaxCustomerResult.warn(message);
    }


    protected AjaxCustomerResult toAjax(int rows) {
        return rows > 0 ? AjaxCustomerResult.success() : AjaxCustomerResult.error();
    }


    protected AjaxCustomerResult toAjax(boolean result) {
        return result ? success() : error();
    }


    public String redirect(String url) {
        return StringUtils.format("redirect:{}", url);
    }


    public LoginCustomerVo getLoginUser() {
        return CustomerSecurityUtils.getLoginUser();
    }

    public Long getUserId() {
        return getLoginUser().getUserId();
    }


    public String getUsername() {
        return getLoginUser().getUsername();
    }
}
