package com.delic.security.filter;


import com.delic.common.utils.StringUtils;
import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.login.LoginCustomerVo;
import com.delic.web.service.CustomerTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    @Autowired
    private CustomerTokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        LoginCustomerVo loginUser = tokenService.getLoginCustomerVo(request);
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNull(CustomerSecurityUtils.getAuthentication())) {
//            if (loginUser.getUser().getStatus() == 1) {
//                throw new ServiceException(MessageUtils.message("user.blocked"), HttpStatus.UNAUTHORIZED);
//            }
            tokenService.verifyToken(loginUser);
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
        chain.doFilter(request, response);
    }
}
