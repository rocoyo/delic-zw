package com.delic.utils;


import com.delic.common.constant.HttpStatus;
import com.delic.common.exception.ServiceException;
import com.delic.web.domain.login.LoginCustomerVo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


public class CustomerSecurityUtils {
    public static Long getUserId() {
        try {
            return getLoginUser().getUserId();
        } catch (Exception e) {
            throw new ServiceException("账户状态异常，请联系客服。", HttpStatus.UNAUTHORIZED);
        }
    }


    public static String getUsername() {
        try {
            return getLoginUser().getUsername();
        } catch (Exception e) {
            throw new ServiceException("账户状态异常，请联系客服。", HttpStatus.UNAUTHORIZED);
        }
    }


    public static LoginCustomerVo getLoginUser() {
        try {
            return (LoginCustomerVo) getAuthentication().getPrincipal();
        } catch (Exception e) {
            throw new ServiceException("账户状态异常，请联系客服。", HttpStatus.UNAUTHORIZED);
        }
    }


    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }


    public static String encryptPassword(String password) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.encode(password);
    }


    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }


    public static boolean isAdmin(Long userId) {
        return userId != null && 1L == userId;
    }
}
