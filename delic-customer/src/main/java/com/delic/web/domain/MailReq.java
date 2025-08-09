package com.delic.web.domain;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 */
@Data
public class MailReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "name can not be blank")
    private String name;

    @NotBlank(message = "country can not be blank")
    private String country;

    @NotBlank(message = "phone/whatapps can not be blank")
    private String phone;

    @NotBlank(message = "email can not be blank")
    private String email;

    private String company;

    private String website;

    private String message;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
