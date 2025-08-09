package com.delic.zwds.astro;

/**
 * 星耀类型 （主星 | 吉星 | 煞星 | 杂耀 | 桃花星 | 解神 | 禄存 | 天马）
 */
public enum ZwStarTypeEnum {
    major("major", "主星"),
    soft("soft", "吉星"),
    tough("tough", "煞星"),
    adjective("adjective", "杂耀"),
    flower("flower", "桃花星"),
    helper("helper", "解神"),
    lucun("lucun", "禄存"),

    tianma("tianma", "天马");

    private String code;
    private String name;

    ZwStarTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
