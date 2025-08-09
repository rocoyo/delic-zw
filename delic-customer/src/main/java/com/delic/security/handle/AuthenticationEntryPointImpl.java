package com.delic.security.handle;

import com.alibaba.fastjson2.JSON;
import com.delic.common.constant.HttpStatus;
import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.common.utils.ServletUtils;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;


@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {
    private static final long serialVersionUID = -8970718410437077606L;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        int code = HttpStatus.UNAUTHORIZED;
//        String msg = MessageUtils.message("auth.url",request.getRequestURI());
        ServletUtils.renderString(response, JSON.toJSONString(AjaxCustomerResult.error(code, "认证失败，无法访问系统资源")));
    }
}
