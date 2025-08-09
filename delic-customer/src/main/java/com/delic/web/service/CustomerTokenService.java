package com.delic.web.service;

import com.delic.utils.RedisCache;
import com.delic.common.constant.CacheConstants;
import com.delic.common.constant.Constants;

import com.delic.common.utils.StringUtils;
import com.delic.common.utils.uuid.IdUtils;
import com.delic.web.domain.login.LoginCustomerVo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


@Component
public class CustomerTokenService {
    private static final Logger log = LoggerFactory.getLogger(CustomerTokenService.class);

    @Value("${token.header}")
    private String header;

    @Value("${token.secret}")
    private String secret;

    @Value("${token.expireTime}")
    private int expireTime;

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    private static final Long MILLIS_MINUTE_TEN = 24 * 60 * 60 * 1000L;

    @Autowired
    private RedisCache redisCache;


    public LoginCustomerVo getLoginCustomerVo(HttpServletRequest request) {

        String token = getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            try {
                Claims claims = parseToken(token);

                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
                String userKey = getTokenKey(uuid);
                LoginCustomerVo user = redisCache.getCacheObject(userKey);
                if (null != user) {
                    String key = CacheConstants.CUSTOMER_USER_KEY + user.getUserId();
                    String userKeyCache = redisCache.getCacheObject(key);
                    if (StringUtils.isBlank(userKeyCache) || !Objects.equals(userKeyCache, userKey)) {
                        redisCache.deleteObject(userKey);
                        return null;
                    }
//                    if (!redisCache.hasKey(key)) {
//                        return null;
//                    }
                }
                return user;
            } catch (Exception e) {
                log.error("Description Failed to obtain user information'{}'", e.getMessage());
            }
        }
        return null;
    }

//    public LoginCustomerVo getLoginCustomerVo(ServerHttpRequest request) {
//
//        HttpHeaders headers = request.getHeaders();
//        String token = null;
//        // 检查请求头中是否有Authorization字段
//        if (headers.containsKey(header)) {
//            String authHeader = headers.getFirst(header);
//            if (authHeader != null && authHeader.startsWith(Constants.TOKEN_PREFIX)) {
//                 token = authHeader.substring(Constants.TOKEN_PREFIX.length());
//            }
//        }
//
//        if (StringUtils.isNotEmpty(token)) {
//            try {
//                Claims claims = parseToken(token);
//
//                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
//                String userKey = getTokenKey(uuid);
//                LoginCustomerVo user = redisCache.getCacheObject(userKey);
//                if (null != user) {
//                    String key = CacheConstants.CUSTOMER_USER_KEY + user.getUserId();
//                    String userKeyCache = redisCache.getCacheObject(key);
//                    if (StringUtils.isBlank(userKeyCache) || !Objects.equals(userKeyCache, userKey)) {
//                        redisCache.deleteObject(userKey);
//                        return null;
//                    }
////                    if (!redisCache.hasKey(key)) {
////                        return null;
////                    }
//                }
//                return user;
//            } catch (Exception e) {
//                log.error("Description Failed to obtain user information'{}'", e.getMessage());
//            }
//        }
//        return null;
//    }


    public void setLoginCustomerVo(LoginCustomerVo LoginCustomerVo) {
        if (StringUtils.isNotNull(LoginCustomerVo) && StringUtils.isNotEmpty(LoginCustomerVo.getToken())) {
            refreshToken(LoginCustomerVo);
        }
    }


    public void delLoginCustomerVo(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token);
            redisCache.deleteObject(userKey);
        }
    }


    public String createToken(LoginCustomerVo LoginCustomerVo) {
        String token = IdUtils.fastUUID();
        LoginCustomerVo.setToken(token);
//        setUserAgent(LoginCustomerVo);
        refreshToken(LoginCustomerVo);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_USER_KEY, token);
        return createToken(claims);
    }


    public void verifyToken(LoginCustomerVo LoginCustomerVo) {
        long expireTime = LoginCustomerVo.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
            refreshToken(LoginCustomerVo);
        }
    }


    public void refreshToken(LoginCustomerVo loginCustomerVo) {
        loginCustomerVo.setLoginTime(System.currentTimeMillis());
        loginCustomerVo.setExpireTime(loginCustomerVo.getLoginTime() + expireTime * MILLIS_MINUTE);
        // 根据uuid将LoginCustomerVo缓存
        String userKey = getTokenKey(loginCustomerVo.getToken());
        redisCache.setCacheObject(userKey, loginCustomerVo, expireTime, TimeUnit.MINUTES);
        redisCache.setCacheObject(CacheConstants.CUSTOMER_USER_KEY + loginCustomerVo.getUserId(), userKey, expireTime, TimeUnit.MINUTES);
    }


//    public void setUserAgent(LoginCustomerVo LoginCustomerVo)
//    {
//        UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
//        String ip = IpUtils.getIpAddr();
//        LoginCustomerVo.setIpaddr(ip);
//        LoginCustomerVo.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
//        LoginCustomerVo.setBrowser(userAgent.getBrowser().getName());
//        LoginCustomerVo.setOs(userAgent.getOperatingSystem().getName());
//    }


    private String createToken(Map<String, Object> claims) {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        return token;
    }


    private Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }


    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }


    private String getToken(HttpServletRequest request) {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid) {
        return CacheConstants.CUSTOMER_LOGIN_TOKEN_KEY + uuid;
    }
}
