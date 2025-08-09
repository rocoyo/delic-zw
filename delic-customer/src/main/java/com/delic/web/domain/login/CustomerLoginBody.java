package com.delic.web.domain.login;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;


@Data
public class CustomerLoginBody {

    @NotBlank(message = "{customer.login.username.null}")
    @Size(min = 4, max = 32, message = "{customer.login.username.length}")
    private String username;

    @NotBlank(message = "{customer.login.code.null}")
    @Size(min = 6, max = 6, message = "{customer.login.code.length}")
    private String code;

    @NotBlank(message = "{graphic.error}")
    private String captcha;

    @NotBlank(message = "{graphic.error}")
    private String uuid;


    /**
     * 分享的编号
     */
    private String shareNo;

}
