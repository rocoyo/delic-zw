package com.delic.security.filter;

import com.delic.common.exception.ServiceException;
import com.delic.common.utils.StringUtils;
import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.login.LoginCustomerVo;
import com.delic.web.service.CustomerTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description
 **/
@Component
public class AuthWebFilter implements WebFilter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private CustomerTokenService tokenService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        HttpHeaders headers = request.getHeaders();

        LoginCustomerVo loginUser = tokenService.getLoginCustomerVo((HttpServletRequest) request);
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNull(CustomerSecurityUtils.getAuthentication())) {

            tokenService.verifyToken(loginUser);
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails((HttpServletRequest) request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            // 验证通过，继续处理请求
            return chain.filter(exchange);
        }

        // 未授权请求
        return Mono.error(new ServiceException("认证失败", HttpStatus.UNAUTHORIZED.value()));

        // 未授权请求
//        return ServerResponse.status(HttpStatus.UNAUTHORIZED)
//                .build()
//                .flatMap(response -> response.writeTo(exchange.getResponse(), new ResponseContext()));
    }

    private boolean validateToken(String token) {
        // 实际项目中应该调用JWT验证服务
        return token != null && token.length() > 10; // 简单示例，实际需要更复杂的验证
    }
}