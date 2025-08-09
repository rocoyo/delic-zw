package com.delic.web.domain.login;

import lombok.Data;

@Data
public class CustomerLoginVo {
    private static final long serialVersionUID = 1L;


    private Long customerId;

    private String username;

    private String nickName;

    private String password;

    private Integer status;

    public CustomerLoginVo() {
    }

    public CustomerLoginVo(Long customerId,
                           String username,
                           String nickName,
                           Integer status) {
        this.customerId = customerId;
        this.username = username;
        this.nickName = nickName;
        this.status = status;
        this.password = "$2a$10$AzAOzZSEq/55yingGaOELeWzD/O3MXDUy2/8KkFcT9n1mLIFXZpBe";
    }
}
