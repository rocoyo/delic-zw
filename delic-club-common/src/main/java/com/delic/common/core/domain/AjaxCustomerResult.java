package com.delic.common.core.domain;


import com.delic.common.constant.HttpStatus;

import java.util.HashMap;
import java.util.Objects;


public class AjaxCustomerResult extends HashMap<String, Object> {
    private static final long serialVersionUID = 1L;


    public static final String CODE_TAG = "code";


    public static final String MSG_TAG = "msg";


    public static final String DATA_TAG = "data";


    public AjaxCustomerResult() {
    }


    public AjaxCustomerResult(int code, String msg) {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
    }


    public AjaxCustomerResult(int code, String msg, Object data) {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
//        if (StringUtils.isNotNull(data))
//        {
        super.put(DATA_TAG, data);
//        }
    }

    public static AjaxCustomerResult success() {
        return new AjaxCustomerResult(HttpStatus.SUCCESS, "操作成功", null);
    }


    public static AjaxCustomerResult success(Object data) {
        return AjaxCustomerResult.success("操作成功", data);
    }


//    public static AjaxCustomerResult success(String msg)
//    {
//        return AjaxCustomerResult.success(msg, null);
//    }


    public static AjaxCustomerResult success(String msg, Object data) {
        return new AjaxCustomerResult(HttpStatus.SUCCESS, msg, data);
    }


    public static AjaxCustomerResult warn(String msg) {
        return AjaxCustomerResult.warn(msg, null);
    }


    public static AjaxCustomerResult warn(String msg, Object data) {
        return new AjaxCustomerResult(HttpStatus.WARN, msg, data);
    }


    public static AjaxCustomerResult error() {
        return AjaxCustomerResult.error("操作失败");
    }


    public static AjaxCustomerResult error(String msg) {
        return AjaxCustomerResult.error(msg, null);
    }


    public static AjaxCustomerResult error(String msg, Object data) {
        return new AjaxCustomerResult(HttpStatus.ERROR, msg, data);
    }


    public static AjaxCustomerResult error(int code, String msg) {
        return new AjaxCustomerResult(code, msg, null);
    }


    public boolean isSuccess() {
        return Objects.equals(HttpStatus.SUCCESS, this.get(CODE_TAG));
    }


    public boolean isWarn() {
        return Objects.equals(HttpStatus.WARN, this.get(CODE_TAG));
    }


    public boolean isError() {
        return Objects.equals(HttpStatus.ERROR, this.get(CODE_TAG));
    }


    @Override
    public AjaxCustomerResult put(String key, Object value) {
        super.put(key, value);
        return this;
    }
}
