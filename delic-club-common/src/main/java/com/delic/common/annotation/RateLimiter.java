package com.delic.common.annotation;


import com.delic.common.enums.LimitType;

import java.lang.annotation.*;


@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {
    /**
     * 限流key
     */
    public String key() default "customer:rate_limit:";

    /**
     * 限流时间,单位秒
     */
    public int time() default 60;

    /**
     * 限流次数
     */
    public int count() default 30;

    /**
     * 限流类型
     */
    public LimitType limitType() default LimitType.DEFAULT;
}
