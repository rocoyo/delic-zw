package com.delic.web.domain.login;

import com.alibaba.fastjson2.annotation.JSONField;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;


public class LoginCustomerVo implements UserDetails {
    private static final long serialVersionUID = 1L;


    private Long userId;


    private String token;


    private Long loginTime;


    private Long expireTime;


    private CustomerLoginVo user;

    public LoginCustomerVo() {
    }

    public LoginCustomerVo(CustomerLoginVo user) {
        this.user = user;
    }

    public LoginCustomerVo(Long userId, CustomerLoginVo user) {
        this.userId = userId;
        this.user = user;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    @JSONField(serialize = false)
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }


    @JSONField(serialize = false)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }


    @JSONField(serialize = false)
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }


    @JSONField(serialize = false)
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }


    @JSONField(serialize = false)
    @Override
    public boolean isEnabled() {
        return true;
    }

    public Long getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Long loginTime) {
        this.loginTime = loginTime;
    }

    public Long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Long expireTime) {
        this.expireTime = expireTime;
    }

    public CustomerLoginVo getUser() {
        return user;
    }

    public void setUser(CustomerLoginVo user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }
}
