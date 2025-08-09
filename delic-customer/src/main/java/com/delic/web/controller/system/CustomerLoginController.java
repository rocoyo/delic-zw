package com.delic.web.controller.system;

import com.delic.utils.CustomerBaseController;
import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.web.domain.login.CustomerLoginBody;
import com.delic.web.domain.login.EmailCaptchaBody;
import com.delic.web.service.CustomerLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/customer")
public class CustomerLoginController extends CustomerBaseController {

    @Autowired
    private CustomerLoginService customerLoginService;

    @PostMapping("/captchaEmail")
    public AjaxCustomerResult captcha(@RequestBody @Validated EmailCaptchaBody loginBody) {
        customerLoginService.createEmailCaptcha(loginBody.getUsername(), loginBody.getUuid(), loginBody.getCaptcha());
        return AjaxCustomerResult.success(1);
    }

    @PostMapping("/login")
    public AjaxCustomerResult login(@RequestBody @Validated CustomerLoginBody loginBody) {
        AjaxCustomerResult ajax = AjaxCustomerResult.success();
        customerLoginService.login(loginBody.getUsername(),
                loginBody.getCode(),
                loginBody.getUuid(),
                loginBody.getCaptcha(),
                loginBody.getShareNo(),
                ajax);
        return ajax;
    }


}
