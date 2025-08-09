package com.delic.zwds.astro;

/**
 * 范围：本命｜大限｜流年|流月|流日|流时
 */
public enum ZwScopeEnum {
    origin("origin", "本命"),
    decadal("decadal", "大限"),
    yearly("yearly", "流年"),
    monthly("monthly", "流月"),
    daily("daily", "流日"),

    hourly("hourly", "流时");

    private String code;
    private String name;

    ZwScopeEnum(String code, String name) {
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
