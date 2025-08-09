package com.delic.web.domain.login;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;


@Data
public class EmailCaptchaBody {

    @NotBlank(message = "{customer.login.username.null}")
    @Size(min = 4, max = 32, message = "{customer.login.username.length}")
    private String username;

    @NotBlank(message = "{graphic.error}")
    private String captcha;

    @NotBlank(message = "{graphic.error}")
    private String uuid;

}
