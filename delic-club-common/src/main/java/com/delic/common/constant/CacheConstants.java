package com.delic.common.constant;


public class CacheConstants {

    //admin


    public static final String LOGIN_TOKEN_KEY = "login_tokens:";


    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";


    public static final String CAPTCHA_CODE_NUM_KEY = "captcha_codes:num:";


    public static final String SYS_CONFIG_KEY = "sys_config:";

    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";


    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";


    //admin

    //common


    public static final String BASE_CONFIG_KEY = "config:base";
    public static final String ROBOT_CONFIG_KEY = "sys_config:robot";
    public static final String SERVICE_CONFIG_KEY = "config:service";

    public static final String VIDEO_MAXID_KEY = "video:maxid";

    public static final String CUSTOMER_USER_KEY = "customer:login_user:";

    public static final String LIKE_TASK_LIMIT_KEY = "config:like:task_limit";
    public static final String LIKE_TASK_TODAY_KEY = "config:like:task_today";

    public static final String limitScriptText = "local key = KEYS[1]\n" +
            "local count = tonumber(ARGV[1])\n" +
            "local time = tonumber(ARGV[2])\n" +
            "local current = redis.call('get', key);\n" +
            "if current and tonumber(current) > count then\n" +
            "    return tonumber(current);\n" +
            "end\n" +
            "current = redis.call('incr', key)\n" +
            "if tonumber(current) == 1 then\n" +
            "    redis.call('expire', key, time)\n" +
            "end\n" +
            "return tonumber(current);";

    public static final String likeTaskLimitScriptText = "local key = KEYS[1]\n" +
            "local keytoday = KEYS[2]\n" +
            "local current = redis.call('get', key);\n" +
            "if current and tonumber(current) < 1 then\n" +
            "    return tonumber(-1);\n" +
            "end\n" +
            "current = redis.call('decr', key)\n" +
            "  redis.call('incr', keytoday)\n" +
            "return tonumber(current);";

    public static final String likeTaskEditScriptText = "local key = KEYS[1]\n" +
            "local count = tonumber(ARGV[1])\n" +
            "  redis.call('set', key, tostring(count))\n" +
            "return tonumber(count);";


    //common

    //customer

    public static final String CUSTOMER_CAPTCHA_CODE_KEY = "customer:captcha_codes:";


    public static final String CUSTOMER_LOGIN_TOKEN_KEY = "customer:login_tokens:";
    public static final String CUSTOMER_INFO_TOKEN_KEY = "customer:info:";
    public static final String VIDEO_USER_KEY = "video:user:";

    public static final String CUSTOMER_PROMOTION_NUM_KEY = "customer:promotion:";

    //customer

}
