package com.delic.web.service;


import com.delic.common.enums.UserStatus;
import com.delic.common.exception.ServiceException;
import com.delic.common.utils.StringUtils;
import com.delic.security.context.AuthenticationContextHolder;

import com.delic.web.domain.login.CustomerLoginVo;
import com.delic.web.domain.login.LoginCustomerVo;
import com.delic.web.domain.entity.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private CustomerService userService;

//    @Autowired
//    private SysPasswordService passwordService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        username = username.trim();
        Customer user = userService.selectCustomerByUserName(username);
        int status = 0;
        if (StringUtils.isNull(user)) {
            log.info("Login user：{} inexistence.", username);

            user = new Customer();
            user.setUserName(username);
            user.setUserEmail(username);
            Authentication usernamePasswordAuthenticationToken = AuthenticationContextHolder.getContext();
            String password = usernamePasswordAuthenticationToken.getCredentials().toString();
            user.setPassword(password);
            user.setNickName(username);
            status = 10;
            if (!userService.registerCustomer(user)) {
                throw new ServiceException("账号获取失败，请联系客服");
            }
        } else if (UserStatus.DELETED.getCode().equals(user.getStatus())) {
            log.info("Login user：{} Have been deleted.", username);
            throw new ServiceException("账号已禁用，请联系客服");
        } else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            log.info("Login user：{} Have been deleted.", username);
            throw new ServiceException("账号已禁用，请联系客服");
        }
        user.setStatus(status);
//        passwordService.validate(user);
        return createLoginUser(user);
    }

    public UserDetails createLoginUser(Customer user) {
//        user.setPassword(null);
        return new LoginCustomerVo(user.getCustomerId(),
                new CustomerLoginVo(
                        user.getCustomerId(),
                        user.getUserName(),
                        user.getNickName(),
                        user.getStatus()
                ));
    }
}
